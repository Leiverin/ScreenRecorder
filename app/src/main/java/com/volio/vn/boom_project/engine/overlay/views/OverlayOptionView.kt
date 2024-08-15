package com.volio.vn.boom_project.engine.overlay.views

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.Size
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.base.getScreenWidth
import com.volio.vn.boom_project.databinding.LayoutOverlayOptionBinding
import com.volio.vn.boom_project.engine.record.StateRecord
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.extension.visibleTranslateAlpha
import com.volio.vn.boom_project.extension.windowManager
import com.volio.vn.common.utils.getScreenHeight
import com.volio.vn.common.utils.setPreventDoubleClick
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

class OverlayOptionView(
    private val context: Context
){
    private var params: WindowManager.LayoutParams? = null
    private val size = Size(getScreenWidth(), getScreenHeight())
    private var initialPos = Pair(0, 0)
    private var padding = context.resources.getDimension(R.dimen._8sdp)

    private var binding: LayoutOverlayOptionBinding =
        DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.layout_overlay_option, null, true)

    init {
        getParams()
        initActions()
    }

    private fun initActions() {
        binding.viewContainer.setPreventDoubleClick {
            hide()
        }
        binding.btnClose.setPreventDoubleClick {
            hide()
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
        // Update the position of options button
        binding.viewIdle.x = x.toFloat()
        binding.viewIdle.y = y.toFloat()
        binding.btnClose.x = y.toFloat()
        binding.btnClose.y = y.toFloat()
    }

    fun show(stateRecord: StateRecord, x: Int, y: Int){
        runCatching {
            if (binding.root.windowToken == null){
                updatePosOptions(x, y)
                showOptions(stateRecord, x, y)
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

    private fun showOptions(stateRecord: StateRecord, x: Int, y: Int){
        initialPos = Pair(x, y)
        if(stateRecord == StateRecord.STOPPED){
            binding.viewIdle.beVisible()
            val distance = max(y - (binding.btnClose.height + padding), (binding.btnClose.height + padding))
            // Update position of fab btn when it in the corner of the screen
            if (binding.btnClose.y < distance){
                binding.btnClose.y = distance
                binding.viewIdle.y = distance
            }
            // Update position of options button when visible
            val startAngle = -Math.PI / 2
            if (x < size.width / 2){
                for (i in 0 until binding.viewIdle.childCount) {
                    var angleCurrent = 0.0
                    if (i == 0){
                        angleCurrent = startAngle + (Math.PI / binding.viewIdle.childCount)
                    }
                    val xPos: Int = (binding.btnClose.x + cos(angleCurrent) * (distance)).toInt()
                    val yPos: Int = (binding.btnClose.y + sin(angleCurrent) * (distance)).toInt()

                    binding.viewIdle.getChildAt(i).visibleTranslateAlpha(true, xPos, distance.toInt())
                }
            }else{

            }
        }else{

        }

    }

    fun hideOptions(){

    }
}