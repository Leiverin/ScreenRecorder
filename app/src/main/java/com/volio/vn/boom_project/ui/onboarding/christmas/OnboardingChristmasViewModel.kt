package com.volio.vn.boom_project.ui.onboarding.christmas

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingChristmasViewModel @Inject constructor() : BaseViewModel() {
    val currentIndex = MutableLiveData(0)

}