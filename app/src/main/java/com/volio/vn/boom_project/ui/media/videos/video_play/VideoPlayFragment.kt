package com.volio.vn.boom_project.ui.media.videos.video_play

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoPlayBinding
import com.volio.vn.boom_project.ui.media.videos.video_edit.VideoEditFragmentArgs
import com.volio.vn.common.utils.setBackPressListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoPlayFragment : BaseFragment<FragmentVideoPlayBinding, VideoPlayNavigation>() {

    val viewModel: VideoPlayViewModel by viewModels()

    private val args by navArgs<VideoPlayFragmentArgs>()
    override val navigation = VideoPlayNavigation(this)

    override fun getLayoutId() = R.layout.fragment_video_play
    override fun initListener() {
        setBackPressListener(binding.ivBack){
            navigation.popBackStack()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        binding.playerView.setPath(args.mediaModel.path)
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.playerView.release()
    }
    override fun screenName(): String = ""
}
