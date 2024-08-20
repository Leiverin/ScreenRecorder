package com.volio.vn.boom_project.ui.home

import android.annotation.SuppressLint
import android.widget.PopupWindow
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentHomeBinding
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.extension.hasNotificationPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.ui.view_model.MediaViewModel
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.popup.openPopup
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeNavigation>() {
    val viewModel: HomeViewModel by viewModels()
    val mediaViewModel: MediaViewModel by viewModels()
    override val navigation = HomeNavigation(this)

    @Inject
    lateinit var recordController: RecordController

    override fun getLayoutId() = com.volio.vn.boom_project.R.layout.fragment_home

    override fun observersData() {
        viewModel.stateCurrent.observe(viewLifecycleOwner) {
        }
        mediaViewModel.listMedia.observe(viewLifecycleOwner) {
            binding.ercMedia.requestModelBuild()
        }
        recordController.stateRecord().observe(viewLifecycleOwner){
            binding.bottomNav.setStatusRecord(it)
        }
    }

    override fun initListener() {
        binding.bottomNav.apply {
            settingClick = {
                navigation.navToSetting()
            }
            tutorialClick = {
                navigation.navToOnboard()
            }
            startRecordClick = {
                if (recordController.stateRecord().value != StateRecord.STOPPED){
                    viewModel.serviceManager.stopRecording(false)
                }else{
                    viewModel.serviceManager.startRecording(true)
                }
            }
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
            mediaViewModel.listMedia.value?.forEach { mediaModel ->
                itemMedia {
                    id(mediaModel.id)
                    isShowMore(false)
                    setPath(mediaModel.path)
                    isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                    onClickListener { _ ->
                        if (mediaModel.typeFile == MediaModel.IS_VIDEO) {
                            navigation.navToVideoRecorder()
                        } else {
                            navigation.navToScreenShort()
                        }
                    }
                }
            }
        }
    }

    private fun getPermission() {
        if (mediaViewModel.permissionManager.hasReadStoragePermission()) {
            context?.let { mediaViewModel.getListMediaHome(it) }
        } else {
            askWriteStoragePermission {
                if (it.isAccepted) {
                    context?.let { mediaViewModel.getListMediaHome(it) }
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun initData() {
        binding.pgStorage.setProgress(FileUtils.getStoragePercent())
        binding.tvStorage.text = FileUtils.getStorateValue()
        if (context?.hasNotificationPermission() == true){
            if (!isUpsideDownCake()){
                viewModel.serviceManager.startForegroundService()
            }else{
                viewModel.serviceManager.startService()
            }
        }
    }

    override fun screenName(): String = ""


}