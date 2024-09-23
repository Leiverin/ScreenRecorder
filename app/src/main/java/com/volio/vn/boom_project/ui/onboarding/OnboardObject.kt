package com.volio.vn.boom_project.ui.onboarding

import android.content.Context
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.utils.isNetworkConnected
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils

data class OnboardObject(
    val imageRes: Int,
    val titleRes: Int
) {
    companion object {
        fun onboardObjects(context: Context?, isTutorial: Boolean): List<OnboardObject> {
            val list = arrayListOf<OnboardObject>()
            list.add(OnboardObject(R.drawable.img_onboarding_1, R.string.onboarding_0))
            list.add(OnboardObject(R.drawable.img_onboarding_2, R.string.onboarding_1))
            if (context?.isNetworkConnected() == true && !isTutorial){
                list.add(OnboardObject(-1, -1))
            }
            list.add(OnboardObject(R.drawable.img_onboarding_3, R.string.onboarding_2))
            return list
        }
    }
}
