package com.volio.vn.boom_project.ui.setting.setting

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.fragment.app.viewModels
import com.test.dialognew.DialogLib
import com.test.dialognew.DialogNewInterface
import com.volio.vn.boom_project.BuildConfig
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.data.model.Orientation
import com.volio.vn.boom_project.databinding.FragmentSettingBinding
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.boom_project.extension.plusAction
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.boom_project.utils.tracking.Tracking
import com.volio.vn.common.utils.openBrowser
import com.volio.vn.common.utils.sendShareApp
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingFragment : BaseFragment<FragmentSettingBinding, SettingNavigation>() {

    @Inject
    lateinit var recordController: RecordController

    val viewModel: SettingViewModel by viewModels()
    override val navigation = SettingNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting

    override fun initListener() {
        binding.btnAudioSettings.setPreventDoubleClick {
            actionWithCondition {
                navigation.navToSettingAudio()
            }
        }
        binding.btnVideoSettings.setPreventDoubleClick {
            actionWithCondition {
                navigation.navToSettingVideoQuality()
            }
        }
        binding.btnAuto.setOnClickListener {
            actionWithCondition {
                viewModel.orientation.value = Orientation.AUTO
            }
        }
        binding.btnPortrait.setOnClickListener {
            actionWithCondition {
                viewModel.orientation.value = Orientation.PORTRAIT
            }
        }
        binding.btnLandscape.setOnClickListener {
            actionWithCondition {
                viewModel.orientation.value = Orientation.LANDSCAPE
            }
        }
        binding.btnOff.setOnClickListener {
            actionWithCondition {
                viewModel.timeCountdown.value = 0
            }
        }
        binding.btn3s.setOnClickListener {
            actionWithCondition {
                viewModel.timeCountdown.value = 3
            }
        }
        binding.btn5s.setOnClickListener {
            actionWithCondition {
                viewModel.timeCountdown.value = 5
            }
        }
        binding.btn10s.setOnClickListener {
            actionWithCondition {
                viewModel.timeCountdown.value = 10
            }
        }
        binding.btnNormal.setOnClickListener {
            actionWithCondition {
                viewModel.recordingMode.value = Constants.NORMAL
            }
        }
        binding.btnPerformance.setOnClickListener {
            actionWithCondition {
                viewModel.recordingMode.value = Constants.PERFORMANCE
            }
        }
        binding.swRecordScreenOff.setOnCheckedChangeListener { _, isChecked ->
            actionWithCondition {
                MMKVUtils.enableRecordScreenOff = isChecked
            }
        }
        binding.swPopupResult.setOnCheckedChangeListener { _, isChecked ->
            actionWithCondition {
                MMKVUtils.enablePopupAfterCaptured = isChecked
            }
        }

        // Settings
        binding.btnLanguage.setPreventDoubleClick {
//            if (MMKVUtils.enableNewLanguageScreen){
//                navigation.navToLanguageSecond()
//            }else{
                navigation.navToLanguage()
//            }
        }
        binding.btnRate.setPreventDoubleClick {
            DialogLib.showDialogRate(requireContext(), screenName(), object : DialogNewInterface {
                override fun onCancelFB() {}
                override fun onCancelRate() {}
                override fun onFB(count: Int, text: String) {}
                override fun onRate(count: Int) {
                    Tracking.logParams("hit_102_1") {
                        param("star", count.toString())
                    }
                }
            }, null, {})
        }
        binding.btnFeedback.setPreventDoubleClick {
            DialogLib.showDialogFeedBack(
                requireContext(),
                screenName(),
                object : DialogNewInterface {
                    override fun onRate(count: Int) {}
                    override fun onFB(count: Int, text: String) {
                        Tracking.logParams("hit_103_1") {
                            param("feedback_op", count.toString())
                            param("other_fb", if (count != 3) "null" else text)
                        }
                    }

                    override fun onCancelRate() {}
                    override fun onCancelFB() {}
                }
            ) {}
        }
        binding.btnPrivacyPolicy.setPreventDoubleClick {
            context?.openBrowser("https://smartutilities.mobi/policy.html")

        }
        binding.btnShareApp.setPreventDoubleClick {
            context?.sendShareApp(BuildConfig.APPLICATION_ID)
        }
        binding.btnCheckUpdate.setPreventDoubleClick {

        }
        binding.swRecordScreenOff.isChecked = MMKVUtils.enableRecordScreenOff
        binding.swPopupResult.isChecked = MMKVUtils.enablePopupAfterCaptured
        setBackPressListener(binding.btnBack) {
            navigation.navToHome()
        }
    }

    override fun observersData() {
        binding.viewModel = viewModel
        viewModel.timeCountdown.observe(viewLifecycleOwner) {
            MMKVUtils.timeCountDown = it
        }
        viewModel.recordingMode.observe(viewLifecycleOwner) {
            MMKVUtils.recordingMode = it
        }
        viewModel.orientation.observe(viewLifecycleOwner) {
            MMKVUtils.orientation = it.ordinal
        }
    }

    override fun onViewReady() {
        initData()
        if (isUpsideDownCake()) {
            context?.registerReceiver(
                receiver,
                IntentFilter(context?.packageName?.plusAction(Constants.ACTION_CHANGE_SCREEN_BROADCAST)),
                Context.RECEIVER_EXPORTED
            )
        } else {
            context?.registerReceiver(
                receiver,
                IntentFilter(context?.packageName?.plusAction(Constants.ACTION_CHANGE_SCREEN_BROADCAST))
            )
        }
        loadAdaptiveBanner(binding.layoutAds, "ADMOB_Banner_setting", screenName())
    }

    private fun initData() {
        binding.tvVideoSettings.text = getStringVideo()
        binding.tvAudioVideos.text = getStringAudio()
        binding.tvVersion.text =
            resources.getString(com.example.common.R.string.version).plus(BuildConfig.VERSION_NAME)
    }

    override fun screenName(): String = ScreenTracking.screenSetting

    override fun onDestroyView() {
        context?.unregisterReceiver(receiver)
        super.onDestroyView()
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.extras?.getString(Constants.EXTRA_ACTION_TO_CHANGE_SCREEN)) {
                Constants.ACTION_TO_HOME -> {
                    navigation.navToHome()
                }
            }
        }
    }

    private fun actionWithCondition(action: () -> Unit) {
        if (recordController.stateRecord().value != StateRecord.STOPPED) {
            context?.toast(getString(com.example.common.R.string.cannot_adjust_settings_while_recording))
        } else {
            action.invoke()
        }
    }
}