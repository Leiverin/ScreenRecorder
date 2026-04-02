package com.volio.vn.boom_project.utils

import android.content.Context
import com.volio.vn.boom_project.R

object DataUtils {

    fun listMbps(context: Context?) = arrayListOf(
        Pair(context?.resources?.getString(com.example.common.R.string.auto) ?: "Auto", 0),
        Pair(context?.resources?.getString(com.example.common.R.string.high) ?: "High", 14 * 1000000),
        Pair(context?.resources?.getString(com.example.common.R.string.medium) ?: "Medium", 8 * 1000000),
        Pair(context?.resources?.getString(com.example.common.R.string.low) ?: "Low", 4 * 1000000),
    )

    fun listResolutions() = arrayListOf(
        Pair("2K", Constants.RESOLUTION_2K),
        Pair("1080P", Constants.RESOLUTION_1080),
        Pair("720P", Constants.RESOLUTION_720),
        Pair("640P", Constants.RESOLUTION_640),
        Pair("540P", Constants.RESOLUTION_540),
        Pair("480P", Constants.RESOLUTION_480),
        Pair("360P", Constants.RESOLUTION_360),
        Pair("240P", Constants.RESOLUTION_240)
    )

    fun listFps() = arrayListOf(
        0, 120, 90, 60, 50, 30, 25, 20, 15
    )

}