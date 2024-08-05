package com.volio.vn.boom_project.utils.mmkv

import com.tencent.mmkv.MMKV

object MMKVUtils {

    var firstOpen: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.FIRST_OPEN, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.FIRST_OPEN, value)
        }

    var hasRecord: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.HAS_RECORD, false)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.HAS_RECORD, value)
        }

}