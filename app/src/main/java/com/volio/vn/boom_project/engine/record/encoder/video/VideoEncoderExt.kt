package com.volio.vn.boom_project.engine.record.encoder.video

import android.media.CamcorderProfile
import android.os.Build
import android.util.DisplayMetrics
import android.util.Size
import android.view.Display
import com.volio.vn.boom_project.extension.displayManager
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils

fun VideoEncoder.getCamQuality(): Int{
    return when(MMKVUtils.resolution){
        Constants.RESOLUTION_2K -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            CamcorderProfile.QUALITY_2K
        } else {
            CamcorderProfile.QUALITY_HIGH
        }
        Constants.RESOLUTION_1080 -> CamcorderProfile.QUALITY_1080P
        Constants.RESOLUTION_720 -> CamcorderProfile.QUALITY_720P
        Constants.RESOLUTION_480 -> CamcorderProfile.QUALITY_480P
        Constants.RESOLUTION_360 -> CamcorderProfile.QUALITY_LOW
        else -> CamcorderProfile.QUALITY_HIGH
    }
}

fun VideoEncoder.calBitRateWithResolution(): Int{
    return when(MMKVUtils.resolution){
        Constants.RESOLUTION_240 -> {
            calBitrate( 426, 240, MMKVUtils.fpsCurrent)
        }
        Constants.RESOLUTION_360 -> {
            calBitrate(480, 360, MMKVUtils.fpsCurrent)
        }
        Constants.RESOLUTION_480 -> {
            calBitrate(720, 480, MMKVUtils.fpsCurrent)
        }
        Constants.RESOLUTION_540 -> {
            calBitrate(960, 540, MMKVUtils.fpsCurrent)
        }
        Constants.RESOLUTION_640 -> {
            calBitrate(640, 480, MMKVUtils.fpsCurrent)
        }
        Constants.RESOLUTION_720 -> {
            calBitrate(1280, 720, MMKVUtils.fpsCurrent)
        }
        Constants.RESOLUTION_1080 -> {
            calBitrate(1920, 1080, MMKVUtils.fpsCurrent)
        }
        Constants.RESOLUTION_2K -> {
            calBitrate(2560, 1440, MMKVUtils.fpsCurrent)
        }
        else -> calBitrate(1080, 720, MMKVUtils.fpsCurrent)
    }
}

fun VideoEncoder.scaleByResolution(): Size {
    // Display size
    val display = context.displayManager.getDisplay(Display.DEFAULT_DISPLAY)
    val metrics = DisplayMetrics()
    display.getRealMetrics(metrics)

    val screenWidth = metrics.widthPixels
    val screenHeight = metrics.heightPixels

    // Target resolution
    val targetWidth = screenWidth
    val targetHeight = MMKVUtils.resolution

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