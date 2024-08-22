package com.volio.vn.boom_project.utils

object DataUtils {

    fun listMbps() = arrayListOf(
        Pair("Auto", 0),
        Pair("High", 14 * 1000000),
        Pair("Medium", 8 * 1000000),
        Pair("Low", 4 * 1000000),
    )

    fun listResolutions() = arrayListOf(
        Pair("2K", 2000),
        Pair("1080P", 1080),
        Pair("720P", 720),
        Pair("640P", 640),
        Pair("540P", 540),
        Pair("480P", 480),
        Pair("360P", 360),
        Pair("240P", 240)
    )

    fun listFps() = arrayListOf(
        0, 120, 90, 60, 50, 30, 25, 20, 15
    )

}