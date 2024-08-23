package com.volio.vn.boom_project.ui.media.images.image_edit.drawing.state

import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.DrawContext
import com.volio.vn.boom_project.ui.media.images.image_edit.drawing.actions.Action

class DrawState(
    private val context: DrawContext,
) {

    private val listeners = mutableSetOf<(DrawState) -> Unit>()

    private val actionsStacks = ActionsStacks()

    fun addOnStateChangedListener(listener: (DrawState) -> Unit) {
        listeners.add(listener)
    }

    fun removeOnStateChangedListener(listener: (DrawState) -> Unit) {
        listeners.remove(listener)
    }

    internal fun update(action: Action) {
        val oppositeAction = action.getOppositeAction(context)
        actionsStacks.clearRedoStack()
        actionsStacks.pushUndo(oppositeAction)
        action.perform(context)
        notifyListeners()
    }

    internal fun reset() {
        actionsStacks.clear()
        notifyListeners()
    }

    fun undo() {
        if (!canCallUndo()) {
            throw IllegalStateException("Can't undo. Call rasmState.canCallUndo() before calling this method.")
        }
        val action = actionsStacks.popUndo()
        val oppositeAction = action.getOppositeAction(context)
        actionsStacks.pushRedo(oppositeAction)
        action.perform(context)
        notifyListeners()
    }

    fun redo() {
        if (!canCallRedo()) {
            throw IllegalStateException("Can't redo. Call rasmState.canCallRedo() before calling this method.")
        }
        val action = actionsStacks.popRedo()
        val oppositeAction = action.getOppositeAction(context)
        actionsStacks.pushUndo(oppositeAction)
        action.perform(context)
        notifyListeners()
    }

    fun canCallUndo() = actionsStacks.hasUndo()

    fun canCallRedo() = actionsStacks.hasRedo()

    private fun notifyListeners() {
        for (listener in listeners.toList()) {
            listener.invoke(this)
        }
    }

}
