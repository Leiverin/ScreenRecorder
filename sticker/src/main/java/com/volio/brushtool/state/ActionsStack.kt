package com.volio.brushtool.state

import com.volio.brushtool.action.DrawAction


private val MemoryLimit = Runtime.getRuntime().maxMemory() / 5 //TODO: allow client to choose this value

internal class ActionsStacks {

    private val undoStack = mutableListOf<DrawAction>()
    private val redoStack = mutableListOf<DrawAction>()

    fun pushRedo(action: DrawAction) {
        redoStack.push(action)
    }

    fun pushUndo(action: DrawAction) {
        undoStack.push(action)
    }

    fun clearRedoStack() {
        redoStack.clear()
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }

    fun popUndo(): DrawAction {
        return undoStack.pop()
    }

    fun popRedo(): DrawAction {
        return redoStack.pop()
    }

    fun hasRedo(): Boolean {
        return redoStack.size != 0
    }

    fun hasUndo(): Boolean {
        return undoStack.size != 0
    }

    private fun MutableList<DrawAction>.pop(): DrawAction {
        return removeAt(size - 1)
    }

    private fun MutableList<DrawAction>.push(action: DrawAction) {
        while (findCurrentSize() + action.size > MemoryLimit) {
            if (!dropAction()) //the size of this record is so large, it is larger than the MaxSize.
                return
        }
        add(action)
    }

    private fun findCurrentSize(): Long {
        var size = 0L
        for (entry in undoStack) {
            size += entry.size
        }
        for (entry in redoStack) {
            size += entry.size
        }
        return size
    }

    private fun dropAction(): Boolean {
        if (undoStack.size == 0 && redoStack.size == 0) return false
        if (undoStack.size >= redoStack.size) undoStack.removeAt(0) else redoStack.removeAt(0)
        return true
    }

}