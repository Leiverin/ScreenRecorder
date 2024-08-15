package com.volio.vn.boom_project.ui.home

import android.annotation.SuppressLint
import android.util.Log
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentHomeBinding
import com.volio.vn.boom_project.utils.FileUtils
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeNavigation>() {

    val viewModel: HomeViewModel by viewModels()
    override val navigation = HomeNavigation(this)

    override fun getLayoutId() = R.layout.fragment_home

    override fun observersData() {
        viewModel.stateCurrent.observe(viewLifecycleOwner) {
            Log.d("TAGGGGG", "observersData: ${it}")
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
    }

    @SuppressLint("SetTextI18n")
    private fun initData() {
        binding.pgStorage.setProgress(FileUtils.getStoragePercent())
        binding.tvStorage.text = FileUtils.getStorateValue()
    }

    override fun screenName(): String = ""


}