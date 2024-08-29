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
import com.volio.vn.boom_project.databinding.LayoutOverlayExitFabBinding
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.beInvisible
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.extension.getScreenSize
import com.volio.vn.boom_project.extension.onGlobalLayoutListener
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.boom_project.utils.Constants
import com.volio.vn.common.utils.getScreenHeight
import com.volio.vn.common.utils.getScreenWidth

class OverlayExitFab(
    private val context: Context
) {
    private val binding: LayoutOverlayExitFabBinding =
        DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.layout_overlay_exit_fab, null, true)
    private var params: WindowManager.LayoutParams? = null
    private val anim = ValueAnimator.ofFloat(0f, 1f)

    init {
        getParams()
        binding.btnExit.onGlobalLayoutListener {
            updateViewHide()
        }
    }

    private fun updateViewHide(refreshY: Boolean = true) {
        val size = context.windowManager.getScreenSize()
        params?.x = (size.width - binding.btnExit.width) / 2
        if (refreshY){
            params?.y = size.height - binding.btnExit.height
        }
        context.windowManager.updateViewLayout(binding.root, params)
    }

    private fun getParams() {
        params = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        // Configure the position of the floating button's first appearance
        params?.gravity = Gravity.START or Gravity.TOP
        val size = context.windowManager.getScreenSize()
        params?.x = (size.width - binding.btnExit.width) / 2
        params?.y = size.height - binding.btnExit.height
    }

    fun show(withAnim: Boolean) {
        if (withAnim) {
            runCatching {
                binding.root.beVisible()
                val size = context.windowManager.getScreenSize()
                val yDst = size.height - size.height * Constants.PERCENT_SCREEN
                handleMove(yDst)
            }.onFailure {
//                binding.root.beVisible()
                it.printStackTrace()
            }
        } else {
            show()
        }
    }

    private fun show() {
        runCatching {
            if (binding.root.windowToken == null) {
                context.windowManager.addView(binding.root, params)
                binding.root.beInvisible()
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    fun hide(withAnim: Boolean) {
        if (withAnim) {
            runCatching {
                val size = context.windowManager.getScreenSize()
                val yDst = size.height - binding.btnExit.height
                handleMove(yDst.toFloat(), true)
            }.onFailure {
                it.printStackTrace()
            }
        } else {
            hide()
        }
    }

    private fun hide() {
        runCatching {
            if (binding.root.windowToken != null) {
                context.windowManager.removeView(binding.root)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    private fun handleMove(yDst: Float, isRemove: Boolean = false) {
        anim.removeAllUpdateListeners()
        anim.cancel()
        updateViewHide(false)
        val yCurrent = params?.y?.toFloat()
        Log.d("TAGGGGG", "handleMove: ${yDst} + ${yCurrent}")
        anim.addUpdateListener {
            val value = it.animatedValue as Float
            yCurrent?.let {
                val yPos = yCurrent + (yDst - yCurrent) * value
                params?.y = yPos.toInt()
                runCatching {
                    if (binding.root.isAttachedToWindow){
                        context.windowManager.updateViewLayout(binding.root, params)
                    }
                }
                if (params?.y?.toFloat() == yDst){
                    if (isRemove){
                        binding.root.beGone()
                    }
                }
            }
        }
        anim.duration = 200
        anim.interpolator = LinearInterpolator()
        anim.start()
    }


}