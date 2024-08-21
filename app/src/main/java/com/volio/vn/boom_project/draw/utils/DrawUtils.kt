package com.volio.vn.boom_project.draw.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Picture
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import com.volio.vn.boom_project.draw.Text.DrawText
import com.volio.vn.boom_project.draw.model.Data
import com.volio.vn.boom_project.draw.model.TypeDraw
import com.volio.vn.boom_project.draw.model.draw.DrawPath
import com.volio.vn.boom_project.draw.model.text.TextData
import com.volio.vn.boom_project.draw.tools.DrawCanvas
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

class DrawUtils(
    private val context: Context, private val update: () -> Unit = {}
) {
    var updateDataListener: UpdateDataListener? = null
    private var currentData: Data = Data(0, mutableListOf(), mutableListOf())
    private var viewWidth: Int = 1080
    private var viewHeight: Int = 2160
    private val standardWidth: Float = 1080f
    private val standardHeight: Float = 2160f
    private var handler: Handler = Handler(Looper.getMainLooper())
    private var matrix: Matrix = Matrix()
    private var interMatrix: Matrix = Matrix()
    private var picture = Picture()
    private var isTouchDownSticker: Boolean = false
    private var currentTypeDraw = TypeDraw.BRUSH
    private val drawCanvas = DrawCanvas(updateListPath = {
        updateListDrawPath(it)
    }, addDrawPath = { drawPath ->
        currentData.listRemote.remove(drawPath.timeCreated)
        updateListDrawPath(listOf(drawPath))
        setData(currentData.copy())
    }, removeData = { drawPath ->
        currentData.listRemote.add(drawPath.timeCreated)
        updateListDrawPath(listOf(drawPath))
        setData(currentData.copy())
    }, updateView = update)

    private val drawText = DrawText(context, standardWidth, standardHeight, {
        updatelistText(it)
    }, removeTextData = { text ->
        currentData.listRemote.add(text.timeCreated)
        updatelistText(listOf(text))
        setData(currentData.copy())
    }, addTextData = { text ->
        currentData.listRemote.remove(text.timeCreated)
        updatelistText(listOf(text))
        setData(currentData.copy())
    }, update)

    fun setViewSize(width: Int, height: Int) {
        viewWidth = width
        viewHeight = height
        updateMatrix(width, height)
    }

    private fun updateMatrix(width: Int, height: Int) {
        val scale = width / standardWidth
        val ty = (height - scale * standardHeight) / 2f
        matrix.setScale(scale, scale)
        matrix.postTranslate(0f, ty)
        matrix.invert(interMatrix)
    }

    fun addSticker(pathImage: String) {
        drawText.addText(pathImage)
    }

    fun isErase() = drawCanvas.isErase()

    private fun updatelistText(
        listText: List<TextData>
    ) {
        val copyList = currentData.listText.toList()
        currentData.timeUpdate = System.currentTimeMillis()
        currentData.listText.clear()
        currentData.listText.addAll(
            getlistTextValid(
                currentData.lastTimeClearPath, currentData.listRemote, copyList + listText
            )
        )
        updateDataListener?.updateData(currentData)
    }

    private fun updateListDrawPath(listPath: List<DrawPath> = listOf()) {
        val copyList = currentData.listPath.toList()
        currentData.timeUpdate = System.currentTimeMillis()
        currentData.listPath.clear()
        currentData.listPath.addAll(
            getListPathValid(
                currentData.lastTimeClearPath, currentData.listRemote, copyList + listPath
            )
        )
        updateDataListener?.updateData(currentData)
    }

    fun setData(data: Data) {
        handler.post {
            setData(data, false)
        }
    }

    fun export(data: Data, width: Int, height: Int, onSuccess: (Bitmap) -> Unit) {
        var bitmapExport: Bitmap? = null
        var scale: Float = 1f
        while (bitmapExport == null && scale > 0.1f) {
            runCatching {
                bitmapExport = Bitmap.createBitmap(
                    (width * scale).toInt(), (height * scale).toInt(), Bitmap.Config.ARGB_8888
                )
            }
            scale *= 0.9f
        }
        setViewSize(width, height)
        CoroutineScope(Dispatchers.Default).launch {
            setData(data, true)
            bitmapExport?.let {
                Canvas(it).apply {
                    draw(this)
                }
            }
            withContext(Dispatchers.Main) {
                bitmapExport?.let(onSuccess)
            }
        }

    }

    fun setTypeDraw(typeDraw: TypeDraw) {
        currentTypeDraw = typeDraw
        drawCanvas.setEraseMode(typeDraw == TypeDraw.ERASER)
        if (typeDraw != TypeDraw.TEXT) {
            drawText.setCurrentText(-1)
            update.invoke()
        }
    }

    fun setBrushSize(size: Float) {
        drawCanvas.setSizePath(size)
    }

    fun setBrushColor(color: Int) {
        drawCanvas.setColorPath(color)
    }

    private fun setData(data: Data, isExport: Boolean) {
        val copyData = currentData.copy()
        val lastTimeClearPath: Long = max(currentData.lastTimeClearPath, data.lastTimeClearPath)
        currentData.lastTimeClearPath = lastTimeClearPath

        currentData.listRemote.clear()
        currentData.listRemote.addAll(
            getListRemoteSticker(
                currentData.lastTimeClearPath, copyData.listRemote + data.listRemote
            )
        )

        currentData.listPath.clear()
        currentData.listPath.addAll(
            getListPathValid(
                lastTimeClearPath, data.listRemote, data.listPath + copyData.listPath
            )
        )

        currentData.listText.clear()
        currentData.listText.addAll(
            getlistTextValid(
                data.lastTimeClearPath, data.listRemote, data.listText + copyData.listText
            )
        )
        drawCanvas.setData(currentData.listPath)
        drawText.setData(currentData.listText, isExport)
    }

    private fun getListRemoteSticker(
        lastTimeClearAll: Long, listRemoteSticker: List<Long>
    ): List<Long> {
        val mapCheckRemoteSticker: HashMap<Long, Boolean> = hashMapOf()
        val listRemoteNew: MutableList<Long> = mutableListOf()
        listRemoteSticker.forEach {
            if (it > lastTimeClearAll && mapCheckRemoteSticker[it] != true && checkLifetimeRemove(
                    it, listRemoteSticker.size
                )
            ) {
                mapCheckRemoteSticker[it] = true
                listRemoteNew.add(it)
            }
        }
        return listRemoteNew
    }

    private fun getlistTextValid(
        lastTimeClearAll: Long, listRemoteSticker: List<Long>, listText: List<TextData>
    ): List<TextData> {
        val listTextNew: MutableList<TextData> = mutableListOf()
        val mapCheckAddSticker: HashMap<Long, Boolean> = hashMapOf()
        val mapCheckRemoteSticker: HashMap<Long, Boolean> = hashMapOf()
        listRemoteSticker.forEach {
            mapCheckRemoteSticker[it] = true
        }
        listText.forEach {
            if (it.timeCreated > lastTimeClearAll && mapCheckRemoteSticker[it.timeCreated] != true && mapCheckAddSticker[it.timeCreated] != true && checkLifetime(
                    it.timeCreated, listText.size
                )
            ) {
                mapCheckAddSticker[it.timeCreated] = true
                listTextNew.add(it)
            }
        }
        return listTextNew
    }

    private fun getListPathValid(
        lastTimeClearPath: Long, listRemoteSticker: List<Long>, listPath: List<DrawPath>
    ): List<DrawPath> {
        val listPathNew: MutableList<DrawPath> = mutableListOf()
        val mapCheckAddPath: HashMap<Long, Boolean> = hashMapOf()
        val mapCheckRemoteSticker: HashMap<Long, Boolean> = hashMapOf()
        listRemoteSticker.forEach {
            mapCheckRemoteSticker[it] = true
        }
        listPath.forEach {
            if (it.timeCreated > lastTimeClearPath && mapCheckRemoteSticker[it.timeCreated] != true && mapCheckAddPath[it.timeCreated] != true && checkLifetime(
                    it.timeCreated, listPath.size
                )
            ) {
                mapCheckAddPath[it.timeCreated] = true
                listPathNew.add(it)
            }
        }
        listPathNew.sortBy { it.timeCreated }
        return listPathNew
    }

    private fun checkLifetimeRemove(time: Long, size: Int): Boolean {
        return !(time < System.currentTimeMillis() - SAVED_LIFETIME && size > SAVED_COUNT_LIST_REMOVE)
    }

    private fun checkLifetime(time: Long, size: Int): Boolean {
        return !(time < System.currentTimeMillis() - SAVED_LIFETIME && size > SAVED_COUNT)
    }

    fun draw(canvas: Canvas) {
        val time = System.currentTimeMillis()
        canvas.save()
        canvas.setMatrix(matrix)
        drawCanvas.draw(canvas)
        drawText.draw(canvas)
        canvas.restore()

    }

    fun draw2(canvas: Canvas) {
        canvas.save()
        canvas.setMatrix(matrix)
        drawCanvas.draw(canvas)
        canvas.restore()
    }

    fun touch(event: MotionEvent) {
        val touch: FloatArray = floatArrayOf(event.x, event.y)
        interMatrix.mapPoints(touch)
        if (event.action == MotionEvent.ACTION_DOWN) {
            updateDataListener?.isTouchDown(true)
            isTouchDownSticker = drawText.touch(
                touch[0], touch[1], event.action, event.eventTime - event.downTime
            )
            if (isTouchDownSticker) {
                updateDataListener?.updateTypeDraw(TypeDraw.TEXT)
            } else {
                if (currentTypeDraw != TypeDraw.ERASER) {
                    updateDataListener?.updateTypeDraw(TypeDraw.BRUSH)
                }
            }
        } else if (isTouchDownSticker) {
            drawText.touch(
                touch[0], touch[1], event.action, event.eventTime - event.downTime
            )
        }
        if (!isTouchDownSticker) {
            drawCanvas.touch(touch[0], touch[1], event.action)
        }
        if (event.action == MotionEvent.ACTION_UP) {
            isTouchDownSticker = false
            updateDataListener?.isTouchDown(false)
        }

    }

    fun isActiveUndo(): Boolean =
        (drawCanvas.checkTimeUndo() > 0 || drawText.checkTimeUndo() > 0)

    fun isActiveRedo(): Boolean =
        (drawCanvas.checkTimeRedo() > 0 || drawText.checkTimeRedo() > 0)

    fun undo() {
        if (drawCanvas.checkTimeUndo() > drawText.checkTimeUndo()) {
            drawCanvas.undo()
        } else {
            drawText.undo()
        }
        update.invoke()
    }

    fun redo() {
        if (drawCanvas.checkTimeRedo() > drawText.checkTimeRedo()) {
            drawCanvas.redo()
        } else {
            drawText.redo()
        }
        update.invoke()
    }

    fun clearAll() {
        val newData = currentData.copy()
        newData.lastTimeClearPath = System.currentTimeMillis()
        setData(newData, false)
        drawText.setCurrentText(-1)
        drawText.clearUndoRedo()
        drawCanvas.clearUndoRedo()
        updateDataListener?.updateData(currentData)
    }

    companion object {
        const val SAVED_LIFETIME: Long = 2592000000
        const val SAVED_COUNT: Long = 500
        const val SAVED_COUNT_LIST_REMOVE: Long = 10000
    }
}