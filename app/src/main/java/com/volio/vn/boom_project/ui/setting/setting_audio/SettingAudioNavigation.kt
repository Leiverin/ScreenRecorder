package com.volio.vn.boom_project.ui.setting.setting_audio

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class SettingAudioNavigation(val fragment: SettingAudioFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}