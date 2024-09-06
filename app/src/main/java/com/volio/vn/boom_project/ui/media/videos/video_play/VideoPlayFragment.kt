package com.volio.vn.boom_project.ui.media.videos.video_play

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoPlayBinding
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoPlayFragment : BaseFragment<FragmentVideoPlayBinding, VideoPlayNavigation>() {

    val viewModel: VideoPlayViewModel by viewModels()

    private val args by navArgs<VideoPlayFragmentArgs>()
    override val navigation = VideoPlayNavigation(this)
    private var fromMain = false

    override fun getLayoutId() = R.layout.fragment_video_play
    override fun initListener() {
        setBackPressListener(binding.btnBack) {
            if (fromMain) {
                navigation.navToHome()
            } else {
                navigation.popBackStack()
            }
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        args.mediaModel?.let {
            binding.playerView.setPath(it.path)
        }
        args.path?.let {
            if (it != Constants.EMPTY) {
                binding.playerView.setPath(it)
            }
        }
        val path = arguments?.getString(Constants.EXTRA_PATH_TO_DETAIL)
        path?.let {
            fromMain = true
            binding.playerView.setPath(it)
        }
    }

    override fun onPause() {
        super.onPause()
        binding.playerView.pauseVideo()
    }

    override fun onDestroyView() {
        runCatching {
            binding.playerView.release()
        }
        super.onDestroyView()
    }

    override fun screenName(): String = ScreenTracking.screenVideoView
}
