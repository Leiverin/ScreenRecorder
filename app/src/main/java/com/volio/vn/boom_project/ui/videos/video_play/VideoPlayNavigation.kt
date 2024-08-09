package com.volio.vn.boom_project.ui.videos.video_play

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class VideoPlayNavigation(val fragment: VideoPlayFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}