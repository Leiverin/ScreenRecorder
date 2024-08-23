package com.volio.vn.boom_project.ui.splash

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.splash.SplashFragment
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils

class SplashNavigation(val fragment: SplashFragment) : BaseNavigation() {
    override fun fragment(): BaseFragment<*, *> = fragment
    fun navToHome(){
        val directions = SplashFragmentDirections.actionSplashFragmentToHomeFragment()
        navigateTo(R.id.splashFragment, directions)
    }
    fun navToEdit(){
        val directions = SplashFragmentDirections.actionSplashFragmentToEditVideoFragment()
        navigateTo(R.id.splashFragment, directions)
    }
    fun navToLanguage(){
        val directions = SplashFragmentDirections.actionSplashFragmentToLanguageFragment()
        navigateTo(R.id.splashFragment, directions)
    }
    fun changeScreen() {
        if (MMKVUtils.firstOpen) {
            navToLanguage()
        } else {
            navToHome()
        }
    }
}