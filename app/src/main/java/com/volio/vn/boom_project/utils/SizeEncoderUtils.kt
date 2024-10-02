package com.volio.vn.boom_project.utils

import android.media.MediaCodecList
import android.util.Size
import kotlin.math.abs

//import com.volio.vn.models.RatioModel

object SizeEncoderUtils {

    fun getSizeSupport(ratioModel: Size): SizeVideo? {
        val listSize: MutableList<SizeVideo> = mutableListOf()
        listSize.add(createVideoSize(ratioModel, 1440, "Max (2k)", 1440))
        listSize.add(createVideoSize(ratioModel, 1080, "1080p", 1080))
        listSize.add(createVideoSize(ratioModel, 720, "720p", 720))
        listSize.add(createVideoSize(ratioModel, 640, "640p", 640))
        listSize.add(createVideoSize(ratioModel, 540, "540p", 540))
        listSize.add(createVideoSize(ratioModel, 480, "480p", 480))
        listSize.add(createVideoSize(ratioModel, 360, "360p", 360))
        listSize.add(createVideoSize(ratioModel, 240, "240p", 240))
        val listSizeSupport = checkSupport(listSize)
        return listSizeSupport.minByOrNull { abs(it.width - ratioModel.width) }
    }


    private fun createVideoSize(
        ratioModel: Size,
        size: Int,
        name: String,
        targetPixel: Int
    ): SizeVideo {
        var width = size
        var height = size
        if (ratioModel.width < ratioModel.height) {
            height = (size * ratioModel.height / ratioModel.width)
            if (height % 2 == 1) height += 1
        } else {
            width = (size * ratioModel.width / ratioModel.height)
            if (width % 2 == 1) width += 1
        }
        return SizeVideo(width, height, false, name, targetPixel)
    }

    private fun checkSupport(listSize: List<SizeVideo>): List<SizeVideo> {
        kotlin.runCatching {
            val list = MediaCodecList(MediaCodecList.ALL_CODECS)
            val listCodecInfo = list.codecInfos
            for (info in listCodecInfo) {
                val isEncoder = info.isEncoder
                if (!isEncoder) continue
                val types = info.supportedTypes
                for (type in types) {
                    if (type.equals("video/avc", ignoreCase = true)) {
                        val capabilitiesForType = info.getCapabilitiesForType(type)
                        val videoCapabilities = capabilitiesForType.videoCapabilities
                        if (videoCapabilities != null) {
                            for (size in listSize) {
                                if (!size.isSupport) {
                                    val isSupport =
                                        videoCapabilities.isSizeSupported(size.width, size.height)
                                    size.isSupport = isSupport
                                    var areSupport = false
                                    for (frameRate in 60 downTo 20) {
                                        areSupport = videoCapabilities.areSizeAndRateSupported(
                                            size.width, size.height,
                                            frameRate.toDouble()
                                        )
                                        size.frameRate = frameRate
                                        if (areSupport) break
                                    }
                                    size.isSupport = areSupport
                                }
                            }
                        }
                    }
                }
            }
        }
        val listSizeSupport: MutableList<SizeVideo> = mutableListOf()
        for (size in listSize) {
            if (size.isSupport) {
                listSizeSupport.add(size)
            }
        }
        return listSizeSupport
    }

    data class SizeVideo(
        val width: Int,
        val height: Int,
        var isSupport: Boolean = false,
        var name: String = "",
        var targetPixel: Int,
        var frameRate: Int = 60
    )
}