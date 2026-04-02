@file:Suppress("NAME_SHADOWING")

package com.volio.vn.boom_project.utils

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.database.MergeCursor
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.MediaStore
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.core.database.getIntOrNull
import androidx.core.database.getLongOrNull
import androidx.core.net.toUri
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.extension.isOreo
import com.volio.vn.boom_project.extension.mimeType
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.data.models.MediaModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object FileUtils {

    fun getFolderSaved(): String {
        val folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        if (!folder.exists()) folder.mkdirs()
        val savedFolder = File(folder, Constants.DIRECTORY)
        if (!savedFolder.exists()) savedFolder.mkdirs()
        return savedFolder.path
    }

    fun getFolderVideoSaved(): String {
        val folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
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

    fun deleteFile(
        context: Context?,
        filePath: String,
        launchIntent: ActivityResultLauncher<IntentSenderRequest>,
        onSuccess: () -> Unit,
        onFailed: () -> Unit
    ) {
        runCatching {
            context?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    if (File(filePath).exists()) {
                        MediaScannerConnection.scanFile(
                            it,
                            arrayOf(filePath),
                            null
                        ) { _: String, uri: Uri ->
                            runCatching {
                                val pendingIntent =
                                    MediaStore.createDeleteRequest(
                                        it.contentResolver,
                                        arrayListOf(uri)
                                    )
                                val intentSenderRequest =
                                    IntentSenderRequest.Builder(pendingIntent).build()
                                launchIntent.launch(intentSenderRequest)
                            }
                        }
                    } else {
                        it.toast(context.resources.getString(com.example.common.R.string.file_not_found))
                        onFailed.invoke()
                    }
                } else {
                    val file = File(filePath)
                    if (file.exists()) {
                        if (file.delete()) {
                            exportFileToGallery(context, filePath)
                            it.toast(context.resources.getString(com.example.common.R.string.delete_successfully))
                            onSuccess()
                        } else {
                            it.toast(context.resources.getString(com.example.common.R.string.failed_to_delete))
                            onFailed.invoke()
                        }
                    } else {
                        it.toast(context.resources.getString(com.example.common.R.string.file_not_found))
                        onFailed.invoke()
                    }
                }
            }
        }
    }

    fun shareVideo(context: Context?, path: String) {
        context?.let {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/*"
                putExtra(Intent.EXTRA_STREAM, path.toUri())
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser =
                Intent.createChooser(intent, context.resources.getString(com.example.common.R.string.share_video_via))
            context.startActivity(chooser)
        }
    }

    fun shareImage(context: Context?, path: String) {
        context?.let {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, path.toUri())
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser =
                Intent.createChooser(intent, context.resources.getString(com.example.common.R.string.share_video_via))
            context.startActivity(chooser)
        }
    }

    private val projectionPhoto = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) arrayOf(
        MediaStore.Files.FileColumns.DATA,
        MediaStore.Files.FileColumns.RELATIVE_PATH,
        MediaStore.Files.FileColumns.DISPLAY_NAME,
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
        MediaStore.Files.FileColumns.BUCKET_ID,
        MediaStore.Files.FileColumns.DATE_ADDED,
        MediaStore.Files.FileColumns.MIME_TYPE,
        MediaStore.Files.FileColumns.SIZE,
    )
    else arrayOf(
        MediaStore.Files.FileColumns.DATA,
        MediaStore.Files.FileColumns.TITLE,
        MediaStore.Files.FileColumns._ID,
        MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Images.Media.BUCKET_ID,
        MediaStore.Files.FileColumns.DATE_ADDED,
        MediaStore.Files.FileColumns.MIME_TYPE,
        MediaStore.Files.FileColumns.SIZE,
        MediaStore.Files.FileColumns.DISPLAY_NAME
    )

    private val projectionVideo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) arrayOf(
        MediaStore.Files.FileColumns.DATA,
        MediaStore.Files.FileColumns.RELATIVE_PATH,
        MediaStore.Files.FileColumns.DISPLAY_NAME,
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
        MediaStore.Files.FileColumns.BUCKET_ID,
        MediaStore.Files.FileColumns.DATE_ADDED,
        MediaStore.Files.FileColumns.MIME_TYPE,
        MediaStore.Files.FileColumns.SIZE,
        MediaStore.Video.Media.DURATION,
    )
    else arrayOf(
        MediaStore.Files.FileColumns.DATA,
        MediaStore.Files.FileColumns.TITLE,
        MediaStore.Files.FileColumns._ID,
        MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Video.Media.BUCKET_ID,
        MediaStore.Files.FileColumns.DATE_ADDED,
        MediaStore.Files.FileColumns.MIME_TYPE,
        MediaStore.Files.FileColumns.SIZE,
        MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.DISPLAY_NAME
    )

    val sortOrder = "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"

    var uri: Uri = MediaStore.Files.getContentUri("external")

    fun getDataLocal(context: Context, onComplete: (data: List<MediaModel>) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val listFile = mutableListOf<MediaModel>()

            val cursor = MergeCursor(
                arrayOf(
                    context.contentResolver.query(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        projectionVideo,
                        null,
                        null,
                        sortOrder
                    ),
                    context.contentResolver.query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        projectionPhoto,
                        null,
                        null,
                        sortOrder
                    ),
                )
            )

            if (cursor.count > 0) {
                while (cursor.moveToNext()) {
                    try {
                        val idFile: Long =
                            cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID))

                        val uriFile = ContentUris.withAppendedId(uri, idFile)

                        val timeCreated: Long =
                            cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)) * 1000

                        val nameFile: String =
                            cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME))

                        val path =
                            cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA))

                        val size =
                            cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE))

                        val typeFile = if (getMime(uriFile, context) == "video") {
                            MediaModel.VIDEO
                        } else MediaModel.PHOTO

                        val duration = if (typeFile == MediaModel.VIDEO) {
                            cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
                        } else 0


                        if (size > 0) {
                            val mediaModel = MediaModel(
                                id = idFile,
                                name = nameFile,
                                uri = uriFile.toString(),
                                path = path,
                                timeCreated = timeCreated,
                                size = size,
                                typeFile = typeFile,
                                duration = duration,
                                orientation = 0
                            )
                            listFile.add(mediaModel)
                        }

                    } catch (ex: Exception) {
                        ex.printStackTrace()
                    }
                }
                cursor.close()
                CoroutineScope(Dispatchers.Main).launch {
                    onComplete(listFile)
                }
            } else {
                CoroutineScope(Dispatchers.Main).launch {
                    onComplete(listFile)
                }
            }
        }
    }

    fun getListMediaOfApp(
        context: Context,
        type: Int,
        onComplete: (data: List<MediaModel>) -> Unit
    ) {
        val arrMediaModel = ArrayList<MediaModel>()
        CoroutineScope(Dispatchers.Default).launch {
            val projection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                arrayOf(
                    MediaStore.Files.FileColumns.MEDIA_TYPE,
                    MediaStore.Files.FileColumns.RELATIVE_PATH,
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    MediaStore.Files.FileColumns._ID,
                    MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                    MediaStore.Files.FileColumns.BUCKET_ID,
                    MediaStore.Files.FileColumns.DURATION,
                    MediaStore.Files.FileColumns.SIZE,
                    MediaStore.Files.FileColumns.ORIENTATION,
                )
            else arrayOf(
                MediaStore.Files.FileColumns.MEDIA_TYPE,
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                MediaStore.Files.FileColumns.BUCKET_ID,
                MediaStore.Files.FileColumns.DURATION,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.ORIENTATION,
            )
            // Return only video and image metadata.
            val query =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MediaStore.Files.FileColumns.RELATIVE_PATH + " like ? "
                } else {
                    MediaStore.Files.FileColumns.DATA + " like ? "
                }
            val path = "Pictures/${Constants.DIRECTORY}"

            val queryVideo =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MediaStore.Files.FileColumns.RELATIVE_PATH + " like ? "
                } else {
                    MediaStore.Files.FileColumns.DATA + " like ? "
                }

            val pathVideo = "Documents/${Constants.DIRECTORY}"

            val selectionArgs = arrayOf("%$path%", "%$pathVideo%")
            val selection =
                when (type) {
                    MediaModel.IS_IMAGE -> {
                        (
                                " ( " +
                                        MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                                        + " ) AND "
                                        + query + " OR " + " ( " +
                                        MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                                        + " ) AND " + queryVideo
                                )
                    }

                    MediaModel.IS_VIDEO -> {
                        (
                                " ( " +
                                        MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                                        + " ) AND "
                                        + query + " OR " + " ( " +
                                        MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                                        + " ) AND " + queryVideo
                                )
                    }

                    else -> {
                        (
                                " ( " +
                                        MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                                        + " OR "
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                                        + " ) AND "
                                        + query + " OR " + " ( " +
                                        MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE
                                        + " OR "
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE + "="
                                        + MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                                        + " ) AND " + queryVideo
                                )
                    }
                }


            val uri = MediaStore.Files.getContentUri("external")
            val cursor =
                context.contentResolver?.query(
                    uri,
                    projection,
                    selection,
                    selectionArgs,
                    MediaStore.Images.Media.DATE_ADDED + " DESC "
                )

            if (cursor != null && cursor.count > 0) {
                while (cursor.moveToNext()) {
                    try {
                        val idMedia: Long =
                            cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID))
                        val nameMedia: String =
                            cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME))
//                        val duration = cursor.getFloat(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DURATION))
//                        Log.d("ngoc", "duration:$duration")
                        var pathOrigin: String
                        var path: String


                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            path = "sdcard/" + cursor.getString(
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.RELATIVE_PATH)
                            ) + cursor.getString(
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                            )
                        } else {
                            pathOrigin = cursor.getString(
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                            )
                            val index = pathOrigin.lastIndexOf("/")
                            if (index != -1) {
                                pathOrigin = pathOrigin.substring(0, index)
                            }
                            path = cursor.getString(
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                            )
                        }

                        val file = File(path)
                        if (file.exists()) {
                            var typeMedia = "png"
                            var isHide = false
                            val type = nameMedia.split(".")
                            if (type.isNotEmpty()) {
                                typeMedia = type[type.size - 1]
                                isHide = type[0] == "."
                            }
                            val folderIdIndex: Int =
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.BUCKET_ID)
                            val folderNameIndex: Int =
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME)
                            val durationIndex: Int =
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DURATION)
                            val sizeIndex: Int =
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
                            val orientationIndex: Int =
                                cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.ORIENTATION)
                            val duration = cursor.getLongOrNull(durationIndex) ?: 0L
                            val size = cursor.getLongOrNull(sizeIndex) ?: 0L
                            val orientation = cursor.getIntOrNull(orientationIndex) ?: 0
                            val folderId: Long = cursor.getLong(folderIdIndex)
                            var timeModified = file.lastModified()

                            val isImage = isImageValue(typeMedia)
                            val contentUri =
                                Uri.withAppendedPath(
                                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                    "" + idMedia
                                )

//                            val contentUri = Uri.withAppendedPath(uri, "" + idMedia)
                            var isVideo = false
                            if (path.contains(".mp4")) {
                                isVideo = true
                            }
                            arrMediaModel.add(
                                MediaModel(
                                    id = idMedia,
                                    name = nameMedia,
                                    uri = contentUri.toString(),
                                    path = path,
                                    timeCreated = timeModified,
                                    size = size,
                                    typeFile = if (isVideo) MediaModel.VIDEO else MediaModel.PHOTO,
                                    duration = if (duration != 0L) duration / 1000L else 0L,
                                    orientation = orientation
                                )
                            )
                        }

                    } catch (_: Exception) {
                    }
                }
                cursor.close()
            }
            withContext(Dispatchers.Main) {
                onComplete(arrMediaModel.sortedBy { it.timeCreated }.reversed())
            }
        }
    }

    fun isImageValue(typeMedia: String): Int {
        val list: MutableList<String> = mutableListOf()
        list.add("jpg")
        list.add("jpeg")
        list.add("gif")
        list.add("png")
        list.add("svg")
        list.add("webp")
        list.add("pds")
        list.add("ai")
        list.find { it.equals(typeMedia, ignoreCase = true) }?.let {
            return MediaModel.IS_IMAGE
        }
        return MediaModel.IS_VIDEO
    }


    private fun getMime(uri: Uri, context: Context): String? {
        val cr = context.contentResolver
        return cr.getType(uri)?.substringBefore("/")
    }
//
//    fun deleteFile(
//        context: Context?,
//        filePath: String,
//        launchIntent: ActivityResultLauncher<IntentSenderRequest>,
//        onSuccess: () -> Unit,
//        onFailed: () -> Unit
//    ) {
//        context?.let {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                MediaScannerConnection.scanFile(
//                    it,
//                    arrayOf(filePath),
//                    null
//                ) { _: String, uri: Uri ->
//                    val pendingIntent =
//                        MediaStore.createDeleteRequest(it.contentResolver, arrayListOf(uri))
//                    val intentSenderRequest = IntentSenderRequest.Builder(pendingIntent).build()
//                    launchIntent.launch(intentSenderRequest)
//                }
//            } else {
//                val file = File(filePath)
//                if (file.exists()) {
//                    if (file.delete()) {
//                        exportFileToGallery(context, filePath)
//                        onSuccess()
//                        it.toast(context.resources.getString(R.string.delete_successfully))
//                    } else {
//                        it.toast(context.resources.getString(R.string.failed_to_delete))
//                    }
//                } else {
//                    it.toast(context.resources.getString(R.string.file_not_found))
//                }
//            }
//        }
//    }

    fun getStorateValue(): String {
        return "${getUsedStorage()}/${getTotalStorage()}"
    }

    fun getStoragePercent(): Float {
        val used = getUsedStorageValue()
        val total = getTotalStorageValue()
        val percent: Float = used / total.toFloat()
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
        return formatSize(getUsedStorageValue(), false)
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

    fun formatSize(size: Long, isHasUnit:Boolean = true): String {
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
        if (suffix != null && isHasUnit) resultBuffer.append(suffix)
        return resultBuffer.toString()
    }

    fun getInfoPath(context: Context?, path: String, onSuccess: (MediaModel?) -> Unit) {
        val projection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            arrayOf(
                MediaStore.Files.FileColumns.RELATIVE_PATH,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                MediaStore.Files.FileColumns.BUCKET_ID,
                MediaStore.Files.FileColumns.DURATION,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.ORIENTATION,
            )
        else
            if (isOreo())
                if (isImage(path.mimeType())) {
                    arrayOf(
                        MediaStore.Files.FileColumns.DATA,
                        MediaStore.Files.FileColumns.DISPLAY_NAME,
                        MediaStore.Files.FileColumns._ID,
                        MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                        MediaStore.Files.FileColumns.BUCKET_ID,
                        MediaStore.Files.FileColumns.SIZE,
                    )
                } else {
                    arrayOf(
                        MediaStore.Files.FileColumns.DATA,
                        MediaStore.Files.FileColumns.DISPLAY_NAME,
                        MediaStore.Files.FileColumns._ID,
                        MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                        MediaStore.Files.FileColumns.BUCKET_ID,
                        MediaStore.Files.FileColumns.DURATION,
                        MediaStore.Files.FileColumns.SIZE,
                    )
                }
            else
                arrayOf(
                    MediaStore.Files.FileColumns.DATA,
                    MediaStore.Files.FileColumns.DISPLAY_NAME,
                    MediaStore.Files.FileColumns._ID,
                    MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
                    MediaStore.Files.FileColumns.BUCKET_ID,
                    MediaStore.Files.FileColumns.DURATION,
                    MediaStore.Files.FileColumns.SIZE,
                    MediaStore.Files.FileColumns.ORIENTATION,
                )
        runCatching {
            if (File(path).exists()) {
                MediaScannerConnection.scanFile(context, arrayOf(path), null) { path, uri ->
                    loadCursor(context, uri, path, projection) {
                        Handler(Looper.getMainLooper()).post {
                            onSuccess.invoke(it)
                        }
                    }
                }
            }
        }
    }

    private fun loadCursor(
        context: Context?,
        uri: Uri,
        path: String,
        projection: Array<String>,
        onSuccess: (MediaModel?) -> Unit
    ) {
        runCatching {
            val cursor = context?.contentResolver?.query(
                uri,
                projection,
                null,
                null,
                null
            )
            cursor?.use {
                if (cursor.moveToFirst()) {
                    val idMedia: Long =
                        cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID))
                    val nameMedia: String =
                        cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME))
                    var size = 0L
                    if (!isOreo()) {
                        size =
                            cursor.getLongOrNull(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE))
                                ?: 0L
                    }
                    var duration = 0L
                    if (!isImage(path.mimeType())) {
                        duration =
                            cursor.getLongOrNull(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DURATION))
                                ?: 0L
                    }
                    var orientation = 0
                    if (!isOreo()) {
                        orientation =
                            cursor.getIntOrNull(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.ORIENTATION))
                                ?: 0
                    }

                    val mediaModel = MediaModel(
                        idMedia,
                        nameMedia,
                        uri.toString(),
                        path,
                        File(path).lastModified(),
                        size,
                        if (isImage(path.mimeType())) MediaModel.PHOTO else MediaModel.VIDEO,
                        if (duration != 0L) duration / 1000L else 0L,
                        orientation
                    )
                    onSuccess.invoke(mediaModel)
                }
            }
            if (cursor == null) {
                onSuccess.invoke(null)
            }
        }.onFailure {
            onSuccess.invoke(null)
            it.printStackTrace()
        }
    }

}