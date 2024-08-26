package com.volio.vn.boom_project.engine.record.encoder.audio

import com.volio.vn.boom_project.utils.mmkv.MMKVUtils

fun AudioCaptureEncoder.isAllowedAppSound(): Boolean{
    return MMKVUtils.enableAppSound
}

fun AudioCaptureEncoder.isAllowedMicSound(): Boolean{
    return MMKVUtils.enableMicSound
}