package com.volio.vn.boom_project.ui.splash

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
import com.volio.vn.boom_project.overlay.SimpleFloatingWindow
import com.volio.vn.common.utils.setPreventDoubleClick
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding, SplashNavigation>() {

    private lateinit var simpleFloatingWindow: SimpleFloatingWindow
    val viewModel: SplashViewModel by viewModels()
    override val navigation = SplashNavigation(this)

    override fun getLayoutId() = R.layout.fragment_splash

    override fun observersData() {

    }

    override fun onViewReady() {
        context?.applicationContext?.let {
            simpleFloatingWindow = SimpleFloatingWindow(it)
        }
        binding.btnGoToEdit.setPreventDoubleClick {
            navigation.navToEdit()
        }
        binding.btnGoToHome.setOnClickListener {
            if (requireContext().canDrawOverlays) {
                simpleFloatingWindow.show()
            } else {
                startManageDrawOverlaysPermission()
            }
        }
    }
    override fun screenName(): String = ""

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_DRAW_OVERLAY_PERMISSION -> {
                if (requireContext().canDrawOverlays) {
                    simpleFloatingWindow.show()
                } else {
                    requireContext().showToast("Permission is not granted!")
                }
            }
        }
    }

    private fun startManageDrawOverlaysPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context?.applicationContext?.packageName}")
            ).let {
                startActivityForResult(it, REQUEST_CODE_DRAW_OVERLAY_PERMISSION)
            }
        }
    }

    companion object {
        private const val REQUEST_CODE_DRAW_OVERLAY_PERMISSION = 5
    }
}