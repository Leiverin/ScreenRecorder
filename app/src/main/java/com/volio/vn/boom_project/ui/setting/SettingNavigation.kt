package com.volio.vn.boom_project.ui.setting

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.setting.SettingFragment

class SettingNavigation(val fragment: SettingFragment) : BaseNavigation() {
    override fun fragment(): BaseFragment<*, *> = fragment
}