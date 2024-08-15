package com.volio.vn.boom_project.ui.media.images.image_screenshort

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class ImageScreenShortNavigation(val fragment: ImageScreenShortFragment) : BaseNavigation() {
    fun navToPreview() {
        val directions =
            ImageScreenShortFragmentDirections.actionImageScreenShortFragmentToImagePreviewFragment()
        navigateTo(R.id.imageScreenShortFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}