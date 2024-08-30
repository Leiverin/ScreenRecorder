package com.volio.vn.boom_project.engine.record

import android.content.Context
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.CamcorderProfile
import android.media.Image
import android.media.ImageReader
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.util.Size
import android.util.TypedValue
import android.view.Display
import android.view.Surface
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.data.model.Orientation
import com.volio.vn.boom_project.engine.record.RecordManager.Companion.PARENT_DIRECTORY
import com.volio.vn.boom_project.extension.appendMp4
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.SizeEncoderUtils
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.common.utils.getScreenHeight
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.Long.toHexString
import java.nio.ByteBuffer

internal class RecordingInfo(
    val windowSize: Size,
    val rotation: Int,
    val density: Int
)

internal fun RecordManager.getRecordingInfo(): RecordingInfo{
    return RecordingInfo(
        windowSize = windowSize(),
        rotation = screenRotation(),
        density = screenDensity()
    )
}

fun RecordManager.screenRotation(): Int {
    return application.windowManager.defaultDisplay.rotation
}

fun RecordManager.screenDensity(): Int {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val floatDensity = application.windowManager.currentWindowMetrics.density
        val floatDpi = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            floatDensity,
            application.resources.displayMetrics
        )
        floatDpi.toInt()
    }else {
        val displayMetrics = DisplayMetrics()
        application.windowManager.defaultDisplay.getMetrics(displayMetrics)
        displayMetrics.densityDpi
    }
}

fun RecordManager.windowSize(): Size {
    val displayMetrics = DisplayMetrics()
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val bounds = application.windowManager.maximumWindowMetrics.bounds
        Size(bounds.width(), bounds.height())
    }else{
        application.windowManager.defaultDisplay.getMetrics(displayMetrics)
        Size(displayMetrics.widthPixels, displayMetrics.heightPixels)
    }
}

fun RecordManager.createVisualDisplayAndStart(onFailed: () -> Unit){
    runCatching {
        recordingVirtualDisplay = createVisualDisplay()
    }.onFailure {
        onFailed.invoke()
        throw RuntimeException(Constants.ERROR_CREATE_VISUAL)
    }
}

fun RecordManager.createVisualDisplay(): VirtualDisplay? {
    runCatching {
        val recordingInfo = getRecordingInfo()
        val compatibleScreenSize = compatibleScreenSize(recordingInfo.windowSize.width, recordingInfo.windowSize.height)
        val mWidth = if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal) recordingInfo.windowSize.height else recordingInfo.windowSize.width
        val mHeight = if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal) {
            recordingInfo.windowSize.width
        }else {
            recordingInfo.windowSize.height
        }
        stateRecordCurrent.value = StateRecord.RECORDING
        return projection?.createVirtualDisplay(
            application.resources.getString(R.string.app_name),
            mWidth,
            mHeight,
            application.resources.displayMetrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            videoEncoder.surface,
            null,
            null
        )
    }.onFailure {
        projection?.stop()
        projection = null
        outputFile?.delete()
        throw RuntimeException(Constants.ERROR_CREATE_VISUAL)
    }
    return null
}

fun RecordManager.tmp(): Size{
    // Display size
    val displayMetrics = DisplayMetrics()
    application.windowManager.defaultDisplay.getMetrics(displayMetrics)
    val screenWidth = displayMetrics.widthPixels
    val screenHeight = displayMetrics.heightPixels

    // Target resolution
    val targetWidth = screenWidth
    val targetHeight = 1440

    // Calculate aspect ratios
    val screenAspectRatio = screenWidth.toFloat() / screenHeight.toFloat()
    val targetAspectRatio = targetWidth.toFloat() / targetHeight.toFloat()

    // Adjust dimensions to maintain aspect ratio
    var videoWidth = targetWidth
    var videoHeight = targetHeight
    if (screenAspectRatio > targetAspectRatio) {
        videoHeight = (targetWidth / screenAspectRatio).toInt()
    } else {
        videoWidth = (targetHeight * screenAspectRatio).toInt()
    }
    return Size(videoWidth, videoHeight)
}

