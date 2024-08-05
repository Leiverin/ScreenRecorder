package com.volio.vn.boom_project.utils

import android.media.MediaCodecList
import android.util.Size
import kotlin.math.abs

//import com.volio.vn.models.RatioModel

object SizeEncoderUtils {
    fun getSizeSupport(ratioModel: Size): SizeVideo? {
        val listSize: MutableList<SizeVideo> = mutableListOf()
        listSize.add(createVideoSize(ratioModel, 1440, "Max (2k)"))
        listSize.add(createVideoSize(ratioModel, 1080, "1080p"))
        listSize.add(createVideoSize(ratioModel, 720, "720p"))
        listSize.add(createVideoSize(ratioModel, 480, "480p"))
        val listSizeSupport =  checkSupport(listSize)
        return listSizeSupport.minByOrNull { abs(it.width - ratioModel.width) }
    }


    private fun createVideoSize(ratioModel: Size, size: Int, name: String): SizeVideo {
        var width = size
        var height = size
        if (ratioModel.width < ratioModel.height) {
            height = (size * ratioModel.height / ratioModel.width)
            if (height % 2 == 1) height += 1
        } else {
            width = (size * ratioModel.width / ratioModel.height)
            if (width % 2 == 1) width += 1
        }
        return SizeVideo(width, height, false, name)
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
        var frameRate: Int = 60
    )
}