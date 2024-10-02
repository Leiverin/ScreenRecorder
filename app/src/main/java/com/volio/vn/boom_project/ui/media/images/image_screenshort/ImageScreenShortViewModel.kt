package com.volio.vn.boom_project.ui.media.images.image_screenshort

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ImageScreenShortViewModel @Inject constructor() : BaseViewModel() {
    val viewMode = MutableLiveData(MMKVUtils.isViewBoxMode)
    fun changeMode() {
        viewMode.postValue(!viewMode.value!!)
    }
}