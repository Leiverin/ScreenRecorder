package com.volio.vn.boom_project.ui.home

import android.annotation.SuppressLint
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentHomeBinding
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeNavigation>() {

    val viewModel: HomeViewModel by viewModels()
    override val navigation = HomeNavigation(this)

    override fun getLayoutId() = R.layout.fragment_home

    override fun observersData() {
        viewModel.stateCurrent.observe(viewLifecycleOwner) {
        }
        viewModel.listMedia.observe(viewLifecycleOwner) {
            binding.ercMedia.requestModelBuild()
        }
    }

    override fun initListener() {
        binding.bottomNav.apply {
            settingClick = {
                navigation.navToSetting()
            }
            tutorialClick = {}
            startRecordClick = {}
        }
        binding.btnVideo.setPreventDoubleClick {
            navigation.navToVideoRecorder()
        }
        binding.btnImages.setPreventDoubleClick {
            navigation.navToScreenShort()
        }
    }

    override fun onViewReady() {
        initData()
        initRcv()
        getPermission()
    }

    private fun initRcv() {
        binding.ercMedia.withModels {
            viewModel.listMedia.value?.forEachIndexed { index, mediaModel ->
                itemMedia {
                    id(mediaModel.id)
                    setPath(mediaModel.path)
                    isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                    onClickListener { _ ->

                    }
                }
            }
        }
    }

    fun getPermission() {
        if (viewModel.permissionManager.hasReadStoragePermission()) {
            context?.let { viewModel.getListMedia(it) }
        } else {
            askWriteStoragePermission {
                if (it.isAccepted) {
                    context?.let { viewModel.getListMedia(it) }
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun initData() {
        binding.pgStorage.setProgress(FileUtils.getStoragePercent())
        binding.tvStorage.text = FileUtils.getStorateValue()
    }

    override fun screenName(): String = ""


}