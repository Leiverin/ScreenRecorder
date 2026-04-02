package com.test.dialognew

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.os.StrictMode
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.test.dialognew.databinding.DialogFeedbackUsefulBinding
import com.test.dialognew.databinding.DialogIapBinding
import com.test.dialognew.databinding.DialogRateBinding
import com.volio.vn.common.utils.setPreventDoubleClick
import java.util.Locale
import java.util.Objects
import java.util.TimeZone

object DialogLib {

    const val EMAIL_FEEDBACK = "gofs.studio@gmail.com"
    private var _instance: DialogLib? = null

    fun openMarket2(
        context: Context, packageName: String
    ) {
        val i = Intent(Intent.ACTION_VIEW)
        try {
            i.data = Uri.parse("market://details?id=$packageName")
            context.startActivity(i)
        } catch (ex: ActivityNotFoundException) {
//                openBrowser(
//                    context,
//                    com.volio.textonphoto.PhotorTool.BASE_GOOGLE_PLAY + packageName
//                )
        }
    }


    private fun animScale(view: DialogRateBinding, context: Context) {
        val aimationScale1 = AnimationUtils.loadAnimation(context, R.anim.anim_scale1)
        val aimationScale2 = AnimationUtils.loadAnimation(context, R.anim.anim_scale2)
        val aimationScale3 = AnimationUtils.loadAnimation(context, R.anim.anim_scale3)
        val aimationScale4 = AnimationUtils.loadAnimation(context, R.anim.anim_scale4)
        val aimationScale5 = AnimationUtils.loadAnimation(context, R.anim.anim_scale5)

        view.ivStar1.startAnimation(aimationScale1)
        view.ivStar2.startAnimation(aimationScale2)
        view.ivStar3.startAnimation(aimationScale3)
        view.ivStar4.startAnimation(aimationScale4)
        view.ivStar5.startAnimation(aimationScale5)

        view.ivStar1.setImageResource(R.drawable.ic_star_up2)
        view.ivStar2.setImageResource(R.drawable.ic_star_up2)
        view.ivStar3.setImageResource(R.drawable.ic_star_up2)
        view.ivStar4.setImageResource(R.drawable.ic_star_up2)
        view.ivStar5.setImageResource(R.drawable.ic_star_up2)
    }

    private fun animAlpha(view: DialogRateBinding, context: Context) {
        val aimationAlpha1 = AnimationUtils.loadAnimation(context, R.anim.anim_alpha1)
        val aimationAlpha2 = AnimationUtils.loadAnimation(context, R.anim.anim_alpha2)
        val aimationAlpha3 = AnimationUtils.loadAnimation(context, R.anim.anim_alpha3)
        val aimationAlpha4 = AnimationUtils.loadAnimation(context, R.anim.anim_alpha4)
        val aimationAlpha5 = AnimationUtils.loadAnimation(context, R.anim.anim_alpha5)

        view.ivWave1.visibility = View.VISIBLE
        view.ivWave2.visibility = View.VISIBLE
        view.ivWave3.visibility = View.VISIBLE
        view.ivWave4.visibility = View.VISIBLE
        view.ivWave5.visibility = View.VISIBLE

        view.ivWave1.startAnimation(aimationAlpha1)
        view.ivWave2.startAnimation(aimationAlpha2)
        view.ivWave3.startAnimation(aimationAlpha3)
        view.ivWave4.startAnimation(aimationAlpha4)
        view.ivWave5.startAnimation(aimationAlpha5)
    }

    private fun resetStar(view: DialogRateBinding) {
        view.ivStar1.setImageResource(R.drawable.ic_un_star_up)
        view.ivStar2.setImageResource(R.drawable.ic_un_star_up)
        view.ivStar3.setImageResource(R.drawable.ic_un_star_up)
        view.ivStar4.setImageResource(R.drawable.ic_un_star_up)
        view.ivStar5.setImageResource(R.drawable.ic_un_star_up)
    }

    private fun isEnable(view: DialogRateBinding, isEnable: Boolean) {
        if (isEnable) {
            view.ivStar1.isEnabled = true
            view.ivStar2.isEnabled = true
            view.ivStar3.isEnabled = true
            view.ivStar4.isEnabled = true
            view.ivStar5.isEnabled = true
        } else {
            view.ivStar1.isEnabled = false
            view.ivStar2.isEnabled = false
            view.ivStar3.isEnabled = false
            view.ivStar4.isEnabled = false
            view.ivStar5.isEnabled = false
        }

    }

