package com.volio.vn.boom_project.ui.media.images.image_edit

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageEditBinding
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageEditFragment : BaseFragment<FragmentImageEditBinding, ImageEditNavigation>() {

    val viewModel: ImageEditViewModel by viewModels()

    override val navigation = ImageEditNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_edit

    override fun initListener() {
        binding.btnView.setPreventDoubleClick {
            navigation.navToView()
        }
    }
    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
