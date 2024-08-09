package com.volio.vn.boom_project.ui.home

import android.util.Log
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentHomeBinding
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
        binding.btnSetting.setPreventDoubleClick {
            navigation.navToSetting()
        }
        binding.btnVideo.setPreventDoubleClick {
            navigation.navToVideoRecorder()
        }
        binding.btnImages.setPreventDoubleClick {
            navigation.navToScreenShort()
        }
    }

    override fun onViewReady() {
        initEvents()
    }

    private fun initEvents() {
        binding.btnSetting.setPreventDoubleClick {
            viewModel.serviceManager.startForegroundService()
        }
    }

    override fun screenName(): String = ""


}