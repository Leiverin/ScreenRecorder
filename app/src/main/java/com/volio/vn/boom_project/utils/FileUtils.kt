package com.volio.vn.boom_project.utils

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
import android.os.StatFs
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
    fun getStorateValue():String{
        return "${getAvailableStorage()}/\n${getTotalStorage()}"
    }
    fun getTotalStorage():String{
        val iPath: File = Environment.getDataDirectory()
        val iStat = StatFs(iPath.path)
        val iBlockSize = iStat.blockSizeLong
        val iTotalBlocks = iStat.blockCountLong
        val iTotalSpace = formatSize(iTotalBlocks * iBlockSize)
        return iTotalSpace
    }
    fun getAvailableStorage():String{
        val iPath: File = Environment.getDataDirectory()
        val iStat = StatFs(iPath.path)
        val iBlockSize = iStat.blockSizeLong
        val iAvailableBlocks = iStat.availableBlocksLong
        val iAvailableSpace = formatSize(iAvailableBlocks * iBlockSize)
        return iAvailableSpace
    }
    private fun formatSize(size: Long): String {
        var size = size
        var suffix: String? = null
        if (size >= 1024) {
            suffix = "KB"
            size /= 1024
            if (size >= 1024) {
                suffix = "MB"
                size /= 1024
                if (size >= 1024) {
                    suffix = "GB"
                    size /= 1024
                }
            }
        }
        val resultBuffer = StringBuilder(java.lang.Long.toString(size))
        var commaOffset = resultBuffer.length - 3
        while (commaOffset > 0) {
            resultBuffer.insert(commaOffset, ',')
            commaOffset -= 3
        }
        if (suffix != null) resultBuffer.append(suffix)
        return resultBuffer.toString()
    }
}