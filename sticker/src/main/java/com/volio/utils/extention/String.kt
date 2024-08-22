package com.volio.utils.extention

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.webkit.MimeTypeMap

fun String.toBitmap(): Bitmap {
    val decodedBytes = Base64.decode(this, Base64.DEFAULT)
    return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
}

fun String.getMimetype(): String? {
    val extension = MimeTypeMap.getFileExtensionFromUrl(this)
    if (extension != null){
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(extension)
    }
    return null
}