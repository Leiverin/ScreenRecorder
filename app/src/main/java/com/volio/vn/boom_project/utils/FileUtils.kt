package com.volio.vn.boom_project.utils

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
import android.os.StatFs
import android.util.Log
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

    fun getStorateValue(): String {
        return "${getUsedStorage()}/\n${getTotalStorage()}"
    }

    fun getStoragePercent(): Float {
        val used = getUsedStorageValue()
        val total = getTotalStorageValue()
        val percent:Float = used/total.toFloat()
        return percent
    }

    fun getTotalStorage(): String {
        return formatSize(getTotalStorageValue())
    }

    fun getTotalStorageValue(): Long {
        val iPath: File = Environment.getDataDirectory()
        val iStat = StatFs(iPath.path)
        val iBlockSize = iStat.blockSizeLong
        val iTotalBlocks = iStat.blockCountLong
        return iTotalBlocks * iBlockSize
    }

    fun getAvailableStorage(): String {
        return formatSize(getAvailableStorageValue())
    }

    fun getAvailableStorageValue(): Long {
        val iPath: File = Environment.getDataDirectory()
        val iStat = StatFs(iPath.path)
        val iBlockSize = iStat.blockSizeLong
        val iAvailableBlocks = iStat.availableBlocksLong
        return iAvailableBlocks * iBlockSize
    }

    fun getUsedStorage(): String {
        return formatSize(getUsedStorageValue())
    }

    fun getUsedStorageValue(): Long {
        val iPath: File = Environment.getDataDirectory()
        val iStat = StatFs(iPath.path)
        val iBlockSize = iStat.blockSizeLong
        val iAvailableBlocks = iStat.availableBlocksLong
        val iTotalBlocks = iStat.blockCountLong
        val iUsedSpace = (iTotalBlocks - iAvailableBlocks) * iBlockSize
        return iUsedSpace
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