package com.volio.vn.boom_project.ui.language

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.language_second.LanguageSecondFragment


class LanguageNavigation(val fragment: LanguageFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }

    fun navToOnboard() {
        val directions = LanguageFragmentDirections.actionLanguageFragmentToOnboardingFragment()
        navigateTo(R.id.languageFragment, directions)
    }

    fun navToOnboardingChristmas() {
        val directions = LanguageFragmentDirections.actionLanguageFragmentToOnboardingChristmasFragment()
        navigateTo(R.id.languageFragment, directions)
    }

    fun navToHome() {
        val directions = LanguageFragmentDirections.actionLanguageFragmentToHomeFragment()
        navigateTo(R.id.languageFragment, directions)
    }
}