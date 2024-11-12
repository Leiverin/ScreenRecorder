/**
 * @author Boom Team
 * Created 11/12/2024 at 9:16 AM
 */

package com.volio.vn.boom_project.ui.onboarding.christmas

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.viewpager2.widget.ViewPager2
import com.airbnb.epoxy.EpoxyController
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentOnboardingChristmasBinding
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.itemAdsNative
import com.volio.vn.boom_project.itemOnboardingChristmas
import com.volio.vn.boom_project.ui.onboarding.OnboardObject
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import kotlin.system.exitProcess

class OnboardingChristmasFragment :
    BaseFragment<FragmentOnboardingChristmasBinding, OnboardingChristmasNavigation>() {

    val viewModel: OnboardingChristmasViewModel by viewModels()

    private val list = mutableListOf<OnboardObject>()
    private var isNetworkConnected = false

    private val args by navArgs<OnboardingChristmasFragmentArgs>()

    override val navigation = OnboardingChristmasNavigation(this)

    override fun getLayoutId() = R.layout.fragment_onboarding_christmas

    override fun initListener() {
        binding.btnNext.setPreventDoubleClick {
            if (viewModel.currentIndex.value!! < 2) {
                binding.viewPager2.currentItem = viewModel.currentIndex.value!! + 1
            } else {
                if (MMKVUtils.enableFavouriteScreen){
                    navigation.navToOnboardingChristmas()
                }else{
                    navigation.navToHome()
                }
            }
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        MMKVUtils.currentScreen = Constants.ONBOARDING_SCREEN
        isNetworkConnected = isNetworkConnected()
        list.clear()
        list.addAll(OnboardObject.onboardingChristmasObjects(isNetworkConnected, args.isTutorial))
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
                        itemOnboardingChristmas {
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
                viewModel.currentIndex.value = position
                binding.tvDes.text = context?.getString(list[if (position > 0) list.size - 1 else 0].titleRes) ?: getTextIfContextNull(position)
                if (list[position].titleRes == -1) {
                    binding.viewBottom.beGone()
                    binding.viewPager2.isUserInputEnabled = false
                } else {
                    binding.viewBottom.beVisible()
                    binding.viewPager2.isUserInputEnabled = true
                }
            }
        })
    }

    private fun getTextIfContextNull(pos: Int): String{
       return when(pos){
            0 -> "Record hot video with high quality"
            else -> "Capture Screen One Click"
        }
    }

    override fun screenName(): String = ScreenTracking.screenOnboarding

}