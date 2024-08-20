package com.volio.vn.boom_project.ui.setting.setting_audio

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingAudioBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingAudioFragment : BaseFragment<FragmentSettingAudioBinding, SettingAudioNavigation>() {

    val viewModel: SettingAudioViewModel by viewModels()

    override val navigation = SettingAudioNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting_audio


    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun screenName(): String = ""
}
