package com.volio.vn.boom_project.ui.home

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.data.models.MediaModel

class HomeNavigation(val fragment: HomeFragment) : BaseNavigation() {

    fun navToSetting() {
        showInter(nextScreen = ScreenTracking.screenSetting) {
            val directions = HomeFragmentDirections.actionHomeFragmentToSettingFragment()
            navigateTo(R.id.homeFragment, directions)
        }
    }

    fun navToVideoRecorder() {
        showInter(nextScreen = ScreenTracking.screenVideoRecorded) {
            val directions = HomeFragmentDirections.actionHomeFragmentToVideoRecorderFragment()
            navigateTo(R.id.homeFragment, directions)
        }
    }

    fun navToVideoPreview(mediaModel: MediaModel) {
        showInter(space = "Admob_Interstitial_GeneralID", nextScreen = ScreenTracking.screenOptionsEditVideo) {
            val directions =
                HomeFragmentDirections.actionHomeFragmentToVideoPreviewFragment().apply {
                    this.mediaModel = mediaModel
                }
            navigateTo(R.id.homeFragment, directions)
        }
    }

    fun navToImagePreview(mediaModel: MediaModel) {
        showInter(space = "Admob_Interstitial_GeneralID", nextScreen = ScreenTracking.screenOptionsEditScreenshot) {
            val directions =
                HomeFragmentDirections.actionHomeFragmentToImagePreviewFragment().apply {
                    this.mediaModel = mediaModel
                }
            navigateTo(R.id.homeFragment, directions)
        }
    }

    fun navToScreenShort() {
        showInter(nextScreen = ScreenTracking.screenScreenshot) {
            val directions = HomeFragmentDirections.actionHomeFragmentToImageScreenShortFragment()
            navigateTo(R.id.homeFragment, directions)
        }
    }

    fun navToOnboard() {
        showInter(nextScreen = ScreenTracking.screenOnboarding) {
            val directions = HomeFragmentDirections.actionHomeFragmentToOnboardingFragment().apply {
                this.isTutorial = true
            }
            navigateTo(R.id.homeFragment, directions)
        }
    }

    fun navToDetail(path: String?) {
        val directions = HomeFragmentDirections.actionHomeFragmentToVideoPlayFragment().apply {
            this.path = path
            this.mediaModel = null
        }
        navigateTo(R.id.homeFragment, directions)
    }

    fun navToDetailImage(path: String?) {
        val directions = HomeFragmentDirections.actionHomeFragmentToImagePreviewFragment().apply {
            this.mediaModel = null
            this.path = path
        }
        navigateTo(R.id.homeFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}