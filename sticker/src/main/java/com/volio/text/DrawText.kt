package com.volio.text

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MotionEvent
import androidx.lifecycle.MutableLiveData
import com.bumptech.glide.Glide
import com.volio.model.TypeStyleText
import com.volio.model.sticker.StickerData
import com.volio.model.text.TextData
import com.volio.sticker.DrawSticker
import com.volio.sticker.R
import com.volio.sticker.StickerImage
import com.volio.utils.MetricsUtil
import com.volio.utils.TrueTimerUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DrawText(
    private val context: Context,
    private val standardWidth: Float,
    private val standardHeight: Float,
    private val updateListTextData: (List<TextData>) -> Unit,
    private val removeTextData: (TextData) -> Unit,
    private val addTextData: (TextData) -> Unit,
    private val updateText:(TextData)->Unit,
    private val updateView: () -> Unit
) {
    private enum class TypeUndoRedo { UPDATE, ADD, REMOVE }
    private data class UndoRedoText(
        val typeUndoRedo: TypeUndoRedo,
        val nextData: TextData,
        val preData: TextData
    )

    private var bitmapRotate: Bitmap? = null
    private var bitmapResize: Bitmap? = null
    private var bitmapDelete: Bitmap? = null
    private var bitmapEdit: Bitmap? = null

    private val handle = Handler(Looper.getMainLooper())
    private var currentTextStyleDrawing: TextStyleDrawing? = null
    private val listText: MutableList<TextStyleDrawing> = mutableListOf()
    private val currentListTextData: MutableList<TextData> = mutableListOf()
    private var isTouchDownToText: Boolean = false
    private var isDrawControl: Boolean = true

    private val listUndo: ArrayDeque<UndoRedoText> = ArrayDeque()
    private val listRedo: ArrayDeque<UndoRedoText> = ArrayDeque()

    private val sizeControlIcon = MetricsUtil.convertDpToPixel(30f, context).toInt()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            bitmapRotate =
                Glide.with(context).asBitmap().load(R.drawable.btn_roate).override(sizeControlIcon)
                    .submit().get()
            bitmapResize =
                Glide.with(context).asBitmap().load(R.drawable.btn_resize).override(sizeControlIcon)
                    .submit().get()
            bitmapDelete =
                Glide.with(context).asBitmap().load(R.drawable.btn_close).override(sizeControlIcon)
                    .submit().get()
            bitmapEdit =
                Glide.with(context).asBitmap().load(R.drawable.btn_edit).override(sizeControlIcon)
                    .submit().get()
            withContext(Dispatchers.Main) {
                updateView.invoke()
            }
        }
    }

    fun setDrawController(boolean: Boolean){
        isDrawControl = boolean
    }

    fun setData(listTextData: MutableList<TextData>?, isExport: Boolean){
        listTextData?.sortBy { it.timeCreated }
        val listStickerNew: MutableList<TextStyleDrawing> = mutableListOf()
        listTextData?.forEach {
            var textStyle = getTextByTextData(it)
            if (textStyle == null){
                textStyle = TextStyleDrawing(
                    context, it.copy(timeUpdated = it.timeCreated),
                    removeData = { textData ->
                        currentTextStyleDrawing = null
                        listUndo.add(UndoRedoText(TypeUndoRedo.REMOVE, textData.copy(), textData.copy()))
                        listRedo.clear()
                        removeTextData.invoke(textData)
                    },
                    updateData = { textData ->
                        listRedo.clear()
                        updateData(textData)
                    },
                    updateEditText = { textData ->
                        updateText(textData)
                    },
                    updateView
                )
                textStyle.setViewSize(standardWidth, standardHeight)
            }else if (it.timeUpdated > textStyle.textData.timeCreated){
                textStyle.updateData(it, false)
            }
            listStickerNew.add(textStyle)
        }
        listText.clear()
        listText.addAll(listStickerNew)
        currentListTextData.clear()
        currentListTextData.addAll(listTextData ?: arrayListOf())
        updateView.invoke()
    }

    private fun getTextByTextData(textData: TextData): TextStyleDrawing? {
        listText.forEach {
            if (it.textData.timeCreated == textData.timeCreated) return it
        }
        return null
    }

    private val pathLine = Path()

    private val paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val dashSize = MetricsUtil.convertDpToPixel(6f, context)
        val strokeWidthSize = MetricsUtil.convertDpToPixel(2f, context)
        style = Paint.Style.STROKE
        color = Color.WHITE
        strokeWidth = strokeWidthSize
        pathEffect = DashPathEffect(floatArrayOf(dashSize, dashSize, dashSize, dashSize), 0f)
    }
    private fun drawController(canvas: Canvas){
        pathLine.reset()
        currentTextStyleDrawing?.let {
            val border = it.getRectBorder()
            val halfSizeIcon = sizeControlIcon / 2f
            canvas.save()
            it.setMatrix(canvas)
            pathLine.moveTo(border.left, border.top)
            pathLine.lineTo(border.right, border.top)
            pathLine.lineTo(border.right, border.bottom)
            pathLine.lineTo(border.left, border.bottom)
            pathLine.close()
            canvas.drawPath(pathLine, paint)
            bitmapDelete?.let { it1 ->
                canvas.drawBitmap(
                    it1,
                    border.left - halfSizeIcon,
                    border.top - halfSizeIcon,
                    paint
                )
            }
            bitmapRotate?.let { it1 ->
                canvas.drawBitmap(
                    it1,
                    border.right - halfSizeIcon,
                    border.top - halfSizeIcon,
                    paint
                )
            }
            bitmapResize?.let { it1 ->
                canvas.drawBitmap(
                    it1,
                    border.right - halfSizeIcon,
                    border.bottom - halfSizeIcon,
                    paint
                )
            }
            bitmapEdit?.let { it1 ->
                canvas.drawBitmap(
                    it1,
                    border.left - halfSizeIcon,
                    border.bottom - halfSizeIcon,
                    paint
                )
            }
            canvas.restore()
        }
    }

    fun touch(x: Float, y: Float, action: Int, eventTime: Long): Boolean{
        val isTouchCurrent = currentTextStyleDrawing?.touch(x, y, action, eventTime)
        if (action == MotionEvent.ACTION_DOWN){
            if (findText(x, y) != null) isTouchDownToText = true
            if (isTouchCurrent != true && !isTouchDownToText) {
                currentTextStyleDrawing = null
            } else {
                isDrawControl = true
            }
        }
        if (action == MotionEvent.ACTION_UP){
            if (eventTime < 150 && isTouchCurrent != true) {
                currentTextStyleDrawing = findText(x, y)
                val dataText = currentListTextData.find {
                    it.timeCreated == currentTextStyleDrawing?.textData?.timeCreated
                }
                currentTextStyleDrawing?.let {
                    listText.remove(it)
                    listText.add(it)
                }
                if (dataText != null){
                    dataText.timeUpdated = TrueTimerUtils.currentTimeMillis()
                    updateListTextData.invoke(currentListTextData)
                }
            }
            isTouchDownToText = false
        }
        updateView.invoke()
        return isTouchCurrent == true || isTouchDownToText
    }

    private fun findText(x: Float, y: Float): TextStyleDrawing?{
        for (index in listText.size - 1 downTo 0) {
            val text = listText[index]
            if (text.checkTouchText(x, y)) return text
        }
        return null
    }

    fun getListText() = listText

    fun draw(canvas: Canvas){
//        listText.forEach {
//            it.draw(canvas)
//        }
        if (isDrawControl){
            drawController(canvas)
        }
    }

    fun setCurrentText(timeCreated: Long) {
        currentTextStyleDrawing = listText.find { it.textData.timeCreated == timeCreated }
    }

    private fun updateData(textData: TextData) {
        val data = currentListTextData.find { it.timeCreated == textData.timeCreated }
        if (data != null) {
            listUndo.add(
                UndoRedoText(
                    TypeUndoRedo.UPDATE,
                    nextData = textData.copy(),
                    preData = data.copy()
                )
            )
            data.setData(textData)
            updateListTextData.invoke(currentListTextData)
        }
    }

    fun addText(data: TextData) {
        val textData = TextData(
            timeCreated = TrueTimerUtils.currentTimeMillis(),
            timeUpdated = TrueTimerUtils.currentTimeMillis(),
            text = data.text,
            font = data.font,
            textSize = data.textSize,
            color = data.color,
            backgroundColor = data.backgroundColor,
            typeStyleText = data.typeStyleText
        )
        addTextData.invoke(textData.copy())
        listUndo.add(
            UndoRedoText(
                TypeUndoRedo.ADD,
                textData.copy(),
                textData.copy()
            )
        )
        listRedo.clear()
        handle.postDelayed({
            currentTextStyleDrawing = listText.find { it.textData.timeCreated == textData.timeCreated }
            updateView.invoke()
        }, 50)
    }

    fun checkTimeUndo(): Long {
        return listUndo.lastOrNull()?.nextData?.timeUpdated ?: 0
    }

    fun checkTimeRedo(): Long {
        return listRedo.lastOrNull()?.nextData?.timeUpdated ?: 0
    }

    fun undo() {
        val textUndoRedo = listUndo.removeLastOrNull()
        if (textUndoRedo != null) {
            Log.d("vvvset", "undo: ${textUndoRedo.typeUndoRedo}")
            listRedo.add(textUndoRedo)
            when (textUndoRedo.typeUndoRedo) {
                TypeUndoRedo.REMOVE -> {
                    currentListTextData.add(textUndoRedo.preData.copy())
                    addTextData.invoke(textUndoRedo.preData)
                }

                TypeUndoRedo.ADD -> {
                    currentListTextData.removeIf { it.timeCreated == textUndoRedo.preData.timeCreated }
                    removeTextData.invoke(textUndoRedo.preData)
                }

                TypeUndoRedo.UPDATE -> {
                    listText.find { it.textData.timeCreated == textUndoRedo.preData.timeCreated }
                        ?.updateData(textUndoRedo.preData)
                    currentListTextData.find { it.timeCreated == textUndoRedo.preData.timeCreated }
                        ?.setData(textUndoRedo.preData)
                    updateListTextData.invoke(currentListTextData)
                }
            }
        }
    }

    fun redo() {
        val stickerUndoRedo = listRedo.removeLastOrNull()
        if (stickerUndoRedo != null) {
            Log.d(
                "vvvset",
                "redo: ${stickerUndoRedo.typeUndoRedo} ${stickerUndoRedo.nextData.toString()}"
            )
            listUndo.add(stickerUndoRedo)
            when (stickerUndoRedo.typeUndoRedo) {
                TypeUndoRedo.REMOVE -> {
                    currentListTextData.removeIf { it.timeCreated == stickerUndoRedo.nextData.timeCreated }
                    removeTextData.invoke(stickerUndoRedo.nextData)
                }

                TypeUndoRedo.ADD -> {
                    currentListTextData.add(stickerUndoRedo.nextData.copy())
                    addTextData.invoke(stickerUndoRedo.nextData)
                }

                TypeUndoRedo.UPDATE -> {
                    listText.find { it.textData.timeCreated == stickerUndoRedo.nextData.timeCreated }
                        ?.updateData(stickerUndoRedo.nextData)
                    currentListTextData.find { it.timeCreated == stickerUndoRedo.nextData.timeCreated }
                        ?.setData(stickerUndoRedo.nextData)
                    updateListTextData.invoke(currentListTextData)

                }
            }
        }
    }

    fun clearUndoRedo() {
        listUndo.clear()
        listRedo.clear()
    }

}