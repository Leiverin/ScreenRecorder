package com.volio.vn.boom_project.ui.images.image_view

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.ui.images.image_edit.ImageEditFragmentDirections

class ImageViewNavigation(val fragment: ImageViewFragment) : BaseNavigation() {

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}