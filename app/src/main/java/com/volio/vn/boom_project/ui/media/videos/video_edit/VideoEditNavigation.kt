package com.volio.vn.boom_project.ui.media.videos.video_edit

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.data.models.MediaModel

class VideoEditNavigation(val fragment: VideoEditFragment) : BaseNavigation() {

    fun navToPlay(mediaModel: MediaModel) {
        val directions =
            VideoEditFragmentDirections.actionVideoEditFragmentToVideoPlayFragment().apply {
                this.path = null
                this.mediaModel = mediaModel
            }
        navigateTo(R.id.videoEditFragment, directions)
    }

    fun navToPreview(mediaModel: MediaModel) {
        val directions =
            VideoEditFragmentDirections.actionVideoEditFragmentToVideoPreviewFragment().apply {
                this.mediaModel = mediaModel
                this.fromEdit = true
            }
        navigateTo(R.id.videoEditFragment, directions)
    }

    fun navToHome() {
        val directions = VideoEditFragmentDirections.actionVideoEditFragmentToHomeFragment()
        navigateTo(R.id.videoEditFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}