package com.volio.vn.boom_project.extension

import android.annotation.SuppressLint

@SuppressLint("DefaultLocale")
fun Long?.toTimeString(): String {
    if (this == null) return "null"
    val seconds = this.div(1000)
    val minutes = seconds.div(60)
    val hours = minutes.div(60)
    return String.format("%02d:%02d", minutes, seconds)
}
