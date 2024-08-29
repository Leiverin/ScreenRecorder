package com.volio.vn.boom_project.extension

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

fun Context.hasPermission(array: Array<String>): Boolean{
    return array.all { per -> ContextCompat.checkSelfPermission(this, per) == PackageManager.PERMISSION_GRANTED }
}

fun Context.hasStoragePermission(): Boolean{
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
        hasPermission(arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO))
    }else{
        hasPermission(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE))
    }
}

fun Context.hasNotificationPermission(): Boolean{
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        hasPermission(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
    else
        true
}

fun Context.hasRecordPermission(): Boolean{
    return hasPermission(arrayOf(Manifest.permission.RECORD_AUDIO))
}

fun Context.hasOverlayPermission(): Boolean{
    return Settings.canDrawOverlays(this)
}

fun isUpsideDownCake() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

fun isQVersion() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

fun isOreo() = Build.VERSION.SDK_INT == Build.VERSION_CODES.O