    private fun openBrowser(context: Context, url: String) {
        var url = url
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://$url"
        }
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(browserIntent)
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }
    }


    fun showDialogFeedBack(
        context: Context,
        nameScreen: String,
        dialogNewInterface: DialogNewInterface,
        onCancel: () -> Unit
    ) {
        val dialog: Dialog
        var text = ""
//        val view: View = LayoutInflater.from(context).inflate(
//            R.layout.dialog_feedback_useful,
//            null
//        )
        val view = DataBindingUtil.inflate<DialogFeedbackUsefulBinding>(
            LayoutInflater.from(context),
            R.layout.dialog_feedback_useful,
            null,
            false
        )
        val builder = android.app.AlertDialog.Builder(context)
        builder.setView(view.root)
        dialog = builder.create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        if (!dialog.isShowing) {
            dialog.show()
        }

        var opt = 1
        view.btnSubmit.setPreventDoubleClickScaleView(300) {
            if (view.rbOther.isChecked) {
                text = view.edFeedback.text.toString().trim()
            }

            if (text.isEmpty()) {
                Toast.makeText(
                    context,
                    context.getString(com.example.common.R.string.please_enter_feedback),
                    Toast.LENGTH_SHORT
                ).show()
                return@setPreventDoubleClickScaleView
            }
            dialog.dismiss()
            var version = ""
            try {
                val pInfo: PackageInfo
                pInfo = Objects.requireNonNull<Context>(context).packageManager.getPackageInfo(
                    context.getPackageName(),
                    0
                )
                version = pInfo.versionName

            } catch (e: PackageManager.NameNotFoundException) {
                e.printStackTrace()
            }
            val title = "Wifi Manager $version $nameScreen Feedback"
            sendEmailMoree(context, arrayOf(EMAIL_FEEDBACK), title, text)
            dialogNewInterface.onFB(opt, text)
        }

        view.ivCancel2.setPreventDoubleClickScaleView(300) {
            dialog.dismiss()
            dialogNewInterface.onCancelFB()
            onCancel()
        }
        view.edFeedback.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                if (opt == 3) {
                    if (view.edFeedback.text.isEmpty()) {
                        view.btnSubmit.setBackgroundResource(R.drawable.bg_button_rate_gray)
                        view.btnSubmit.isEnabled = false
                    } else {
                        view.btnSubmit.setBackgroundResource(R.drawable.radius_20)
                        view.btnSubmit.isEnabled = true
                    }
                }
            }

        })
        view.radioGroup.setOnCheckedChangeListener(object : RadioGroup.OnCheckedChangeListener {
            override fun onCheckedChanged(group: RadioGroup?, checkedId: Int) {
                view.btnSubmit.apply {
                    isClickable = true
                    alpha = 1f
//                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00A3FF"))
                }
                when (checkedId) {
                    R.id.rbFeedback1 -> {
                        opt = 1
                        view.edFeedback.visibility = View.GONE
                        text = view.rbFeedback1.text.toString()
                        view.btnSubmit.setBackgroundResource(R.drawable.radius_20)
                        view.btnSubmit.isEnabled = true
                        rateCallback?.onFBChoose(text)
                    }

                    R.id.rbFeedback2 -> {
                        opt = 2
                        view.edFeedback.visibility = View.GONE
                        text = view.rbFeedback2.text.toString()
                        view.btnSubmit.setBackgroundResource(R.drawable.radius_20)
                        view.btnSubmit.isEnabled = true
                        rateCallback?.onFBChoose(text)
                    }

//                    R.id.rbFeedback3 -> {
//                        opt = 3
//                        view.edFeedback.visibility = View.GONE
//                        text = view.rbFeedback3.text.toString()
//                        view.btnSubmit.setBackgroundResource(R.drawable.radius_20)
//                        view.btnSubmit.isEnabled = true
//                        rateCallback?.onFBChoose(text)
//                    }

                    else -> {
                        opt = 3
                        view.edFeedback.visibility = View.VISIBLE
                        if (view.edFeedback.text.isEmpty()) {
                            view.btnSubmit.setBackgroundResource(R.drawable.bg_button_rate_gray)
                            view.btnSubmit.isEnabled = false
                        } else {
                            view.btnSubmit.setBackgroundResource(R.drawable.radius_20)
                            view.btnSubmit.isEnabled = true
                        }
                        rateCallback?.onFBChoose("Other")
                    }
                }
            }
        })
    }

    private var rateCallback: RateCallback? = null
    fun showDialogHelpUs(
        context: Context,
        screenName: String,
        iapCallback: ()->Unit,
        freeCallback: ()->Unit
    ){
        val dialog: Dialog
        val view = DataBindingUtil.inflate<DialogIapBinding>(
            LayoutInflater.from(context), R.layout.dialog_iap, null, false
        )
        val builder = android.app.AlertDialog.Builder(context)
        builder.setView(view.root)
        dialog = builder.create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        dialog.getWindow()?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (!dialog.isShowing) {
            dialog.show()
        }
        view.btnIap.setPreventDoubleClick {
            dialog.dismiss()
            iapCallback.invoke()
        }
        view.btnFree.setPreventDoubleClick {
            dialog.dismiss()
            freeCallback.invoke()
        }
        view.ivCancel.setPreventDoubleClick { dialog.dismiss() }
    }
    fun showDialogRate(
        context: Context,
        screenName: String,
        dialogNewInterface: DialogNewInterface?,
        rateCallback: RateCallback?,
        onCancel: () -> Unit
    ) {
        val aimation = AnimationUtils.loadAnimation(context, R.anim.anim_rate)

        var numRate = 0
        val dialog: Dialog
        val view = DataBindingUtil.inflate<DialogRateBinding>(
            LayoutInflater.from(context), R.layout.dialog_rate, null, false
        )
        val builder = android.app.AlertDialog.Builder(context)
        builder.setView(view.root)
        dialog = builder.create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        dialog.getWindow()?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        if (!dialog.isShowing) {
            dialog.show()
            isEnable(view, false)
            animScale(view, context)
            animAlpha(view, context)

            Handler(Looper.getMainLooper()).postDelayed({
                resetStar(view)
            }, 1700)

            Handler(Looper.getMainLooper()).postDelayed({
                resetStar(view)
                isEnable(view, true)
            }, 4200)
        }

        Glide.with(context).load(R.drawable.ic_rate_1).into(view.imgRate)
        view.imThbest.isSelected = true
        view.ivStar1.setPreventDoubleClickScaleView(300) {
            view.btnRate.setBackgroundResource(R.drawable.radius_20)
            view.tvContents.text = context.getString(com.example.common.R.string.oh_no_please_leave_us_some_feedback)
//            clickButton(view.btnRate,context)
            Glide.with(context).load(R.drawable.ic_rate_2).into(view.imgRate)
            rateCallback?.onClickStar(1)
//            view.btnRate.text = context.getString(R.string.rate)
            view.btnRate.alpha = 1f
            numRate = 1
            RateUtil.star1(view)
            view.imThbest.visibility = View.VISIBLE
            view.img.visibility = View.VISIBLE
//            view.tvContents.text = context.getString(R.string.oh_no_n_please_leave_us_some_feedback)
        }
        view.ivStar2.setPreventDoubleClickScaleView(300) {
            view.btnRate.setBackgroundResource(R.drawable.radius_20)
            view.tvContents.text = context.getString(com.example.common.R.string.oh_no_please_leave_us_some_feedback)
//            clickButton(view.btnRate,context)
            numRate = 2
            Glide.with(context).load(R.drawable.ic_rate_3).into(view.imgRate)
            rateCallback?.onClickStar(2)
//            view.btnRate.text = context.getString(R.string.rate)
            view.btnRate.alpha = 1f
            RateUtil.star2(view)
            view.imThbest.visibility = View.VISIBLE
            view.img.visibility = View.VISIBLE
//            view.tvContents.text = context.getString(R.string.oh_no_n_please_leave_us_some_feedback)
        }
        view.ivStar3.setPreventDoubleClickScaleView(300) {
            view.btnRate.setBackgroundResource(R.drawable.radius_20)
            view.tvContents.text = context.getString(com.example.common.R.string.oh_no_please_leave_us_some_feedback)
//            clickButton(view.btnRate,context)
            numRate = 3
            Glide.with(context).load(R.drawable.ic_rate_4).into(view.imgRate)
            rateCallback?.onClickStar(3)
            view.btnRate.alpha = 1f
//            view.btnRate.text = context.getString(R.string.rate)
            RateUtil.star3(view)
            view.imThbest.visibility = View.VISIBLE
            view.img.visibility = View.VISIBLE
//            view.tvContents.text = context.getString(R.string.oh_no_n_please_leave_us_some_feedback)

        }
        view.ivStar4.setPreventDoubleClickScaleView(300) {
            view.btnRate.setBackgroundResource(R.drawable.radius_20)
            view.tvContents.text = context.getString(com.example.common.R.string.we_like_too)
//            clickButton(view.btnRate,context)
            numRate = 4
            Glide.with(context).load(R.drawable.ic_rate_5).into(view.imgRate)
            view.btnRate.alpha = 1f
            rateCallback?.onClickStar(4)
//            view.btnRate.text = context.getString(R.string.rate)
            RateUtil.star4(view)
            view.imThbest.visibility = View.VISIBLE
            view.img.visibility = View.VISIBLE
//            view.tvContents.text =
//                context.getString(R.string.we_like_you_too_n_thanks_for_your_feedback)
        }
        view.ivStar5.setPreventDoubleClickScaleView(300) {
            view.btnRate.setBackgroundResource(R.drawable.radius_20)
            view.tvContents.text = context.getString(com.example.common.R.string.we_like_too)

//            clickButton(view.btnRate,context)
            numRate = 5
            Glide.with(context).load(R.drawable.ic_rate_6).into(view.imgRate)
            view.btnRate.alpha = 1f
            rateCallback?.onClickStar(5)
//            view.btnRate.text = context.getString(R.string.rate_gp)
            RateUtil.star5(view)
//            view.imThbest.visibility = View.INVISIBLE
            view.img.visibility = View.INVISIBLE
//            view.tvContents.text =
//                context.getString(R.string.we_like_you_too_n_thanks_for_your_feedback)
        }

        view.ivCancel.setPreventDoubleClickScaleView(300) {
            dialog.dismiss()
            dialogNewInterface?.onCancelRate()
        }

        view.btnRate.setPreventDoubleClickScaleView(300) {
            if (numRate == 0) {
                Toast.makeText(
                    context,
                    context.getString(com.example.common.R.string.you_must_choose_star), Toast.LENGTH_SHORT
                ).show()
                return@setPreventDoubleClickScaleView
            } else {
                dialogNewInterface?.onRate(numRate)
                if (numRate > 4) {
                    openMarket2(context, context.packageName)
                } else {
                    showDialogFeedBack(context, screenName, object : DialogNewInterface {
                        override fun onRate(count: Int) {
                        }

                        override fun onFB(count: Int, text: String) {
                        }

                        override fun onCancelRate() {
                        }

                        override fun onCancelFB() {
                        }
                    }) {}
//                    Toast.makeText(context,
//                        context.getString(R.string.thank_you_for_rating_our_app), Toast.LENGTH_SHORT)
//                        .show()
                    rateCallback?.onFBShow(numRate)
                }
                dialog.dismiss()
            }

        }
    }

    //    fun showFeedback(context: Context?) {
