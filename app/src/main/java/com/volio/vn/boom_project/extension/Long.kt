package com.volio.vn.boom_project.extension

import android.annotation.SuppressLint
import java.util.Locale

@SuppressLint("DefaultLocale")
fun Long?.toTimeString(): String {
    if (this == null) return "null"
    val seconds = this.div(1000)
    val minutes = seconds.div(60)
    val hours = minutes.div(60)
    return String.format("%02d:%02d:%02d",hours, minutes, seconds)
}

fun Long?.getFormattedDuration(forceShowHours: Boolean = false): String {
    if (this == null) return "null"
    val sb = StringBuilder(8)
    val hours = this / 3600
    val minutes = this % 3600 / 60
    val seconds = this % 60

    if (this >= 3600) {
        sb.append(String.format(Locale.getDefault(), "%02d", hours)).append(":")
    } else if (forceShowHours) {
        sb.append("00:")
    }

    sb.append(String.format(Locale.getDefault(), "%02d", minutes))
    sb.append(":").append(String.format(Locale.getDefault(), "%02d", seconds))
    return sb.toString()
}