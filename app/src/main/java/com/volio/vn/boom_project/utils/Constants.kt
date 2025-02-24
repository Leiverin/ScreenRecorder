package com.volio.vn.boom_project.utils

import android.content.Context
import android.net.ConnectivityManager
import android.view.View

object Constants {
    const val FULL_SCREEN = true
    const val DIRECTORY = "ScreenRecorder"
    const val bppForH264 = 0.16
    const val EMPTY = "Empty"
    const val PERCENT_SCREEN = 0.5f
    var adResumeLoaded = false

    const val TIME_GAP_NATIVE_COLLAPSE = "time_gap_native_collapse"
    const val ENABLE_NATIVE_COLLAPSE = "enable_native_collapse"
    const val ENABLE_FAVOURITE_SCREEN = "enable_favourite_screen"
    const val ENABLE_NEW_LANGUAGE_SCREEN = "enable_new_language_screen"

    // Screen first open
    const val LANGUAGE_SCREEN = 1
    const val ONBOARDING_SCREEN = 2
    const val FAVOURITE_SCREEN = 3

    // Action
    const val ACTION_START_FOREGROUND = "action_start_foreground"
    const val ACTION_UPDATE_STATE_FAB = "action_update_state_fab"
    const val ACTION_START_RECORDING = "action_start_recording"
    const val ACTION_TAKE_SCREENSHOT = "action_take_screenshot"
    const val ACTION_STOP_RECORDING = "action_stop_recording"
    const val ACTION_EXIT_RECORDING = "action_exit_recording"
    const val ACTION_FROM_BROADCAST = "action_from_broadcast"
    const val ACTION_STATE_RECORD = "action_state_record"
    const val ACTION_CHANGE_SCREEN_BROADCAST = "action_change_screen_broadcast"
    const val EXTRA_ACTION_TO_CHANGE_SCREEN = "EXTRA_ACTION_TO_CHANGE_SCREEN"

    const val ACTION_STOP = "action_stop"
    const val ACTION_EXIT = "action_exit"
    const val ACTION_PAUSE = "action_pause"
    const val ACTION_RESUME = "action_resume"
    const val ACTION_TO_HOME = "action_to_home"
    const val ACTION_TO_SETTING = "action_to_setting"
    const val ACTION_TO_DETAIL_VIDEO = "action_to_detail_video"
    const val ACTION_TO_EDIT_VIDEO = "action_to_edit_video"
    const val ACTION_TO_EDIT_PHOTO = "action_to_edit_photo"

    // Register actions
    const val EXTRA_TO_REGISTER_PERMISSION = "extra_to_register_permission"
    const val EXTRA_TYPE_ACTION_TO_PERMISSION = "extra_type_action_to_permission"
    const val REGISTER_STORAGE = "register_storage"
    const val REGISTER_NOTIFICATION = "register_notification"
    const val REGISTER_RECORD_AUDIO = "register_record_audio"
    const val REGISTER_OVERLAY = "register_overlay"
    const val REGISTER_CAPTURE_INTENT = "register_capture_intent"

    const val TYPE_ERROR_PROJECTION = 0
    const val TYPE_ERROR_SECURITY = 1

    // Extra
    const val EXTRA_PATH_TO_RESULT = "extra_path_to_result"
    const val EXTRA_PATH_TO_DETAIL = "extra_path_to_detail"
    const val EXTRA_PATH_TO_EDIT = "extra_path_to_edit"
    const val EXTRA_ACTION_TO_SCREENSHOT = "extra_action_to_screen"
    const val EXTRA_MEDIA_MODEL_TO_PREVIEW = "extra_media_model_to_preview"

    // Settings
    const val NORMAL = 0
    const val PERFORMANCE = 1

    // Action type
    const val TYPE_RECORDING = 0
    const val TYPE_TAKE_SCREENSHOT = 1
    const val ACTION_CLICK_INTERNAL_SOUND = 0
    const val ACTION_CLICK_MIC_SOUND = 1

    // Type screenshot
    const val TYPE_FROM_NOTIFICATION = 0
    const val TYPE_RESULT_FROM_SERVICE = 1
    const val TYPE_RECORD_FROM_NOTIFICATION = 3

    // Resolution
    const val RESOLUTION_240 = 240
    const val RESOLUTION_360 = 360
    const val RESOLUTION_480 = 480
    const val RESOLUTION_540 = 540
    const val RESOLUTION_640 = 640
    const val RESOLUTION_720 = 720
    const val RESOLUTION_1080 = 1080
    const val RESOLUTION_2K = 1440

    const val ERROR_SCREENSHOT = "error_create_virtual_screenshot"
    const val ERROR_NOT_SUPPORT_AUDIO_ENCODER = "0x80001001"
    const val ERROR_CREATE_VISUAL = "projection_must_be_stop"

    var nativeCollapseId = "ca-app-pub-8187491187762346/3070681191"
}

fun View.haveInternet(): Boolean {
    var haveConnectedWifi = false
    var haveConnectedMobile = false
    return try {
        val cm = context
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = cm.allNetworkInfo
        for (ni in netInfo) {
            if (ni.typeName
                    .equals("WIFI", ignoreCase = true)
            ) if (ni.isConnected) haveConnectedWifi = true
            if (ni.typeName
                    .equals("MOBILE", ignoreCase = true)
            ) if (ni.isConnected) haveConnectedMobile = true
        }
        haveConnectedWifi || haveConnectedMobile
    } catch (e: Exception) {
        System.err.println(e.toString())
        false
    }


}