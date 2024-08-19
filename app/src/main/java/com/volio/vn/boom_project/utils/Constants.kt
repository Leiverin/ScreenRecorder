package com.volio.vn.boom_project.utils

object Constants {
    const val FULL_SCREEN = true
    const val DIRECTORY = "ScreenRecorder"
    const val bppForH264 = 0.16

    // Action
    const val ACTION_START_FOREGROUND = "action_start_foreground"
    const val ACTION_START_RECORDING = "action_start_recording"
    const val ACTION_STOP_RECORDING = "action_stop_recording"
    const val ACTION_FROM_BROADCAST = "action_from_broadcast"
    const val ACTION_STATE_RECORD = "action_state_record"

    // Register actions
    const val EXTRA_TO_REGISTER_PERMISSION = "extra_to_register_permission"
    const val REGISTER_STORAGE = "register_storage"
    const val REGISTER_NOTIFICATION = "register_notification"
    const val REGISTER_OVERLAY = "register_overlay"
    const val REGISTER_CAPTURE_INTENT = "register_capture_intent"

    const val TYPE_ERROR_PROJECTION = 0

    // Extra
    const val EXTRA_PATH_TO_RESULT = "extra_path_to_result"
}