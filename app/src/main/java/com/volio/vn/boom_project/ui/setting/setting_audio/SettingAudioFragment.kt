package com.volio.vn.boom_project.ui.setting.setting_audio

import android.Manifest
import android.annotation.SuppressLint
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingAudioBinding
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.askPermissions
import com.volio.vn.boom_project.extension.hasRecordPermission
import com.volio.vn.boom_project.extension.isQVersion
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingAudioFragment : BaseFragment<FragmentSettingAudioBinding, SettingAudioNavigation>() {

    @Inject
    lateinit var recordController: RecordController

    val viewModel: SettingAudioViewModel by viewModels()

    private var enableNoiseReduction = MMKVUtils.enableNoiseReduction
    private var volumeAppSound = MMKVUtils.appVolume
    private var volumeMicSound = MMKVUtils.voiceVolume
    private var typeAction = Constants.ACTION_CLICK_INTERNAL_SOUND

    private val launchPer =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { pers ->
            val granted = pers.values.all { granted -> granted }
            when (typeAction) {
                Constants.ACTION_CLICK_MIC_SOUND -> {
                    binding.swMicSound.isChecked = granted
                    viewModel.enableMicSound.value = granted
                    if (binding.swMicSound.isChecked) {
                        binding.tvVolumeMicSound.text = "${volumeAppSound.toInt()}%"
                    }
                }

                Constants.ACTION_CLICK_INTERNAL_SOUND -> {
                    binding.swAppSound.isChecked = granted
                    viewModel.enableAppSound.value = granted
                    if (binding.swAppSound.isChecked) {
                        binding.tvVolumeAppSound.text = "${volumeAppSound.toInt()}%"
                    }
                }
            }
        }

    override val navigation = SettingAudioNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting_audio

    override fun observersData() {
        binding.viewModel = viewModel
        recordController.stateRecord().observe(viewLifecycleOwner) {
            binding.stateCurrent = it
        }
    }

    override fun onViewReady() {
        initData()
        initEvents()
        loadNative(
            binding.layoutAds,
            "ADMOB_Native_settingVideo",
            R.layout.layout_native_large,
            screenName()
        )
    }

    private fun initData() {
        binding.viewAppSound.visible(isQVersion())
    }

    @SuppressLint("SetTextI18n")
    private fun initEvents() {
        setBackPressListener(binding.btnBack) {
            navigation.popBackStack()
        }
        binding.btnDone.setPreventDoubleClick {
            actionWithCondition {
                MMKVUtils.enableAppSound = viewModel.enableAppSound.value!!
                MMKVUtils.enableMicSound = viewModel.enableMicSound.value!!
                MMKVUtils.enableNoiseReduction = enableNoiseReduction
                MMKVUtils.appVolume = volumeAppSound
                MMKVUtils.voiceVolume = volumeMicSound
                context?.toast(resources.getString(com.example.common.R.string.set_up_successfully))
                navigation.popBackStack()
            }
        }
        binding.swAppSound.setOnCheckedChangeListener { btn, isChecked ->
            actionWithCondition(actionWhileRecording = {
                btn.isChecked = !isChecked
            }) {
                if (isChecked) {
                    askPermissions(listOf(Manifest.permission.RECORD_AUDIO)) {
                        if (it) {
                            viewModel.enableAppSound.value = true
                            binding.tvVolumeAppSound.text = "${volumeAppSound.toInt()}%"
                        } else {
                            btn.isChecked = false
                            typeAction = Constants.ACTION_CLICK_INTERNAL_SOUND
                        }
                    }
                } else {
                    viewModel.enableAppSound.value = false
                    binding.tvVolumeAppSound.text = resources.getString(com.example.common.R.string.muted)
                }
            }
        }
        binding.swMicSound.setOnCheckedChangeListener { btn, isChecked ->
            actionWithCondition(actionWhileRecording = {
                btn.isChecked = !isChecked
            }) {
                if (isChecked) {
                    if (context?.hasRecordPermission() == true) {
                        viewModel.enableMicSound.value = true
                        binding.tvVolumeMicSound.text = "${volumeMicSound.toInt()}%"
                    } else {
                        typeAction = Constants.ACTION_CLICK_MIC_SOUND
                        btn.isChecked = false
                        launchPer.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                    }
                } else {
                    viewModel.enableMicSound.value = false
                    binding.tvVolumeMicSound.text = resources.getString(com.example.common.R.string.muted)
                }
            }
        }
        binding.swNoiseReduction.setOnCheckedChangeListener { btn, isChecked ->
            actionWithCondition(actionWhileRecording = {
                btn.isChecked = !isChecked
            }) {
                enableNoiseReduction = isChecked
            }
        }
        binding.progressMicSound.onProgressChanged = {
            volumeMicSound = it.toFloat()
            binding.tvVolumeMicSound.text = "${it}%"
        }
        binding.progressAppSound.onProgressChanged = {
            volumeAppSound = it.toFloat()
            binding.tvVolumeAppSound.text = "${it}%"
        }
        viewModel.enableMicSound.value =
            context?.hasRecordPermission() == true && MMKVUtils.enableMicSound
        viewModel.enableAppSound.value =
            context?.hasRecordPermission() == true && MMKVUtils.enableAppSound
        binding.swAppSound.isChecked =
            viewModel.enableAppSound.value!! && context?.hasRecordPermission() == true
        binding.swMicSound.isChecked =
            viewModel.enableMicSound.value!! && context?.hasRecordPermission() == true
        binding.swNoiseReduction.isChecked = enableNoiseReduction
        binding.tvVolumeAppSound.text =
            if (binding.swAppSound.isChecked) "${volumeAppSound.toInt()}%" else resources.getString(
                com.example.common.R.string.muted
            )
        binding.tvVolumeMicSound.text =
            if (binding.swMicSound.isChecked) "${volumeMicSound.toInt()}%" else resources.getString(
                com.example.common.R.string.muted
            )
        binding.progressAppSound.setProgress(volumeAppSound)
        binding.progressMicSound.setProgress(volumeMicSound)
    }

    override fun screenName(): String = ScreenTracking.screenSettingAudio

    private fun actionWithCondition(
        actionWhileRecording: (() -> Unit)? = null,
        action: () -> Unit
    ) {
        if (recordController.stateRecord().value != StateRecord.STOPPED) {
            context?.toast(getString(com.example.common.R.string.cannot_adjust_settings_while_recording))
            actionWhileRecording?.invoke()
        } else {
            action.invoke()
        }
    }
}


