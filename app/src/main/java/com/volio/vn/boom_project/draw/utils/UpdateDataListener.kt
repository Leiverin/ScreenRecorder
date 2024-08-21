package com.volio.vn.boom_project.draw.utils

import com.volio.vn.boom_project.draw.model.Data
import com.volio.vn.boom_project.draw.model.TypeDraw

interface UpdateDataListener {
    fun updateData(data: Data)
    fun updateTypeDraw(typeDraw: TypeDraw)

    fun isTouchDown(isTouch: Boolean)
}