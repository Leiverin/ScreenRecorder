package com.volio.vn.boom_project.utils

import android.content.Context
import android.util.Log
import com.volio.vn.boom_project.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun getDay(day:String, context: Context):String{
    return when (day) {
        getToday() -> context.getString(R.string.today)
        getYesterday() -> context.getString(R.string.yesterday)
        else -> day
    }
}
fun getToday(): String {
    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return dateFormat.format(calendar.time)
}

fun getYesterday(): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, -1)
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return dateFormat.format(calendar.time)
}
fun getClock(miliSeconds: Long): String {
    if (miliSeconds <= 0) {
        return "00:00"
    }
    val minutes: Int = (miliSeconds / 1000 / 60).toInt()
    val seconds: Int = (miliSeconds - (minutes * 1000 * 60)).toInt() / 1000
    var minuteString = minutes.toString()
    if (minutes < 10) {
        minuteString = "0$minutes"
    }
    var secondString = seconds.toString()
    if (seconds < 10) {
        secondString = "0$seconds"
    }
    return "$minuteString:$secondString"
}