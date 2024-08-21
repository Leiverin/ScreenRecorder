package com.volio.vn.boom_project.ui.setting.setting

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingBinding
import com.volio.vn.common.utils.setBackPressListener
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingFragment : BaseFragment<FragmentSettingBinding, SettingNavigation>() {

    val viewModel: SettingViewModel by viewModels()
    override val navigation = SettingNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting

    override fun initListener() {
        binding.btnAudioSettings.setPreventDoubleClick {
            navigation.navToSettingAudio()
        }
        binding.btnVideoSettings.setPreventDoubleClick {
            navigation.navToSettingVideoQuality()
        }
        setBackPressListener(binding.btnBack) {
            navigation.popBackStack()
        }
    }

    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}