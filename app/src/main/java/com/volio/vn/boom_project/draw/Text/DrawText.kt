package com.volio.vn.boom_project.draw.Text

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import com.bumptech.glide.Glide
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.draw.model.text.TextData
import com.volio.vn.boom_project.draw.utils.MetricsUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DrawText(
    private val context: Context,
    private val standardWidth: Float,
    private val standardHeight: Float,
    private val updatelistText: (List<TextData>) -> Unit,
    private val removeTextData: (TextData) -> Unit,
    private val addTextData: (TextData) -> Unit,
    private val updateView: () -> Unit
) {
    private enum class TypeUndoRedo { UPDATE, ADD, REMOVE }
    private data class UndoRedoText(
        val typeUndoRedo: TypeUndoRedo,
        val nextData: TextData,
        val preData: TextData
    )

    private val handle = Handler(Looper.getMainLooper())
    private val listText: MutableList<TextDrawData> = mutableListOf()
    private val currentListTextData: MutableList<TextData> = mutableListOf()
    private var currentText: TextDrawData? = null
    private var isTouchDownText: Boolean = false
    private var isDrawControl: Boolean = false

    private val listUndo: ArrayDeque<UndoRedoText> = ArrayDeque()
    private val listRedo: ArrayDeque<UndoRedoText> = ArrayDeque()

    private var bitmapRotate: Bitmap? = null
    private var bitmapResize: Bitmap? = null
    private var bitmapDelete: Bitmap? = null

    private val sizeControlIcon = MetricsUtil.convertDpToPixel(24f, context).toInt()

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
            withContext(Dispatchers.Main) {
                updateView.invoke()
            }
        }
    }

    fun setData(textData: MutableList<TextData>, isExport: Boolean) {
        isDrawControl = !isExport
        val listTextNew: MutableList<TextDrawData> = mutableListOf()
        textData.sortBy { it.timeUpdate }
        textData.forEach {
            var text = getTextByTextData(it)
            if (text == null) {
                text = TextDrawData(
                    context,
                    isExport,
                    it.copy(),
                    removeData = { textData ->
                        currentText = null
                        listUndo.add(
                            UndoRedoText(
                                TypeUndoRedo.REMOVE,
                                textData.copy(),
                                textData.copy()
                            )
                        )
                        listRedo.clear()
                        removeTextData.invoke(textData)
                    },
                    updateData = { textData ->
                        listRedo.clear()
                        updateData(textData)
                    },
                    updateView
                )
                text.setViewSize(standardWidth, standardHeight)
            } else if (it.timeUpdate > text.data.timeUpdate) {
                text.updateData(it, false)
            }
            listTextNew.add(text)
        }
        listText.clear()
        listText.addAll(listTextNew)
        currentListTextData.clear()
        currentListTextData.addAll(textData)
        updateView.invoke()
    }

    fun setCurrentText(timeCreated: Long) {
        currentText = listText.find { it.data.timeCreated == timeCreated }
    }

    private fun updateData(textData: TextData) {
        val text = currentListTextData.find { it.timeCreated == textData.timeCreated }
        if (text != null) {
            listUndo.add(
                UndoRedoText(
                    TypeUndoRedo.UPDATE,
                    nextData = textData.copy(),
                    preData = text.copy()
                )
            )
            text.setData(textData)
            updatelistText.invoke(currentListTextData)
        }
    }


    private fun getTextByTextData(textData: TextData): TextDrawData? {
        listText.forEach {
            if (it.data.timeCreated == textData.timeCreated) return it
        }
        return null
    }

    fun draw(canvas: Canvas) {
        listText.forEach {
            it.draw(canvas)
        }
        if (isDrawControl) {
            drawController(canvas)
        }
    }

    private val paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val dashSize = MetricsUtil.convertDpToPixel(6f, context)
        val strokeWidthSize = MetricsUtil.convertDpToPixel(2f, context)
        style = Paint.Style.STROKE
        color = Color.WHITE
        strokeWidth = strokeWidthSize
        pathEffect = DashPathEffect(floatArrayOf(dashSize, dashSize, dashSize, dashSize), 0f)
    }
    private val pathLine = Path()
    private fun drawController(canvas: Canvas) {
        pathLine.reset()
        currentText?.let {
            val border = it.getBorder()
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

            canvas.restore()
        }
    }

    fun touch(x: Float, y: Float, action: Int, eventTime: Long): Boolean {
        val isCurrentTouch = currentText?.touch(x, y, action, eventTime)
        if (action == MotionEvent.ACTION_DOWN) {
            if (findText(x, y) != null) isTouchDownText = true
            if (isCurrentTouch != true && !isTouchDownText) {
                currentText = null
            } else {
                isDrawControl = true
            }
        }
        if (action == MotionEvent.ACTION_UP) {
            if (eventTime < 150 && isCurrentTouch != true) {
                currentText = findText(x, y)
                val dataText = currentListTextData.find {
                    it.timeCreated == currentText?.data?.timeCreated
                }
                currentText?.let {
                    listText.remove(it)
                    listText.add(it)
                }
                if (dataText != null) {
                    dataText.timeUpdate = System.currentTimeMillis()
                    updatelistText.invoke(currentListTextData)
                }
            }
            isTouchDownText = false
        }
        updateView.invoke()
        return isCurrentTouch == true || isTouchDownText
    }

    private fun findText(x: Float, y: Float): TextDrawData? {
        for (index in listText.size - 1 downTo 0) {
            val text = listText[index]
            if (text.checkTouchText(x, y)) return text
        }
        return null
    }

    fun addText(text: String) {
        val textData = TextData(
            timeCreated = System.currentTimeMillis(),
            timeUpdate = System.currentTimeMillis(),
            text = text
        )
        addTextData.invoke(textData.copy())
        listUndo.add(UndoRedoText(TypeUndoRedo.ADD, textData.copy(), textData.copy()))
        listRedo.clear()
        handle.postDelayed({
            currentText = listText.find { it.data.timeCreated == textData.timeCreated }
            updateView.invoke()
        }, 50)
    }

    fun checkTimeUndo(): Long {
        return listUndo.lastOrNull()?.nextData?.timeUpdate ?: 0
    }

    fun checkTimeRedo(): Long {
        return listRedo.lastOrNull()?.nextData?.timeUpdate ?: 0
    }

    fun undo() {
        val textUndoRedo = listUndo.removeLastOrNull()
        if (textUndoRedo != null) {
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
                    listText.find { it.data.timeCreated == textUndoRedo.preData.timeCreated }
                        ?.updateData(textUndoRedo.preData)
                    currentListTextData.find { it.timeCreated == textUndoRedo.preData.timeCreated }
                        ?.setData(textUndoRedo.preData)
                    updatelistText.invoke(currentListTextData)

                }
            }
        }
    }

    fun redo() {
        val textUndoRedo = listRedo.removeLastOrNull()
        if (textUndoRedo != null) {
            listUndo.add(textUndoRedo)
            when (textUndoRedo.typeUndoRedo) {
                TypeUndoRedo.REMOVE -> {
                    currentListTextData.removeIf { it.timeCreated == textUndoRedo.nextData.timeCreated }
                    removeTextData.invoke(textUndoRedo.nextData)
                }

                TypeUndoRedo.ADD -> {
                    currentListTextData.add(textUndoRedo.nextData.copy())
                    addTextData.invoke(textUndoRedo.nextData)
                }

                TypeUndoRedo.UPDATE -> {
                    listText.find { it.data.timeCreated == textUndoRedo.nextData.timeCreated }
                        ?.updateData(textUndoRedo.nextData)
                    currentListTextData.find { it.timeCreated == textUndoRedo.nextData.timeCreated }
                        ?.setData(textUndoRedo.nextData)
                    updatelistText.invoke(currentListTextData)

                }
            }
        }
    }

    fun clearUndoRedo() {
        listUndo.clear()
        listRedo.clear()
    }

}