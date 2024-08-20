package com.volio.vn.boom_project.ui.media.videos.video_recorder

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentVideoRecorderBinding
import com.volio.vn.boom_project.databinding.ItemSectionMediaBinding
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.extension.shareVideoFile
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.itemMediaList
import com.volio.vn.boom_project.itemSectionMedia
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.view_model.MediaViewModel
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.dialog.openDialogDelete
import com.volio.vn.boom_project.utils.dialog.openDialogInfo
import com.volio.vn.boom_project.utils.getDay
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VideoRecorderFragment :
    BaseFragment<FragmentVideoRecorderBinding, VideoRecorderNavigation>() {

    private val launchIntent =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                context?.toast(R.string.delete_successfully)
                Handler(Looper.getMainLooper()).postDelayed({
                    getPermission()
                }, 200)
            }
        }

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
            binding.ercRecord.scrollTo(0, 0)
            binding.ercRecordBox.scrollTo(0, 0)
            binding.ercRecord.gone(it)
            binding.ercRecordBox.visible(it)
            binding.ivMode.loadImage(drawableRes = if (it) R.drawable.ic_mode_box else R.drawable.ic_mode_list)
        }
        mediaViewModel.videoList.observe(viewLifecycleOwner) {
            binding.ercRecord.requestModelBuild()
            binding.ercRecordBox.requestModelBuild()
        }
    }

    override fun onViewReady() {
        initRcv()
        getPermission()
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
        binding.ercRecordBox.withModels {
            mediaViewModel.videoList.value?.forEach { sectionMediaModel ->
                itemSectionMedia {
                    id(sectionMediaModel.id)
                    onBind { model, view, position ->
                        val itemBinding = view.dataBinding
                        if (itemBinding is ItemSectionMediaBinding) {
                            itemBinding.tvDay.text =
                                getDay(sectionMediaModel.name, requireContext())
                            itemBinding.ercMedia.layoutManager =
                                GridLayoutManager(requireContext(), 3)
                            itemBinding.ercMedia.withModels {
                                sectionMediaModel.mediaList.forEachIndexed { _, mediaModel ->
                                    itemMedia {
                                        id(mediaModel.id)
                                        isShowMore(true)
                                        setPath(mediaModel.path)
                                        isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                                        onClickListener { _ ->
                                            navigation.navToPreview(mediaModel)
                                        }
                                        moreOnClickListener { v ->
                                            showPopup(true, v, {
                                                dialogInfor?.openDialogInfo(mediaModel)
                                            }, {
                                                navigation.navToEdit(mediaModel)
                                            }, {
                                                dialogDelete?.openDialogDelete {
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
                            }
                        }
                    }
                }
            }
        }
        binding.ercRecord.withModels {
            mediaViewModel.videoList.value?.forEach { sectionMediaModel ->
                itemSectionMedia {
                    id(sectionMediaModel.id)
                    onBind { model, view, position ->
                        val itemBinding = view.dataBinding
                        if (itemBinding is ItemSectionMediaBinding) {
                            itemBinding.tvDay.text =
                                getDay(sectionMediaModel.name, requireContext())
                            itemBinding.ercMedia.layoutManager =
                                LinearLayoutManager(requireContext())
                            itemBinding.ercMedia.withModels {
                                sectionMediaModel.mediaList.forEachIndexed { _, mediaModel ->
                                    itemMediaList {
                                        id(mediaModel.id)
                                        setPath(mediaModel.path)
                                        name(mediaModel.name)
                                        des(mediaModel.getDate())
                                        onClickListener { _ ->
                                            navigation.navToPreview(mediaModel)
                                        }
                                        moreOnClickListener { v ->
                                            showPopup(true, v, {
                                                dialogInfor?.openDialogInfo(mediaModel)
                                            }, {
                                                navigation.navToEdit(mediaModel)
                                            }, {
                                                dialogDelete?.openDialogDelete {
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
                            }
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

    override fun screenName(): String = ""
}
