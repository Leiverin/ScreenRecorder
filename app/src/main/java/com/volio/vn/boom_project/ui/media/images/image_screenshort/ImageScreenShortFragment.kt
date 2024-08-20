package com.volio.vn.boom_project.ui.media.images.image_screenshort

import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentImageScreenShortBinding
import com.volio.vn.boom_project.databinding.ItemSectionMediaBinding
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.extension.shareImage
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.itemMediaList
import com.volio.vn.boom_project.itemSectionMedia
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.loadImage
import com.volio.vn.boom_project.ui.view_model.MediaViewModel
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.dialog.openDialogDelete
import com.volio.vn.boom_project.utils.dialog.openDialogInfo
import com.volio.vn.boom_project.utils.getDay
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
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

    override fun observersData() {
        viewModel.viewMode.observe(viewLifecycleOwner) {
            MMKVUtils.isViewBoxMode = it
            binding.ercRecord.scrollTo(0, 0)
            binding.ercRecordBox.scrollTo(0, 0)
            binding.ercRecord.gone(it)
            binding.ercRecordBox.visible(it)
            binding.ivMode.loadImage(drawableRes = if (it) R.drawable.ic_mode_box else R.drawable.ic_mode_list)
        }
        mediaViewModel.imageList.observe(viewLifecycleOwner) {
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
        binding.ercRecordBox.withModels {
            mediaViewModel.imageList.value?.forEachIndexed { index, sectionMediaModel ->
                itemSectionMedia {
                    id(sectionMediaModel.id)
                    onBind { _, view, _ ->
                        val itemBinding = view.dataBinding
                        if (itemBinding is ItemSectionMediaBinding) {
                            itemBinding.tvDay.text =
                                getDay(sectionMediaModel.name, requireContext())
                            itemBinding.ercMedia.layoutManager =
                                GridLayoutManager(requireContext(), 3)
                            itemBinding.ercMedia.withModels {
                                sectionMediaModel.mediaList.forEachIndexed { index, mediaModel ->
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
                                            { dialogDelete?.openDialogDelete { } },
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
                                }
                            }
                        }
                    }
                }
            }
        }
        binding.ercRecord.withModels {
            mediaViewModel.imageList.value?.forEachIndexed { index, sectionMediaModel ->
                itemSectionMedia {
                    id(sectionMediaModel.id)
                    onBind { _, view, _ ->
                        val itemBinding = view.dataBinding
                        if (itemBinding is ItemSectionMediaBinding) {
                            itemBinding.tvDay.text =
                                getDay(sectionMediaModel.name, requireContext())
                            itemBinding.ercMedia.layoutManager =
                                LinearLayoutManager(requireContext())
                            itemBinding.ercMedia.withModels {
                                sectionMediaModel.mediaList.forEachIndexed { index, mediaModel ->
                                    itemMediaList {
                                        id(mediaModel.id)
                                        setPath(mediaModel.path)
                                        name(mediaModel.name)
                                        des(mediaModel.getDate())
                                        onClickListener { _ ->
                                            navigation.navToPreview(mediaModel)
                                        }
                                        moreOnClickListener { v ->
                                            showPopup(false, v, {
                                                dialogInfor?.openDialogInfo(mediaModel)
                                            },
                                                { navigation.navToEdit(mediaModel) },
                                                { dialogDelete?.openDialogDelete { } },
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
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun screenName(): String = ""
}
