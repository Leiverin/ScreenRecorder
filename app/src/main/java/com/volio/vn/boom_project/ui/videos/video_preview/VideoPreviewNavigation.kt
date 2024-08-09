package com.volio.vn.boom_project.ui.videos.video_preview

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.videos.video_edit.VideoEditFragmentDirections

class VideoPreviewNavigation(val fragment: VideoPreviewFragment) : BaseNavigation() {
    fun navToEdit(){
        val directions = VideoPreviewFragmentDirections.actionVideoPreviewFragmentToVideoEditFragment()
        navigateTo(R.id.videoPreviewFragment, directions)
    }
    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}