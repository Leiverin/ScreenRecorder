package com.volio.vn.boom_project.engine.record.encoder.audio

import com.volio.vn.boom_project.utils.mmkv.MMKVUtils

fun AudioCaptureEncoder.isAllowedAppSound(): Boolean{
    return MMKVUtils.enableAppSound && MMKVUtils.appVolume > 0
}

fun AudioCaptureEncoder.isAllowedMicSound(): Boolean{
    return MMKVUtils.enableMicSound && MMKVUtils.voiceVolume > 0
}