fun RecordManager.initMuxer() {
    try {
        outputFile = File(Environment.getExternalStoragePublicDirectory(PARENT_DIRECTORY), Constants.DIRECTORY + File.separator + toHexString(System.currentTimeMillis()).appendMp4())
        if (outputFile?.parentFile?.exists() == false) {
            outputFile?.parentFile?.mkdirs()
        }
        outputFile?.let {
            mediaMuxer = MediaMuxer(it.canonicalPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        }
    } catch (ioe: IOException) {
        outputFile?.delete()
        throw java.lang.RuntimeException("MediaMuxer creation failed", ioe)
    }
}

fun RecordManager.createScreenShotVisualDisplay(context: Context): VirtualDisplay? {
    runCatching {
        val recordingInfo = getRecordingInfo()
        val compatibleScreenSize = compatibleScreenSize(recordingInfo.windowSize.width, recordingInfo.windowSize.height)
        imageReader = ImageReader.newInstance(recordingInfo.windowSize.width, recordingInfo.windowSize.height, PixelFormat.RGBA_8888, 2)
        return projection?.createVirtualDisplay(
            "Screenshot",
            recordingInfo.windowSize.width ?: compatibleScreenSize.width,
            recordingInfo.windowSize.height ?: compatibleScreenSize.height,
            recordingInfo.density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface,
            null,
            null
        )
    }.onFailure {
        it.printStackTrace()
        if (stateRecordCurrent.value == StateRecord.RECORDING){
            releaseEncoders(true)
        }
        outputFile?.delete()
        throw RuntimeException(Constants.ERROR_SCREENSHOT)
    }
    return null
}

private val validWidthSizes = listOf(
    4320,
    2160,
    1440,
    1080,
    1088,
    720,
    480,
).sortedDescending()

private val validHeightSizes = listOf(
    7680,
    4096,
    3840,
    2560,
    2048,
    1280,
    720,
    704,
    640,
).sortedDescending()

fun RecordManager.saveToFiles(context: Context, bm: Bitmap, onSuccess: (String) -> Unit, onFail: (Int) -> Unit) {
    CoroutineScope(Dispatchers.IO).launch {
        runCatching {
            val file = File(
                FileUtils.getFolderSaved(), "screenshot_${System.currentTimeMillis()}.png"
            )
            file.createNewFile()
            FileOutputStream(file).apply {
                bm.compress(Bitmap.CompressFormat.JPEG, 100, this)
            }.close()
            withContext(Dispatchers.Main){
                MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), null){ path, uri ->
                    if (MMKVUtils.orientation == Orientation.LANDSCAPE.ordinal){
                        MMKVUtils.addLandscape(uri.toString().split("/").lastOrNull())
                    }
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    onSuccess(file.absolutePath)
                    if (isUpsideDownCake()){
                        projection?.stop()
                        projection = null
                    }
                },150)
            }
        }.onFailure {
            Log.d("TAGGGG", "saveToFiles: TYPE_ERROR_PROJECTION")
            outputFile?.delete()
            onFail(Constants.TYPE_ERROR_PROJECTION)
            if (stateRecordCurrent.value == StateRecord.STOPPED){
                projection?.stop()
                projection = null
            }else{

            }
            it.printStackTrace()
        }
    }
}

fun RecordManager.imageToBitmap(image: Image): Bitmap {
    val planes = image.planes
    val buffer: ByteBuffer = planes[0].buffer
    val pixelStride: Int = planes[0].pixelStride
    val rowStride: Int = planes[0].rowStride
    val rowPadding = rowStride - pixelStride * image.width
    val bitmap = Bitmap.createBitmap(
        image.width + rowPadding / pixelStride,
        image.height,
        Bitmap.Config.ARGB_8888
    )
    // Copy the image data to the bitmap
    bitmap.copyPixelsFromBuffer(buffer)
    return bitmap
}

fun compatibleScreenSize(width: Int, height: Int): Size {
    var outWidth = width
    var outHeight = height
    for (validWidth in validWidthSizes) {
        if (outWidth >= validWidth) {
            outWidth = validWidth
            break
        }
    }
    for (validHeight in validHeightSizes) {
        if (outHeight >= validHeight) {
            outHeight = validHeight
            break
        }
    }
    return Size(outWidth, outHeight)
}


fun RecordManager.makeSureAudioCapturePrepared(): Boolean{
    if (application.hasRecordPermission() && MMKVUtils.appVolume > 0){
        return audioCaptureEncoder.trackIndex >= 0
    }
    return true
}

fun RecordManager.makeSureAudioMicPrepared(): Boolean{
    if (application.hasRecordPermission() && MMKVUtils.voiceVolume > 0){
//        return audioMicEncoder.trackIndex >= 0
        return true
    }
    return true
}


