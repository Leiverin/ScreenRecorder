package com.volio.vn.boom_project.engine.record

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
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
import android.view.PixelCopy
import android.view.Surface
import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.data.model.Orientation
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.engine.overlay.OverlayController
import com.volio.vn.boom_project.engine.record.encoder.audio.AudioCaptureEncoder
import com.volio.vn.boom_project.engine.record.encoder.video.VideoEncoder
import com.volio.vn.boom_project.extension.displayManager
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.projectionManager
import com.volio.vn.boom_project.extension.startActivity
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.SizeEncoderUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import javax.inject.Inject


class RecordManager @Inject constructor(
    val application: Application
): RecordController {

    private var codecThread: HandlerThread? = null
    val handler = Handler(Looper.getMainLooper())

    private var codecHandler: Handler? = null
    internal var outputFile: File? = null
    var videoEncoder = VideoEncoder(application)
    var audioCaptureEncoder = AudioCaptureEncoder(application)
//    var audioMicEncoder = AudioMicEncoder(application)
    var mediaMuxer: MediaMuxer? = null

    internal var stateRecordCurrent = MutableLiveData(StateRecord.STOPPED)
    internal var projection: MediaProjection? = null
    internal var imageReader: ImageReader? = null
    private var wasCaptured = false

    var muxerStarted = false

    // With api lower 33 (With api > 33 must be register intent projection for each times record)
    private var intent: Intent? = null
    private var resultCode: Int? = null
    private var size: Size = Size(720, 1492)
    var recordingVirtualDisplay: VirtualDisplay? = null
    var screenshotVirtualDisplay: VirtualDisplay? = null

    var onDurationChanged: (Long) -> Unit = {}

    init {
        // Get size of screen
        val display = application.displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)
        size = Size(metrics.widthPixels, metrics.heightPixels)
    }

    override fun onPreparing() {
        runCatching {
            videoEncoder.onCodecCallback = videoEncoderCallback
            codecThread = HandlerThread("RecordManager")
            codecThread?.start()
            codecHandler = Handler(codecThread?.looper!!)
            if (application.hasRecordPermission()){
                audioCaptureEncoder.onEventCodecCallback = audioCaptureEncoderCallback
                audioCaptureEncoder.prepare(projection, codecHandler!!)
                audioCaptureEncoder.startRecording()
            }
            videoEncoder.prepare(projection, codecHandler!!)
            videoEncoder.startRecording()
        }.onFailure {
            it.printStackTrace()
            releaseEncoders(isUpsideDownCake())
            throw RuntimeException(Constants.ERROR_NOT_SUPPORT_AUDIO_ENCODER)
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
            if (!muxerStarted && makeSureAudioCapturePrepared() && videoEncoder.trackIndex >= 0){
                stateRecordCurrent.postValue(StateRecord.RECORDING)
                mediaMuxer?.start()
                muxerStarted = true
            }
        }

        override fun onOutputBufferAvailable(
            outputBuffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo,
            elapsedTimeSeconds: Long
        ) {
            if (muxerStarted){
                runCatching {
                    mediaMuxer?.writeSampleData(audioCaptureEncoder.trackIndex, outputBuffer, bufferInfo)
                }
            }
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
            if (!muxerStarted && videoEncoder.trackIndex >= 0 && makeSureAudioCapturePrepared()) {
                stateRecordCurrent.postValue(StateRecord.RECORDING)
                if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal){
                    mediaMuxer?.setOrientationHint(90)
                }
                mediaMuxer?.start()
                muxerStarted = true
            }
        }

        override fun onElapsedTime(elapsedTimeSeconds: Long) {
            onDurationChanged.invoke(elapsedTimeSeconds)
        }

        override fun onOutputBufferAvailable(
            outputBuffer: ByteBuffer,
            bufferInfo: MediaCodec.BufferInfo
        ) {
            if (muxerStarted){
                runCatching {
                    if (isScreenShot){
                        saveFrameAsBitmap(outputBuffer, bufferInfo)
                    }
                    mediaMuxer?.writeSampleData(videoEncoder.trackIndex, outputBuffer, bufferInfo)
                }.onFailure {
                    it.printStackTrace()
                }
            }
        }
    }

    private var isScreenShot = false

    private fun saveFrameAsBitmap(buffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo) {
        val display = application.displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)
        val size = SizeEncoderUtils.getSizeSupport(Size(metrics.widthPixels, metrics.heightPixels))
