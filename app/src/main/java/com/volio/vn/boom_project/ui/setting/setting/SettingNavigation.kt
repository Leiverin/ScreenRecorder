package com.volio.vn.boom_project.ui.setting.setting

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class SettingNavigation(val fragment: SettingFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> = fragment

    fun navToSettingAudio() {
        val directions = SettingFragmentDirections.actionSettingFragmentToSettingAudioFragment()
        navigateTo(R.id.settingFragment, directions)
    }

    fun navToSettingVideoQuality() {
        val directions = SettingFragmentDirections.actionSettingFragmentToSettingVideoQualityFragment()
        navigateTo(R.id.settingFragment, directions)
    }

    fun navToHome(){
        val directions = SettingFragmentDirections.actionSettingFragmentToHomeFragment()
        navigateTo(R.id.settingFragment, directions)
    }


    fun navToLanguage(){
        val directions = SettingFragmentDirections.actionSettingFragmentToLanguageFragment()
        navigateTo(R.id.settingFragment, directions)
    }

}