package com.volio.vn.boom_project.extension

fun String.plusAction(action: String): String {
    return this.plus(".").plus(action)
}

fun String.appendMp4(): String{
    return if (this.contains(".mp4")) this
    else this.plus(".mp4")
}

fun String.mimeType(): String {
    val texts = this.split(".")
    if (texts.isNotEmpty()){
        return texts[texts.size - 1]
    }
    return ""
}

fun String.getFileName(): String {
    val texts = this.split("/")
    if (texts.isNotEmpty()){
        return texts[texts.size - 1]
    }
    return ""

}