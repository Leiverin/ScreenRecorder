package com.volio.vn.boom_project.ui.media.images.image_preview

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImagePreviewBinding
import com.volio.vn.boom_project.ui.media.images.image_edit.ImageEditFragmentArgs
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImagePreviewFragment : BaseFragment<FragmentImagePreviewBinding, ImagePreviewNavigation>() {

    val viewModel: ImagePreviewViewModel by viewModels()
    private val args by navArgs<ImagePreviewFragmentArgs>()

    override val navigation = ImagePreviewNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_preview

    override fun initListener() {
        binding.btnEdit.setPreventDoubleClick {
            navigation.navToEdit(args.mediaModel)
        }
    }
    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
