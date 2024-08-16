package com.volio.vn.boom_project.engine.overlay.views

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.Size
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.getScreenWidth
import com.volio.vn.boom_project.databinding.LayoutBtnFabBinding
import com.volio.vn.boom_project.databinding.LayoutBtnFabBindingImpl
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.extension.getFormattedDuration
import com.volio.vn.boom_project.extension.onGlobalLayoutListener
import com.volio.vn.boom_project.extension.toTimeString
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.boom_project.ui.visible
import com.volio.vn.common.utils.dp
import com.volio.vn.common.utils.getScreenHeight
import com.volio.vn.common.utils.px
import kotlin.math.max
import kotlin.math.min

class OverlayButtonFab(
    private val context: Context
) {

    private var binding: LayoutBtnFabBinding =
        DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.layout_btn_fab, null, false)
    private var padding = 0f
    private var params: WindowManager.LayoutParams? = null
    val size = Size(getScreenWidth(), getScreenHeight())
    private var anim: ValueAnimator? = null
    private val handle = Handler(Looper.getMainLooper())
    private val handlerMove = Handler(Looper.getMainLooper())
    private var animFade: ValueAnimator?= null
    private var allowMove = true
    var onEventStatusFabListener: IOnEventStatusFabListener? = null

    // Handle move
    private var initialX = 0f
    private var initialY = 0f
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var realWidth = 0

    private val runnableMove = Runnable {
        // Call back để ẩn view control
        onEventStatusFabListener?.onFabCollapse()
        allowMove = true
        handleMove()
    }

    // Handle anim fade out to left or right of screen
    private val runnable = object: Runnable {
        override fun run() {
            params?.let {
                animFade = ValueAnimator.ofFloat(1f, 0.6f)
                animFade?.addUpdateListener { animate ->
                    val value = animate.animatedValue as Float
                    setValueFab(value)
                    if (it.x > realWidth / 2f){
                        binding.btnFab.x = (1f.minus(value)) * binding.btnFab.width
                    }else {
                        binding.btnFab.x = (1f.minus(value)) * binding.btnFab.width * -1
                    }
                }
                animFade?.duration = 450
                animFade?.doOnEnd {
                    handle.removeCallbacks(this)
                }
                animFade?.interpolator = LinearInterpolator()
                onEventStatusFabListener?.onFabCollapse()
                animFade?.start()
            }
        }
    }

    init {
        getParams()
        initAction()
        updateViewBegin()
    }

    private fun updateViewBegin() {
        binding.btnFab.onGlobalLayoutListener {
            realWidth = size.width - binding.btnFab.width
            params?.x = padding.toInt()
            handle.removeCallbacks(runnable)
            handle.postDelayed(runnable, 2000)
            context.windowManager.updateViewLayout(binding.root, params)
        }
    }

    private fun getParams(){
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
        params?.y = size.height / 2
        realWidth = size.width - binding.btnFab.width / 2
    }

    fun show(){
        runCatching {
            if (binding.root.windowToken == null){
                context.windowManager.addView(binding.root, params)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    fun hide(){
        runCatching {
            if (binding.root.windowToken != null){
                context.windowManager.removeView(binding.root)
            }
        }.onFailure {
            it.printStackTrace()
        }
    }

    fun setTimeCounting(stateRecord: StateRecord, time: Long){
        binding.viewTime.visible(stateRecord != StateRecord.STOPPED)
        binding.viewNormal.visible(stateRecord == StateRecord.STOPPED)
        binding.tvTimeCounting.text = (time / 1000).getFormattedDuration(true)
    }

    fun updatePosFab(x: Int, y: Int, moveImmediately: Boolean = false){
        allowMove = false
        anim?.pause()
        anim?.removeAllUpdateListeners()
        anim?.removeAllListeners()
        anim = null
        params?.x = x
        params?.y = y
        setValueFab(1f)
        context.windowManager.updateViewLayout(binding.root, params)
        // Sau 2 giây tiếp tục di chuyển về góc màn hình
        handlerMove.removeCallbacks(runnableMove)
        if (moveImmediately){
            allowMove = true
            handleMove()
        }else{
            handlerMove.postDelayed(runnableMove, 2000)
        }
    }

    // Handle action of floating button
    @SuppressLint("ClickableViewAccessibility")
    private fun initAction() {
        binding.btnFab.setOnTouchListener { v, event ->
            val dx = event.rawX
            val dy = event.rawY
            when(event.action){
                MotionEvent.ACTION_DOWN -> {
                    initialX = params?.x?.toFloat() ?: dx
                    initialY = params?.y?.toFloat() ?: dy
                    initialTouchX = dx
                    initialTouchY = dy
                    animFade?.removeAllUpdateListeners()
                    anim?.pause()
                    anim?.removeAllUpdateListeners()
                    anim?.removeAllListeners()
                    handle.removeCallbacks(runnable)
                    setValueFab(1f)
                    onEventStatusFabListener?.onFocusChanged(true)
                    binding.btnFab.x = 0f
                }
                MotionEvent.ACTION_MOVE -> {
                    val pointX = initialX + (dx - initialTouchX)
                    params?.x = if (pointX > realWidth) realWidth else pointX.toInt()
                    params?.y = initialY.toInt() + (dy - initialTouchY).toInt()
                    onEventStatusFabListener?.onPosFabChanged(params?.x ?: 0, params?.y ?: 0)
                    context.windowManager.updateViewLayout(binding.root, params)
                }
                MotionEvent.ACTION_UP -> {
                    realWidth = size.width - binding.btnFab.width
                    params?.let {
                        handleMove()
                    }
                    onEventStatusFabListener?.onFocusChanged(false)
                    if (event.eventTime - event.downTime < 120){
                        onEventStatusFabListener?.onClickFab(binding.btnFab, params?.x ?: 0, params?.y ?: (size.height / 2))
                    }
                }
            }
            true
        }
    }

    private fun setValueFab(value: Float){
        binding.btnFab.alpha = value
        binding.btnFab.scaleX = value
        binding.btnFab.scaleY = value
    }

    // Handle anim move to left or right when floating button in the middle of screen
    private fun handleMove() {
        if (params?.x!! > realWidth / 2){
            val duration = DURATION_ANIM - DURATION_ANIM * ((params!!.x - realWidth / 2f).div(realWidth / 2f))
            anim = ValueAnimator.ofInt(params!!.x, realWidth - padding.toInt())
            anim?.addUpdateListener {
                val value = it.animatedValue as Int
                if (allowMove){
                    params?.x = value
                    context.windowManager.updateViewLayout(binding.root, params)
                    if (params?.x == realWidth - padding.toInt()){
                        handle.removeCallbacks(runnable)
                        handle.postDelayed(runnable, 2000)
                    }
                }
            }
            anim?.duration = max(duration.toLong(), 0L)
        }else{
            val duration = DURATION_ANIM * (params!!.x.toFloat().div(realWidth / 2f))
            anim = ValueAnimator.ofInt(params!!.x, padding.toInt())
            anim?.addUpdateListener {
                val value = it.animatedValue as Int
                if(allowMove){
                    params?.x = value
                    context.windowManager.updateViewLayout(binding.root, params)
                    if (params?.x == padding.toInt()){
                        handle.removeCallbacks(runnable)
                        handle.postDelayed(runnable, 2000)
                    }
                }
            }
            anim?.duration = max(duration.toLong(), 0L)
        }
        anim?.interpolator = LinearInterpolator()
        anim?.start()
    }

    companion object{
        const val DURATION_ANIM = 300L
    }

    interface IOnEventStatusFabListener{
        fun onClickFab(view: View, x: Int, y: Int)
        fun onPosFabChanged(x: Int, y: Int)
        fun onFabCollapse()
        fun onFocusChanged(isFocus: Boolean)
    }

}