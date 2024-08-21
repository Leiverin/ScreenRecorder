package com.volio.brushtool.renderer

import android.graphics.Canvas
import android.util.Log

internal class ListRenderer(
    private var renderers: List<Renderer>,
): Renderer {

    constructor(vararg renderers: Renderer): this(renderers.toList())

    override fun renderer(canvas: Canvas) {
        for (renderer in renderers) {
            renderer.renderer(canvas)
        }
    }

}
