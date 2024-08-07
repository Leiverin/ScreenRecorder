package com.volio.vn.boom_project.engine.record

import android.app.Application
import android.content.Context
import android.content.Intent
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.Size
import android.util.SparseIntArray
import android.view.Surface
import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.getScreenWidth
import com.volio.vn.boom_project.engine.activities.PermissionActivity
import com.volio.vn.boom_project.extension.appendMp4
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.projectionManager
import com.volio.vn.boom_project.extension.startActivity
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.SizeEncoderUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.common.utils.getScreenHeight
import java.io.File
import javax.inject.Inject

class RecordManager @Inject constructor(
    val application: Application
): RecordController {

    val handler = Handler(Looper.getMainLooper())
    private var outputFile: File? = null
    internal var recorder: MediaRecorder? = null
    internal var display: VirtualDisplay? = null
    internal var stateRecordCurrent = MutableLiveData(StateRecord.STOPPED)
    internal var projection: MediaProjection? = null
    internal var imageReader: ImageReader? = null
    private var wasCaptured = false

    // With api lower 33 (With api > 33 must be register intent projection for each times record)
    private var intent: Intent? = null
    private var resultCode: Int? = null


    override fun onPreparing() {
        // Get size video recording
        val size = SizeEncoderUtils.getSizeSupport(Size(getScreenWidth(), getScreenHeight()))
        val mWidth = size?.width ?: 720
        val mHeight = size?.height?: 1492
        val bitRate = (mWidth * mHeight * MMKVUtils.fps * Constants.bppForH264).toInt()
        val resourceId = application.resources.getIdentifier("status_bar_height", "dimen", "android")
        val result = if (resourceId > 0) (application.resources.getDimensionPixelSize(resourceId)) else 0
        val statusBarSize = if (result % 2 == 0) result else 0

        outputFile = File(Environment.getExternalStoragePublicDirectory(PARENT_DIRECTORY), Constants.DIRECTORY + File.separator + System.currentTimeMillis().toString().appendMp4())
        if (outputFile?.parentFile?.exists() == false) {
            outputFile?.parentFile?.mkdirs()
        }
        // Initial recording
        recorder = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.R) MediaRecorder(application) else MediaRecorder()
        if (MMKVUtils.hasRecord) recorder?.setAudioSource(MediaRecorder.AudioSource.MIC)
        recorder?.setVideoSource(MediaRecorder.VideoSource.SURFACE)
        recorder?.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        recorder?.setVideoFrameRate(MMKVUtils.fps)
        recorder?.setVideoSize(mWidth - statusBarSize, mHeight - statusBarSize)
        recorder?.setVideoEncodingBitRate(bitRate)
        if (MMKVUtils.hasRecord) recorder?.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        recorder?.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
        val orientation = ORIENTATIONS[getRecordingInfo().rotation + 90]
        recorder?.setOrientationHint(orientation)

        recorder?.setOutputFile(outputFile?.absolutePath)
        recorder?.prepare()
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
        runCatching {
            onPreparing()
            createVisualDisplayAndStart()
        }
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
            recorder?.stop()
            recorder?.release()
            recorder = null
            display?.release()
            display = null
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
                recorder?.stop()
                application.toast("Saved to: ${outputFile?.absolutePath}")
            }catch (ex: Exception){
                ex.printStackTrace()
                application.toast("Failed to generate video by too short")
                if (outputFile?.exists() == true) outputFile?.delete()
            }finally{
                recorder?.release()
                recorder = null
                display?.release()
                display = null
                if (application.isUpsideDownCake()){
                    projection?.stop()
                    projection = null
                }else{
                    projection?.stop()
                }
            }
        }
    }

    override fun onExit() {
        if (stateRecordCurrent.value != StateRecord.STOPPED) {
            stateRecordCurrent.value = StateRecord.STOPPED
            try {
                // If call stop immediately after start() returns RuntimeException ( Because there wasn't enough time to record any data )
                recorder?.stop()
                application.toast("Saved to: ${outputFile?.absolutePath}")
            }catch (ex: Exception){
                application.toast("Failed to generate video by too short")
                ex.printStackTrace()
                if (outputFile?.exists() == true) outputFile?.delete()
            }finally {
                recorder?.release()
                recorder = null
                display?.release()
                display = null
                projection?.stop()
                projection = null
            }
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