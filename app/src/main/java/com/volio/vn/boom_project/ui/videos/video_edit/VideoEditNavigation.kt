package com.volio.vn.boom_project.ui.videos.video_edit

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.videos.video_recorder.VideoRecorderFragmentDirections

class VideoEditNavigation(val fragment: VideoEditFragment) : BaseNavigation() {
    fun navToPlay(){
        val directions = VideoEditFragmentDirections.actionVideoEditFragmentToVideoPlayFragment()
        navigateTo(R.id.videoEditFragment, directions)
    }
    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}