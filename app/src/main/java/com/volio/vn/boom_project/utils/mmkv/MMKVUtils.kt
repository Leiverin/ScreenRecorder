package com.volio.vn.boom_project.utils.mmkv

import android.graphics.Color
import android.media.AudioFormat
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.data.model.Orientation
import com.volio.vn.boom_project.utils.Constants

object MMKVUtils {

    var isViewBoxMode: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.VIEW_MODE, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.VIEW_MODE, value)
        }

    var isPremium: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.IS_PREMIUM, false)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.IS_PREMIUM, value)
        }

    var firstOpen: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.FIRST_OPEN, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.FIRST_OPEN, value)
        }

    var currentScreen: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.CURRENT_SCREEN_FIRST_OPEN, Constants.LANGUAGE_SCREEN)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.CURRENT_SCREEN_FIRST_OPEN, value)
        }

    var hasRecord: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.HAS_RECORD, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.HAS_RECORD, value)
        }

    var enableFab: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.ENABLED_FAB, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ENABLED_FAB, value)
        }

    // ------------------------- Settings ------------------------

    var enableRecordScreenOff: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.RECORD_SCREEN_OFF, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.RECORD_SCREEN_OFF, value)
        }

    var enablePopupAfterCaptured: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.ENABLE_POPUP_AFTER_CAPTURED, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ENABLE_POPUP_AFTER_CAPTURED, value)
        }

    // ------------------------- Video Settings ------------------------

    var timeCountDown: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.TIME_COUNTDOWN, 0)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.TIME_COUNTDOWN, value)
        }

    var recordingMode: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.RECORDING_MODE, Constants.NORMAL)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.RECORDING_MODE, value)
        }

    var orientation: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.ORIENTATION, Orientation.AUTO.ordinal)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ORIENTATION, value)
        }

    var resolution: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.RESOLUTION, 720)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.RESOLUTION, value)
        }

    var bitRate: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.BITRATE, 0)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.BITRATE, value)
        }

    var fpsCurrent: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.FPS, 30)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.FPS, value)
        }

    var channelAudioCurrent: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.CHANNEL_AUDIO, AudioFormat.CHANNEL_IN_MONO)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.CHANNEL_AUDIO, value)
        }


    // ------------------------------- Sound --------------------------------
    var voiceVolume: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.AUDIO_VOICE_VOLUME, 0f)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.AUDIO_VOICE_VOLUME, value)
        }

    var appVolume: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.APP_VOICE_VOLUME, 0f)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.APP_VOICE_VOLUME, value)
        }
    var penOpacitySize: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.PEN_OPACITY_SIZE, 0.2f)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.PEN_OPACITY_SIZE, value)
        }
    var eraserSize: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.ERASER_SIZE, 0.2f)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ERASER_SIZE, value)
        }
    var penOpacityColor: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.PEN_OPACITY_COLOR, Color.BLACK)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.PEN_OPACITY_COLOR, value)
        }
    var brushColor: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.BRUSH_COLOR, Color.BLACK)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.BRUSH_COLOR, value)
        }
    var currentColor: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.COLOR, Color.BLACK)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.COLOR, value)
        }
    var brushSize: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.BRUSH_SIZE, 0.2f)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.BRUSH_SIZE, value)
        }

    var enableAppSound: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.ENABLE_APP_SOUND, false)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ENABLE_APP_SOUND, value)
        }

    var enableMicSound: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.ENABLE_MIC_SOUND, false)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ENABLE_MIC_SOUND, value)
        }

    var enableNoiseReduction: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.NOISE_REDUCTION, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.NOISE_REDUCTION, value)
        }

    var listLandscape: String
        get() = MMKV.defaultMMKV().decodeString(MMKVKey.LIST_LANDSCAPE, "") ?: ""
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.LIST_LANDSCAPE, value)
        }

    var enableNativeCollapse: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.NATIVE_COLLAPSE, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.NATIVE_COLLAPSE, value)
        }

    var enableFavouriteScreen: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.ENABLE_FAVOURITE_SCREEN, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ENABLE_FAVOURITE_SCREEN, value)
        }

    var enableNewLanguageScreen: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.ENABLE_NEW_LANGUAGE_SCREEN, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.ENABLE_NEW_LANGUAGE_SCREEN, value)
        }

    var timeGapNativeCollapse: Long
        get() = MMKV.defaultMMKV().decodeLong(MMKVKey.TIME_GAP_NATIVE_COLLAPSE, 10000L)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.TIME_GAP_NATIVE_COLLAPSE, value)
        }

    fun getListLandscape(): List<String> {
        return listLandscape.split(",").filter { it.isNotBlank() }
    }

    fun addLandscape(landscapeId: String?) {
        if (landscapeId.isNullOrBlank()) return
        val list = getListLandscape()
        if (!list.contains(landscapeId)) {
            val newList = list + landscapeId
            listLandscape = newList.joinToString(",")
        }
    }

}