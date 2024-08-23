package com.volio.draw

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Point
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.text.method.Touch
import android.util.Log
import android.view.MotionEvent
import com.volio.brushtool.BrushTool
import com.volio.brushtool.ResultBitmapUpdater
import com.volio.brushtool.handler.BrushToolEventHandler
import com.volio.brushtool.handler.CubicInterpolationTouchHandler
import com.volio.brushtool.handler.LinearInterpolationTouchHandler
import com.volio.brushtool.handler.MotionEventHandler
import com.volio.brushtool.handler.TouchHandler
import com.volio.brushtool.renderer.DrawViewRendererFactory
import com.volio.brushtool.renderer.Renderer
import com.volio.brushtool.renderer.StampRendererFactory
import com.volio.brushtool.renderer.set
import com.volio.model.TouchEvent
import com.volio.model.TypeDraw
import com.volio.model.draw.DrawPath
import com.volio.model.draw.DrawPoint
import com.volio.utils.Constants
import com.volio.utils.DrawContext
import com.volio.utils.TrueTimerUtils
import java.lang.Exception
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round
import kotlin.math.roundToInt


class DrawCanvas(
    private val updateListPath: (List<DrawPath>) -> Unit,
    private val removeData: (DrawPath) -> Unit,
    private val addDrawPath: (DrawPath) -> Unit,
    private val updateView: () -> Unit
) {
    private val listUndo: ArrayDeque<DrawPath> = ArrayDeque()
    private val listRedo: ArrayDeque<DrawPath> = ArrayDeque()
    private var matrix = Matrix()

    private data class DataPathDraw(
        var time: Long,
        val path: Path,
        var size: Float,
        var color: Int,
        var bitmap: Bitmap? = null,
        var colorNeon: Int = Color.BLUE,
        var colorBrush: Int = Color.BLUE,
        var alpha: Float = 1f,
        var typeDraw: TypeDraw?,
    )

    private var listDrawPathData: MutableList<DrawPath> = mutableListOf()
    private var listDrawPoint: MutableList<DrawPoint> = mutableListOf()
    private var listDraw: MutableList<DataPathDraw> = mutableListOf()
    private var currentPath: DataPathDraw = DataPathDraw(0, Path(), 10f, Color.BLACK, null, Color.BLUE, Color.BLUE, 1f, TypeDraw.BRUSH)

    private var paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        maskFilter = BlurMaskFilter(1f, BlurMaskFilter.Blur.NORMAL)
    }
    private var paintShadow: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = Color.BLUE
        xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
        maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL)
    }
    private var paintShadowLater: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = Color.BLUE
        xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
        maskFilter = BlurMaskFilter(62f, BlurMaskFilter.Blur.NORMAL)
    }
    private var paintErase: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        maskFilter = BlurMaskFilter(2f, BlurMaskFilter.Blur.NORMAL)
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }

    private var renderer: Renderer? = null
    private var touchHandler: MotionEventHandler? = null
    val drawContext = DrawContext()
    private val rendererFactory = DrawViewRendererFactory()
    private var strokeBm: Bitmap? = null
    private var mCanvas: Canvas? = null
    private var stampRendererFactory: StampRendererFactory? = null
    private var brushTool: BrushTool? = null
    private var handler = createTouchHandler()
    private var stepSize = lerp(1, 80, 0.2f)
    private var heightBm = 0
    private var widthBm = 0

    init {
        drawContext.brushToolStatus.addOnChangeListener {
            renderer = rendererFactory.createOnscreenRenderer(drawContext)
            updateView.invoke()
        }
    }

    fun setSizePath(size: Float) {
        currentPath.size = size
        stepSize = lerp(1, 80, abs((size - 1f) / 84))
    }

    fun setColorPath(color: Int) {
        currentPath.color = color
    }

    fun setColorNeonPath(color: Int){
        currentPath.colorNeon = color
    }

    fun setColorPenOpacity(color: Int){
        currentPath.colorBrush = color
    }

    fun setMode(typeDraw: TypeDraw) {
        currentPath.typeDraw = typeDraw
    }

    fun isErase() = currentPath.typeDraw == TypeDraw.ERASER

    fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int){
        heightBm = h
        widthBm = w
//        strokeBm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
//        mCanvas = Canvas(strokeBm!!)
//        stampRendererFactory = StampRendererFactory(strokeBm!!)
//        drawContext.setBrush(w, h)
//        renderer = rendererFactory.createOnscreenRenderer(drawContext)
//        brushTool = BrushTool(
//            stampRendererFactory!!.create(Color.RED),
//            drawContext.brushToolBitmaps?.let { ResultBitmapUpdater(it) },
//            1f,
//        )
        updateView.invoke()
    }

    fun setMatrix(matrix: Matrix){
        this.matrix = matrix
        drawContext.transformation = matrix
    }

    fun setData(listPath: List<DrawPath>?) {
        listPath?.let {
            Log.d("vvvset", "setData123: ${listPath.size}")
            listDrawPathData.clear()
            listDrawPathData.addAll(listPath)
            listDrawPathData.sortBy { it.timeCreated }
            updateAllPath()
        }
    }

    private fun updateAllPath(isUpdateView: Boolean = true, event: MotionEvent? = null) {
        val listDrawNew: MutableList<DataPathDraw> = mutableListOf()
        listDrawPathData.forEach {
            var draw = getListPathByData(it)
            if (draw == null) {
                val path = Path()
                updatePath(path, it.listPoint, it.typeDraw, it.colorBrush, it.size, Constants.ACTION_UP)
                draw = DataPathDraw(it.timeCreated, path, it.size, it.color, strokeBm, it.colorNeon, it.colorBrush, it.alpha, it.typeDraw)
                remakeCanvas()
            }
            listDrawNew.add(draw)
        }
        listDraw.clear()
        listDraw.addAll(listDrawNew)
        if (isUpdateView) {
            updateView.invoke()
        }
    }

    private fun getListPathByData(drawPath: DrawPath): DataPathDraw? {
        listDraw.forEach {
            if (it.time == drawPath.timeCreated) {
                return it
            }
        }
        if (drawPath.timeCreated == currentPath.time) return currentPath.copy(
            path = Path(
                currentPath.path
            )
        )
        return null
    }

    private fun remakeCanvas(){
//        mCanvas?.drawColor(Color.TRANSPARENT,PorterDuff.Mode.CLEAR)
//        try {
//            if (widthBm > 0 && heightBm > 0){
//                strokeBm = Bitmap.createBitmap(widthBm, heightBm, Bitmap.Config.ARGB_8888)
//                mCanvas = Canvas(strokeBm!!)
//            }
//        }catch (ex: Exception){
//            ex.printStackTrace()
//        }
    }

    fun draw(canvas: Canvas) {
        listDraw.forEach {
            drawPath(canvas, it)
        }
        drawPath(canvas, currentPath)
    }

    private fun randomFloat() = Math.random().toFloat()

    private fun drawPath(canvas: Canvas, dataPathDraw: DataPathDraw) {
        when(dataPathDraw.typeDraw){
            TypeDraw.ERASER -> {
                paintErase.strokeWidth = dataPathDraw.size
                canvas.drawPath(dataPathDraw.path, paintErase)
            }
            TypeDraw.BRUSH -> {
                paint.color = dataPathDraw.color
                paint.strokeWidth = dataPathDraw.size
                paint.alpha = 1 * 255
                canvas.drawPath(dataPathDraw.path, paint)
            }
            TypeDraw.NEON -> {
                paint.color = Color.WHITE
                paint.strokeWidth = dataPathDraw.size
                paintShadowLater.strokeWidth = dataPathDraw.size + 4
                paintShadowLater.color = dataPathDraw.colorNeon
                paintShadow.strokeWidth = dataPathDraw.size + 2
                paintShadow.color = dataPathDraw.colorNeon
                canvas.drawPath(dataPathDraw.path, paint)
                canvas.drawPath(dataPathDraw.path, paintShadow)
                canvas.drawPath(dataPathDraw.path, paintShadowLater)
            }
            TypeDraw.STICKER -> {}
            TypeDraw.TEXT -> {}
            TypeDraw.PEN_OPACITY ->{
                paint.color = dataPathDraw.colorBrush
                paint.strokeWidth = dataPathDraw.size
                paint.alpha = (0.6 * 255).toInt()
                canvas.drawPath(dataPathDraw.path, paint)
            }
            else -> {}
        }
    }

    private fun updatePath(path: Path, listPoint: List<DrawPoint>, typeDraw: TypeDraw?, colorBrush: Int, size: Float, typeAction: Int) {
        path.reset()
        if (listPoint.isNotEmpty()) {
//            if (typeDraw == TypeDraw.PEN_OPACITY){
//                if (typeAction == Constants.ACTION_MOVE){
//                    val point = listPoint.last()
//                    handler.handleTouch(TouchEvent(point.x, point.y), colorBrush, size)
//                }else{
//                    touchHandler = BrushToolEventHandler(drawContext)
//                    listPoint.forEachIndexed { index, point ->
//                        when (index) {
//                            0 -> {
//                                handler.handleFirstTouch(TouchEvent(point.x, point.y))
//                            }
//                            listPoint.size - 1 -> {
//                                handler.handleLastTouch(TouchEvent(point.x, point.y), colorBrush, size)
//                            }
//                            else -> {
//                                handler.handleTouch(TouchEvent(point.x, point.y), colorBrush, size)
//                            }
//                        }
//                    }
//                }
//            }
//            else{
                var lastPoint = listPoint[0]
                path.moveTo(lastPoint.x, lastPoint.y)
                for (index in 1 until listPoint.size) {
                    val point = listPoint[index]
                    path.quadTo(
                        lastPoint.x,
                        lastPoint.y,
                        (point.x + lastPoint.x) / 2f,
                        (point.y + lastPoint.y) / 2f
                    )
                    lastPoint = point
                }
//            }
        }
    }

    private var mMatrix = Matrix()
    private val boundaryRectF = RectF()
    fun touch(x: Float, y: Float, event: MotionEvent, action: Int) {
        when (action) {
            MotionEvent.ACTION_DOWN -> {
//                if(currentPath.typeDraw == TypeDraw.PEN_OPACITY){
//                    handler = createTouchHandler()
//                    handler.handleFirstTouch(TouchEvent(x,y))
//                }
                listDrawPoint = mutableListOf()
            }

            MotionEvent.ACTION_MOVE -> {
                listDrawPoint.add(DrawPoint(x, y))
                updatePath(currentPath.path, listDrawPoint, currentPath.typeDraw, currentPath.colorBrush, currentPath.size, Constants.ACTION_MOVE)
            }

            MotionEvent.ACTION_UP -> {
                val drawPath = DrawPath(
                    TrueTimerUtils.currentTimeMillis(),
                    listDrawPoint,
                    currentPath.size,
                    currentPath.color,
                    currentPath.colorNeon,
                    currentPath.colorBrush,
                    currentPath.alpha,
                    currentPath.typeDraw
                )
                listDrawPathData.add(drawPath)
                listUndo.add(drawPath)
                listRedo.clear()
                updateAllPath(false)
                currentPath.path.reset()
                updateListPath.invoke(listDrawPathData)
            }
        }
        updateView.invoke()
    }

    private val stampBoundary = Rect()

    private fun render(touchEvent: TouchEvent, color: Int, size: Float){
        stepSize = lerp(1, 80, abs((size - 1f) / 84))
        mMatrix.reset()
        mMatrix.setTranslate(touchEvent.x, touchEvent.y)
        mMatrix.preRotate(45f + 0f * (randomFloat() * 360 - 180))
        mMatrix.preTranslate(-stepSize / 2f, -stepSize / 2f)
        mCanvas?.setMatrix(mMatrix)
        mCanvas?.drawOval(0f ,0f, stepSize.toFloat(), stepSize.toFloat() / 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = (0.8 * 255).roundToInt()
        })
        boundaryRectF.set(0f, 0f, stepSize.toFloat(), stepSize.toFloat())
        mMatrix.mapRect(boundaryRectF)
        stampBoundary.set(boundaryRectF)
    }

    private fun lerp(a: Int, b: Int, t: Float) = (a + t * (b - a)).roundToInt()

    fun checkTimeUndo(): Long {
        return listUndo.lastOrNull()?.timeCreated ?: 0
    }

    fun checkTimeRedo(): Long {
        return listRedo.lastOrNull()?.timeCreated ?: 0
    }

    fun undo() {
        val drawPath = listUndo.removeLastOrNull()
        if (drawPath != null) {
            listRedo.add(drawPath)
            removeData.invoke(drawPath.copy())
        }
    }

    fun redo() {
        val drawPath = listRedo.removeLastOrNull()
        if (drawPath != null) {
            listUndo.add(drawPath)
            addDrawPath.invoke(drawPath.copy())
        }
    }

    fun clearUndoRedo() {
        listUndo.clear()
        listRedo.clear()
    }

    private fun createTouchHandler(): TouchHandler {
        return CubicInterpolationTouchHandler(
            max(round( stepSize * 0f), 1f),
            LinearInterpolationTouchHandler(
                max(round( stepSize * 0f), 1f),
                createRenderingTouchHandler(),
            ),
        )
    }
    private fun createRenderingTouchHandler() = object : TouchHandler {
        override fun handleFirstTouch(event: TouchEvent) { }

        override fun handleTouch(event: TouchEvent, color: Int, size: Float) {
            render(event, color, size)
        }

        override fun handleLastTouch(event: TouchEvent, color: Int, size: Float) {
            render(event, color, size)
        }

    }


}