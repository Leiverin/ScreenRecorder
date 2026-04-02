package com.volio.vn.boom_project.ui.setting.setting

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils

fun SettingFragment.getStringAudio(): String {
    val listAudio = mutableListOf<String>()
    if (MMKVUtils.enableAppSound) listAudio.add(resources.getString(com.example.common.R.string.app_sound))
    if (MMKVUtils.enableMicSound) listAudio.add(resources.getString(com.example.common.R.string.microphone))
    if (listAudio.isEmpty()) return resources.getString(com.example.common.R.string.audio_is_disabled)
    return listAudio.joinToString(", ")
}

fun SettingFragment.getStringVideo(): String {
    val bitRate = if (MMKVUtils.bitRate == 0) resources.getString(com.example.common.R.string.auto)
        .plus(" Mbps") else "${MMKVUtils.bitRate / 1000000} Mbps"
    val fps = if (MMKVUtils.fpsCurrent == 0) resources.getString(com.example.common.R.string.auto)
        .plus(" FPS") else "${MMKVUtils.fpsCurrent} FPS"
    return MMKVUtils.resolution.toString().plus("P, ").plus(bitRate).plus(", ").plus(fps)
}