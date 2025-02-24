package com.volio.vn.boom_project.ui.splash

import androidx.fragment.app.viewModels
import com.admob.Ads
import com.admob.ads.AdsSDK
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.BaseFragment
import com.volio.vn.boom_project.databinding.FragmentSplashBinding
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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