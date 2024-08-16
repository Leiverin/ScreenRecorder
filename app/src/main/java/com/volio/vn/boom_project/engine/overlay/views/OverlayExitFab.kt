package com.volio.vn.boom_project.engine.overlay.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.util.Size
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.databinding.DataBindingUtil
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.getScreenWidth
import com.volio.vn.boom_project.databinding.LayoutOverlayExitFabBinding
import com.volio.vn.boom_project.extension.onGlobalLayoutListener
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.common.utils.getScreenHeight

class OverlayExitFab(
    private val context: Context
) {
    private val binding: LayoutOverlayExitFabBinding =
        DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.layout_overlay_exit_fab, null, true)
    private var params: WindowManager.LayoutParams? = null
    private val size = Size(getScreenWidth(), getScreenHeight())
    private val anim = ValueAnimator.ofFloat(0f, 1f)

    init {
        getParams()
        binding.btnExit.onGlobalLayoutListener {
            params?.x = (size.width - binding.btnExit.width) / 2
            params?.y = size.height - binding.btnExit.height
            context.windowManager.updateViewLayout(binding.root, params)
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

        // Configure the position of the floating button's first appearance
        params?.gravity = Gravity.START or Gravity.TOP
    }

    fun show(){
        runCatching {
            if (binding.root.windowToken == null){
                val yDst = size.height - size.height / 2.5f
                Log.d("TAGGGGGG", "show: ${yDst}")
                handleMove(yDst, true)
                context.windowManager.addView(binding.root, params)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    fun hide(){
        runCatching {
            if (binding.root.windowToken != null){
                val yDst = size.height - binding.btnExit.height
                handleMove(yDst.toFloat())
                context.windowManager.removeView(binding.root)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    private fun handleMove(yDst: Float, isRemoveAllUpdate: Boolean = false){
        if (isRemoveAllUpdate){
            anim.removeAllUpdateListeners()
        }
        val yCurrent = params?.y?.toFloat()
        anim.addUpdateListener {
            val value = it.animatedValue as Float
            yCurrent?.let {
                val yPos = yCurrent + (yDst - yCurrent) * value
                params?.y = yPos.toInt()
            }
        }
        anim.duration = 200
        anim.interpolator = LinearInterpolator()
        anim.start()
    }


}