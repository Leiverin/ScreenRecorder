package com.volio.vn.boom_project.ui.media.images.image_screenshort

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageScreenShortBinding
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.extension.getFormattedDuration
import com.volio.vn.boom_project.extension.shareImage
import com.volio.vn.boom_project.extension.toOrientationString
import com.volio.vn.boom_project.extension.toSizeString
import com.volio.vn.boom_project.extension.toTimeFormat
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.itemDay
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.itemMediaList
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.view_model.MediaViewModel
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.FileUtils.formatSize
import com.volio.vn.boom_project.utils.dialog.openDialogDelete
import com.volio.vn.boom_project.utils.dialog.openDialogInfo
import com.volio.vn.boom_project.utils.getDay
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageScreenShortFragment :
    BaseFragment<FragmentImageScreenShortBinding, ImageScreenShortNavigation>() {

    val viewModel: ImageScreenShortViewModel by viewModels()
    val mediaViewModel: MediaViewModel by viewModels()

    override val navigation = ImageScreenShortNavigation(this)

    override fun getLayoutId() = R.layout.fragment_image_screen_short
    override fun initListener() {
        setBackPressListener(binding.ivBack) {
            navigation.popBackStack()
        }
        binding.ivMode.setPreventDoubleClick {
            viewModel.changeMode()
        }
    }

    private val launchIntent =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                context?.toast(R.string.delete_successfully)
                Handler(Looper.getMainLooper()).postDelayed({
                    getPermission()
                }, 200)
            }
        }

    override fun observersData() {
        viewModel.viewMode.observe(viewLifecycleOwner) {
            MMKVUtils.isViewBoxMode = it
            binding.ivMode.loadImage(drawableRes = if (it) R.drawable.ic_mode_box else R.drawable.ic_mode_list)
            binding.ercRecord.requestModelBuild()
        }
        mediaViewModel.imageList.observe(viewLifecycleOwner) {
            binding.ercRecord.visible(it.isNotEmpty())
            binding.layoutNoMedia.visible(it.isEmpty())
            binding.ercRecord.requestModelBuild()
        }
    }

    override fun onViewReady() {
        initRcv()
        getPermission()
        loadNative(binding.layoutAds, "ADMOB_Native_Cate", R.layout.layout_native_small, screenName())
    }

    private fun getPermission() {
        if (mediaViewModel.permissionManager.hasReadStoragePermission()) {
            context?.let { mediaViewModel.getListMedia(it, MediaModel.IS_IMAGE) }
        } else {
            askWriteStoragePermission {
                if (it.isAccepted) {
                    context?.let { mediaViewModel.getListMedia(it, MediaModel.IS_IMAGE) }
                }
            }
        }
    }

    private fun initRcv() {
        binding.ercRecord.withModels {
            mediaViewModel.imageList.value?.forEachIndexed { index, sectionMediaModel ->
                itemDay {
                    id(sectionMediaModel.id)
                    name(getDay(sectionMediaModel.name, requireContext()))
                    spanSizeOverride { _, _, _ -> 3 }
                }
                sectionMediaModel.mediaList.forEachIndexed { index, mediaModel ->
                    if (viewModel.viewMode.value == true) {
                        itemMedia {
                            id(mediaModel.id)
                            isShowMore(true)
                            setPath(mediaModel.path)
                            isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                            onClickListener { _ ->
                                navigation.navToPreview(mediaModel)
                            }
                            moreOnClickListener { v ->
                                showPopup(false, v, {
                                    dialogInfor?.openDialogInfo(mediaModel)
                                }, { navigation.navToEdit(mediaModel) },
                                    {
                                        dialogDelete?.openDialogDelete(resources.getString(R.string.string_delete_photo)) {
                                            FileUtils.deleteFile(
                                                context,
                                                mediaModel.path,
                                                launchIntent,
                                                {},
                                                {})
                                        }
                                    },
                                    {
                                        context?.let {
                                            it.shareImage(
                                                it.packageName,
                                                mediaModel.path
                                            )
                                        }
                                    })
                            }
                        }
                    } else {
                        val des = mediaModel.timeCreated.toTimeFormat("HH:mm:ss").plus(" - ").plus(mediaModel.size.toSizeString())
//                            .plus(" - ").plus(mediaModel.id.toString().toOrientationString(context))
                        itemMediaList {
                            id(mediaModel.id)
                            setPath(mediaModel.path)
                            isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                            name(mediaModel.name)
                            des(des)
                            onClickListener { _ ->
                                navigation.navToPreview(mediaModel)
                            }
                            moreOnClickListener { v ->
                                showPopup(false, v, {
                                    dialogInfor?.openDialogInfo(mediaModel)
                                },
                                    { navigation.navToEdit(mediaModel) },
                                    {
                                        dialogDelete?.openDialogDelete(context?.getString(R.string.string_delete_photo)) {
                                            FileUtils.deleteFile(
                                                context,
                                                mediaModel.path,
                                                launchIntent,
                                                {},
                                                {})
                                        }
                                    },
                                    {
                                        context?.let {
                                            it.shareImage(
                                                it.packageName,
                                                mediaModel.path
                                            )
                                        }
                                    })
                            }
                            spanSizeOverride { _, _, _ -> 3 }
                        }
                    }
                }
            }
        }
    }

    override fun screenName(): String = ScreenTracking.screenScreenshot
}
