package com.volio.vn.boom_project.ui.splash

import android.util.Log
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.fragment.app.viewModels
import com.aminography.floatingwindowapp.canDrawOverlays
import com.aminography.floatingwindowapp.showToast
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSplashBinding
import com.volio.vn.boom_project.engine.record.RecordController
import com.volio.vn.boom_project.engine.record.RecordManager
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.hasNotificationPermission
import com.volio.vn.boom_project.extension.isUpsideDownCake
import com.volio.vn.common.utils.setPreventDoubleClick
import com.volio.vn.boom_project.overlay.SimpleFloatingWindow
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding, SplashNavigation>() {

    private val viewModel: SplashViewModel by viewModels()

    override val navigation = SplashNavigation(this)

    override fun getLayoutId() = R.layout.fragment_splash

    override fun observersData() {
    }

    override fun onViewReady() {
        isUseBackPress = false
        CoroutineScope(Dispatchers.Main).launch {
            delay(1000)
            navigation.changeScreen()
        }
    }

    override fun screenName(): String = ScreenTracking.screenSplash

    companion object {
        private const val REQUEST_CODE_DRAW_OVERLAY_PERMISSION = 5
        const val DURATION = 2000L
    }
}