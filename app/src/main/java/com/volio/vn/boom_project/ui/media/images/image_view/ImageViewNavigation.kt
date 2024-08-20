package com.volio.vn.boom_project.ui.media.images.image_view

import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation

class ImageViewNavigation(val fragment: ImageViewFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}