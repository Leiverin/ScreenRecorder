package com.volio.vn.data.permission

import android.content.Context
import android.content.pm.PackageManager

fun Context.hasPermission(array: Array<String>): Boolean {
    var granted = 0
    array.forEach {
        if (checkSelfPermission(it) == PackageManager.PERMISSION_DENIED) granted++
    }
    return granted == 0
}