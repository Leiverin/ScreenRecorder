package com.volio.vn.boom_project.utils.exo_player

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.volio.vn.boom_project.R
import com.volio.vn.common.utils.TimeUtils
import com.volio.vn.common.utils.dp
import com.volio.vn.common.utils.px
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class VideoCutterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var sizeFrame: Int = 6
    private var listBitmap: MutableList<Bitmap> = mutableListOf()
    private var videoDuration: Long = 1L
    private var cutterWidth = context.resources.getDimension(R.dimen._10sdp)
    private var backgroundBorderWidth = context.resources.getDimension(R.dimen._2sdp)
    private var currentTimeHeight = context.resources.getDimension(R.dimen._20sdp)
    private var currentTimePadding = context.resources.getDimension(R.dimen._2sdp)
    private var currentTimeRadius = context.resources.getDimension(R.dimen._4sdp)
    private var currentTimeBorderRadius = context.resources.getDimension(R.dimen._6sdp)
    private var currentTimeDotRadius = context.resources.getDimension(R.dimen._6sdp)
    private var currentTimeDotPadding = 1.5f.px
    private var currentTime: Long = 6000L
    private var jobGeneratorBitmapGridCell: Job? = null
    private var bitmapGridCell: Bitmap? = null
    private val paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        typeface = ResourcesCompat.getFont(context, R.font.inter_medium)
        textSize = context.resources.getDimension(R.dimen._10ssp)
        textAlign = Paint.Align.CENTER
        strokeWidth = context.resources.getDimension(R.dimen._2sdp)
    }
    private val colorPrimary = Color.parseColor("#00FFFF")
    private val colorBorder = Color.parseColor("#FF472E")
    private val colorBackground = Color.parseColor("#FF000E20")
    private val colorWhite09 = Color.parseColor("#CC001837")
    private var currentTimeBoundWidth: Float = 0f
    private var drawCutterStart =
        ResourcesCompat.getDrawable(resources, R.drawable.ic_cutter_left, null)
    private var drawCutterEnd =
        ResourcesCompat.getDrawable(resources, R.drawable.ic_cutter_right, null)
    private var timeStart: Long = 0L
    private var timeEnd: Long = 0L
    private var currentAction = TypeAction.NONE
    private var spaceTimeCutter: Long = 2000
    private var srcThumbImage = Rect()
    private var listener: Listener? = null
    private val rectBg = RectF()
    private val radius = 12f.dp
    private var borderSize = resources.getDimension(R.dimen._2sdp)
    private val paintRectBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = borderSize
        color = colorBorder
    }

    fun setListener(videoCutterListener: Listener) {
        listener = videoCutterListener
    }

    private fun setWidthText() {
        val rectText = Rect()
        val text = TimeUtils.formatMillisToTimeProgress(videoDuration)
        paint.getTextBounds(text, 0, text.length, rectText)
        currentTimeBoundWidth = rectText.width() + context.resources.getDimension(R.dimen._16sdp)
    }

    @SuppressLint("DrawAllocation")
    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        ViewCompat.setSystemGestureExclusionRects(this, mutableListOf(Rect(0, 0, width, height)))
        generateGridCell()
    }

    private fun generateGridCell() {
        if (width != 0 && height != 0) {
            jobGeneratorBitmapGridCell?.cancel()
            jobGeneratorBitmapGridCell = CoroutineScope(Dispatchers.Default).launch {
                kotlin.runCatching {
                    val borderRadius = context.resources.getDimension(R.dimen._8sdp)
                    val borderRadiusParent = context.resources.getDimension(R.dimen._10sdp)
                    val widthBitmap = width - paddingEnd - paddingStart
                    val heightBitmap = getHeightBitmap().toInt()
                    bitmapGridCell = Bitmap.createBitmap(
                        widthBitmap, heightBitmap, Bitmap.Config.ARGB_8888
                    ).apply {
                        Canvas(this).apply {
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                            paint.color = colorBorder
                            drawColor(colorBackground)
                            drawRoundRect(
                                0f,
                                0f,
                                width.toFloat(),
                                heightBitmap.toFloat(),
                                borderRadiusParent,
                                borderRadiusParent,
                                paint
                            )
                            paint.color = Color.TRANSPARENT
                            paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
                            drawRoundRect(
                                backgroundBorderWidth,
                                backgroundBorderWidth,
                                widthBitmap.toFloat() - backgroundBorderWidth,
                                heightBitmap - backgroundBorderWidth,
                                borderRadius,
                                borderRadius,
                                paint
                            )
                        }
                    }
                }
                postInvalidate()


            }
        }
    }

    private fun getHeightBitmap(): Float {
        return height - currentTimeDotRadius * 2 - currentTimeHeight + backgroundBorderWidth * 2
    }

    fun setData(pathVideo: String, startTime: Long = 0, endTime: Long = 0) {
        CoroutineScope(Dispatchers.IO).launch {
            setDuration(pathVideo)
            timeEnd = if (endTime > 0) {
                min(endTime, videoDuration)
            } else {
                videoDuration
            }
            timeStart = max(startTime, 0)
            listBitmap.clear()
            for (index in 0 until sizeFrame) {

                var bitmap: Bitmap? = null
                withContext(Dispatchers.IO) {
                    kotlin.runCatching {
                        val options = RequestOptions()
                            .frame((videoDuration * 0.2 + videoDuration * 0.8 * index / sizeFrame).toLong() * 1000L)
                        bitmap = Glide.with(context)
                            .asBitmap()
                            .load(pathVideo) //Actual path for a .mp4 file that works without the .apply(options) but loads the thumbnail which is not what I want
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .override(200)
                            .skipMemoryCache(true)
                            .apply(options)
                            .submit().get()
                    }.onFailure {
                        it.printStackTrace()
                    }
                }

                if (bitmap != null) {
                    listBitmap.add(bitmap!!)
                } else {
                    listBitmap.add(Bitmap.createBitmap(200, 200, Bitmap.Config.RGB_565))

                }
            }
            postInvalidate()
            withContext(Dispatchers.Main) {
                listener?.onChangeEndTime(timeEnd, true)
                listener?.onChangeStartTime(timeStart, true)
            }
        }
    }


    private fun setDuration(pathVideo: String) {
        kotlin.runCatching {
            val retriever = MediaMetadataRetriever()
            if (pathVideo.contains("file:///android_asset/")) {
                val source = context.assets.openFd(pathVideo.replace("file:///android_asset/", ""))
                retriever.setDataSource(source.fileDescriptor, source.startOffset, source.length)
            } else {
                retriever.setDataSource(context, Uri.fromFile(File(pathVideo)))
            }
            val time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            videoDuration = time?.toLong() ?: 1L
            retriever.release()
        }
        setWidthText()
    }

    override fun onDraw(canvas: Canvas) {
        bitmapGridCell?.let {
            drawImage(canvas)
            drawCurrentLineTime(canvas)
            drawStart(canvas)
            drawEnd(canvas)
            drawBg(canvas)
//            canvas.drawBitmap(
//                it,
//                paddingStart.toFloat(),
//                currentTimeHeight - backgroundBorderWidth,
//                null
//            )
            drawThumb(canvas)
            drawCurrentTime(canvas)
        }
    }

    private fun drawBg(canvas: Canvas) {
        rectBg.set(timeToPixel(timeStart), currentTimeHeight, timeToPixel(timeEnd), currentTimeHeight + getHeightBitmap() - borderSize * 2 )
        canvas.drawRoundRect(rectBg, radius, radius, paintRectBg)
    }

    private fun drawThumb(canvas: Canvas) {
        val px = timeToPixel(currentTime)
        val py = height - currentTimeDotRadius
        paint.color = colorBorder
        canvas.drawCircle(px, py, currentTimeDotRadius, paint)
        paint.color = colorPrimary
        canvas.drawCircle(px, py, currentTimeDotRadius - currentTimeDotPadding, paint)
    }


    private fun drawStart(canvas: Canvas) {
        bitmapGridCell?.let {
            val px = timeToPixel(timeStart)
            val cutterHeight = it.height - backgroundBorderWidth * 2 + 1
            val cutterWidth = cutterWidth
            paint.color = colorWhite09
            canvas.drawRect(
                paddingStart.toFloat(),
                currentTimeHeight,
                px,
                currentTimeHeight + cutterHeight,
                paint
            )
            paint.color = Color.TRANSPARENT
            drawCutterStart?.setBounds(
                (px - cutterWidth / 2).toInt(),
                currentTimeHeight.toInt(),
                (px + cutterWidth / 2).toInt(),
                (currentTimeHeight + cutterHeight).toInt()
            )
            drawCutterStart?.draw(canvas)
        }

    }

    private fun drawEnd(canvas: Canvas) {
        bitmapGridCell?.let {
            val px = timeToPixel(timeEnd)
            val cutterHeight = it.height - backgroundBorderWidth * 2 + 1
            val cutterWidth = cutterWidth
            paint.color = colorWhite09
            canvas.drawRect(
                px,
                currentTimeHeight,
                width - paddingEnd.toFloat(),
                currentTimeHeight + cutterHeight,
                paint
            )
            drawCutterEnd?.setBounds(
                (px - cutterWidth / 2).toInt(),
                currentTimeHeight.toInt(),
                (px + cutterWidth / 2).toInt(),
                (currentTimeHeight + cutterHeight).toInt()
            )
            drawCutterEnd?.draw(canvas)
        }

    }

    private fun drawCurrentLineTime(canvas: Canvas) {
        bitmapGridCell?.let {
            val px = timeToPixel(currentTime)
            paint.color = colorPrimary
            canvas.drawLine(
                px,
                currentTimeHeight - backgroundBorderWidth,
                px,
                currentTimeHeight - backgroundBorderWidth + it.height,
                paint
            )
        }

    }

    private fun drawCurrentTime(canvas: Canvas) {
        val px = timeToPixel(currentTime)
        val py = currentTimeHeight / 2
        var left = px - currentTimeBoundWidth / 2f
        if (left < paddingStart) {
            left = paddingStart.toFloat()
        }
        if (left + currentTimeBoundWidth > width - paddingEnd) {
            left = width - paddingEnd - currentTimeBoundWidth
        }
        paint.color = colorBorder
        canvas.drawRoundRect(
            left,
            0f,
            left + currentTimeBoundWidth,
            currentTimeHeight,
            currentTimeBorderRadius,
            currentTimeBorderRadius,
            paint
        )
        paint.color = colorPrimary
        canvas.drawRoundRect(
            left + currentTimePadding,
            currentTimePadding,
            left + currentTimeBoundWidth - currentTimePadding,
            currentTimeHeight - currentTimePadding,
            currentTimeRadius,
            currentTimeRadius,
            paint
        )
        paint.color = colorBorder
        canvas.drawText(
            TimeUtils.formatMillisToTimeProgress(currentTime),
            left + currentTimeBoundWidth / 2,
            py + paint.textSize / 3,
            paint
        )
    }

    private var dstRectDraw = RectF()
    private fun drawImage(canvas: Canvas) {
        bitmapGridCell?.let {
            val widthImage = (width - backgroundBorderWidth - paddingStart - paddingEnd) / sizeFrame
            val heightImage = it.height - backgroundBorderWidth
            dstRectDraw.top = currentTimeHeight - backgroundBorderWidth / 2
            dstRectDraw.bottom = currentTimeHeight + heightImage
            listBitmap.forEachIndexed { index, bitmap ->
                if (bitmap.width.toFloat() / bitmap.height > widthImage / heightImage) {
                    val heightThumb = (bitmap.height * widthImage / heightImage).toInt()
                    val top = (bitmap.height - heightThumb) / 2
                    srcThumbImage.set(0, top, bitmap.width, top + heightThumb)
                } else {
                    val widthThumb = (bitmap.width * heightImage / widthImage).toInt()
                    val start = (bitmap.width - widthThumb) / 2
                    srcThumbImage.set(start, 0, start + widthThumb, bitmap.height)
                }
                dstRectDraw.left = index * widthImage + paddingStart.toFloat()
                dstRectDraw.right = (index + 1) * widthImage + paddingStart.toFloat()
                canvas.drawBitmap(bitmap, srcThumbImage, dstRectDraw, null)
            }
        }

    }

    private var downX: Float = 0f
    private var downTimeX: Float = 0f
    private var downTime: Long = 0L

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        when (event?.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                handleAction(event.x)
            }

            MotionEvent.ACTION_MOVE -> {
                actionMove(event.x)
            }

            MotionEvent.ACTION_UP -> {
                actionUp()
                if (event.eventTime - event.downTime < 150) {
                    touchTime(event.x)
                }
            }
        }
        invalidate()
        return true
    }

    private fun actionUp() {
        when (currentAction) {
            TypeAction.START -> {
                listener?.onChangeStartTime(timeStart, true)
            }

            TypeAction.END -> {
                listener?.onChangeEndTime(timeEnd, true)
            }

            TypeAction.PROGRESS -> {
                listener?.onChangeProgressTime(currentTime, true)
            }

            else -> {}
        }
        currentAction = TypeAction.NONE
    }

    private fun handleAction(x: Float) {
        val startX = timeToPixel(timeStart)
        val endX = timeToPixel(timeEnd)
        val progressX = timeToPixel(currentTime)
        val list: MutableList<Pair<TypeAction, Float>> = mutableListOf(
            Pair(TypeAction.START, abs(startX - x)),
            Pair(TypeAction.END, abs(endX - x)),
            Pair(TypeAction.PROGRESS, abs(progressX - x)),
        )
        list.sortBy { it.second }
        if (list.first().second < 50) {
            currentAction = list.first().first
            when (currentAction) {
                TypeAction.START -> {
                    downTimeX = startX
                    downTime = timeStart
                }

                TypeAction.END -> {
                    downTimeX = endX
                    downTime = timeEnd
                }

                TypeAction.PROGRESS -> {
                    downTimeX = progressX
                    downTime = currentTime
                }

                else -> {}
            }
        }
    }

    private fun touchTime(x: Float) {
        currentTime = pixelToTime(x)
        if (currentTime < timeStart) {
            currentTime = timeStart
        }
        if (currentTime > timeEnd) {
            currentTime = timeEnd
        }
        listener?.onChangeProgressTime(currentTime, true)
    }


    private fun actionMove(x: Float) {
        val spaceDown = downX - downTimeX
        val moveTime = pixelToTime((x - downX) + spaceDown)
        var isChangeProgress = false
        when (currentAction) {
            TypeAction.START -> {
                timeStart = downTime + moveTime
                if (timeStart > timeEnd - spaceTimeCutter) timeStart = timeEnd - spaceTimeCutter
                if (timeStart < 0) timeStart = 0
                listener?.onChangeStartTime(timeStart, false)
            }

            TypeAction.END -> {
                timeEnd = downTime + moveTime
                if (timeEnd < timeStart + spaceTimeCutter) timeEnd = timeStart + spaceTimeCutter
                if (timeEnd > videoDuration) timeEnd = videoDuration
                listener?.onChangeEndTime(timeEnd, false)
            }

            TypeAction.PROGRESS -> {
                isChangeProgress = true
                currentTime = downTime + moveTime
            }

            else -> {}
        }
        if (currentTime < timeStart) {
            isChangeProgress = true
            currentTime = timeStart
        }
        if (currentTime > timeEnd) {
            isChangeProgress = true
            currentTime = timeEnd
        }
        if (isChangeProgress) {
            listener?.onChangeProgressTime(currentTime, false)
        }
    }

    fun setProgressTime(progress: Long) {
        if (currentAction != TypeAction.PROGRESS) {
            currentTime = progress
            postInvalidate()
        }
    }

    private fun getPaddingProgress(): Float {
        return paddingStart + backgroundBorderWidth + cutterWidth / 3f
    }

    private fun getProgressWidth(): Float {
        return (width - paddingEnd - paddingStart - backgroundBorderWidth * 2 - cutterWidth * 2 / 3)
    }

    private fun timeToPixel(time: Long): Float {
        return getPaddingProgress() + (time * getProgressWidth() / videoDuration)
    }

    private fun pixelToTime(pixelX: Float): Long {
        return (videoDuration * (pixelX - getPaddingProgress()) / getProgressWidth()).toLong()
    }

    enum class TypeAction { NONE, START, END, PROGRESS }
    interface Listener {
        fun onChangeStartTime(time: Long, isStopTouch: Boolean)
        fun onChangeEndTime(time: Long, isStopTouch: Boolean)
        fun onChangeProgressTime(time: Long, isStopTouch: Boolean)
    }
}