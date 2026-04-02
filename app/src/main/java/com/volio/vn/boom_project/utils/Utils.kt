package com.volio.vn.boom_project.utils

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.ConnectivityManager
import android.view.View
import android.view.inputmethod.InputMethodManager
import com.volio.vn.boom_project.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


fun getDay(day: String, context: Context): String {
    return when (day) {
        getToday() -> context.getString(com.example.common.R.string.today)
        getYesterday() -> context.getString(com.example.common.R.string.yesterday)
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

fun flipRotateBitmap(source: Bitmap, xFlip: Boolean, yFlip: Boolean, rotate: Float): Bitmap {
    val matrix = Matrix()
    matrix.postScale(
        (if (xFlip) -1 else 1).toFloat(),
        (if (yFlip) -1 else 1).toFloat(),
        source.width / 2f,
        source.height / 2f
    )
    matrix.postRotate(rotate)
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
}

fun hideKeyboard(activity: Activity) {
    val imm = activity.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    var view = activity.currentFocus
    if (view == null) {
        view = View(activity)
    }
    imm.hideSoftInputFromWindow(view.windowToken, 0)
}

fun Context?.isNetworkConnected(): Boolean {
    val cm = this?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
    return cm?.activeNetworkInfo != null && cm.activeNetworkInfo?.isConnected ?: false
}