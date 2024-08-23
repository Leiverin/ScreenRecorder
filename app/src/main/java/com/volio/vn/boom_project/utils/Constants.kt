package com.volio.vn.boom_project.utils

object Constants {
    const val FULL_SCREEN = true
    const val DIRECTORY = "ScreenRecorder"
    const val bppForH264 = 0.16

    // Action
    const val ACTION_START_FOREGROUND = "action_start_foreground"
    const val ACTION_START_RECORDING = "action_start_recording"
    const val ACTION_TAKE_SCREENSHOT = "action_take_screenshot"
    const val ACTION_STOP_RECORDING = "action_stop_recording"
    const val ACTION_EXIT_RECORDING = "action_exit_recording"
    const val ACTION_FROM_BROADCAST = "action_from_broadcast"
    const val ACTION_STATE_RECORD = "action_state_record"

    const val ACTION_STOP = "action_stop"
    const val ACTION_EXIT = "action_exit"
    const val ACTION_PAUSE = "action_pause"
    const val ACTION_RESUME = "action_resume"
    const val ACTION_TO_HOME = "action_to_home"
    const val ACTION_TO_SETTING = "action_to_setting"

    // Register actions
    const val EXTRA_TO_REGISTER_PERMISSION = "extra_to_register_permission"
    const val EXTRA_TYPE_ACTION_TO_PERMISSION = "extra_type_action_to_permission"
    const val REGISTER_STORAGE = "register_storage"
    const val REGISTER_NOTIFICATION = "register_notification"
    const val REGISTER_OVERLAY = "register_overlay"
    const val REGISTER_CAPTURE_INTENT = "register_capture_intent"

    const val TYPE_ERROR_PROJECTION = 0
    const val TYPE_ERROR_SECURITY = 1

    // Extra
    const val EXTRA_PATH_TO_RESULT = "extra_path_to_result"

    // Settings
    const val NORMAL = 0
    const val PERFORMANCE = 1

    // Action type
    const val TYPE_RECORDING = 0
    const val TYPE_TAKE_SCREENSHOT = 1
}