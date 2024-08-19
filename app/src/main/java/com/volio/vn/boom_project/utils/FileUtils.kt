package com.volio.vn.boom_project.utils

import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.core.net.toUri
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.extension.toast
import java.io.File

object FileUtils {

    fun getFolderSaved(): String {
        val folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        if (!folder.exists()) folder.mkdirs()
        val savedFolder = File(folder, Constants.DIRECTORY)
        if (!savedFolder.exists()) savedFolder.mkdirs()
        return savedFolder.path
    }

    fun exportFileToGallery(context: Context?, filePath: String?) {
        MediaScannerConnection.scanFile(
            context, arrayOf(filePath),
            null, null
        )
    }

    fun isImage(mimeType: String): Boolean {
        val list: MutableList<String> = mutableListOf()
        list.add("jpg")
        list.add("jpeg")
        list.add("gif")
        list.add("png")
        list.add("svg")
        list.add("webp")
        list.add("pds")
        list.add("ai")
        list.find { it.equals(mimeType, ignoreCase = true) }?.let {
            return true
        }
        return false
    }

    fun deleteFile(context: Context?, filePath: String, launchIntent: ActivityResultLauncher<IntentSenderRequest>, onSuccess: () -> Unit, onFailed: () -> Unit){
        context?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                MediaScannerConnection.scanFile(
                    it,
                    arrayOf(filePath),
                    null
                ) { _: String, uri: Uri ->
                    val pendingIntent =
                        MediaStore.createDeleteRequest(it.contentResolver, arrayListOf(uri))
                    val intentSenderRequest = IntentSenderRequest.Builder(pendingIntent).build()
                    launchIntent.launch(intentSenderRequest)
                }
            } else {
                val file = File(filePath)
                if (file.exists()) {
                    if (file.delete()) {
                        exportFileToGallery(context, filePath)
                        it.toast(context.resources.getString(R.string.delete_successfully))
                        onSuccess()
                    } else {
                        it.toast(context.resources.getString(R.string.failed_to_delete))
                        onFailed.invoke()
                    }
                } else {
                    it.toast(context.resources.getString(R.string.file_not_found))
                    onFailed.invoke()
                }
            }
        }
    }

    fun shareVideo(context: Context?, path: String){
        context?.let {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/*"
                putExtra(Intent.EXTRA_STREAM, path.toUri())
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, context.resources.getString(R.string.share_video_via))
            context.startActivity(chooser)
        }
    }
    fun shareImage(context: Context?, path: String){
        context?.let {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, path.toUri())
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, context.resources.getString(R.string.share_video_via))
            context.startActivity(chooser)
        }
    }

}