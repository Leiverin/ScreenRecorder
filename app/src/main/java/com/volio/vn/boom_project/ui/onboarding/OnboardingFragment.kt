package com.volio.vn.boom_project.ui.onboarding

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.viewpager2.widget.ViewPager2
import com.airbnb.epoxy.EpoxyController
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentOnboardingBinding
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.itemAdsNative
import com.volio.vn.boom_project.itemOnboard
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import kotlin.system.exitProcess

class OnboardingFragment : BaseFragment<FragmentOnboardingBinding, OnboardingNavigation>() {

    val viewModel: OnboardingViewModel by viewModels()

    private val list = mutableListOf<OnboardObject>()
    private var isNetworkConnected = false

    private val args by navArgs<OnboardingFragmentArgs>()

    override val navigation = OnboardingNavigation(this)

    override fun getLayoutId() = R.layout.fragment_onboarding

    override fun initListener() {
        binding.btnNext.setPreventDoubleClick {
            if (viewModel.currentIndex.value!! < 2) {
                binding.viewPager2.currentItem = viewModel.currentIndex.value!! + 1
            } else {
                navigation.navToHome()
            }
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        if (!MMKVUtils.enableFavouriteScreen){
            MMKVUtils.firstOpen = false
        }
        isNetworkConnected = isNetworkConnected()
        list.clear()
        list.addAll(OnboardObject.onboardObjects(isNetworkConnected, args.isTutorial))
        setBackPressListener {
            if (binding.viewPager2.currentItem > 0) {
                binding.viewPager2.currentItem = viewModel.currentIndex.value!! - 1
            } else {
                if (args.isTutorial) {
                    navigation.popBackStack()
                } else {
                    exitProcess(0)
                }
            }
        }
        initViewPager()
        loadNative(binding.layoutAds, "ADMOB_Native_OnBoading", R.layout.layout_native_small)
    }

    private fun initViewPager() {
        val controller = object : EpoxyController() {
            override fun buildModels() {
                list.forEachIndexed { index, onboardObject ->
                    if (onboardObject.titleRes == -1) {
                        itemAdsNative {
                            id(-1)
                            space("ADMOB_Native_Onboarding-Full")
                            onClickNext { _ ->
                                binding.viewPager2.currentItem = viewModel.currentIndex.value!! + 1
                            }
                        }
                    } else {
                        itemOnboard {
                            id(index)
                            imageRes(onboardObject.imageRes)
                            nameRes(onboardObject.titleRes)
                        }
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
                binding.layoutAds.gone(list[position].imageRes == -1)
                viewModel.currentIndex.value = position
                binding.btnNext.text = when (position) {
                    0, 1 -> getText(com.example.common.R.string.next)
                    else -> getText(com.example.common.R.string.get_started)
                }
                if (list[position].titleRes == -1) {
                    binding.viewBottom.beGone()
//                    binding.viewPager2.isUserInputEnabled = false
                } else {
                    binding.viewBottom.beVisible()
//                    binding.viewPager2.isUserInputEnabled = true
                }
            }
        })
    }

    override fun screenName(): String = ScreenTracking.screenOnboarding

}
