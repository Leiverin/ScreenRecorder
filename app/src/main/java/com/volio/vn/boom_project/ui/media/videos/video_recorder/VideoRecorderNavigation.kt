package com.volio.vn.boom_project.ui.media.videos.video_recorder

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class VideoRecorderNavigation(val fragment: VideoRecorderFragment) : BaseNavigation() {
    fun navToPreview() {
        val directions =
            VideoRecorderFragmentDirections.actionVideoRecorderFragmentToVideoPreviewFragment()
        navigateTo(R.id.videoRecorderFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}