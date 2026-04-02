package com.volio.vn.boom_project.ui.media.videos.video_recorder

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoRecorderBinding
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.extension.getFileName
import com.volio.vn.boom_project.extension.getFormattedDuration
import com.volio.vn.boom_project.extension.shareVideoFile
import com.volio.vn.boom_project.extension.toSizeString
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.itemDay
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.itemMediaList
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.view_model.MediaViewModel
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.dialog.openDialogDelete
import com.volio.vn.boom_project.utils.dialog.openDialogInfo
import com.volio.vn.boom_project.utils.getDay
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class VideoRecorderFragment :
    BaseFragment<FragmentVideoRecorderBinding, VideoRecorderNavigation>() {

    private val launchIntent =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                context?.toast(com.example.common.R.string.delete_successfully)
                Handler(Looper.getMainLooper()).postDelayed({
                    getPermission()
                }, 200)
            }
        }

    @Inject
    lateinit var recordController: RecordController

    val viewModel: VideoRecorderViewModel by viewModels()
    val mediaViewModel: MediaViewModel by viewModels()

    override val navigation = VideoRecorderNavigation(this)

    override fun getLayoutId() = R.layout.fragment_video_recorder

    override fun initListener() {
        setBackPressListener(binding.ivBack) {
            navigation.popBackStack()
        }
        binding.ivMode.setPreventDoubleClick {
            viewModel.changeMode()
        }
    }

    override fun observersData() {
        viewModel.viewMode.observe(viewLifecycleOwner) {
            MMKVUtils.isViewBoxMode = it
            binding.ivMode.loadImage(drawableRes = if (it) R.drawable.ic_mode_box else R.drawable.ic_mode_list)
            binding.ercRecord.requestModelBuild()
        }
        mediaViewModel.videoList.observe(viewLifecycleOwner) {
            binding.ercRecord.visible(it.isNotEmpty())
            binding.layoutNoMedia.visible(it.isEmpty())
            binding.ercRecord.requestModelBuild()
        }
    }

    override fun onViewReady() {
        initRcv()
        getPermission()
        loadNative(
            binding.layoutAds,
            "ADMOB_Native_Cate",
            R.layout.layout_native_small,
            screenName()
        )
    }

    private fun getPermission() {
        if (mediaViewModel.permissionManager.hasReadStoragePermission()) {
            context?.let { mediaViewModel.getListMedia(it, MediaModel.IS_VIDEO) }
        } else {
            askWriteStoragePermission {
                if (it.isAccepted) {
                    context?.let { mediaViewModel.getListMedia(it, MediaModel.IS_VIDEO) }
                }
            }
        }
    }

    private fun initRcv() {
        binding.ercRecord.withModels {
            mediaViewModel.videoList.value?.forEach { sectionMediaModel ->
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
                            time(mediaModel.duration.getFormattedDuration(true))
                            isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                            onClickListener { _ ->
                                conditionAction(mediaModel) {
                                    navigation.navToPreview(mediaModel)
                                }
                            }
                            moreOnClickListener { v ->
                                conditionAction(mediaModel) {
                                    showPopup(true, v, {
                                        dialogInfor?.openDialogInfo(mediaModel)
                                    }, {
                                        navigation.navToEdit(mediaModel)
                                    }, {
                                        dialogDelete?.openDialogDelete(context?.getString(com.example.common.R.string.do_you_want_to_delete_this_video_this_action_cannot_be_undone)) {
                                            deleteMedia(mediaModel)
                                        }
                                    }, {
                                        context?.let {
                                            it.shareVideoFile(
                                                it.packageName,
                                                mediaModel.path
                                            )
                                        }
                                    })
                                }
                            }
                        }
                    } else {
                        val des = mediaModel.duration.getFormattedDuration(true).plus(" - ")
                            .plus(mediaModel.size.toSizeString())
//                            .plus(" - ").plus(mediaModel.id.toString().toOrientationString(context))
                        itemMediaList {
                            id(mediaModel.id)
                            setPath(mediaModel.path)
                            time(mediaModel.duration.getFormattedDuration(true))
                            isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                            name(mediaModel.name)
                            marquee(true)
                            des(des)
                            onClickListener { _ ->
                                conditionAction(mediaModel) {
                                    navigation.navToPreview(mediaModel)
                                }
                            }
                            moreOnClickListener { v ->
                                conditionAction(mediaModel) {
                                    showPopup(true, v, {
                                        dialogInfor?.openDialogInfo(mediaModel)
                                    }, {
                                        navigation.navToEdit(mediaModel)
                                    }, {
                                        dialogDelete?.openDialogDelete(context?.getString(com.example.common.R.string.do_you_want_to_delete_this_video_this_action_cannot_be_undone)) {
                                            deleteMedia(mediaModel)
                                        }
                                    }, {
                                        context?.let {
                                            it.shareVideoFile(
                                                it.packageName,
                                                mediaModel.path
                                            )
                                        }
                                    })
                                }
                            }
                            spanSizeOverride { _, _, _ -> 3 }
                        }
                    }
                }

            }
        }
    }

    private fun deleteMedia(mediaModel: MediaModel) {
        FileUtils.deleteFile(
            context,
            mediaModel.path,
            launchIntent,
            onSuccess = {},
            onFailed = {})
    }

    private fun conditionAction(mediaModel: MediaModel, action: (MediaModel) -> Unit) {
        if (recordController.stateRecord().value != StateRecord.STOPPED && mediaModel.path.getFileName() == recordController.getPath()
                ?.getFileName()
        ) {
            context?.toast(com.example.common.R.string.string_announce_video_recording)
        } else {
            action.invoke(mediaModel)
        }
    }

    override fun screenName(): String = ScreenTracking.screenVideoRecorded
}
