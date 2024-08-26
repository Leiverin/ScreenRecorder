package com.volio.sticker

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
import com.bumptech.glide.Glide
import com.volio.model.sticker.StickerData
import com.volio.utils.MetricsUtil
import com.volio.utils.TrueTimerUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class DrawSticker(
    private val context: Context,
    private val standardWidth: Float,
    private val standardHeight: Float,
    private val updateListSticker: (List<StickerData>) -> Unit,
    private val removeStickerData: (StickerData) -> Unit,
    private val addStickerData: (StickerData) -> Unit,
    private val stateImageLoad: (Boolean) -> Unit,
    private val updateView: () -> Unit
) {

    private enum class TypeUndoRedo { UPDATE, ADD, REMOVE }
    private data class UndoRedoSticker(
        val typeUndoRedo: TypeUndoRedo,
        val nextData: StickerData,
        val preData: StickerData
    )

    private val handle = Handler(Looper.getMainLooper())
    private val listSticker: MutableList<StickerImage> = mutableListOf()
    private val currentListStickerData: MutableList<StickerData> = mutableListOf()
    private var currentSticker: StickerImage? = null
    private var isTouchDownSticker: Boolean = false
    private var isDrawControl: Boolean = false

    private val listUndo: ArrayDeque<UndoRedoSticker> = ArrayDeque()
    private val listRedo: ArrayDeque<UndoRedoSticker> = ArrayDeque()

    private var bitmapRotate: Bitmap? = null
    private var bitmapResize: Bitmap? = null
    private var bitmapDelete: Bitmap? = null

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
            withContext(Dispatchers.Main) {
                updateView.invoke()
            }
        }
    }

    fun setData(listStickerData: MutableList<StickerData>?, isExport: Boolean) {
        val listStickerNew: MutableList<StickerImage> = mutableListOf()
        listStickerData?.sortBy { it.timeUpdate }
        listStickerData?.forEach {
            var sticker = getStickerByStickerData(it)
            if (sticker == null) {
                sticker = StickerImage(
                    context,
                    isExport,
                    it.copy(timeUpdate = it.timeCreated),
                    removeData = { stickerData ->
                        currentSticker = null
                        listUndo.add(
                            UndoRedoSticker(
                                TypeUndoRedo.REMOVE,
                                stickerData.copy(),
                                stickerData.copy()
                            )
                        )
                        listRedo.clear()
                        removeStickerData.invoke(stickerData)
                    },
                    updateData = { stickerData ->
                        listRedo.clear()
                        updateData(stickerData)
                    },
                    stateImageLoad = { b ->
                        stateImageLoad.invoke(b)
                    },
                    updateView
                )
                sticker.setViewSize(standardWidth, standardHeight)
            } else if (it.timeUpdate > sticker.data.timeUpdate) {
                sticker.updateData(it, false)
            }
            listStickerNew.add(sticker)
        }
        listSticker.clear()
        listSticker.addAll(listStickerNew)
        currentListStickerData.clear()
        currentListStickerData.addAll(listStickerData ?: arrayListOf())
        updateView.invoke()
    }

    fun setCurrentSticker(timeCreated: Long) {
        currentSticker = listSticker.find { it.data.timeCreated == timeCreated }
    }

    private fun updateData(stickerData: StickerData) {
        val sticker = currentListStickerData.find { it.timeCreated == stickerData.timeCreated }
        if (sticker != null) {
            listUndo.add(
                UndoRedoSticker(
                    TypeUndoRedo.UPDATE,
                    nextData = stickerData.copy(),
                    preData = sticker.copy()
                )
            )
            sticker.setData(stickerData)
            updateListSticker.invoke(currentListStickerData)
        }
    }

    private fun getStickerByStickerData(stickerData: StickerData): StickerImage? {
        listSticker.forEach {
            if (it.data.timeCreated == stickerData.timeCreated) return it
        }
        return null
    }

    fun setDrawController(boolean: Boolean){
        isDrawControl = boolean
    }

    fun getListSticker() = listSticker

    fun draw(canvas: Canvas) {
//        listSticker.forEach {
//            it.draw(canvas)
//        }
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
        currentSticker?.let {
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
        val isCurrentTouch = currentSticker?.touch(x, y, action, eventTime)
        if (action == MotionEvent.ACTION_DOWN) {
            if (findSticker(x, y) != null) isTouchDownSticker = true
            if (isCurrentTouch != true && !isTouchDownSticker) {
                currentSticker = null
            } else {
                isDrawControl = true
            }
        }
        if (action == MotionEvent.ACTION_UP) {
            if (eventTime < 150 && isCurrentTouch != true) {
                currentSticker = findSticker(x, y)
                val dataSticker = currentListStickerData.find {
                    it.timeCreated == currentSticker?.data?.timeCreated
                }
                currentSticker?.let {
                    listSticker.remove(it)
                    listSticker.add(it)
                }
                if (dataSticker != null){
                    dataSticker.timeUpdate = TrueTimerUtils.currentTimeMillis()
                    updateListSticker.invoke(currentListStickerData)
                }
            }
            isTouchDownSticker = false
        }
        updateView.invoke()
        return isCurrentTouch == true || isTouchDownSticker
    }

    private fun findSticker(x: Float, y: Float): StickerImage? {
        for (index in listSticker.size - 1 downTo 0) {
            val sticker = listSticker[index]
            if (sticker.checkTouchSticker(x, y)) return sticker
        }
        return null
    }

    fun addSticker(pathImage: String, isBase64: Boolean) {
        val stickerData = StickerData(
            timeCreated = TrueTimerUtils.currentTimeMillis(),
            timeUpdate = TrueTimerUtils.currentTimeMillis(),
            pathImage = pathImage,
            isBase64 = isBase64,
        )
        addStickerData.invoke(stickerData.copy())
        listUndo.add(UndoRedoSticker(TypeUndoRedo.ADD, stickerData.copy(), stickerData.copy()))
        listRedo.clear()
        handle.postDelayed({
            currentSticker = listSticker.find { it.data.timeCreated == stickerData.timeCreated }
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
        val stickerUndoRedo = listUndo.removeLastOrNull()
        if (stickerUndoRedo != null) {
            Log.d("vvvset", "undo: ${stickerUndoRedo.typeUndoRedo}")
            listRedo.add(stickerUndoRedo)
            when (stickerUndoRedo.typeUndoRedo) {

                TypeUndoRedo.REMOVE -> {
                    currentListStickerData.add(stickerUndoRedo.preData.copy())
                    addStickerData.invoke(stickerUndoRedo.preData)
                }

                TypeUndoRedo.ADD -> {
                    currentListStickerData.removeIf { it.timeCreated == stickerUndoRedo.preData.timeCreated }
                    removeStickerData.invoke(stickerUndoRedo.preData)
                }

                TypeUndoRedo.UPDATE -> {
                    listSticker.find { it.data.timeCreated == stickerUndoRedo.preData.timeCreated }
                        ?.updateData(stickerUndoRedo.preData)
                    currentListStickerData.find { it.timeCreated == stickerUndoRedo.preData.timeCreated }
                        ?.setData(stickerUndoRedo.preData)
                    updateListSticker.invoke(currentListStickerData)

                }
            }
        }
    }

    fun redo() {
        val stickerUndoRedo = listRedo.removeLastOrNull()
        if (stickerUndoRedo != null) {
            Log.d(
                "vvvset",
                "redo: ${stickerUndoRedo.typeUndoRedo} ${stickerUndoRedo.nextData}"
            )
            listUndo.add(stickerUndoRedo)
            when (stickerUndoRedo.typeUndoRedo) {
                TypeUndoRedo.REMOVE -> {
                    currentListStickerData.removeIf { it.timeCreated == stickerUndoRedo.nextData.timeCreated }
                    removeStickerData.invoke(stickerUndoRedo.nextData)
                }

                TypeUndoRedo.ADD -> {
                    currentListStickerData.add(stickerUndoRedo.nextData.copy())
                    addStickerData.invoke(stickerUndoRedo.nextData)
                }

                TypeUndoRedo.UPDATE -> {
                    listSticker.find { it.data.timeCreated == stickerUndoRedo.nextData.timeCreated }
                        ?.updateData(stickerUndoRedo.nextData)
                    currentListStickerData.find { it.timeCreated == stickerUndoRedo.nextData.timeCreated }
                        ?.setData(stickerUndoRedo.nextData)
                    updateListSticker.invoke(currentListStickerData)
                }
            }
        }
    }

    fun clearUndoRedo() {
        listUndo.clear()
    }
}