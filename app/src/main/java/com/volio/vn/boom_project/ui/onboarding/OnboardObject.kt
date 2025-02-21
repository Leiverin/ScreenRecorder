package com.volio.vn.boom_project.ui.onboarding

import com.volio.vn.boom_project.R

data class OnboardObject(
    val imageRes: Int,
    val titleRes: Int
) {
    companion object {
        fun onboardObjects(isNetworkConnected: Boolean, isTutorial: Boolean): List<OnboardObject> {
            val list = arrayListOf<OnboardObject>()
            list.add(OnboardObject(R.drawable.img_onboarding_1, R.string.onboarding_0))
            list.add(OnboardObject(R.drawable.img_onboarding_2, R.string.onboarding_1))
//            if (isNetworkConnected && !isTutorial) {
//                list.add(OnboardObject(-1, -1))
//            }
            list.add(OnboardObject(R.drawable.img_onboarding_3, R.string.onboarding_2))
            return list
        }
        fun onboardingChristmasObjects(isNetworkConnected: Boolean, isTutorial: Boolean): List<OnboardObject>{
            val list = mutableListOf(
                OnboardObject(R.drawable.bg_onboarding_christmas_first, R.string.onboarding_0),
                OnboardObject(R.drawable.bg_onboarding_christmas_second, R.string.onboarding_2_christmas),
            )
            if (isNetworkConnected && !isTutorial) list.add(1, OnboardObject(-1, -1))
            return list
        }
    }
}
