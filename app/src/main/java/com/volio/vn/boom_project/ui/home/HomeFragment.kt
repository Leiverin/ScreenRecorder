package com.volio.vn.boom_project.ui.home

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import com.admob.ads.AdsSDK
import com.admob.app_update.Update
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentHomeBinding
import com.volio.vn.boom_project.engine.overlay.OverlayController
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.engine.services.RecordServiceController
import com.volio.vn.boom_project.extension.askWriteStoragePermission
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.extension.getFileName
import com.volio.vn.boom_project.extension.getFormattedDuration
import com.volio.vn.boom_project.extension.hasNotificationPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.itemMedia
import com.volio.vn.boom_project.ui.dialog.PermissionDialog
import com.volio.vn.boom_project.ui.gone
import com.volio.vn.boom_project.ui.view_model.MediaViewModel
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.AdsUtils
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.boom_project.utils.XiaomiUtilities
import com.volio.vn.boom_project.utils.dialog.openDialogRecordLoading
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.boom_project.utils.tracking.Tracking
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.data.models.MediaModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeNavigation>() {
    val viewModel: HomeViewModel by viewModels()
    val mediaViewModel: MediaViewModel by viewModels()
    override val navigation = HomeNavigation(this)

    val loadingDialog by lazy { context?.let { Dialog(it) } }

    @Inject
    lateinit var recordController: RecordController

    @Inject
    lateinit var overlayManager: OverlayController

    @Inject
    lateinit var recordService: RecordServiceController

    private val handlerCollapse = Handler(Looper.getMainLooper())

    private val runnableCollapse = object : Runnable {
        override fun run() {
            if (isAdded && view != null && Constants.nativeCollapseId != "" && isNetworkConnected() && MMKVUtils.enableNativeCollapse) {
                AdsUtils.loadNativeCollapsible(
                    activity,
                    viewLifecycleOwner,
                    Constants.nativeCollapseId,
                    binding.layoutAdsNative,
                    false
                ) {
                    handlerCollapse.removeCallbacks(this)
                    handlerCollapse.postDelayed(this, MMKVUtils.timeGapNativeCollapse)
                }
                handlerCollapse.postDelayed(this, MMKVUtils.timeGapNativeCollapse)
            }
        }
    }

    private val xiaomiActivityResultLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (withXiaomi(false)) {
                binding.switchFloatingButton.isChecked = withXiaomi(false)
                MMKVUtils.enableMicSound = true
                dismissDialog()
                AdsSDK.setEnableOpenAds(true)
                recordService.startForegroundService()
                if (binding.switchFloatingButton.isChecked) {
                    recordService.startEnableFab(true)
                }
            } else {

                if (!dialogPermission.isAdded && isAdded) dialogPermission.show(
                    childFragmentManager,
                    HomeFragment::class.java.name
                )
            }
        }

    private val dialogPermission by lazy {
        PermissionDialog().apply {
            onActionAllowPer = {
                AdsSDK.setEnableOpenAds(false)
                if (XiaomiUtilities.isMIUI()) {
                    if (Settings.canDrawOverlays(context)) {
                        XiaomiUtilities.openSettingXiaomi(xiaomiActivityResultLauncher) {
                        }
                    } else {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            "package:${context?.packageName}".toUri()
                        )
                        launchResultOverlay.launch(intent)
                    }
                } else {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        "package:${context?.packageName}".toUri()
                    )
                    launchResultOverlay.launch(intent)
                }
            }
            onCanceled = {
                if (this@HomeFragment.isAdded) dismiss()
            }
        }
    }

    private val launchResultOverlay =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (XiaomiUtilities.isMIUI()) {
                if (XiaomiUtilities.withXiaomi(context, false)) {
                    binding.switchFloatingButton.isChecked = Settings.canDrawOverlays(context)
                    dismissDialog()
                    AdsSDK.setEnableOpenAds(true)
                    if (binding.switchFloatingButton.isChecked) {
                        recordService.startEnableFab(true)
                    }
                }
            } else {
                binding.switchFloatingButton.isChecked = Settings.canDrawOverlays(context)
                dismissDialog()
                AdsSDK.setEnableOpenAds(true)
                if (binding.switchFloatingButton.isChecked) {
                    recordService.startEnableFab(true)
                }
            }
        }

    override fun getLayoutId() = R.layout.fragment_home

    override fun observersData() {
        MMKVUtils.firstOpen = false
        isUseBackPress = false
        viewModel.stateCurrent.observe(viewLifecycleOwner) {
        }
        mediaViewModel.listMedia.observe(viewLifecycleOwner) {
            binding.ercMedia.visible(it.isNotEmpty())
            binding.layoutNoMedia.visible(it.isEmpty())
            binding.ercMedia.requestModelBuild()
        }
        recordController.stateRecord().observe(viewLifecycleOwner) {
            binding.bottomNav.setStatusRecord(it)
        }
        binding.btnPermission.setPreventDoubleClick {
            getPermission()
        }
        overlayManager.isCountingDown().observe(viewLifecycleOwner) {
            binding.bottomNav.setEnableRecord(!it)
        }
        overlayManager.timeCounting().observe(viewLifecycleOwner) {
            if (it != 0L) {
                binding.bottomNav.setTimeRecord((it / 1000).getFormattedDuration(true))
            } else {
                binding.bottomNav.setStatusRecord(StateRecord.STOPPED)
            }
        }
    }

    override fun initListener() {
        binding.bottomNav.apply {
            videoClick = {
                navigation.navToVideoRecorder()
            }
            screenshotClick = {
                navigation.navToScreenShort()
            }
            startRecordClick = {
                if (recordController.stateRecord().value != StateRecord.STOPPED) {
                    viewModel.serviceManager.stopRecording(false)
                } else {
                    loadingDialog?.openDialogRecordLoading {
                        Tracking.logEvent("hit_4_1")
                        viewModel.serviceManager.startRecording(true)
                    }
                }
            }
        }
        binding.ivTutorial.setPreventDoubleClick {
            navigation.navToOnboard()
        }
        binding.ivMenu.setPreventDoubleClick {
            navigation.navToSetting()
        }
        binding.btnVideo.setPreventDoubleClick {
            navigation.navToVideoRecorder()
        }
        binding.switchFloatingButton.setOnCheckedChangeListener { btn, isChecked ->
            if (isChecked) {
                if (Settings.canDrawOverlays(context)) {
                    if (XiaomiUtilities.isMIUI()) {
                        if (XiaomiUtilities.withXiaomi(context, false)) {
                            MMKVUtils.enableFab = true
                            recordService.startEnableFab(true)
                        } else {
                            if (isAdded && !dialogPermission.isAdded) dialogPermission.show(
                                childFragmentManager,
                                HomeFragment::class.java.name
                            )
                            btn.isChecked = false
                        }
                    } else {
                        MMKVUtils.enableFab = true
                        recordService.startEnableFab(true)
                    }
                } else {
                    btn.isChecked = false
                    if (isAdded && !dialogPermission.isAdded) dialogPermission.show(
                        childFragmentManager,
                        HomeFragment::class.java.name
                    )
                }
            } else {
                MMKVUtils.enableFab = false
                recordService.startEnableFab(false)
            }
        }
        binding.switchFloatingButton.isChecked =
            if (XiaomiUtilities.isMIUI()) withXiaomi() else Settings.canDrawOverlays(context) && MMKVUtils.enableFab

        binding.btnImages.setPreventDoubleClick {
            navigation.navToScreenShort()
        }
    }

    private fun withXiaomi(enableFabCondition: Boolean = true): Boolean {
        context?.let {
            return if (enableFabCondition) {
                XiaomiUtilities.isCustomPermissionGranted(
                    it,
                    XiaomiUtilities.OP_BACKGROUND_START_ACTIVITY
                ) &&
                        Settings.canDrawOverlays(context) &&
                        MMKVUtils.enableFab &&
                        XiaomiUtilities.isCustomPermissionGranted(
                            it,
                            XiaomiUtilities.OP_SHOW_WHEN_LOCKED
                        )
            } else {
                XiaomiUtilities.isCustomPermissionGranted(
                    it,
                    XiaomiUtilities.OP_BACKGROUND_START_ACTIVITY
                ) &&
                        Settings.canDrawOverlays(context) &&
                        XiaomiUtilities.isCustomPermissionGranted(
                            it,
                            XiaomiUtilities.OP_SHOW_WHEN_LOCKED
                        )
            }
        }
        return false
    }

    override fun onViewReady() {
        Update.checkShowUpdate()
        initData()
        initRcv()
        getPermission()
        initAds()
    }

    private fun initAds() {
        if (isNetworkConnected()) {
            binding.layoutAds.beVisible()
            binding.layoutAdsNative.beVisible()
            binding.viewDecorator.beVisible()
            if (MMKVUtils.enableNativeCollapse && Constants.nativeCollapseId != "") {
                AdsUtils.loadNativeCollapsible(
                    activity,
                    viewLifecycleOwner,
                    Constants.nativeCollapseId,
                    binding.layoutAdsNative,
                    true
                ) {
                    handlerCollapse.removeCallbacks(runnableCollapse)
                    handlerCollapse.postDelayed(runnableCollapse, MMKVUtils.timeGapNativeCollapse)
                }
            } else {
                binding.viewDecorator.beGone()
                loadCollapsibleBanner(
                    binding.layoutAds,
                    "ADMOB_CollapsibleBanner_Home",
                    screenName()
                )
            }
        } else {
            binding.viewDecorator.beGone()
            binding.layoutAds.beGone()
            binding.layoutAdsNative.beGone()
        }
    }

    private fun initRcv() {
        binding.ercMedia.withModels {
            mediaViewModel.listMedia.value?.forEach { mediaModel ->
                itemMedia {
                    id(mediaModel.id)
                    isShowMore(false)
                    time(mediaModel.duration.getFormattedDuration())
                    setPath(mediaModel.path)
                    isVideo(mediaModel.typeFile == MediaModel.VIDEO)
                    onClickListener { _ ->
                        if (mediaModel.typeFile == MediaModel.IS_VIDEO) {
                            if (recordController.stateRecord().value != StateRecord.STOPPED && mediaModel.path.getFileName() == recordController.getPath()
                                    ?.getFileName()
                            ) {
                                context?.toast(resources.getString(R.string.string_announce_video_recording))
                            } else {
                                navigation.navToVideoPreview(mediaModel)
                            }
                        } else {
                            navigation.navToImagePreview(mediaModel)
                        }
                    }
                }
            }
        }
    }

    private fun getPermission() {
        if (mediaViewModel.permissionManager.hasReadStoragePermission()) {
            context?.let { mediaViewModel.getListMediaHome(it) }
            binding.layoutPermission.gone(true)
        } else {
            binding.layoutPermission.visible(true)
            askWriteStoragePermission {
                if (it.isAccepted) {
                    binding.layoutPermission.gone(true)
                    context?.let { mediaViewModel.getListMediaHome(it) }
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun initData() {
        binding.layoutStorage.setProgress(FileUtils.getStoragePercent(), FileUtils.getStorateValue())
//        binding.pgStorage.setProgress(FileUtils.getStoragePercent())
//        binding.tvStorage.text = FileUtils.getStorateValue()
        if (context?.hasNotificationPermission() == true) {
            if (!isUpsideDownCake()) {
                viewModel.serviceManager.startForegroundService()
            } else {
                viewModel.serviceManager.startService()
            }
        }
    }

    private fun dismissDialog() {
        if (isAdded && dialogPermission.isAdded) dialogPermission.dismiss()
    }

    override fun onResume() {
        super.onResume()
        binding.switchFloatingButton.isChecked =
            MMKVUtils.enableFab && Settings.canDrawOverlays(context)
        if (isNetworkConnected() && MMKVUtils.enableNativeCollapse) {
            handlerCollapse.removeCallbacks(runnableCollapse)
            handlerCollapse.post(runnableCollapse)
        }
    }

    override fun onPause() {
        super.onPause()
        handlerCollapse.removeCallbacks(runnableCollapse)
    }

    override fun screenName(): String = ScreenTracking.screenHome
    override fun onDestroyView() {
        super.onDestroyView()
        if (loadingDialog?.isShowing == true) {
            loadingDialog?.dismiss()
        }
    }
}