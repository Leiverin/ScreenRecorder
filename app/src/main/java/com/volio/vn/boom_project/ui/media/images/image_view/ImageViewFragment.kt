package com.volio.vn.boom_project.ui.media.images.image_view

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageViewBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageViewFragment : BaseFragment<FragmentImageViewBinding, ImageViewNavigation>() {

    val viewModel: ImageViewViewModel by viewModels()

    override val navigation = ImageViewNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_view


    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
