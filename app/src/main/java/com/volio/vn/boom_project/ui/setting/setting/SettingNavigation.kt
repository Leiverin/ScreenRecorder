package com.volio.vn.boom_project.ui.setting.setting

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.utils.tracking.ScreenTracking

class SettingNavigation(val fragment: SettingFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> = fragment

    fun navToSettingAudio() {
        showInter(nextScreen = ScreenTracking.screenSettingAudio) {
            val directions = SettingFragmentDirections.actionSettingFragmentToSettingAudioFragment()
            navigateTo(R.id.settingFragment, directions)
        }
    }

    fun navToSettingVideoQuality() {
        showInter(nextScreen = ScreenTracking.screenSettingVideo) {
            val directions =
                SettingFragmentDirections.actionSettingFragmentToSettingVideoQualityFragment()
            navigateTo(R.id.settingFragment, directions)
        }
    }

    fun navToHome() {
        val directions = SettingFragmentDirections.actionSettingFragmentToHomeFragment()
        navigateTo(R.id.settingFragment, directions)
    }


    fun navToLanguage() {
        val directions = SettingFragmentDirections.actionSettingFragmentToLanguageFragment()
        navigateTo(R.id.settingFragment, directions)
    }

//    fun navToLanguageSecond() {
//        val directions = SettingFragmentDirections.actionSettingFragmentToLanguageSecondFragment()
//        navigateTo(R.id.settingFragment, directions)
//    }

}