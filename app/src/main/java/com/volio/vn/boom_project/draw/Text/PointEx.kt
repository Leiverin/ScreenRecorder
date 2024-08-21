package com.volio.vn.boom_project.draw.Text

import android.graphics.RectF
import kotlin.math.hypot

val FloatArray.x: Float
    get() = if (this.isNotEmpty()) this[0] else 0f
val FloatArray.y: Float
    get() = if (this.size > 1) this[1] else 0f

val RectF.leftTop: FloatArray
    get() = floatArrayOf(left, top)
val RectF.leftBottom: FloatArray
    get() = floatArrayOf(left, bottom)
val RectF.rightTop: FloatArray
    get() = floatArrayOf(right, top)
val RectF.rightBottom: FloatArray
    get() = floatArrayOf(right, bottom)

fun FloatArray.checkTouchPoint(x: Float, y: Float, range: Float): Boolean {
    if (this.size > 1) {
        val length = hypot(this[0] - x, this[1] - y)
        if (length < range) return true
    }
    return false
}