//        if (context != null) {
//            DialogLib.showDialogFeedBack(context, "", object : DialogNewInterface {
//                override fun onRate(count: Int) {
//                }
//
//                override fun onFB(count: Int) {
//                }
//
//                override fun onCancelRate() {
//                }
//
//                override fun onCancelFB() {
//                }
//
//            }) {}
//        }
//    }
    private fun clickButton(textView: TextView, context: Context?) {
//        context?.let {
//            textView.setTextColor(ContextCompat.getColor(context, R.color.color_101010))
//            textView.setBackgroundTintList(context?.getResources()?.getColorStateList(R.color.color_choose));
//        }
    }


    fun sendEmailMoree(
        context: Context, addresses: Array<String>, subject: String, body: String
    ) {

        disableExposure()
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.putExtra(Intent.EXTRA_EMAIL, addresses)
        intent.data = Uri.parse("mailto:")
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)

        intent.putExtra(
            Intent.EXTRA_TEXT,
            body + "\n\n\n" + "DEVICE INFORMATION (Device information is useful for application improvement and development)" + "\n\n" + getDeviceInfo()
        )

        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                context.getString(com.example.common.R.string.you_need_install_gmail), Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun disableExposure() {
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                val m = StrictMode::class.java.getMethod("disableDeathOnFileUriExposure")
                m.invoke(null)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun getDeviceInfo(): String {
        val densityText = when (Resources.getSystem().displayMetrics.densityDpi) {
            DisplayMetrics.DENSITY_LOW -> "LDPI"
            DisplayMetrics.DENSITY_MEDIUM -> "MDPI"
            DisplayMetrics.DENSITY_HIGH -> "HDPI"
            DisplayMetrics.DENSITY_XHIGH -> "XHDPI"
            DisplayMetrics.DENSITY_XXHIGH -> "XXHDPI"
            DisplayMetrics.DENSITY_XXXHIGH -> "XXXHDPI"
            else -> "HDPI"
        }

        //TODO: Update android Q
        val stat = StatFs(Environment.getExternalStorageDirectory().path)
        var megAvailable = 0L
        val bytesAvailable: Long
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            bytesAvailable = stat.blockSizeLong * stat.availableBlocksLong
            megAvailable = bytesAvailable / (1024 * 1024)
        }


        return "Manufacturer ${Build.MANUFACTURER}, Model ${Build.MODEL}," + " ${Locale.getDefault()}, " + "osVer ${Build.VERSION.RELEASE}, Screen ${Resources.getSystem().displayMetrics.widthPixels}x${Resources.getSystem().displayMetrics.heightPixels}, " + "$densityText, Free space ${megAvailable}MB, TimeZone ${
            TimeZone.getDefault().getDisplayName(false, TimeZone.SHORT)
        }"
    }
}