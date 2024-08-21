package com.volio.vn.boom_project.draw.Text

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.hypot

object CoordinatesUtils {
    fun calculateAngle(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        var angle = Math.toDegrees(atan2((x2 - x1).toDouble(), (y2 - y1).toDouble())).toFloat()
        angle = (angle + ceil((-angle / 360).toDouble()) * 360).toFloat()
        return angle
    }

    fun calculateScale(
        srcCenter: FloatArray,
        srcCorner: FloatArray,
        dstCenter: FloatArray,
        x: Float,
        y: Float
    ): Float {
        return hypot(x - dstCenter.x, y - dstCenter.y) / hypot(
            srcCorner.x - srcCenter.x,
            srcCorner.y - srcCenter.y
        )
    }

    fun calculateScale(
        centerX: Float,
        centerY: Float,
        lastX: Float,
        lastY: Float,
        x: Float,
        y: Float
    ): Float {
        return hypot(x - centerX, y - centerY) / hypot(
            lastX - centerX,
            lastY - centerY
        )
    }

    fun calculateScaleX(
        srcCenter: FloatArray,
        srcCorner: FloatArray,
        dstCenter: FloatArray,
        x: Float
    ): Float {
        return abs(x - dstCenter.x) / abs(srcCorner.x - srcCenter.x)
    }

    fun calculateScaleY(
        srcCenter: FloatArray,
        srcCorner: FloatArray,
        dstCenter: FloatArray,
        y: Float
    ): Float {
        return abs(y - dstCenter.y) / abs(srcCorner.y - srcCenter.y)
    }

    fun calculateLength(
        point1: FloatArray,
        point2: FloatArray,
    ): Float {
        return hypot(point1.x - point2.x, point1.y - point2.y)
    }

    fun getXLine(point1: FloatArray, point2: FloatArray, y: Float): Float {
        return point1.x + (y - point1.y) * (point2.x - point1.x) / (point2.y - point1.y)
    }

    fun getYLine(point1: FloatArray, point2: FloatArray, x: Float): Float {
        return point1.y + (x - point1.x) * (point2.y - point1.y) / (point2.x - point1.x)
    }
}