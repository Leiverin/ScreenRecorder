package com.volio.vn.boom_project.ui.media.videos.video_recorder

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoRecorderBinding
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoRecorderFragment :
    BaseFragment<FragmentVideoRecorderBinding, VideoRecorderNavigation>() {

    val viewModel: VideoRecorderViewModel by viewModels()

    override val navigation = VideoRecorderNavigation(this)

    override fun getLayoutId() = R.layout.fragment_video_recorder

    override fun initListener() {
        binding.btnPreview.setPreventDoubleClick {
            navigation.navToPreview()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
