package com.volio.vn.boom_project.draw.tools

import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.Log
import android.view.MotionEvent
import com.volio.vn.boom_project.draw.model.draw.DrawPath
import com.volio.vn.boom_project.draw.model.draw.DrawPoint

//import com.volio.utils.TrueTimerUtils

class DrawCanvas(
    private val updateListPath: (List<DrawPath>) -> Unit,
    private val removeData: (DrawPath) -> Unit,
    private val addDrawPath: (DrawPath) -> Unit,
    private val updateView: () -> Unit
) {
    private val listUndo: ArrayDeque<DrawPath> = ArrayDeque()
    private val listRedo: ArrayDeque<DrawPath> = ArrayDeque()

    private data class DataPathDraw(
        var time: Long,
        val path: Path,
        var size: Float,
        var color: Int,
        var isErase: Boolean
    )

    private var listDrawPathData: MutableList<DrawPath> = mutableListOf()
    private var listDrawPoint: MutableList<DrawPoint> = mutableListOf()
    private var listDraw: MutableList<DataPathDraw> = mutableListOf()
    private var currentPath: DataPathDraw = DataPathDraw(0, Path(), 10f, Color.BLACK, false)
    private var paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        maskFilter = BlurMaskFilter(1f, BlurMaskFilter.Blur.NORMAL)

    }
    private var paintErase: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        maskFilter = BlurMaskFilter(2f, BlurMaskFilter.Blur.NORMAL)
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)

    }

    fun setSizePath(size: Float) {
        currentPath.size = size
    }

    fun setColorPath(color: Int) {
        currentPath.color = color
    }

    fun setEraseMode(isErase: Boolean) {
        currentPath.isErase = isErase
    }

    fun isErase() = currentPath.isErase

    fun setData(listPath: List<DrawPath>) {
        Log.d("vvvset", "setData123: ${listPath.size}")
        listDrawPathData.clear()
        listDrawPathData.addAll(listPath)
        listDrawPathData.sortBy { it.timeCreated }
        updateAllPath()
    }

    private fun updateAllPath(isUpdateView: Boolean = true) {
        val listDrawNew: MutableList<DataPathDraw> = mutableListOf()
        listDrawPathData.forEach {
            var draw = getListPathByData(it)
            if (draw == null) {
                val path = Path()
                updatePath(path, it.listPoint)
                draw = DataPathDraw(it.timeCreated, path, it.size, it.color, it.isErase)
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

    fun draw(canvas: Canvas) {
        listDraw.forEach {
            drawPath(canvas, it)
        }
        drawPath(canvas, currentPath)
    }

    private fun drawPath(canvas: Canvas, dataPathDraw: DataPathDraw) {
        if (dataPathDraw.isErase) {
            paintErase.strokeWidth = dataPathDraw.size
            canvas.drawPath(dataPathDraw.path, paintErase)

        } else {
            paint.color = dataPathDraw.color
            paint.strokeWidth = dataPathDraw.size
            canvas.drawPath(dataPathDraw.path, paint)
        }
    }

    private fun updatePath(path: Path, listPoint: List<DrawPoint>) {
        path.reset()
        if (listPoint.isNotEmpty()) {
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
        }

    }

    fun touch(x: Float, y: Float, action: Int) {
        when (action) {
            MotionEvent.ACTION_DOWN -> {
                listDrawPoint = mutableListOf()
            }

            MotionEvent.ACTION_MOVE -> {
                listDrawPoint.add(DrawPoint(x, y))
                updatePath(currentPath.path, listDrawPoint)
            }

            MotionEvent.ACTION_UP -> {
                val drawPath = DrawPath(
                    System.currentTimeMillis(),
                    listDrawPoint,
                    currentPath.size,
                    currentPath.color,
                    currentPath.isErase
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

}