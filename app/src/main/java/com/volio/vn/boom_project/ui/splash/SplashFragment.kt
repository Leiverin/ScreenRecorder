package com.volio.vn.boom_project.ui.splash

import android.util.Log
import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSplashBinding
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding, SplashNavigation>() {

    val viewModel: SplashViewModel by viewModels()
    override val navigation = SplashNavigation(this)

    override fun getLayoutId() = R.layout.fragment_splash

    override fun observersData() {
        viewModel.stateCurrent.observe(viewLifecycleOwner){

        }
    }

    override fun onViewReady() {
        binding.btnGoToHome.setPreventDoubleClick {
            viewModel.serviceManager.startForegroundService()
        }
    }

    override fun screenName(): String = ""
}