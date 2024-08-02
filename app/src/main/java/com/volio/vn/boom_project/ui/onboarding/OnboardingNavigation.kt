package com.volio.vn.boom_project.ui.onboarding

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation


class OnboardingNavigation(val fragment: OnboardingFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}