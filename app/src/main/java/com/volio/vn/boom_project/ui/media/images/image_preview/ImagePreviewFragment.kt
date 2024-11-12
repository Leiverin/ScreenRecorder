package com.volio.vn.boom_project.ui.media.images.image_preview

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImagePreviewBinding
import com.volio.vn.boom_project.extension.getObjectParcelable
import com.volio.vn.boom_project.extension.shareVideoFile
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.dialog.openDialogDelete
import com.volio.vn.boom_project.utils.dialog.openDialogInfo
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class ImagePreviewFragment : BaseFragment<FragmentImagePreviewBinding, ImagePreviewNavigation>() {

    val viewModel: ImagePreviewViewModel by viewModels()
    private val args by navArgs<ImagePreviewFragmentArgs>()
    private var mediaModel: MediaModel? = null
    private var path: String? = null
    private var fromMain = false

    private val launchIntent =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                context?.toast(R.string.delete_successfully)
                Handler(Looper.getMainLooper()).postDelayed({
                    if (fromMain || args.fromEdit) {
                        navigation.navToHome()
                    } else {
                        navigation.popBackStack()
                    }
                }, 200)
            }
        }

    override val navigation = ImagePreviewNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_preview

    override fun initListener() {
        binding.btnEdit.setPreventDoubleClick {
            mediaModel?.let {
                navigation.navToEdit(it)
            }
        }
        setBackPressListener(binding.ivBack) {
            if (fromMain || args.fromEdit) {
                navigation.navToHome()
            } else {
                navigation.popBackStack()
            }
        }
        binding.ivInfo.setPreventDoubleClick {
            mediaModel?.let {
                dialogInfor?.openDialogInfo(it)
            }
        }
        binding.btnDelete.setPreventDoubleClick {
            dialogDelete?.openDialogDelete(resources.getString(R.string.string_delete_photo)) {
                mediaModel?.path?.let {
                    FileUtils.deleteFile(
                        context,
                        it,
                        launchIntent,
                        onSuccess = {
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (fromMain || args.fromEdit) {
                                    navigation.navToHome()
                                } else {
                                    navigation.popBackStack()
                                }
                            }, 200)
                        },
                        onFailed = {})
                }
            }
        }
        binding.btnShare.setPreventDoubleClick {
            context?.let { context ->
                mediaModel?.path?.let {
                    context.shareVideoFile(context.packageName, it)
                }
            }
        }
        binding.ivMedia.setPreventDoubleClick {
            navigation.navToPreview(mediaModel, path)
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {
        getPathData()
        mediaModel?.path?.let { path -> updateData(path) }
//        loadCollapsibleBanner(binding.layoutAds, "ADMOB_CollapsibleBanner_Preview", screenName())
        loadNative(binding.layoutAds, "Admob_Native_GeneralID", R.layout.layout_native_small, screenName())
    }

    private fun getPathData() {
        // Data when MainActivity is activated
        arguments?.getObjectParcelable<MediaModel>(Constants.EXTRA_MEDIA_MODEL_TO_PREVIEW)?.let {
            fromMain = true
            mediaModel = it
        }
        // Data when MainActivity is deactivated
        arguments?.getString(Constants.EXTRA_PATH_TO_DETAIL)?.let {
            fromMain = true
            FileUtils.getInfoPath(context, it) { mediaModel ->
                this.mediaModel = mediaModel
                mediaModel?.path?.let { path -> updateData(path) }
            }
        }
        args.mediaModel?.let {
            mediaModel = it
        }
        args.path?.let {
            if (it != Constants.EMPTY) {
                mediaModel?.path = it
                path = it
            }
        }
    }

    private fun updateData(path: String) {
        binding.tvTitle.text = File(path).name
        binding.ivMedia.loadImage(url = path)
    }

    override fun screenName(): String = ScreenTracking.screenOptionsEditScreenshot
}
