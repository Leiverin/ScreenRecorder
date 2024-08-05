package com.volio.vn.boom_project.extension

import android.Manifest
import android.content.Context
import android.hardware.display.DisplayManager
import android.media.projection.MediaProjectionManager
import android.os.Build

val Context.projectionManager: MediaProjectionManager
    get() = this.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

val Context.displayManager: DisplayManager
    get() = this.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

val Context.storagePermission: Array<String>
    get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
        arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
    }else
        arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)