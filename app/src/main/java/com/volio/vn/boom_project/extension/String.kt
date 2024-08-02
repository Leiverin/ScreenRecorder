package com.volio.vn.boom_project.extension

fun String.plusAction(action: String): String {
    return this.plus(".").plus(action)
}