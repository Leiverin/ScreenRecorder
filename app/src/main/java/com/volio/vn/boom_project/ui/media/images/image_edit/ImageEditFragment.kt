package com.volio.vn.boom_project.ui.media.images.image_edit

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageEditBinding
import com.volio.vn.boom_project.ui.media.videos.video_edit.VideoEditFragmentArgs
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageEditFragment : BaseFragment<FragmentImageEditBinding, ImageEditNavigation>() {

    val viewModel: ImageEditViewModel by viewModels()

    private val args by navArgs<ImageEditFragmentArgs>()
    override val navigation = ImageEditNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_edit

    override fun initListener() {
        binding.btnView.setPreventDoubleClick {
            navigation.navToView(args.mediaModel)
        }
    }
    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
