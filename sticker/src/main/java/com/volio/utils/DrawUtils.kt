package com.volio.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Picture
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.util.Log
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import com.volio.draw.DrawCanvas
import com.volio.model.Data
import com.volio.model.TypeDraw
import com.volio.model.draw.DrawPath
import com.volio.model.sticker.StickerData
import com.volio.model.text.TextData
import com.volio.sticker.DrawSticker
import com.volio.sticker.StickerImage
import com.volio.text.DrawText
import com.volio.text.TextStyleDrawing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

class DrawUtils(
    private val context: Context, private val updateText:(TextData) -> Unit = {}, private val stateImageLoad: (Boolean) -> Unit ,private val update: () -> Unit = {}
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
    private var isTouchDownSticker: Boolean = false
    private var isTouchDownText: Boolean = false
    private var currentTypeDraw = TypeDraw.BRUSH

    // Scale
    private var scaleFactor = 1f
    private var isFirstDraw: Boolean = true
    private var canvasX = 0f
    private var canvasY = 0f
    private var initX = 0f
    private var initY = 0f
    private var dragging = false
    private var detector: ScaleGestureDetector = ScaleGestureDetector(context, ScaleListener())

    private val drawCanvas = DrawCanvas(updateListPath = {
        updateListDrawPath(it)
    }, addDrawPath = { drawPath ->
        currentData.listRemote?.remove(drawPath.timeCreated)
        updateListDrawPath(listOf(drawPath))
        setData(currentData.copy())
    }, removeData = { drawPath ->
        currentData.listRemote?.add(drawPath.timeCreated)
        updateListDrawPath(listOf(drawPath))
        setData(currentData.copy())
    }, updateView = update)

    private val drawSticker = DrawSticker(context, standardWidth, standardHeight, {
        updateListSticker(it)
    }, removeStickerData = { sticker ->
        currentData.listRemote?.add(sticker.timeCreated)
        updateListSticker(listOf(sticker))
        setData(currentData.copy())
    }, addStickerData = { sticker ->
        currentData.listRemote?.remove(sticker.timeCreated)
        updateListSticker(listOf(sticker))
        setData(currentData.copy())
    }, stateImageLoad = { b ->
        stateImageLoad.invoke(b)
    }, update)

    private val drawText = DrawText(context, standardWidth, standardHeight, {
        updateListText(it)
    }, removeTextData = { textData ->
        currentData.listRemote?.add(textData.timeCreated)
        updateListText(listOf(textData))
        setData(currentData.copy())
    }, addTextData = { textData ->
        currentData.listRemote?.remove(textData.timeCreated)
        updateListText(listOf(textData))
        setData(currentData.copy())
    }, { textData ->
        updateText(textData)
    } , update)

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
        drawCanvas.setMatrix(matrix)
    }

    fun addSticker(pathImage: String, isBase64: Boolean) {
        drawSticker.addSticker(pathImage, isBase64)
    }

    fun addText(text: TextData) {
        drawText.addText(text)
    }

    fun isErase() = drawCanvas.isErase()

    fun updateFirst(data: Data){
        updateDataListener?.updateData(data)
    }

    private fun updateListSticker(
        listSticker: List<StickerData>
    ) {
        val copyList = currentData.listSticker?.toList() ?: arrayListOf()
        currentData.timeUpdate = TrueTimerUtils.currentTimeMillis()
        currentData.listSticker?.clear()
        currentData.listSticker?.addAll(
            getListStickerValid(
                currentData.lastTimeClearPath, currentData.listRemote, copyList + listSticker
            )
        )
        updateDataListener?.updateData(currentData)
    }

    private fun updateListText(
        listText: List<TextData>
    ) {
        val copyList = currentData.listText?.toList() ?: arrayListOf()
        currentData.timeUpdate = TrueTimerUtils.currentTimeMillis()
        currentData.listText?.clear()
        currentData.listText?.addAll(
            getListTextValid(
                currentData.lastTimeClearPath, currentData.listRemote, copyList + listText
            )
        )
        updateDataListener?.updateData(currentData)
    }

    private fun updateListDrawPath(listPath: List<DrawPath> = listOf()) {
        val copyList = currentData.listPath?.toList() ?: arrayListOf()
        currentData.timeUpdate = TrueTimerUtils.currentTimeMillis()
        currentData.listPath?.clear()
        currentData.listPath?.addAll(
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

    fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int){
        val scaleW = standardWidth / w
        val scaleH = standardHeight / h
        drawCanvas.onSizeChanged((w * scaleW).toInt(), (h * scaleH).toInt(), oldw, oldh)
    }

    fun export(data: Data, width: Int, height: Int, onSuccess: (Bitmap) -> Unit) {
        val scaleW = standardWidth / width
        val scaleH = standardHeight / height
        drawCanvas.onSizeChanged((width * scaleW).toInt(), (height * scaleH).toInt(), width, height)
        var bitmapExport: Bitmap? = null
        var scale = 1f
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
        drawCanvas.setMode(typeDraw)
        if (typeDraw != TypeDraw.STICKER){
            drawSticker.setCurrentSticker(-1)
            update.invoke()
        }
        if (typeDraw != TypeDraw.TEXT){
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

    fun setNeonColor(color: Int){
        drawCanvas.setColorNeonPath(color)
    }
    fun setPenOpacityColor(color: Int){
        drawCanvas.setColorPenOpacity(color)
    }

    private fun setData(data: Data, isExport: Boolean) {
        val copyData = currentData.copy()
        val lastTimeClearPath: Long = max(currentData.lastTimeClearPath ?: 0, data.lastTimeClearPath ?: 0)
        currentData.lastTimeClearPath = lastTimeClearPath

        currentData.listRemote?.clear()
        currentData.listRemote?.addAll(
            getListRemoteSticker(
                currentData.lastTimeClearPath ?: 0, (copyData.listRemote ?: arrayListOf()) + (data.listRemote ?: arrayListOf())
            )
        )
        // update list path
        currentData.listPath?.clear()
        currentData.listPath?.addAll(
            getListPathValid(
                lastTimeClearPath, data.listRemote, (data.listPath?: arrayListOf())  + (copyData.listPath ?: arrayListOf())
            )
        )
        // update list sticker
        currentData.listSticker?.clear()
        currentData.listSticker?.addAll(
            getListStickerValid(
                data.lastTimeClearPath, data.listRemote, (data.listSticker ?: arrayListOf()) + (copyData.listSticker ?: arrayListOf())
            )
        )
        // Update list text
        currentData.listText?.clear()
        currentData.listText?.addAll(
            getListTextValid(
                data.lastTimeClearPath, data.listRemote, (data.listText ?: arrayListOf()) + (copyData.listText ?: arrayListOf())
            )
        )
        drawCanvas.setData(currentData.listPath)
        drawSticker.setData(currentData.listSticker, isExport)
        drawText.setData(currentData.listText, isExport)
        addEntity()
        update.invoke()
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

    private fun getListStickerValid(
        lastTimeClearAll: Long?, listRemoteSticker: List<Long>?, listSticker: List<StickerData>?
    ): List<StickerData> {
        val listStickerNew: MutableList<StickerData> = mutableListOf()
        val mapCheckAddSticker: HashMap<Long, Boolean> = hashMapOf()
        val mapCheckRemoteSticker: HashMap<Long, Boolean> = hashMapOf()
        listRemoteSticker?.forEach {
            mapCheckRemoteSticker[it] = true
        }
        listSticker?.forEach {
            if (it.timeCreated > (lastTimeClearAll ?: 0) && mapCheckRemoteSticker[it.timeCreated] != true && mapCheckAddSticker[it.timeCreated] != true && checkLifetime(
                    it.timeCreated, listSticker.size
                )
            ) {
                mapCheckAddSticker[it.timeCreated] = true
                listStickerNew.add(it)
            }
        }
        return listStickerNew
    }

    private fun getListTextValid(
        lastTimeClearAll: Long?, listRemoteText: List<Long>?, listText: List<TextData>?
    ): List<TextData> {
        val listTextNew: MutableList<TextData> = mutableListOf()
        val mapCheckAddText: HashMap<Long, Boolean> = hashMapOf()
        val mapCheckRemoteText: HashMap<Long, Boolean> = hashMapOf()
        listRemoteText?.forEach {
            mapCheckRemoteText[it] = true
        }
        listText?.forEach {
            if (it.timeCreated > (lastTimeClearAll ?: 0) && mapCheckRemoteText[it.timeCreated] != true && mapCheckAddText[it.timeCreated] != true && checkLifetime(
                    it.timeCreated, listText.size
                )
            ) {
                mapCheckAddText[it.timeCreated] = true
                listTextNew.add(it)
            }
        }
        return listTextNew
    }

    private fun getListPathValid(
        lastTimeClearPath: Long?, listRemoteSticker: List<Long>?, listPath: List<DrawPath>?
    ): List<DrawPath> {
        val listPathNew: MutableList<DrawPath> = mutableListOf()
        val mapCheckAddPath: HashMap<Long, Boolean> = hashMapOf()
        val mapCheckRemoteSticker: HashMap<Long, Boolean> = hashMapOf()
        listRemoteSticker?.forEach {
            mapCheckRemoteSticker[it] = true
        }
        listPath?.forEach {
            if (it.timeCreated > (lastTimeClearPath ?: 0) &&
                mapCheckRemoteSticker[it.timeCreated] != true &&
                mapCheckAddPath[it.timeCreated] != true &&
                checkLifetime(it.timeCreated, listPath.size
                )) {
                mapCheckAddPath[it.timeCreated] = true
                listPathNew.add(it)
            }
        }
        listPathNew.sortBy { it.timeCreated }
        Log.d("vvvset", "1: ${listPathNew.size}")
        return listPathNew
    }

    private fun checkLifetimeRemove(time: Long, size: Int): Boolean {
        return !(time < TrueTimerUtils.currentTimeMillis() - SAVED_LIFETIME && size > SAVED_COUNT_LIST_REMOVE)
    }

    private fun checkLifetime(time: Long, size: Int): Boolean {
        return !(time < TrueTimerUtils.currentTimeMillis() - SAVED_LIFETIME && size > SAVED_COUNT)
    }
    private val mListData :MutableList<Any> = mutableListOf()

    fun draw(canvas: Canvas) {
        val time = TrueTimerUtils.currentTimeMillis()

        canvas.save()
//        if (isFirstDraw){
//            canvasX = canvas.width / 2f
//            canvasY = canvas.height / 2f
//            isFirstDraw = false
//        }
        canvas.setMatrix(matrix)
//        canvas.scale(scaleFactor, scaleFactor)
//        canvas.translate(canvasX, canvasY)
        drawCanvas.draw(canvas)
        mListData.forEach {
            if (it is StickerImage) it.draw(canvas)
            if (it is TextStyleDrawing) it.draw(canvas)
        }
        drawSticker.draw(canvas)
        drawText.draw(canvas)
        canvas.restore()
        Log.d("wwwww", "draw2: ${TrueTimerUtils.currentTimeMillis() - time}")
    }

    fun draw2(canvas: Canvas) {
        canvas.save()
        canvas.setMatrix(matrix)
        drawCanvas.draw(canvas)
        canvas.restore()
    }

    fun touch(event: MotionEvent) {
        val touch: FloatArray = floatArrayOf(event.x, event.y)
//        if (event.pointerCount > 1){
//            scaleWithTouch(event)
//        }else{
            interMatrix.mapPoints(touch)
            if (event.action == MotionEvent.ACTION_DOWN) {
                updateDataListener?.isTouchDown(true)
                isTouchDownText = drawText.touch(touch[0], touch[1], event.action, event.eventTime - event.downTime)
                isTouchDownSticker = drawSticker.touch(touch[0], touch[1], event.action, event.eventTime - event.downTime)
                updateDataListener?.updateTypeDraw(currentTypeDraw)
                addEntity()
            }else if (isTouchDownText){
                updateDataListener?.updateTypeDraw(TypeDraw.TEXT)
                drawText.touch(
                    touch[0], touch[1], event.action, event.eventTime - event.downTime
                )
                drawSticker.setDrawController(false)
            } else if (isTouchDownSticker) {
                updateDataListener?.updateTypeDraw(TypeDraw.STICKER)
                drawSticker.touch(
                    touch[0], touch[1], event.action, event.eventTime - event.downTime
                )
                drawText.setDrawController(false)
            }
            if (!isTouchDownSticker && !isTouchDownText) {
                drawCanvas.touch(touch[0], touch[1], event, event.action)
            }
            if (event.action == MotionEvent.ACTION_UP){
                isTouchDownSticker = false
                isTouchDownText = false
                updateDataListener?.isTouchDown(false)
            }
//        }
    }

    fun setStatusDrawTextController(boolean: Boolean){
        drawText.setDrawController(boolean)
    }
    fun setStatusDrawStickerController(boolean: Boolean){
        drawSticker.setDrawController(boolean)
    }

    private fun addEntity() {
        mListData.clear()
        mListData.addAll(drawSticker.getListSticker())
        mListData.addAll(drawText.getListText())
        mListData.sortBy { if (it is StickerImage) it.data.timeUpdate else if (it is TextStyleDrawing) it.textData.timeUpdated  else 0 }
    }

    fun isActiveUndo(): Boolean =
        (drawCanvas.checkTimeUndo() > 0 || drawSticker.checkTimeUndo() > 0 || drawText.checkTimeUndo() > 0)

    fun isActiveRedo(): Boolean =
        (drawCanvas.checkTimeRedo() > 0 || drawSticker.checkTimeRedo() > 0 || drawText.checkTimeRedo() > 0)

    fun undo() {
        if (drawCanvas.checkTimeUndo() > drawSticker.checkTimeUndo() && drawCanvas.checkTimeUndo() > drawText.checkTimeUndo()) {
            drawCanvas.undo()
        } else if (drawSticker.checkTimeUndo() > drawCanvas.checkTimeUndo() && drawSticker.checkTimeUndo() > drawText.checkTimeUndo()){
            drawSticker.undo()
        } else if (drawText.checkTimeUndo() > drawCanvas.checkTimeUndo() && drawText.checkTimeUndo() > drawSticker.checkTimeUndo()) {
            drawText.undo()
        }
        update.invoke()
    }

    fun redo() {
        if (drawCanvas.checkTimeRedo() > drawSticker.checkTimeRedo() && drawCanvas.checkTimeRedo() > drawText.checkTimeRedo()) {
            drawCanvas.redo()
        } else if(drawSticker.checkTimeRedo() > drawCanvas.checkTimeRedo() && drawSticker.checkTimeRedo() > drawText.checkTimeRedo()) {
            drawSticker.redo()
        } else if (drawText.checkTimeRedo() > drawCanvas.checkTimeRedo() && drawText.checkTimeRedo() > drawSticker.checkTimeRedo()) {
            drawText.redo()
        }
        update.invoke()
    }

    fun clearAll() {
        val newData = currentData.copy()
        newData.lastTimeClearPath = TrueTimerUtils.currentTimeMillis()
        setData(newData, false)
        drawSticker.setCurrentSticker(-1)
        drawSticker.clearUndoRedo()
        drawCanvas.clearUndoRedo()
        drawText.clearUndoRedo()
        updateDataListener?.updateData(currentData)
    }

    fun clearSticker(){
        drawSticker.setCurrentSticker(-1)
        drawSticker.clearUndoRedo()
    }
    fun clearText(){
        drawText.setCurrentText(-1)
        drawText.clearUndoRedo()
    }

    companion object {
        const val SAVED_LIFETIME: Long = 2592000000
        const val SAVED_COUNT: Long = 500
        const val MIN_ZOOM: Float = 0.1f
        const val MAX_ZOOM: Float = 10f
        const val SAVED_COUNT_LIST_REMOVE: Long = 10000
    }


    private fun scaleWithTouch(event: MotionEvent){
        val x = event.x
        val y = event.y
        when(event.action and MotionEvent.ACTION_MASK){
            MotionEvent.ACTION_DOWN -> {
                dragging = true
                initX = x
                initY = y
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = x - initX
                val dy = y - initY
                if (dragging){
                    canvasX += dx / scaleFactor
                    canvasY += dy / scaleFactor
                    update()
                    initX = x
                    initY = y
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                initX = x
                initY = y
            }
            MotionEvent.ACTION_UP -> {
                dragging = false
            }
        }
        Log.d("TOUCHEVENT", "x: $x, y: $y,\ninitX: $initX, initY: $initY,\n" +
                "canvasX: $canvasX, canvasY: $canvasY,\nwidth: $, height: $\n" +
                "focusX: ${detector.focusX}, focusY: ${detector.focusY}")
        detector.onTouchEvent(event)
    }


    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            scaleFactor *= detector.scaleFactor
            Log.d("TAGGGGG", "onScale: ${ scaleFactor}")
            scaleFactor = MIN_ZOOM.coerceAtLeast(scaleFactor.coerceAtMost(MAX_ZOOM))
            update()
            return true
        }
    }
}