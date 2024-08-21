package com.volio.vn.boom_project.utils.mmkv

import android.graphics.Color
import android.media.AudioFormat
import com.tencent.mmkv.MMKV

object MMKVUtils {

    var isViewBoxMode: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.VIEW_MODE, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.VIEW_MODE, value)
        }

    var firstOpen: Boolean
        get() = MMKV.defaultMMKV().decodeBool(MMKVKey.FIRST_OPEN, true)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.FIRST_OPEN, value)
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

    var timeCountDown: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.TIME_COUNTDOWN, 5)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.TIME_COUNTDOWN, value)
        }

    var resolution: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.RESOLUTION, 0)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.RESOLUTION, value)
        }

    var bitRate: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.BITRATE, 0)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.BITRATE, value)
        }

    var fps: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.FPS, 30)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.FPS, value)
        }

    var channelAudioCurrent: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.CHANNEL_AUDIO, AudioFormat.CHANNEL_IN_MONO)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.CHANNEL_AUDIO, value)
        }

    var voiceVolume: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.AUDIO_VOICE_VOLUME, 1.0f)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.AUDIO_VOICE_VOLUME, value)
        }

    var appVolume: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.APP_VOICE_VOLUME, 1.0f)
        set(value) {
            MMKV.defaultMMKV().encode(MMKVKey.APP_VOICE_VOLUME, value)
        }
    var penOpacitySize: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.PEN_OPACITY_SIZE, 0.2f)
        set(value){
            MMKV.defaultMMKV().encode(MMKVKey.PEN_OPACITY_SIZE, value)
        }
    var eraserSize: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.ERASER_SIZE, 0.2f)
        set(value){
            MMKV.defaultMMKV().encode(MMKVKey.ERASER_SIZE, value)
        }
    var penOpacityColor: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.PEN_OPACITY_COLOR, Color.BLACK)
        set(value){
            MMKV.defaultMMKV().encode(MMKVKey.PEN_OPACITY_COLOR, value)
        }
    var brushColor: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.BRUSH_COLOR, Color.BLACK)
        set(value){
            MMKV.defaultMMKV().encode(MMKVKey.BRUSH_COLOR, value)
        }
    var currentColor: Int
        get() = MMKV.defaultMMKV().decodeInt(MMKVKey.COLOR, Color.BLACK)
        set(value){
            MMKV.defaultMMKV().encode(MMKVKey.COLOR, value)
        }
    var brushSize: Float
        get() = MMKV.defaultMMKV().decodeFloat(MMKVKey.BRUSH_SIZE, 0.2f)
        set(value){
            MMKV.defaultMMKV().encode(MMKVKey.BRUSH_SIZE, value)
        }

}