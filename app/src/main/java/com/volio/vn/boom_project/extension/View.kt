package com.volio.vn.boom_project.extension

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.view.View
import android.view.ViewTreeObserver
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible


fun View.beGone(){
    this.visibility = View.GONE
}

fun View.beInvisible(){
    this.visibility = View.INVISIBLE
}

fun View.beVisible(){
    this.visibility = View.VISIBLE
}

fun TextView.setColorRes(resId: Int){
    this.setTextColor(ContextCompat.getColor(this.context, resId))
}

fun ImageView.setColorRes(resId: Int){
    this.setColorFilter(ContextCompat.getColor(this.context, resId))
}

fun View.setOnPreventDoubleClick(timeDelay: Long = 500, action: (View) -> Unit){
    this.setOnClickListener {
        if (this.isEnabled){
            this.isEnabled = false
            action(it)
            this.postDelayed({this.isEnabled = true}, timeDelay)
        }
    }
}
fun View.visibleTranslateAlpha(isVisible: Boolean, x: Int, y: Int) {
    animate().cancel()
    if (isVisible) {
        animate()
            .alpha(1f)
            .translationXBy(x.toFloat())
            .translationYBy(y.toFloat())
            .setDuration(300)
            .setListener(null)
        visibility = View.VISIBLE
    } else {
        animate()
            .translationZ(0f)
            .translationY(0f)
            .alpha(0.0f)
            .setDuration(300)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    visibility = View.GONE
                }
            })
    }
}

fun View.visibleScaleFade(duration: Long){
    animate().cancel()
    this.beVisible()
    animate()
        .alpha(1f)
        .scaleX(1f)
        .scaleY(1f)
        .setDuration(duration)
        .setListener(object : AnimatorListenerAdapter(){
            override fun onAnimationEnd(animation: Animator) {
            }
        })
        .start()
}

fun View.onGlobalLayoutListener(action: () -> Unit){
    this.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
        override fun onGlobalLayout() {
            this@onGlobalLayoutListener.viewTreeObserver.removeOnGlobalLayoutListener(this)
            action.invoke()
        }
    })
}
