package com.volio.vn.boom_project.ui.onboarding.christmas

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.onboarding.OnboardingFragmentDirections

class OnboardingChristmasNavigation(val fragment: OnboardingChristmasFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }

    fun navToOnboardingChristmas() {
        val directions = OnboardingChristmasFragmentDirections.actionOnboardingChristmasFragmentToFavouriteFragment()
        navigateTo(R.id.onboardingChristmasFragment, directions)
    }

    fun navToHome() {
        val directions = OnboardingChristmasFragmentDirections.actionOnboardingChristmasFragmentToHomeFragment()
        navigateTo(R.id.onboardingChristmasFragment, directions)
    }

}
