package com.volio.vn.boom_project.ui.images.image_preview

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.images.image_screenshort.ImageScreenShortFragmentDirections

class ImagePreviewNavigation(val fragment: ImagePreviewFragment) : BaseNavigation() {
    fun navToEdit(){
        val directions = ImagePreviewFragmentDirections.actionImagePreviewFragmentToImageEditFragment()
        navigateTo(R.id.imagePreviewFragment, directions)
    }
    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}