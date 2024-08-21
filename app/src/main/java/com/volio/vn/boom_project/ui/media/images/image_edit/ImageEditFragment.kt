package com.volio.vn.boom_project.ui.media.images.image_edit

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageEditBinding
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.common.utils.setBackPressListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageEditFragment : BaseFragment<FragmentImageEditBinding, ImageEditNavigation>() {

    val viewModel: ImageEditViewModel by viewModels()

    private val args by navArgs<ImageEditFragmentArgs>()
    override val navigation = ImageEditNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_edit

    override fun initListener() {
        setBackPressListener(binding.ivClose) {
            navigation.popBackStack()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        binding.ivPreview.loadImage(url = args.mediaModel.path)
    }

    override fun screenName(): String = ""
}
