package com.volio.vn.data.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import javax.inject.Inject

class PermissionManager @Inject constructor(private val context: Context) : PermissionController {

    override fun hasNotification(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    override fun hasWriteStoragePermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.hasPermission(arrayOf(Manifest.permission.READ_MEDIA_IMAGES))
        }
        return context.hasPermission(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE))
    }

    override fun hasReadStoragePermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.hasPermission(
                arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO
                )
            )
        }
        return context.hasPermission(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE))
    }

}