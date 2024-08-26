package com.volio.vn.boom_project.ui.onboarding

import com.volio.vn.boom_project.R

data class OnboardObject(
    val imageRes: Int,
    val titleRes: Int
) {
    companion object {
        fun onboardObjects(): List<OnboardObject> {
            val list = arrayListOf<OnboardObject>()
            list.add(OnboardObject(R.drawable.img_onboarding_1, R.string.onboarding_0))
            list.add(OnboardObject(R.drawable.img_onboarding_2, R.string.onboarding_1))
            list.add(OnboardObject(R.drawable.img_onboarding_3, R.string.onboarding_2))
            return list
        }
    }
}
