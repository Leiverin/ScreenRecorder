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

    val orientation = MutableLiveData(Orientation.AUTO)
    val timeCountdown = MutableLiveData(MMKVUtils.timeCountDown)
    val recordingMode = MutableLiveData(Constants.NORMAL)

}