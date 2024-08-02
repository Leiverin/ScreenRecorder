package com.volio.vn.boom_project.ui.splash

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.splash.SplashFragment

class SplashNavigation(val fragment: SplashFragment) : BaseNavigation() {
    override fun fragment(): BaseFragment<*, *> = fragment
}