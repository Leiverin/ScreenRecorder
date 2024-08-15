package com.volio.vn.boom_project.ui.media.videos.video_preview

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoPreviewBinding
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoPreviewFragment : BaseFragment<FragmentVideoPreviewBinding, VideoPreviewNavigation>() {

    val viewModel: VideoPreviewViewModel by viewModels()

    override val navigation = VideoPreviewNavigation(this)

    override fun getLayoutId() = R.layout.fragment_video_preview
    override fun initListener() {
        binding.btnEdit.setPreventDoubleClick {
            navigation.navToEdit()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
