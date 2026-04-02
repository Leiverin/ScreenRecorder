package com.volio.vn.boom_project.engine.overlay.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.Size
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import androidx.databinding.DataBindingUtil
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.LayoutOverlayOptionBinding
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.extension.getScreenSize
import com.volio.vn.boom_project.extension.onGlobalLayoutListener
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.boom_project.utils.tracking.Tracking
import com.volio.vn.common.utils.getScreenHeight
import com.volio.vn.common.utils.getScreenWidth
import com.volio.vn.common.utils.setPreventDoubleClick
import java.lang.Thread.State
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class OverlayOptionView(
    private val context: Context
){
    private var params: WindowManager.LayoutParams? = null
    private var size = context.windowManager.getScreenSize()
    private var initialPos = Pair(0, 0)
    private var padding = context.resources.getDimension(com.admob.ads.R.dimen._8sdp)
    private var yDisplayRange = Pair(0f, 0f)
    private var windowHeight = size.height
    private var alreadyHidden = false
    private var stateCurrent = StateRecord.STOPPED
    private var numViewDisplay = 4
    private var wasEnabled = true
    private var countDisplayWhenRecord = 5

    var onEventOptionsListener: IOnEventOptionsListener? = null
    var onOptionsHidden: (Int, Int) -> Unit = {_, _ -> }

    private var binding: LayoutOverlayOptionBinding =
        DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.layout_overlay_option, null, true)

    init {
        getParams()
        initActions()
    }

    private fun initActions() {
        binding.viewContainer.setPreventDoubleClick {
            hide(true)
        }
        binding.btnClose.setPreventDoubleClick {
            hide(true)
        }
        binding.btnHome.setPreventDoubleClick {
            Tracking.logParams("hit_4_2"){
                param("option", "home")
            }
            onEventOptionsListener?.onHome()
            hide(true)
        }
        binding.btnSetting.setPreventDoubleClick {
            Tracking.logParams("hit_4_2"){
                param("option", "setting")
            }
            onEventOptionsListener?.onSetting()
            hide(true)
        }
        binding.btnScreenShot.setPreventDoubleClick {
            Tracking.logParams("hit_4_2"){
                param("option", "screenshot")
            }
            onEventOptionsListener?.onScreenShot()
            hide(true)
        }
        binding.btnRecord.setPreventDoubleClick {
            Tracking.logParams("hit_4_2"){
                param("option", "recording")
            }
            onEventOptionsListener?.onStartRecording()
            hide(true)
        }
        binding.btnHome.setPreventDoubleClick {
            Tracking.logParams("hit_4_2"){
                param("option", "home")
            }
            onEventOptionsListener?.onHome()
            hide(true)
        }
        binding.btnPause.setPreventDoubleClick {
            if (wasEnabled){
                wasEnabled = false
                if (stateCurrent == StateRecord.PAUSED){
                    onEventOptionsListener?.onResume()
                    binding.imgPause.setImageResource(R.drawable.ic_resume_fab)
                }else{
                    onEventOptionsListener?.onPause()
                    binding.imgPause.setImageResource(R.drawable.ic_pause_fab)
                }
                hide(true)
            }
        }
        binding.btnStop.setPreventDoubleClick {
            if (wasEnabled){
                wasEnabled = false
                onEventOptionsListener?.onStop()
                hide(true)
            }
        }
        binding.btnHomeRecording.setPreventDoubleClick {
            onEventOptionsListener?.onHome()
            hide(true)
        }
    }

    private fun getParams() {
        params = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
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

    fun updatePosOptions(x: Int, y: Int){
//        initialPos = Pair(x, y)
//        updatePosView(x, y)
    }

    fun show(stateRecord: StateRecord, x: Int, y: Int, onPosChanged: (Int, Int) -> Unit){
        runCatching {
            if (binding.root.windowToken == null){
                val sizeChange = context.windowManager.getScreenSize()
                alreadyHidden = false
                binding.btnClose.beVisible()
                context.windowManager.addView(binding.root, params)
                binding.root.onGlobalLayoutListener {
                    size = Size(binding.viewContainer.width, sizeChange.height)
                    windowHeight = size.height
                    val posX = if (x > size.width - binding.btnClose.width) size.width - binding.btnClose.width else x
                    initialPos = Pair(posX, y)
                    updatePosView(posX, y)
                    stateCurrent = stateRecord
                    if (stateCurrent == StateRecord.PAUSED){
                        binding.imgPause.setImageResource(R.drawable.ic_resume_fab)
                    }else{
                        binding.imgPause.setImageResource(R.drawable.ic_pause_fab)
                    }
                    // Số view hiện thị khi expanded fab
                    numViewDisplay = if (stateRecord == StateRecord.STOPPED) 4 else 3
                    showOptions(stateRecord, posX, y, onPosChanged)
                }
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    fun hide(fromUser: Boolean){
        Handler(Looper.getMainLooper()).postDelayed({
            wasEnabled = true
        }, 200)
        runCatching {
            if (!alreadyHidden){
                alreadyHidden = true
                binding.btnClose.beGone()
                hideOptions{
                    if (fromUser){
                        onOptionsHidden.invoke(initialPos.first, initialPos.second)
                    }
                    if (binding.root.windowToken != null){
                        context.windowManager.removeView(binding.root)
                    }
                }
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    private fun showOptions(stateRecord: StateRecord, x: Int, y: Int, onPosChanged: (Int, Int) -> Unit) {
        size = context.windowManager.getScreenSize()
        windowHeight = size.height
        yDisplayRange = Pair(binding.btnClose.height + padding, windowHeight - (binding.btnClose.height + padding) * 2)

        // Update position of fab btn when it in the corner of the screen
        val yValidDisplay = if (y < windowHeight / 2)
            max(y.toFloat(), yDisplayRange.first)
        else
            min(y.toFloat(), yDisplayRange.second)

        onPosChanged.invoke(x, yValidDisplay.toInt())
        initialPos = Pair(x, yValidDisplay.toInt())
        updatePosView(x, yValidDisplay.toInt(), true)
        val radius = binding.btnClose.width + padding

        // Handle display options
        if(stateRecord == StateRecord.STOPPED){
            //  Handle display options when not recorded
            val startAngle = -Math.PI / 2
            for (i in 0 until numViewDisplay) {
                val angleCurrent = if (i == 0){ startAngle }else{
                    // Xử lý khi fab đang ở bên trái hay bên phải của màn hình khi chưa quay
                    if (x < size.width / 2) startAngle + (Math.PI / (numViewDisplay - 1)) * i else startAngle - (Math.PI / (numViewDisplay - 1)) * i
                }
                val xDst: Int = ((binding.btnClose.x + binding.btnClose.width / 8f) + cos(angleCurrent) * (radius)).toInt()
                val yDst: Int = ((binding.btnClose.y + binding.btnClose.height / 8f) + sin(angleCurrent) * (radius)).toInt()
                moveOptions(i,1, xDst, yDst, true)
            }
        }else{
            // Handle display options when recording
            val startAngle = if (x < size.width / 2) - Math.PI / 4 else - 3 * Math.PI / 4
            for (i in 0 until numViewDisplay) {
                // Xử lý khi fab đang ở bên trái hay bên phải của màn hình khi đang quay
                val angleCurrent = if (i == 0){
                    startAngle
                }else{
                    if (x < size.width / 2) startAngle + (Math.PI / 2 / (numViewDisplay - 1)) * i else startAngle - (Math.PI / 2 / (numViewDisplay - 1)) * i
                }
                val xDst: Int = ((binding.btnClose.x + binding.btnClose.width / 8f) + cos(angleCurrent) * (radius)).toInt()
                val yDst: Int = ((binding.btnClose.y + binding.btnClose.height / 8f) + sin(angleCurrent) * (radius)).toInt()

                // posPlus is 4 coz this is in order of view
                moveOptions(i,countDisplayWhenRecord, xDst, yDst, true)
            }
        }

    }

    private fun moveOptions(i: Int, posPlus: Int, xDst: Int, yDst: Int, isShowing: Boolean, onEnd: ((Int) -> Unit)? = null) {
        val xCurrent = binding.viewContainer.getChildAt(i + posPlus).x
        val yCurrent = binding.viewContainer.getChildAt(i + posPlus).y
        val animMove = ValueAnimator.ofFloat(0f, 1f)
        animMove.addUpdateListener {
            val value = it.animatedValue as Float
            val viewMoving = binding.viewContainer.getChildAt(i + posPlus)
            viewMoving?.let {
                viewMoving.beVisible()
                viewMoving.x = xCurrent + (xDst - xCurrent) * value
                viewMoving.y = yCurrent + (yDst - yCurrent) * value
                if (isShowing){
                    viewMoving.alpha = value
                }else{
                    viewMoving.alpha = 1f - value
                }
            }
        }
        animMove.duration = 300
        animMove.doOnEnd {
            onEnd?.invoke(i)
        }
        animMove.interpolator = LinearInterpolator()
        animMove.start()
    }

    private fun updatePosView(x: Int, y: Int, onlyY: Boolean = false){
        for (i in 0 until binding.viewContainer.childCount) {
            if (!onlyY){
                binding.viewContainer.getChildAt(i).x = x.toFloat()
            }
            binding.viewContainer.getChildAt(i).y = y.toFloat()
        }
    }

    private fun hideOptions(onEnd: () -> Unit){
        for (i in 0 until numViewDisplay) {
            // Fix position in here
            moveOptions(i, if(stateCurrent == StateRecord.STOPPED) 1 else countDisplayWhenRecord, initialPos.first, initialPos.second, false){ pos ->
               if (pos == numViewDisplay - 1){
                   onEnd.invoke()
               }
            }
        }
    }

    interface IOnEventOptionsListener{
        fun onHome()
        fun onSetting()
        fun onStartRecording()
        fun onPause()
        fun onStop()
        fun onResume()
        fun onScreenShot()
    }
}