package com.volio.vn.boom_project.ui.onboarding

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentOnboardingBinding

class OnboardingFragment : BaseFragment<FragmentOnboardingBinding, OnboardingNavigation>() {

    val viewModel: OnboardingViewModel by viewModels()

    override val navigation = OnboardingNavigation(this)

    override fun getLayoutId() = R.layout.fragment_onboarding


    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""

}
