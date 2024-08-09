package com.volio.vn.boom_project.engine.record

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.util.Size
import android.util.SparseIntArray
import android.view.Display
import android.view.Surface
import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.BuildConfig
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.engine.record.encoder.audio.AudioEncoder
import com.volio.vn.boom_project.engine.record.encoder.video.VideoEncoder
import com.volio.vn.boom_project.extension.displayManager
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.projectionManager
import com.volio.vn.boom_project.extension.startActivity
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.SizeEncoderUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import javax.inject.Inject


class RecordManager @Inject constructor(
    val application: Application
): RecordController {

    val handler = Handler(Looper.getMainLooper())
    internal var outputFile: File? = null
    var videoEncoder = VideoEncoder()
    var audioEncoder = AudioEncoder(application)
    var mediaMuxer: MediaMuxer? = null

    private var stateRecordCurrent = MutableLiveData(StateRecord.STOPPED)
    internal var projection: MediaProjection? = null
    internal var imageReader: ImageReader? = null
    private var wasCaptured = false

    var muxerStarted = false
    val bufferSize = AudioRecord.getMinBufferSize(44100, MMKVUtils.channelAudioCurrent, AudioFormat.ENCODING_PCM_16BIT)

    // With api lower 33 (With api > 33 must be register intent projection for each times record)
    private var intent: Intent? = null
    private var resultCode: Int? = null
    private var size: Size = Size(720, 1492)

    private val codecHandlerThread = HandlerThread("CodecHandlerThread")


    init {
        // Get size of screen
        val display = application.displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)
        size = Size(metrics.widthPixels, metrics.heightPixels)
    }

    override fun onPreparing() {
        audioEncoder.onEventCodecCallback = audioEncoderCallback
        videoEncoder.onCodecCallback = videoEncoderCallback
        audioEncoder.prepare(projection)
        videoEncoder.prepare(projection)
        audioEncoder.startRecording()
        videoEncoder.startRecording()
    }

    private val audioEncoderCallback = object : AudioEncoder.IOnEventCodecCallback{
        override fun onOutputFormatChanged(mediaFormat: MediaFormat) {
            audioEncoder.trackIndex = mediaMuxer?.addTrack(mediaFormat) ?: -1
            if (audioEncoder.trackIndex >= 0) {
//                throw RuntimeException("format changed twice")
            }
            if (!muxerStarted){
                stateRecordCurrent.value = StateRecord.RECORDING
                mediaMuxer?.start()
                muxerStarted = true
            }
        }

        override fun onOutputBufferAvailable(
            outputBuffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            mediaMuxer?.writeSampleData(audioEncoder.trackIndex, outputBuffer, bufferInfo)
        }
    }

    private val videoEncoderCallback = object : VideoEncoder.IOnCodecCallback{
        override fun onOutputFormatChanged(mediaFormat: MediaFormat) {
            videoEncoder.trackIndex = mediaMuxer?.addTrack(mediaFormat) ?: -1
            if (videoEncoder.trackIndex >= 0) {
//                throw RuntimeException("format changed twice")
            }
            if (!muxerStarted && videoEncoder.trackIndex >= 0) {
                stateRecordCurrent.value = StateRecord.RECORDING
                mediaMuxer?.start()
                muxerStarted = true
            }
        }

        override fun onOutputBufferAvailable(
            outputBuffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            mediaMuxer?.writeSampleData(videoEncoder.trackIndex, outputBuffer, bufferInfo)
        }
    }

    override fun onStart(state: StateAction): Boolean?{
        if (stateRecordCurrent.value != StateRecord.STOPPED) return null
        if (projection == null){
            application.startActivity<PermissionActivity>(
                flags = Intent.FLAG_ACTIVITY_NEW_TASK,
                extras = Bundle().apply {
                    putString(Constants.EXTRA_TO_REGISTER_PERMISSION, Constants.REGISTER_CAPTURE_INTENT)
                }
            )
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
        initMuxer()
        createVisualDisplayAndStart()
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
            releaseEncoders(application.isUpsideDownCake())
            projection?.unregisterCallback(this)
            initProjection()
        }
    }

    private fun initProjection() {
        if (resultCode != null && intent != null && !application.isUpsideDownCake()){
            runCatching {
                projection = application.projectionManager.getMediaProjection(resultCode!!, intent!!).apply {
                    this.registerCallback(projectionCallback, handler)
                }
            }
        }
    }

    override fun onPause() {

    }

    override fun onResume() {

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
        audioEncoder.stopRecording()
        videoEncoder.stopRecording()
        if (projection != null) {
            projection?.stop()
            if (isExit){
                projection = null
            }
        }
    }

    private fun captureScreenshot(context: Context, onSuccess: (String) -> Unit, onFail: (Int) -> Unit, onReCapture: (() -> Unit)? = null) {
        imageReader?.setOnImageAvailableListener({ reader ->
            projection?.stop()
            handler.postDelayed({
                val image = reader.acquireLatestImage()
                if (image == null) {
                    onFail(Constants.TYPE_ERROR_PROJECTION)
                }
                image?.let {
                    // Process the screenshot
                    wasCaptured = true
                    val bm = imageToBitmap(it)
                    saveToFiles(context, bm, onSuccess, onFail)
                    it.close()
                }
            },150)
        }, handler)
        Handler(Looper.getMainLooper()).postDelayed({
            if (!wasCaptured){
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE){
                    onReCapture?.invoke()
                }
            }
        }, 1000)
    }

    override fun onStop() {
        if (stateRecordCurrent.value != StateRecord.STOPPED){
            stateRecordCurrent.value = StateRecord.STOPPED
            try {
                // If call stop immediately after start() returns RuntimeException ( Because there wasn't enough time to record any data )
                releaseEncoders(application.isUpsideDownCake())
                application.toast("Saved to: ${outputFile?.absolutePath}")
            }catch (ex: Exception){
                ex.printStackTrace()
                application.toast("Failed to generate video by too short")
                if (outputFile?.exists() == true) outputFile?.delete()
            }
        }
    }

    override fun onExit() {
        if (stateRecordCurrent.value != StateRecord.STOPPED) {
            stateRecordCurrent.value = StateRecord.STOPPED
            releaseEncoders(application.isUpsideDownCake())
        }
    }

    override fun stateRecord(): MutableLiveData<StateRecord> = stateRecordCurrent

    override fun getPath(): String? = outputFile?.absolutePath

    companion object{
        var PARENT_DIRECTORY: String = Environment.DIRECTORY_DOCUMENTS

        private val ORIENTATIONS = SparseIntArray()

        init {
            ORIENTATIONS.append(Surface.ROTATION_0, 90)
            ORIENTATIONS.append(Surface.ROTATION_90, 0)
            ORIENTATIONS.append(Surface.ROTATION_180, 270)
            ORIENTATIONS.append(Surface.ROTATION_270, 180)
        }
    }

}