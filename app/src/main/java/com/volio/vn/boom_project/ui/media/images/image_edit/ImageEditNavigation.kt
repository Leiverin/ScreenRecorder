package com.volio.vn.boom_project.ui.media.images.image_edit

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.data.models.MediaModel

class ImageEditNavigation(val fragment: ImageEditFragment) : BaseNavigation() {

    fun navToView(mediaModel: MediaModel) {
        val directions = ImageEditFragmentDirections.actionImageEditFragmentToImageViewFragment()
        navigateTo(R.id.imageEditFragment, directions)
    }

    fun navToPreview(mediaModel: MediaModel) {
        val directions =
            ImageEditFragmentDirections.actionImageEditFragmentToImagePreviewFragment().apply {
                this.mediaModel = mediaModel
                this.fromEdit = true
            }
        navigateTo(R.id.imageEditFragment, directions)
    }

    fun navToHome() {
        val directions = ImageEditFragmentDirections.actionImageEditFragmentToHomeFragment()
        navigateTo(R.id.imageEditFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}