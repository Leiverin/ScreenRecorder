package com.volio.vn.boom_project.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.databinding.BindingAdapter
import com.admob.TAdCallback
import com.admob.ads.nativead.AdmobNative
import com.bumptech.glide.Glide
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.ui.views.ColorView
import com.volio.vn.boom_project.ui.views.ProgressSoundView
import com.volio.vn.boom_project.utils.haveInternet
import com.volio.vn.boom_project.utils.isNetworkConnected
import com.volio.vn.boom_project.utils.tracking.ScreenTracking
import com.volio.vn.boom_project.utils.tracking.Tracking
import java.io.File
import java.nio.ByteBuffer


@BindingAdapter("visible")
fun View.visible(isVisible: Boolean) {
    visibility = if (isVisible) View.VISIBLE else View.GONE
}

@BindingAdapter("visibleOrInvisible")
fun View.visibleOrInvisible(isVisible: Boolean) {
    visibility = if (isVisible) View.VISIBLE else View.INVISIBLE
}


@BindingAdapter("invisible")
fun View.invisible(isInvisible: Boolean) {
    visibility = if (isInvisible) View.INVISIBLE else View.GONE
}


@BindingAdapter("gone")
fun View.gone(isGone: Boolean) {
    visibility = if (isGone) View.GONE else View.VISIBLE
}


@BindingAdapter("setColorView")
fun ColorView.setColorView(color: Int?) {
    color?.let { setColor(it) }
}

@BindingAdapter("setSelectView")
fun ColorView.setSelectView(isSelect: Boolean?) {
    isSelect?.let { setSelect(isSelect) }
}


@BindingAdapter("rlDrawableRes")
fun RelativeLayout.loadBackground(rlDrawableRes: Drawable?) {
    if (rlDrawableRes == null) {
        this.setBackgroundColor(Color.TRANSPARENT)
        return
    }
    this.background = rlDrawableRes
}

/**
 * Load ảnh với coil
 * @param => Truyền vào 1 trong các key Source bên dưới
 */
@BindingAdapter(
    value = ["url", "uri", "file", "drawableRes", "drawable", "bitmap", "byteArray", "byteBuffer"],
    requireAll = false
)
fun ImageView.loadImage(
    url: String? = null,
    uri: Uri? = null,
    file: File? = null,
    drawableRes: Int? = null,
    drawable: Drawable? = null,
    bitmap: Bitmap? = null,
    byteArray: ByteArray? = null,
    byteBuffer: ByteBuffer? = null,
) {
    when {
        url != null -> Glide.with(context).load(url).into(this)
        uri != null -> Glide.with(context).load(uri).into(this)
        file != null -> Glide.with(context).load(file).into(this)
        drawableRes != null -> Glide.with(context).load(drawableRes).into(this)
        drawable != null -> Glide.with(context).load(drawable).into(this)
        bitmap != null -> Glide.with(context).load(bitmap).into(this)
        byteArray != null -> Glide.with(context).load(byteArray).into(this)
        byteBuffer != null -> Glide.with(context).load(byteBuffer).into(this)
    }
}

@BindingAdapter("background_tint_int")
fun View.setBackgroundTintInt(color: Int?) {
    color?.let {
        backgroundTintList = ColorStateList.valueOf(it)
    }

}

@BindingAdapter("text_color_int")
fun TextView.setTextColorInt(color: Int?) {
    color?.let {
        setTextColor(it)
    }
}

@BindingAdapter("setTextRes")
fun TextView.setTextRes(idRes: Int?) {
    if (idRes != null) {
        text = context.getString(idRes)
    }
}

@BindingAdapter("marquee")
fun TextView.setMarquee(isMarquee: Boolean?) {
    if (isMarquee == true) {
        marqueeRepeatLimit = -1
        isSingleLine = true
        isSelected = true
    }
}

@BindingAdapter("visibleAnimAlpha")
fun View.visibleAnimAlpha(isVisible: Boolean) {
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

@BindingAdapter("setColorRes")
fun View.setColorRes(int: Int) {
    this.setBackgroundColor(int)
}

@BindingAdapter("loadNative")
fun ViewGroup.loadNative(space: String) {
    if (context.isNetworkConnected()) {
        this.gone(false)
        AdmobNative.show(
            this,
            space,
            R.layout.item_native_fullscreen,
            false,
            callback = object : TAdCallback {
                override fun onPaidValueListener(bundle: Bundle) {
                    super.onPaidValueListener(bundle)
                    Tracking.logPairValueNative(ScreenTracking.screenOnboarding, bundle)
                }
            }
        )
    } else {
        this.gone(true)
    }
}

@BindingAdapter("setEnableView")
fun ProgressSoundView.setEnableView(boolean: Boolean) {
    this.enableTouch(boolean)
}

@BindingAdapter(value = ["loadNativeDialog"], requireAll = true)
fun ViewGroup.loadNativeDialog(spaceName: String) {
    if (!haveInternet()) {
        this.visibility = View.GONE
    } else {
        this.gone(false)
        AdmobNative.show(
            this,
            spaceName,
            R.layout.layout_native_dialog,
            false,
            callback = object : TAdCallback {
                override fun onPaidValueListener(bundle: Bundle) {
                    super.onPaidValueListener(bundle)
                    Tracking.logPairValueNative(ScreenTracking.screenHome, bundle)
                }
            }
        )
    }
}

