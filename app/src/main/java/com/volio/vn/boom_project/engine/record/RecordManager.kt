package com.volio.vn.boom_project.engine.record

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.util.Size
import android.util.SparseIntArray
import android.view.Display
import android.view.Surface
import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.engine.record.encoder.audio.AudioCaptureEncoder
import com.volio.vn.boom_project.engine.record.encoder.audio.AudioMicEncoder
import com.volio.vn.boom_project.engine.record.encoder.video.VideoEncoder
import com.volio.vn.boom_project.extension.displayManager
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.projectionManager
import com.volio.vn.boom_project.extension.startActivity
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.io.File
import java.nio.ByteBuffer
import javax.inject.Inject


class RecordManager @Inject constructor(
    val application: Application
): RecordController {

    val handler = Handler(Looper.getMainLooper())
    internal var outputFile: File? = null
    var videoEncoder = VideoEncoder(application)
    var audioCaptureEncoder = AudioCaptureEncoder(application)
    var audioMicEncoder = AudioMicEncoder(application)
    var mediaMuxer: MediaMuxer? = null

    private var stateRecordCurrent = MutableLiveData(StateRecord.STOPPED)
    internal var projection: MediaProjection? = null
    internal var imageReader: ImageReader? = null
    private var wasCaptured = false

    var muxerStarted = false

    // With api lower 33 (With api > 33 must be register intent projection for each times record)
    private var intent: Intent? = null
    private var resultCode: Int? = null
    private var size: Size = Size(720, 1492)

    init {
        // Get size of screen
        val display = application.displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)
        size = Size(metrics.widthPixels, metrics.heightPixels)
    }

    override fun onPreparing() {
        audioCaptureEncoder.onEventCodecCallback = audioCaptureEncoderCallback
        audioMicEncoder.onEventAudioMicCodecCallback = audioMicCaptureEncoderCallback
        videoEncoder.onCodecCallback = videoEncoderCallback
        if (application.hasRecordPermission()){
            audioCaptureEncoder.prepare(projection)
            audioMicEncoder.prepare(null)
        }
        videoEncoder.prepare(projection)
        audioMicEncoder.startRecording()
        audioCaptureEncoder.startRecording()
        videoEncoder.startRecording()
    }

    /**
     * Codec callback to mux audio data from mic
     * */
    private val audioMicCaptureEncoderCallback = object : AudioMicEncoder.IOnEventAudioMicCodecCallback{
        override fun onOutputBufferAvailable(
            buffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            if (muxerStarted){
                mediaMuxer?.writeSampleData(audioMicEncoder.trackIndex, buffer, bufferInfo)
            }
            Log.d("TAGGGG", "Write ${bufferInfo.size} bytes to track ${audioMicEncoder.trackIndex}")
        }

        override fun onOutputFormatChanged(mediaFormat: MediaFormat) {
            if (audioMicEncoder.trackIndex < 0) {
                audioMicEncoder.trackIndex = mediaMuxer?.addTrack(mediaFormat)?: -1
            }
            if (!muxerStarted && makeSureAudioMicPrepared() && videoEncoder.trackIndex >= 0 && makeSureAudioCapturePrepared()) {
                stateRecordCurrent.value = StateRecord.RECORDING
                mediaMuxer?.start()
                muxerStarted = true
            }
        }
    }

    /**
     * Codec callback to mux capture audio data
     * */
    private val audioCaptureEncoderCallback = object : AudioCaptureEncoder.IOnEventCodecCallback{
        override fun onOutputFormatChanged(mediaFormat: MediaFormat) {
            if (audioCaptureEncoder.trackIndex < 0) {
                audioCaptureEncoder.trackIndex = mediaMuxer?.addTrack(mediaFormat) ?: -1
            }
            if (!muxerStarted && makeSureAudioCapturePrepared() && makeSureAudioMicPrepared() && videoEncoder.trackIndex >= 0){
                stateRecordCurrent.value = StateRecord.RECORDING
                mediaMuxer?.start()
                muxerStarted = true
            }
        }

        override fun onOutputBufferAvailable(
            outputBuffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            if (muxerStarted){
                mediaMuxer?.writeSampleData(audioCaptureEncoder.trackIndex, outputBuffer, bufferInfo)
            }
            Log.d("TAGGGG", "Write ${bufferInfo.size} bytes to track ${audioCaptureEncoder.trackIndex}")
        }
    }

    /**
     * Codec callback to mux capture video data
     * */
    private val videoEncoderCallback = object : VideoEncoder.IOnCodecCallback{
        override fun onOutputFormatChanged(mediaFormat: MediaFormat) {
            if (videoEncoder.trackIndex < 0) {
                videoEncoder.trackIndex = mediaMuxer?.addTrack(mediaFormat) ?: -1
            }
            if (!muxerStarted && videoEncoder.trackIndex >= 0 && makeSureAudioCapturePrepared() && makeSureAudioMicPrepared()) {
                stateRecordCurrent.value = StateRecord.RECORDING
                mediaMuxer?.start()
                muxerStarted = true
            }
        }

        override fun onOutputBufferAvailable(
            outputBuffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            if (muxerStarted){
                mediaMuxer?.writeSampleData(videoEncoder.trackIndex, outputBuffer, bufferInfo)
                Log.d("TAGGGG", "Write ${bufferInfo.size} bytes to track ${videoEncoder.trackIndex}")
            }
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
        initMuxer()
        onPreparing()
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
        audioCaptureEncoder.stopRecording()
        audioMicEncoder.stopRecording()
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