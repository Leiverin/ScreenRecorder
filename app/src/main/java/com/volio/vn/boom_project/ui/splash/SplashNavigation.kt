package com.volio.vn.boom_project.ui.splash

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.admob.TAdCallback
import com.admob.ads.interstitial.AdmobInter
import com.admob.ads.interstitial.AdmobInterSplash
import com.admob.ads.nativead.AdmobNative
import com.admob.ads.open.AdmobOpenSplash
import com.admob.cmp.GDPRUtils
import com.volio.vn.boom_project.BuildConfig
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.MainActivity
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.boom_project.utils.tracking.Tracking

class SplashNavigation(val fragment: SplashFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> = fragment

    fun navToHome(){
        val directions = SplashFragmentDirections.actionSplashFragmentToHomeFragment()
        navigateTo(R.id.splashFragment, directions)
    }

    fun navToOnboardingScreen(){
        val directions = SplashFragmentDirections.actionSplashFragmentToOnboardingChristmasFragment()
        navigateTo(R.id.splashFragment, directions)
    }

    private fun navToFavoriteScreen(){
        val directions = SplashFragmentDirections.actionSplashFragmentToFavouriteFragment()
        navigateTo(R.id.splashFragment, directions)
    }

    fun navToEdit(){
        val directions = SplashFragmentDirections.actionSplashFragmentToEditVideoFragment()
        navigateTo(R.id.splashFragment, directions)
    }

    private fun navToLanguage(){
        val directions = SplashFragmentDirections.actionSplashFragmentToLanguageFragment()
        navigateTo(R.id.splashFragment, directions)
    }

    private fun navLanguageWithCondition(){
//        if (MMKVUtils.enableNewLanguageScreen){
//            navToLanguageSecond()
//        }else{
            navToLanguage()
//        }
    }

//    private fun navToLanguageSecond(){
//        val directions = SplashFragmentDirections.actionSplashFragmentToLanguageSecondFragment()
//        navigateTo(R.id.splashFragment, directions)
//    }

    fun changeScreen() {
        showAdsSplash {
            if (MMKVUtils.firstOpen) {
                moveScreenWithFirstOpen()
            } else {
                navToHome()
            }
        }
    }

    private fun moveScreenWithFirstOpen() {
        when(MMKVUtils.currentScreen){
            Constants.LANGUAGE_SCREEN -> navLanguageWithCondition()
            else -> navToFavoriteScreen()
        }
    }

    private fun showAdsSplash(action: () -> Unit) {
        if (!MMKVUtils.isPremium) {
            fragment.activity?.let {
                GDPRUtils.showCMP(it as MainActivity, BuildConfig.DEBUG) {
                    AdmobInter.load("ADMOB_Interstitial_IDchung")
                    if (MMKVUtils.firstOpen && MMKVUtils.currentScreen == Constants.LANGUAGE_SCREEN) {
                        AdmobNative.loadOnly("ADMOB_Native_Language")
                        AdmobNative.loadOnly("ADMOB_Native_Language-request")
                        AdmobNative.loadOnly("ADMOB_Native_OnBoading")
                        AdmobNative.loadOnly("ADMOB_Native_Onboarding-Full")
                    }
                    showInterSplash { action.invoke() }
                }
            }
        } else {
            Handler(Looper.getMainLooper()).postDelayed({
                action()
            }, SplashFragment.DURATION)
        }
    }

    private fun showOpenAdsSplash(action: () -> Unit) {
        AdmobOpenSplash.show(
            "ADMOB_AppOpenAds_Splash",
            15000L,
            onPaidValueListener = {
                Tracking.logPairValueOpen(
                    fragment.screenName(),
                    if (MMKVUtils.firstOpen) ScreenTracking.screenLanguage else ScreenTracking.screenHome,
                    it
                )
            },
            nextAction = {
                action()
            }
        )
    }

    private fun showInterSplash(action: () -> Unit) {
        AdmobInterSplash.show(
            "ADMOB_Interstitial_Splash",
            15000L,
            showAdCallback = object : TAdCallback {
                override fun onPaidValueListener(bundle: Bundle) {
                    super.onPaidValueListener(bundle)
                    Tracking.logShowInterScreenParams(
                        fragment.screenName(),
                        if (MMKVUtils.firstOpen) ScreenTracking.screenLanguage else ScreenTracking.screenHome,
                        bundle
                    )
                }
            },
            nextAction = {
                action()
            }
        )
    }

}