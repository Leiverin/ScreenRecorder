package com.volio.vn.boom_project.ui.media.images.image_view

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageViewBinding
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.media.images.image_preview.ImagePreviewFragmentArgs
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageViewFragment : BaseFragment<FragmentImageViewBinding, ImageViewNavigation>() {

    val viewModel: ImageViewViewModel by viewModels()
    val args by navArgs<ImagePreviewFragmentArgs>()

    override val navigation = ImageViewNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_view

    override fun observersData() {

    }

    override fun onViewReady() {
        args.mediaModel?.let {
            binding.imgPreview.loadImage(url = it.path)
        }
        args.path?.let {
            if (it != Constants.EMPTY) binding.imgPreview.loadImage(url = it)
        }
        setBackPressListener(binding.btnBack) {
            navigation.popBackStack()
        }
    }

    override fun screenName(): String = ScreenTracking.screenPhotoView
}
