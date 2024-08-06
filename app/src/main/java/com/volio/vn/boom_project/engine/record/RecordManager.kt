package com.volio.vn.boom_project.engine.record

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Point
import android.hardware.display.DisplayManager
import android.media.CamcorderProfile
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.projection.MediaProjection
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.util.Size
import android.view.Display
import android.view.Surface
import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.extension.displayManager
import com.volio.vn.boom_project.extension.hasStoragePermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.projectionManager
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.SizeEncoderUtils
import com.volio.vn.common.utils.getScreenHeight
import java.io.File
import java.io.IOException
import java.security.Permission
import javax.inject.Inject


class RecordManager @Inject constructor(
    private val application: Application
): RecordController {

    private var stateRecordCurrent = MutableLiveData(StateRecord.STOPPED)
//    private var recorder: MediaRecorder? = null
    private var videoEncoder: MediaCodec? = null
    private var mediaMuxer: MediaMuxer? = null
    private var surface: Surface? = null
    private var screenPoint: Point? = null

    private var projection: MediaProjection? = null
    private val handler = Handler(Looper.getMainLooper())
    private var outputFile: File? = null
    private var trackIndex = -1
    private var muxerStarted = false
    private var encoderCallback: MediaCodec.Callback? = null

    // With api lower 33 (With api > 33 must be register intent projection for each times record)
    private var intent: Intent? = null
    private var resultCode: Int? = null


    override fun onPreparing() {
        val profile: CamcorderProfile = CamcorderProfile.get(CamcorderProfile.QUALITY_HIGH)

//        recorder = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.R) MediaRecorder(application) else MediaRecorder()

//        if (MMKVUtils.hasRecord) recorder?.setAudioSource(MediaRecorder.AudioSource.MIC)
//        recorder?.setVideoSource(MediaRecorder.VideoSource.SURFACE)
//        recorder?.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
//        recorder?.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
//        recorder?.setVideoEncoder(MediaRecorder.VideoEncoder.MPEG_4_SP)
//        recorder?.setOutputFile(fileResult?.absolutePath)
//        recorder?.prepare()

        // Lấy thông tin kích thước và tỉ lệ màn hình
        val display = application.displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)
        // Khởi tạo các thành phần
        initCallback()
        prepareVideoEncoder(metrics.widthPixels, metrics.heightPixels)
        initMuxer()
        initVirtualDisplay(metrics)
    }

    private fun initMuxer() {
        try {
            outputFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString() + "/video",
                "Screen-record-" + java.lang.Long.toHexString(System.currentTimeMillis()) + ".mp4")
            if (outputFile?.parentFile?.exists() == false) {
                outputFile?.parentFile?.mkdirs()
            }
            outputFile?.let {
                mediaMuxer = MediaMuxer(it.canonicalPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            }
        } catch (ioe: IOException) {
            throw java.lang.RuntimeException("MediaMuxer creation failed", ioe)
        }
    }

    private fun initVirtualDisplay(metrics: DisplayMetrics) {
        projection?.createVirtualDisplay(
            "Recording Display",
            metrics.widthPixels,
            metrics.heightPixels,
            metrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,  /* flags */
            surface,
            null,  /* callback */
            null /* handler */
        )
    }

    private fun prepareVideoEncoder(width: Int, height: Int) {
        val fps = 30
        val size = SizeEncoderUtils.getSizeSupport(Size(width, height))
        val mWidth = size?.width ?: 720
        val mHeight = size?.height ?: 1492
        val bitRate = (mWidth * mHeight * fps * Constants.bppForH264).toInt() / 1000
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, mWidth, mHeight)
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
        format.setInteger(MediaFormat.KEY_BIT_RATE, bitRate) // 16Mbps
        format.setInteger(MediaFormat.KEY_FRAME_RATE, size?.frameRate ?: fps) // 30fps
        format.setInteger(MediaFormat.KEY_CAPTURE_RATE, size?.frameRate ?: fps) // 30fps
        // Microsecond time for repeating current frame if no new frame is available
        format.setInteger(MediaFormat.KEY_REPEAT_PREVIOUS_FRAME_AFTER, 1000000 / (size?.frameRate ?: fps))
        format.setInteger(MediaFormat.KEY_CHANNEL_COUNT, 1)
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)

        //Create instance MediaCodec and config it, take Surface to record
        try {
            videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            videoEncoder?.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            surface = videoEncoder?.createInputSurface()
            videoEncoder?.setCallback(encoderCallback)
            videoEncoder?.start()
            stateRecordCurrent.value = StateRecord.RECORDING

        } catch (e: IOException) {
            releaseEncoders()
        }
    }

    private fun initCallback() {
        encoderCallback = object : MediaCodec.Callback() {
            override fun onInputBufferAvailable(codec: MediaCodec, index: Int) {
                Log.d("-----", "Input Buffer Avail")
            }

            override fun onOutputBufferAvailable(
                codec: MediaCodec,
                index: Int,
                info: MediaCodec.BufferInfo
            ) {
                Log.d("-----", "onOutputBufferAvailable: $index")
                val encodedData = videoEncoder?.getOutputBuffer(index)
                    ?: throw RuntimeException("couldn't fetch buffer at index $index")

                if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                    info.size = 0
                }

                if (info.size != 0) {
                    if (muxerStarted) {
                        encodedData.position(info.offset)
                        encodedData.limit(info.offset + info.size)
                        mediaMuxer!!.writeSampleData(trackIndex, encodedData, info)
                    }
                }

                videoEncoder?.releaseOutputBuffer(index, false)
            }

            override fun onError(
                codec: MediaCodec,
                e: MediaCodec.CodecException
            ) {
                Log.e("-----", "MediaCodec " + codec.name + " onError:", e)
            }

            override fun onOutputFormatChanged(
                codec: MediaCodec,
                format: MediaFormat
            ) {
                Log.d("-----", "Output Format changed")
                if (trackIndex >= 0) {
                    throw RuntimeException("format changed twice")
                }
                trackIndex = mediaMuxer?.addTrack(videoEncoder!!.outputFormat) ?: -1
                if (!muxerStarted && trackIndex >= 0) {
                    mediaMuxer?.start()
                    muxerStarted = true
                }
            }
        }
    }

    private fun releaseEncoders(isExit: Boolean = false) {
        stateRecordCurrent.value = StateRecord.STOPPED
        if (mediaMuxer != null) {
            if (muxerStarted) {
                mediaMuxer?.stop()
            }
            mediaMuxer?.release()
            mediaMuxer = null
            muxerStarted = false
        }
        if (videoEncoder != null) {
            videoEncoder?.stop()
            videoEncoder?.release()
            videoEncoder = null
        }
        if (surface != null) {
            surface?.release()
            surface = null
        }
        if (projection != null) {
            projection?.stop()
            if (isExit){
                projection = null
            }
        }
        trackIndex = -1
    }

    override fun onStart(state: StateAction): Boolean?{
        if (stateRecordCurrent.value != StateRecord.STOPPED) return null
        if (projection == null){
            application.startActivity(Intent(application, PermissionActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra(Constants.EXTRA_TO_REGISTER_PERMISSION, Constants.REGISTER_CAPTURE_INTENT)
            })
            return false
        }
        return true
    }

    override fun takeScreenShot(
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit,
        onReCapture: () -> Unit
    ) {

    }

    override fun startWithCountdown() {
        onPreparing()
    }

    override fun onReceiveProjection(context: Context, resultCode: Int, intent: Intent) {
        if (this.resultCode == null && !context.isUpsideDownCake()){
            this.resultCode = resultCode
            this.intent = intent
        }
        projection = if (!context.isUpsideDownCake()){
            context.projectionManager.getMediaProjection(this.resultCode!!, this.intent!!)
        }else{
            context.projectionManager.getMediaProjection(resultCode, intent)
        }
        projection?.registerCallback(projectionCallback, handler)
    }

    private val projectionCallback = object : MediaProjection.Callback(){
        override fun onStop() {
//            recorder?.release()
            releaseEncoders(application.isUpsideDownCake())
            projection?.unregisterCallback(this)
        }
    }

    override fun onPause() {

    }

    override fun onResume() {

    }

    override fun onStop() {
        releaseEncoders(application.isUpsideDownCake())
    }

    override fun onExit() {
        releaseEncoders(true)
    }

    override fun stateRecord(): MutableLiveData<StateRecord> = stateRecordCurrent

    override fun getPath(): String? = outputFile?.absolutePath

}