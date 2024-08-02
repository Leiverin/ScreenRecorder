package com.volio.vn.boom_project.ui.home

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.home.HomeFragmentDirections
import com.volio.vn.boom_project.ui.home.HomeFragment

class HomeNavigation(val fragment: HomeFragment) : BaseNavigation() {

    fun gotoSetting() {
        val directions = HomeFragmentDirections.actionHomeFragmentToSettingFragment()
        navigateTo(R.id.homeFragment, directions)
    }

    fun gotoPolicy() {
        val directions = HomeFragmentDirections.actionHomeFragmentToPolicyFragment()
        navigateTo(R.id.homeFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}