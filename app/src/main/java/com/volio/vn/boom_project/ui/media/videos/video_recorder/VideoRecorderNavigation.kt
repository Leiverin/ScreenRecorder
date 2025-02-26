package com.volio.vn.boom_project.ui.media.videos.video_recorder

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.data.models.MediaModel

class VideoRecorderNavigation(val fragment: VideoRecorderFragment) : BaseNavigation() {
    fun navToPreview(mediaModel: MediaModel) {
        showInter(nextScreen = ScreenTracking.screenOptionsEditVideo) {
            val directions =
                VideoRecorderFragmentDirections.actionVideoRecorderFragmentToVideoPreviewFragment()
                    .apply {
                        this.mediaModel = mediaModel
                    }
            navigateTo(R.id.videoRecorderFragment, directions)
        }
    }

    fun navToEdit(mediaModel: MediaModel) {
        val directions =
            VideoRecorderFragmentDirections.actionVideoRecorderFragmentToVideoEditFragment().apply {
                this.mediaModel = mediaModel
            }
        navigateTo(R.id.videoRecorderFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}