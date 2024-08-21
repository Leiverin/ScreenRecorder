package com.volio.vn.boom_project.ui.media.images.image_edit.drawing

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.renderer.DrawRendererFactory
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.renderer.Renderer
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.state.DrawState
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.touch.handler.DrawViewEventHandlerFactory
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.touch.handler.MotionEventHandler

class DrawingView(
    context: Context,
    attrs: AttributeSet?,
    defStyleAttr: Int,
) : View(context, attrs, defStyleAttr) {

    constructor(context: Context) : this(context, null)

    constructor(context: Context, attrs: AttributeSet? = null) : this(context, attrs, 0)

    val drawContext = DrawContext()

    init {
        drawContext.state.addOnStateChangedListener(::onDrawStateChanged)
        drawContext.brushToolStatus.addOnChangeListener {
            updateRenderer()
        }
    }

    private val eventHandlerFactory = DrawViewEventHandlerFactory()
    private var touchHandler: MotionEventHandler? = null
    private var rendererFactory = DrawRendererFactory()
    private var render: Renderer? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (drawContext.hasRasm || w == 0 || h == 0) {
            return
        }
        drawContext.setDraw(w, h)
        updateRenderer()
        resetTransformation()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        render?.render(canvas)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touchHandler = eventHandlerFactory.create(drawContext)
                touchHandler!!.handleFirstTouch(event)
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    touchHandler!!.handleLastTouch(event)
                } else {
                    touchHandler!!.cancel()
                }
                touchHandler = null
            }

            else -> {
                touchHandler!!.handleTouch(event)
            }
        }
        invalidate()
        return true
    }

    private fun resetTransformation() {
        drawContext.resetTransformation(width, height)
        invalidate()
    }

    private fun updateRenderer() {
        render = rendererFactory.createOnscreenRenderer(drawContext)
        invalidate()
    }

    private fun onDrawStateChanged(drawState: DrawState) {
        render = rendererFactory.createOnscreenRenderer(drawContext)
        invalidate()
    }

}