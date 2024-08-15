package com.volio.vn.boom_project.extension

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat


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
        visibility = View.VISIBLE
        animate()
            .alpha(1f)
            .setDuration(300)
            .setListener(null)
    } else {
        animate()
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