//        val bitmap = Bitmap.createBitmap(size?.width ?: 720, size?.height ?: 1280, Bitmap.Config.ARGB_8888)
//        val expectedSize = (size?.width ?: 720) * (size?.height ?: 1280) * 4
//        if (buffer.remaining() > expectedSize) {
//            buffer.position(bufferInfo.offset)
//            buffer.limit(bufferInfo.offset + bufferInfo.size)
//            bitmap.copyPixelsFromBuffer(buffer)
//            saveBitmapToFile(bitmap)
//            isScreenShot = false
//        }

        val yuvBuffer = ByteArray(bufferInfo.size)
        buffer.get(yuvBuffer)

        // Assuming colorFormat is COLOR_FormatYUV420SemiPlanar (NV12)
        val yuvImage = YuvImage(yuvBuffer, ImageFormat.NV21, size?.width ?: 720, size?.height ?: 1280, null)

        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(Rect(0, 0, size?.width ?: 720, size?.height ?: 1280), 100, out)
        val imageBytes = out.toByteArray()

        val bitmapp = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        Log.d("TAGGGG","saveFrameAsBitmap: $bitmapp")
        isScreenShot = false
    }

    private fun saveBitmapToFile(bitmap: Bitmap) {
        val file = File(application.getExternalFilesDir(null), "screenshot_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    override fun isReadyToTakeScreenshot(): Boolean{
        if (projection == null){
            application.startActivity<PermissionActivity>(
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK,
                extras = Bundle().apply {
                    putString(Constants.EXTRA_TO_REGISTER_PERMISSION, Constants.REGISTER_CAPTURE_INTENT)
                    putInt(Constants.EXTRA_TYPE_ACTION_TO_PERMISSION, Constants.TYPE_TAKE_SCREENSHOT)
                }
            )
            return false
        }
        return true
    }

    override fun takeScreenshotWhenRecording(
        onSuccess: (String) -> Unit,
        onFailure: (Int) -> Unit
    ) {
//        isScreenShot = true
//        videoEncoder.surface?.let {
//            videoEncoder.onPause()
//            audioCaptureEncoder.onPause()
//            captureScreenshot(it){ bitmap ->
//                if (bitmap != null){
//                    Log.d("TAGGGG", "takeScreenshotWhenRecording: $bitmap")
//                }else{
//                    Log.d("TAGGGG", "Failed to take screenshot")
//                }
//                videoEncoder.onResume()
//                audioCaptureEncoder.onResume()
//            }
//        }
    }

    private fun captureScreenshot(surface: Surface, callback: (Bitmap?) -> Unit) {
        val info = getRecordingInfo()
        val size = SizeEncoderUtils.getSizeSupport(Size(info.windowSize.width, info.windowSize.height))
        val bitmap = Bitmap.createBitmap(size!!.width, size!!.height, Bitmap.Config.ARGB_8888)
        PixelCopy.request(surface, bitmap, { result ->
            if (result == PixelCopy.SUCCESS) {
                callback.invoke(bitmap)
            } else {
                callback.invoke(null)
            }
        }, Handler(Looper.getMainLooper()))
    }

    override fun onStart(context: Context, state: StateAction): Boolean?{
        if (stateRecordCurrent.value != StateRecord.STOPPED) return null
        if (projection == null){
            context.startActivity<PermissionActivity>(
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK,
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
        onFailure: (Int) -> Unit,
        onReCapture: () -> Unit
    ) {
        if (projection == null){
            onFailure.invoke(Constants.TYPE_ERROR_PROJECTION)
            return
        }
        try {
            screenshotVirtualDisplay = createScreenShotVisualDisplay(application)
            captureScreenshot(application, onSuccess, onFailure, onReCapture = {
                application.toast("Unknown error occurred")
                projection?.stop()
                projection = null
            })
        }catch (ex: Exception){
            ex.printStackTrace()
            Log.d("TAGGGGG", "error 2: ${ex.message}")
            projection?.stop()
            projection = null
            releaseEncoders(isUpsideDownCake())
            onFailure.invoke(Constants.TYPE_ERROR_SECURITY)
            return
        }
    }

    override fun startWithCountdown() {
        runCatching {
            initMuxer()
            onPreparing()
            createVisualDisplayAndStart()
        }.onFailure {
            it.printStackTrace()
            throw RuntimeException(Constants.ERROR_NOT_SUPPORT_AUDIO_ENCODER)
        }
    }

    override fun onReceiveProjection(context: Context, resultCode: Int, intent: Intent) {
        if (this.resultCode == null && !isUpsideDownCake()){
            this.resultCode = resultCode
            this.intent = intent
        }
        projection = if (!isUpsideDownCake()){
            context.projectionManager.getMediaProjection(this.resultCode!!, this.intent!!)
        }else{
            context.projectionManager.getMediaProjection(resultCode, intent)
        }
        projection?.registerCallback(projectionCallback, handler)
    }

    private val projectionCallback = object : MediaProjection.Callback(){
        override fun onStop() {
            Log.d("TAGGGGG", "onStop: Top stop projection")
//            releaseEncoders(isUpsideDownCake())
            projection?.unregisterCallback(this)
            initProjection()
        }
    }

    private fun initProjection() {
        if (resultCode != null && intent != null && !isUpsideDownCake()){
            runCatching {
                projection = application.projectionManager.getMediaProjection(resultCode!!, intent!!).apply {
                    this.registerCallback(projectionCallback, handler)
                }
            }
        }
    }

    override fun onPause() {
        if (stateRecordCurrent.value != StateRecord.RECORDING){
            return
        }
        audioCaptureEncoder.onPause()
        videoEncoder.onPause()
        stateRecordCurrent.value = StateRecord.PAUSED
    }

    override fun onResume() {
        if (stateRecordCurrent.value != StateRecord.PAUSED){
            return
        }
        audioCaptureEncoder.onResume()
        videoEncoder.onResume()
        stateRecordCurrent.value = StateRecord.RECORDING
    }

    fun releaseEncoders(isExit: Boolean = false) {
        stateRecordCurrent.value = StateRecord.STOPPED
        audioCaptureEncoder.stopRecording()
        videoEncoder.stopRecording()
        screenshotVirtualDisplay?.release()
        recordingVirtualDisplay?.release()
        screenshotVirtualDisplay = null
        recordingVirtualDisplay = null
        if (projection != null) {
            projection?.stop()
            if (isExit){
                projection = null
            }
        }
        if (mediaMuxer != null) {
            if (muxerStarted) {
                muxerStarted = false
                mediaMuxer?.stop()
                mediaMuxer?.release()
                mediaMuxer = null
            }
        }
        codecThread?.let {
            codecHandler?.removeCallbacks(it)
            codecThread?.quitSafely()
            codecThread = null
        }
    }

    private fun captureScreenshot(context: Context, onSuccess: (String) -> Unit, onFail: (Int) -> Unit, onReCapture: (() -> Unit)? = null) {
        imageReader?.setOnImageAvailableListener({ reader ->
//            projection?.stop()
            handler.postDelayed({
                val image = reader.acquireLatestImage()
                image?.let {
                    // Process the screenshot
                    wasCaptured = true
                    val bm = imageToBitmap(it)
                    saveToFiles(context, bm, onSuccess, onFail)
                    image.close()
                    imageReader?.close()
                }
                if (image == null) {
                    Log.d("TAGGGGG", "error3:")
                    onFail.invoke(Constants.TYPE_ERROR_PROJECTION)
                }
            },150)
        }, Handler(Looper.getMainLooper()))
        Handler(Looper.getMainLooper()).postDelayed({
            if (!wasCaptured){
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE){
                    onReCapture?.invoke()
                }
            }
        }, 1000)
    }

    override fun onStop(action: () -> Unit) {
        if (stateRecordCurrent.value != StateRecord.STOPPED){
            stateRecordCurrent.value = StateRecord.STOPPED
            try {
                // If call stop immediately after start() returns RuntimeException ( Because there wasn't enough time to record any data )
                releaseEncoders(isUpsideDownCake())
                action.invoke()
//                application.toast("Saved to: ${outputFile?.absolutePath}")
            }catch (ex: Exception){
                ex.printStackTrace()
                projection?.stop()
                projection = null
                application.toast("Failed to generate video by too short")
                if (outputFile?.exists() == true) outputFile?.delete()
            }
        }
    }

    override fun onExit() {
        if (stateRecordCurrent.value != StateRecord.STOPPED) {
            stateRecordCurrent.value = StateRecord.STOPPED
            releaseEncoders(isUpsideDownCake())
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