package com.volio.vn.boom_project.ui.media.images.image_edit

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class ImageEditNavigation(val fragment: ImageEditFragment) : BaseNavigation() {
    fun navToView() {
        val directions = ImageEditFragmentDirections.actionImageEditFragmentToImageViewFragment()
        navigateTo(R.id.imageEditFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}