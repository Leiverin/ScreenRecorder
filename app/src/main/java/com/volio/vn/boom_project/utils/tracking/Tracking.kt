package com.volio.vn.boom_project.utils.tracking

import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.ParametersBuilder
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.analytics.ktx.logEvent
import com.google.firebase.ktx.Firebase
import com.vdurmont.emoji.EmojiParser

/**
 * Tracking file
 * https://docs.google.com/spreadsheets/d/1AoPTn-JlRbArxrrvvNKhKOzZcK7Vj2dWB4IGwiPXnhk/edit#gid=0
 */
object Tracking {

    private val logger: FirebaseAnalytics = Firebase.analytics

    private var lastTimeLogLine = 0L

    fun logParamsName(event: Pair<String, String>, block: ParametersBuilder.() -> Unit) {
        val trackingName: String = event.first
        val humanTrackingName = event.second
        logParams(trackingName, block)
        if (humanTrackingName.isNotBlank()) {
            logParams(humanTrackingName, block)
        }
    }

    fun logParams(trackingName: String, block: ParametersBuilder.() -> Unit) {
        logLine()
        val result =
            EmojiParser.removeAllEmojis(trackingName).trim().replace("__", "_").replace(" ", "_")
        Log.e("Tracking", "logParams: $result")
        logger.logEvent(result) {
            block()
            this.bundle.keySet().forEach {
                Log.e("Tracking", "param: [$it = ${this.bundle.get(it)}]")
            }
        }
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        v")
    }


    fun logEvent(event: String, param: String, value: String) {
        logLine()
        val result = EmojiParser.removeAllEmojis(event).trim().replace("__", "_").replace(" ", "_")
        if (result.isBlank()) return
        Log.e("Tracking", "logEvent:| $result")
        Log.e("Tracking", "             |")
        Log.e("Tracking", "             |")
        Log.e("Tracking", "             v")
        logParams(result) {
            param(param, value)
        }
    }

    fun logEvent(eventName: String) {
        logLine()
        val result = EmojiParser.removeAllEmojis(eventName).trim().replace(" ", "_").trim()
            .replace("__", "_")
        if (result.isBlank()) return
//        Logger.DucLH("logEvent---").e("")
        Log.e("Tracking", "logEvent: $result")
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        v")
        logger.logEvent(result, Bundle.EMPTY)
    }

    fun logEventName(event: Pair<String, String>) {
        val eventName = event.first
        val humanEventName = event.second
        logEvent(eventName)
        if (humanEventName.isNotBlank()) {
            logEvent(humanEventName)
        }
    }


    fun logScreen(screenName: String) {
        logLine()
        val result =
            EmojiParser.removeAllEmojis(screenName).trim().replace("__", "_").replace(" ", "_")
        Log.e("Tracking", "logView: $result")
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        v")
        logger.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, result)
        }
    }

    private fun logLine() {
        if (System.currentTimeMillis() - lastTimeLogLine > 5000) {
            Log.e("Tracking", "        ")
            Log.e("Tracking", "        ")
            Log.e("Tracking", "_______________________________________________________")
            Log.e("Tracking", "        ")
            Log.e("Tracking", "        ")
        }
        lastTimeLogLine = System.currentTimeMillis()
    }


    fun logAdPairBundle(trackingName: String, bundle: Bundle) {
        logLine()
        val result =
            EmojiParser.removeAllEmojis(trackingName).trim().replace("__", "_").replace(" ", "_")
        Log.e("Tracking", "logParams: $result")

        logger.logEvent(trackingName, bundle)
        bundle.keySet().forEach {
            Log.e("Tracking", "param: [$it = ${bundle.get(it)}]")
        }
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        |")
        Log.e("Tracking", "        v")
    }

    fun logShowInterScreenParams(currentScreen: String, nextScreen: String, bundle: Bundle) {
        AppFlyerUtils.logAdRevenue(bundle)
        bundle.putString("previous_screen", currentScreen)
        bundle.putString("next_screen", nextScreen)
        logAdPairBundle(TrackingConst.show_ad_interstitial, bundle)
    }

//    fun logRewardScreenParams(current_screen: String, bundle: Bundle) {
//        bundle.putString("current_screen", current_screen)
//        logAdPairBundle(TrackingConst.show_ad_rewarded, bundle)
//    }

    fun logPairValueOpen(currentScreen: String, nextScreen: String, bundle: Bundle) {
        AppFlyerUtils.logAdRevenue(bundle)
        bundle.putString("previous_screen", currentScreen)
        bundle.putString("next_screen", nextScreen)
        logAdPairBundle(TrackingConst.show_ad_open_ads, bundle)
    }

    fun logPairValueBanner(currentScreen: String, bundle: Bundle) {
        AppFlyerUtils.logAdRevenue(bundle)
        bundle.putString("current_screen", currentScreen)
        logAdPairBundle(TrackingConst.show_ad_banner, bundle)
    }

    fun logPairValueReward(currentScreen: String, bundle: Bundle) {
        AppFlyerUtils.logAdRevenue(bundle)
        bundle.putString("current_screen", currentScreen)
        logAdPairBundle(TrackingConst.show_ad_rewarded, bundle)
    }

    fun logPairValueNative(currentScreen: String, bundle: Bundle) {
        AppFlyerUtils.logAdRevenue(bundle)
        bundle.putString("current_screen", currentScreen)
        logAdPairBundle(TrackingConst.show_ad_native, bundle)
    }

    fun logAdClickInter() {
        logParams("ad_click_custom") {
            param("ad_format", "ad_interstitial")
        }
    }

//    fun logAdClickOpen(adUnit: String) {
//        logParams("ad_click_custom") {
//            if (adUnit == Constant.openSplash) {
//                param("ad_format", "ad_open_ads_resume")
//            } else {
//                param("ad_format", "ad_open_ads")
//            }
//        }
//    }

    fun logAdClickBanner() {
        logParams("ad_click_custom") {
            param("ad_format", "ad_banner")
        }
    }

    fun logAdClickNative() {
        logParams("ad_click_custom") {
            param("ad_format", "ad_native")
        }
    }

    fun logAdClickRewarded() {
        logParams("ad_click_custom") {
            param("ad_format", "ad_rewarded")
        }
    }

}