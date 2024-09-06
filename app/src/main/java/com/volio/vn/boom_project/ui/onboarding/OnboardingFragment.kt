package com.volio.vn.boom_project.ui.onboarding

import android.util.Log
import androidx.fragment.app.viewModels
import androidx.viewpager2.widget.ViewPager2
import com.airbnb.epoxy.EpoxyController
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentOnboardingBinding
import com.volio.vn.boom_project.itemOnboard
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setPreventDoubleClick

class OnboardingFragment : BaseFragment<FragmentOnboardingBinding, OnboardingNavigation>() {

    val viewModel: OnboardingViewModel by viewModels()

    override val navigation = OnboardingNavigation(this)

    override fun getLayoutId() = R.layout.fragment_onboarding
    override fun initListener() {
        binding.btnNext.setPreventDoubleClick {
            Log.d("ngoc", "i: ${viewModel.currentIndex.value!!}")
            if (viewModel.currentIndex.value!! < 2) {
                binding.viewPager2.currentItem = viewModel.currentIndex.value!! + 1
            } else {
                Log.d("ngoc", "navToHome")
                navigation.navToHome()
            }
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        MMKVUtils.firstOpen = false
        initViewPager()
//        loadNative(binding.layoutAds, "ADMOB_Native_OnBoading", R.layout.layout_native_small)
    }

    private fun initViewPager() {
        val controller = object : EpoxyController() {
            override fun buildModels() {
                OnboardObject.onboardObjects().forEachIndexed { index, onboardObject ->
                    itemOnboard {
                        id(index)
                        imageRes(onboardObject.imageRes)
                        nameRes(onboardObject.titleRes)
                    }
                }
            }
        }
        binding.viewPager2.adapter = controller.adapter
        controller.requestModelBuild()
        binding.indicator.attachTo(binding.viewPager2)

        binding.viewPager2.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                viewModel.currentIndex.value = position
                binding.btnNext.text =
                    when (position) {
                        0 -> getText(R.string.next)
                        1 -> getText(R.string.next)
                        2 -> getText(R.string.get_started)
                        else -> getText(R.string.next)
                    }
            }
        })
    }

    override fun screenName(): String = ScreenTracking.screenOnboarding

}
