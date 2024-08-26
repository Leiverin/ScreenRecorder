package com.volio.vn.boom_project.utils

object DataUtils {

    fun listMbps() = arrayListOf(
        Pair("Auto", 0),
        Pair("High", 14 * 1000000),
        Pair("Medium", 8 * 1000000),
        Pair("Low", 4 * 1000000),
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