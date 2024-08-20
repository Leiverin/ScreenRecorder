package com.volio.vn.boom_project.ui.media.videos.video_edit

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class VideoEditViewModel @Inject constructor() : BaseViewModel() {
    val isMute = MutableLiveData(false)
    val startTime = MutableLiveData(0L)
    val endTime = MutableLiveData(0L)
}