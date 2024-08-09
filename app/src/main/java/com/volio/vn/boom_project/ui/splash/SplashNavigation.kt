package com.volio.vn.boom_project.ui.splash

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class SplashNavigation(val fragment: SplashFragment) : BaseNavigation() {
    override fun fragment(): BaseFragment<*, *> = fragment
    fun navToHome() {
        val directions = SplashFragmentDirections.actionSplashFragmentToHomeFragment()
        navigateTo(R.id.splashFragment, directions)
    }
}