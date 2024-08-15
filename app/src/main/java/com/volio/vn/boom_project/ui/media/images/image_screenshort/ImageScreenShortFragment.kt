package com.volio.vn.boom_project.ui.media.images.image_screenshort

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageScreenShortBinding
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageScreenShortFragment :
    BaseFragment<FragmentImageScreenShortBinding, ImageScreenShortNavigation>() {

    val viewModel: ImageScreenShortViewModel by viewModels()

    override val navigation = ImageScreenShortNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_screen_short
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
