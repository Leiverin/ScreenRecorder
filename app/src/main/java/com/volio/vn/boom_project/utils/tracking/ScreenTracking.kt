package com.volio.vn.boom_project.utils.tracking

import android.util.Log

object ScreenTracking {
    var currentScreen = "null"
    var previousScreen = "null"
    var currentScreenEnterTimer = System.currentTimeMillis()

    /**
     * Gọi khi Màn hình vào onPause()
     * @param screenName là tên màn hình hiện tại
     * Bắn tracking: Tên màn hình hiện tại với param : tên màn hình trước đó, và engagementTime
     * Vì màn hình này pause nên sẽ lưu lại tên màn này là previousScreen
     */
    fun onScreenPause(screenName: String) {
        if (System.currentTimeMillis() - currentScreenEnterTimer > 1000) {
            Tracking.logParams(screenName) {
                param("previous_screen", previousScreen)
                param("engagement_time", "${System.currentTimeMillis() - currentScreenEnterTimer}")
            }
        }
    }

    /**
     * Gọi khi Màn hình vào trạng thái onResume()
     * Lưu lại màn hinhf hiện tại
     */
    fun onScreenResume(screenName: String) {
        if (currentScreen != screenName) {
            previousScreen = currentScreen
            currentScreen = screenName
            Log.d("TAGGGGGG", "onScreenResume: $previousScreen + $currentScreen")
        }
        currentScreenEnterTimer = System.currentTimeMillis()
    }

    const val screenSplash = "open_screen_1"
    const val screenLanguage = "open_screen_2"
    const val screenOnboarding = "open_screen_3"
    const val screenHome = "open_screen_4"
    const val screenSetting = "open_screen_5"
    const val screenSettingVideo = "open_screen_6"
    const val screenSettingAudio = "open_screen_7"
    const val screenTrimVideo = "open_screen_8"
    const val screenVideoRecorded = "open_screen_9"
    const val screenOptionsEditVideo = "open_screen_10"
    const val screenVideoView = "open_screen_11"
    const val screenScreenshot = "open_screen_12"
    const val screenOptionsEditScreenshot = "open_screen_13"
    const val screenEditScreenshot = "open_screen_14"
    const val screenPhotoView = "open_screen_15"
    const val screenCaptured = "open_screen_16"
}