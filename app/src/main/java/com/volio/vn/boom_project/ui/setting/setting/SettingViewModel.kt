package com.volio.vn.boom_project.ui.setting.setting

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.data.Orientation
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor() : BaseViewModel() {

    val orientation = MutableLiveData(
        when (MMKVUtils.orientation) {
            0 -> Orientation.AUTO
            1 -> Orientation.PORTRAIT
            else -> Orientation.LANDSCAPE
        }
    )
    val timeCountdown = MutableLiveData(MMKVUtils.timeCountDown)
    val recordingMode = MutableLiveData(MMKVUtils.recordingMode)

}