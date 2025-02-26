package com.volio.vn.boom_project.ui.media.images.image_screenshort

import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.base.BaseNavigation
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.data.models.MediaModel

class ImageScreenShortNavigation(val fragment: ImageScreenShortFragment) : BaseNavigation() {

    fun navToPreview(mediaModel: MediaModel) {
        showInter(nextScreen = ScreenTracking.screenOptionsEditScreenshot) {
            val directions =
                ImageScreenShortFragmentDirections.actionImageScreenShortFragmentToImagePreviewFragment()
                    .apply {
                        this.mediaModel = mediaModel
                    }
            navigateTo(R.id.imageScreenShortFragment, directions)
        }
    }

    fun navToEdit(mediaModel: MediaModel) {
        val directions =
            ImageScreenShortFragmentDirections.actionImageScreenShortFragmentToImageEditFragment()
                .apply {
                    this.mediaModel = mediaModel
                }
        navigateTo(R.id.imageScreenShortFragment, directions)
    }

    override fun fragment(): BaseFragment<*, *> {
        return fragment
    }

}