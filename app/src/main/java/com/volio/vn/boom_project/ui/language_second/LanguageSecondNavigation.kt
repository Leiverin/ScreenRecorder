package com.volio.vn.boom_project.ui.language_second

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.language.LanguageFragmentDirections


class LanguageSecondNavigation(val fragment: LanguageSecondFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }

    fun navToOnboard() {
        val directions = LanguageSecondFragmentDirections.actionLanguageSecondFragmentToOnboardingFragment()
        navigateTo(R.id.languageSecondFragment, directions)
    }

    fun navToOnboardingChristmas() {
        val directions =
            LanguageSecondFragmentDirections.actionLanguageSecondFragmentToOnboardingChristmasFragment()
        navigateTo(R.id.languageSecondFragment, directions)
    }

    fun navToHome() {
        val directions = LanguageSecondFragmentDirections.actionLanguageSecondFragmentToHomeFragment()
        navigateTo(R.id.languageSecondFragment, directions)
    }
}