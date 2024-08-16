package com.volio.vn.boom_project.ui.media.videos.video_edit

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoEditBinding
import com.volio.vn.boom_project.ui.media.videos.video_preview.VideoPreviewFragmentArgs
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoEditFragment : BaseFragment<FragmentVideoEditBinding, VideoEditNavigation>() {

    val viewModel: VideoEditViewModel by viewModels()

    private val args by navArgs<VideoEditFragmentArgs>()
    override val navigation = VideoEditNavigation(this)

    override fun getLayoutId() = R.layout.fragment_video_edit
    override fun initListener() {
        binding.btnPlay.setPreventDoubleClick {
            navigation.navToPlay(args.mediaModel)
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
