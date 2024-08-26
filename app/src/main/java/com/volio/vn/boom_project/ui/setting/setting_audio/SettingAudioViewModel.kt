package com.volio.vn.boom_project.ui.setting.setting_audio

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingAudioViewModel @Inject constructor() : BaseViewModel() {
    val enableAppSound = MutableLiveData(MMKVUtils.enableAppSound)
    val enableMicSound = MutableLiveData(MMKVUtils.enableMicSound)

}