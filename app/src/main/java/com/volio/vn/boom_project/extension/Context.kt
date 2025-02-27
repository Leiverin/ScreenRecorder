package com.volio.vn.boom_project.extension

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.os.Vibrator
import android.os.VibratorManager
import android.util.DisplayMetrics
import android.util.Size
import android.view.WindowManager
import android.widget.Toast
import androidx.core.app.ShareCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

fun Context.toast(int: Int, length: Int = Toast.LENGTH_SHORT) {
    toast(getString(int), length)
}

fun Context.toast(msg: String, length: Int = Toast.LENGTH_SHORT) {
    doToast(this@toast, msg, length)
}

private fun doToast(context: Context, msg: String, length: Int) {
    CoroutineScope(Dispatchers.Main).launch {
        if (context is Activity) {
            if (!context.isDestroyed && !context.isFinishing) {
                Toast.makeText(context, msg, length).show()
            }
        } else {
            Toast.makeText(context, msg, length).show()
        }
    }
}

val Context.projectionManager: MediaProjectionManager
    get() = this.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

val Context.displayManager: DisplayManager
    get() = this.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

val Context.windowManager: WindowManager
    get() = this.getSystemService(Context.WINDOW_SERVICE) as WindowManager

val Context.notificationManager: NotificationManager
    get() = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

val Context.vibratorManager: VibratorManager?
    get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
    }else{ null }

val Context.vibrator: Vibrator
    get() = this.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

val storagePermission: Array<String>
    get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
    } else
        arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE)

inline fun <reified T : Activity> Context.startActivity(
    flags: Int? = null,
    extras: Bundle? = null
) {
    this.startActivity(
        Intent(this, T::class.java)
            .applyIf(this is Service) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            .applyIf(flags != null) {
                addFlags(flags!!)
            }
            .applyIf(extras != null) {
                putExtras(extras!!)
            }
    )
}

fun <T> T.applyIf(
    condition: Boolean,
    block: T.() -> Unit
): T {
    if (condition) {
        return apply(block)
    }
    return this
}

fun Context.shareVideoFile(appId: String, path: String) {
    val uri: Uri = FileProvider.getUriForFile(
        this,
        "${appId}.provider",
        File(path)
    )
    val intent: Intent = ShareCompat.IntentBuilder(this)
        .setType("video/*")
        .setStream(uri)
        .createChooserIntent()
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    this.startActivity(intent)
}


fun Context.shareImage(appId: String, path: String) {
    val uri: Uri = FileProvider.getUriForFile(
        this,
        "${appId}.provider",
        File(path)
    )
    val intent: Intent = ShareCompat.IntentBuilder(this)
        .setType("image/*")
        .setStream(uri)
        .createChooserIntent()
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    this.startActivity(intent)
}

inline fun <reified T : Parcelable> Bundle.getObjectParcelable(key: String): T? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
        this.getParcelable(key, T::class.java)
    }else{
        this.getParcelable(key)
    }
}

fun WindowManager.getScreenSize(): Size {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        return Size(this.currentWindowMetrics.bounds.width(), this.currentWindowMetrics.bounds.height())
    }
    else{
        val metrics = DisplayMetrics()
        this.defaultDisplay.getRealMetrics(metrics)
        return Size(metrics.widthPixels, metrics.heightPixels)
    }
}

fun makeDelay(time: Long = 50, action: () -> Unit){
    Handler(Looper.getMainLooper()).postDelayed({
        action.invoke()
    }, time)
}

