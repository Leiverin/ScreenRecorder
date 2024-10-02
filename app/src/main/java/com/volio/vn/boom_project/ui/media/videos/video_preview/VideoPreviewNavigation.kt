package com.volio.vn.boom_project.ui.media.videos.video_preview

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.data.models.MediaModel

class VideoPreviewNavigation(val fragment: VideoPreviewFragment) : BaseNavigation() {

    fun navToEdit(mediaModel: MediaModel?) {
        showInter(nextScreen = ScreenTracking.screenTrimVideo) {
            val directions =
                VideoPreviewFragmentDirections.actionVideoPreviewFragmentToVideoEditFragment()
                    .apply {
                        this.mediaModel = mediaModel
                    }
            navigateTo(R.id.videoPreviewFragment, directions)
        }
    }

    fun navToPlay(mediaModel: MediaModel?) {
        val directions =
            VideoPreviewFragmentDirections.actionVideoPreviewFragmentToVideoPlayFragment().apply {
                this.path = null
                this.mediaModel = mediaModel
            }
        navigateTo(R.id.videoPreviewFragment, directions)
    }

    fun navToHome() {
        val directions = VideoPreviewFragmentDirections.actionVideoPreviewFragmentToHomeFragment()
        navigateTo(R.id.videoPreviewFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}