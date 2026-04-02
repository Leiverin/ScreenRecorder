package com.volio.vn.boom_project.engine.overlay.views

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.LayoutCountdownBinding
import com.volio.vn.boom_project.extension.visibleScaleFade
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.common.utils.setPreventDoubleClick

class OverlayCountdownView(
    private val context: Context
) {

    private val binding: LayoutCountdownBinding =
        DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.layout_countdown, null, true)
    private var params: WindowManager.LayoutParams? = null

    var onStartImmediately: () -> Unit = {}

    init {
        initDataView()
        getParams()
    }

    private fun initDataView() {
        binding.tvCountdown.setStrokeWidth(context.resources.getDimension(com.admob.ads.R.dimen._16sdp))
        binding.tvCountdown.setOutlineColor(Color.WHITE)
        binding.btnStartNow.setPreventDoubleClick {
            onStartImmediately.invoke()
        }
    }

    private fun getParams() {
        params = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >=  Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
            , WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params?.gravity = Gravity.CENTER
    }

    fun show() {
        runCatching {
            if (binding.root.windowToken == null){
                context.windowManager.addView(binding.root, params)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    fun update(text: String) {
        setUpBeginAnimText()
        binding.tvCountdown.text = text
        binding.tvCountdown.visibleScaleFade(300)
    }

    private fun setUpBeginAnimText(){
        binding.tvCountdown.alpha = 0f
        binding.tvCountdown.scaleX = 0f
        binding.tvCountdown.scaleY = 0f
    }

    fun hide() {
        runCatching {
            if (binding.root.windowToken != null){
                context.windowManager.removeView(binding.root)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

}