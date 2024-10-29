package com.volio.vn.boom_project.ui.media.images.image_preview

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.data.models.MediaModel

class ImagePreviewNavigation(val fragment: ImagePreviewFragment) : BaseNavigation() {

    fun navToEdit(mediaModel: MediaModel) {
        showInter(nextScreen = ScreenTracking.screenEditScreenshot) {
            val directions =
                ImagePreviewFragmentDirections.actionImagePreviewFragmentToImageEditFragment()
                    .apply {
                        this.mediaModel = mediaModel
                    }
            navigateTo(R.id.imagePreviewFragment, directions)
        }
    }

    fun navToPreview(mediaModel: MediaModel?, path: String?) {
        val directions =
            ImagePreviewFragmentDirections.actionImagePreviewFragmentToImageViewFragment().apply {
                this.mediaModel = mediaModel
                this.path = path
            }
        navigateTo(R.id.imagePreviewFragment, directions)
    }

    fun navToHome() {
        val directions = ImagePreviewFragmentDirections.actionImagePreviewFragmentToHomeFragment()
        navigateTo(R.id.imagePreviewFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }
}