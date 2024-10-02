package com.volio.vn.boom_project.ui.media.videos.video_play

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class VideoPlayNavigation(val fragment: VideoPlayFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }

    fun navToHome() {
        val directions = VideoPlayFragmentDirections.actionVideoPlayFragmentToHomeFragment()
        navigateTo(R.id.VideoPlayFragment, directions)
    }

    override fun equals(other: Any?): Boolean {
        return super.equals(other)
    }

}