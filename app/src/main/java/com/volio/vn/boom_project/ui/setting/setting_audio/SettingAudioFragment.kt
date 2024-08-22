package com.volio.vn.boom_project.ui.setting.setting_audio

import android.annotation.SuppressLint
import androidx.fragment.app.viewModels
import com.tencent.mmkv.MMKV
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingAudioBinding
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingAudioFragment : BaseFragment<FragmentSettingAudioBinding, SettingAudioNavigation>() {

    val viewModel: SettingAudioViewModel by viewModels()

    private var enableNoiseReduction = MMKVUtils.enableNoiseReduction
    private var volumeAppSound = MMKVUtils.appVolume
    private var volumeMicSound = MMKVUtils.voiceVolume

    override val navigation = SettingAudioNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting_audio

    override fun observersData() {
        binding.viewModel = viewModel
    }

    override fun onViewReady() {
        initData()
        initEvents()
    }

    private fun initData() {

    }

    @SuppressLint("SetTextI18n")
    private fun initEvents() {
        setBackPressListener(binding.btnBack) {
            navigation.popBackStack()
        }
        binding.btnDone.setPreventDoubleClick {
            MMKVUtils.enableAppSound = viewModel.enableAppSound.value!!
            MMKVUtils.enableMicSound = viewModel.enableMicSound.value!!
            MMKVUtils.enableNoiseReduction = enableNoiseReduction
            MMKVUtils.appVolume = volumeAppSound
            MMKVUtils.voiceVolume = volumeMicSound
            context?.toast(resources.getString(R.string.set_up_successfully))
        }
        binding.swAppSound.setOnCheckedChangeListener { _, isChecked ->
            viewModel.enableAppSound.value = isChecked
            binding.tvVolumeAppSound.text = if (isChecked) "${volumeAppSound.toInt()}%" else resources.getString(R.string.muted)
        }
        binding.swMicSound.setOnCheckedChangeListener{ _, isChecked ->
            viewModel.enableMicSound.value = isChecked
            binding.tvVolumeMicSound.text = if (isChecked) "${volumeMicSound.toInt()}%" else resources.getString(R.string.muted)
        }
        binding.swNoiseReduction.setOnCheckedChangeListener{ _, isChecked ->
            enableNoiseReduction = isChecked
        }
        binding.progressMicSound.onProgressChanged = {
            volumeMicSound = it.toFloat()
            binding.tvVolumeMicSound.text = "${it}%"
        }
        binding.progressAppSound.onProgressChanged = {
            volumeAppSound = it.toFloat()
            binding.tvVolumeAppSound.text = "${it}%"
        }
        binding.swAppSound.isChecked = viewModel.enableAppSound.value!!
        binding.swMicSound.isChecked = viewModel.enableMicSound.value!!
        binding.swNoiseReduction.isChecked = enableNoiseReduction
        binding.tvVolumeAppSound.text = if (binding.swAppSound.isChecked) "${volumeAppSound.toInt()}%" else resources.getString(R.string.muted)
        binding.tvVolumeMicSound.text = if (binding.swMicSound.isChecked) "${volumeMicSound.toInt()}%" else resources.getString(R.string.muted)
        binding.progressAppSound.setProgress(volumeAppSound)
        binding.progressMicSound.setProgress(volumeMicSound)
    }

    override fun screenName(): String = ""

}


