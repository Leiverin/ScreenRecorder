package com.volio.vn.boom_project.ui.setting.setting_video_quality

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSettingVideoQualityBinding
import com.volio.vn.common.utils.setBackPressListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingVideoQualityFragment :
    BaseFragment<FragmentSettingVideoQualityBinding, SettingVideoQualityNavigation>() {

    val viewModel: SettingVideoQualityViewModel by viewModels()

    override val navigation = SettingVideoQualityNavigation(this)

    override fun getLayoutId() = R.layout.fragment_setting_video_quality


    override fun observersData() {

    }

    override fun onViewReady() {

    }

    override fun initListener() {
        setBackPressListener(binding.btnBack) {
            navigation.popBackStack()
        }
    }

    override fun screenName(): String = ""
}
