package com.volio.vn.boom_project.utils

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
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


}