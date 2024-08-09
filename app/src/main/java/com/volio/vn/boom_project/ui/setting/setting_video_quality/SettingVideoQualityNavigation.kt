package com.volio.vn.boom_project.ui.setting.setting_video_quality

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class SettingVideoQualityNavigation(val fragment: SettingVideoQualityFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}