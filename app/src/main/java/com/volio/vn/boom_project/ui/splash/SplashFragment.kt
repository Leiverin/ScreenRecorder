package com.volio.vn.boom_project.ui.splash

import androidx.fragment.app.viewModels
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSplashBinding
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.hasNotificationPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding, SplashNavigation>() {

    @Inject
    lateinit var recordController: RecordController
    private val viewModel: SplashViewModel by viewModels()

    override val navigation = SplashNavigation(this)

    override fun getLayoutId() = R.layout.fragment_splash
    override fun initListener() {
        binding.btn.setPreventDoubleClick {
            navigation.navToHome()
        }
    }

    override fun observersData() {
        recordController.stateRecord().observe(viewLifecycleOwner) {
            binding.btnGoToHome.text =
                if (it != StateRecord.STOPPED) "Stop recording" else "Start recording"
        }
    }

    override fun onViewReady() {
        if (context?.hasNotificationPermission() == true && context?.isUpsideDownCake() == false) {
            viewModel.serviceManager.startForegroundService()
        }
        binding.btnGoToHome.setPreventDoubleClick {
            if (recordController.stateRecord().value != StateRecord.STOPPED) {
                viewModel.serviceManager.stopRecording(false)
            } else {
                viewModel.serviceManager.startRecording(true)
            }
        }
    }

    override fun screenName(): String = ""
}