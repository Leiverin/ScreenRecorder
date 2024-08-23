package com.volio.utils

import com.volio.model.Data
import com.volio.model.TypeDraw

interface UpdateDataListener {
    fun updateData(data: Data)
    fun updateTypeDraw(typeDraw: TypeDraw)

    fun isTouchDown(isTouch:Boolean)
}