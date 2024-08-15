package com.volio.vn.boom_project.ui.media.videos.video_play

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoPlayBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoPlayFragment : BaseFragment<FragmentVideoPlayBinding, VideoPlayNavigation>() {

    val viewModel: VideoPlayViewModel by viewModels()

    override val navigation = VideoPlayNavigation(this)

    override fun getLayoutId() = R.layout.fragment_video_play


    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
