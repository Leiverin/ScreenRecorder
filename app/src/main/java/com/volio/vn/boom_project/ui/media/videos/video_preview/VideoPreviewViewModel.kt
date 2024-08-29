package com.volio.vn.boom_project.ui.media.videos.video_preview

import androidx.lifecycle.MutableLiveData
import com.volio.vn.boom_project.base.BaseViewModel
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class VideoPreviewViewModel @Inject constructor() : BaseViewModel() {
    var mediaModel = MutableLiveData<MediaModel?>()
}