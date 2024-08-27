package com.volio.vn.boom_project.base

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.admob.TAdCallback
import com.admob.ads.banner.AdmobBanner
import com.admob.ads.nativead.AdmobNative
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.ui.gone

abstract class BaseDialog<M: ViewDataBinding>: DialogFragment(){

    protected abstract fun onViewReady()

    @LayoutRes
    protected abstract fun layoutRes(): Int

    protected lateinit var binding: M

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, layoutRes(), container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setLayout(0.92f)
        setBackgroundDialog()
        onViewReady()
    }

    fun setLayout(mValue: Float){
        val screenWith = Resources.getSystem().displayMetrics.widthPixels
        val params = dialog?.window?.attributes
        params?.width = (screenWith * mValue).toInt()
        params?.height = WindowManager.LayoutParams.WRAP_CONTENT
        dialog?.window?.attributes = params
    }

    private fun setBackgroundDialog(){
        if (dialog?.window != null){
            dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog!!.setCancelable(false)
        }
    }

    fun isNetworkConnected(): Boolean {
        val cm = context?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
        return cm!!.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
    }

    fun loadNative(viewGroup: ViewGroup, space: String, layoutId: Int) {
        if (isNetworkConnected()) {
            viewGroup.gone(false)
            AdmobNative.show(
                viewGroup,
                space,
                layoutId,
                false,
                callback = object : TAdCallback {
                    override fun onPaidValueListener(bundle: Bundle) {
                        super.onPaidValueListener(bundle)
//                        Tracking.logPairValueNative(screenName(), bundle)
                    }
                }
            )
        } else {
            viewGroup.gone(true)
        }
    }

    fun loadBannerLarge(viewGroup: ViewGroup, space: String){
        if (isNetworkConnected()) {
            viewGroup.beVisible()
            AdmobBanner.show300x250(
                viewGroup,
                space,
                false,
                callback = object : TAdCallback {
                    override fun onPaidValueListener(bundle: Bundle) {
                        super.onPaidValueListener(bundle)
//                        Tracking.logPairValueNative(screenName(), bundle)
                    }
                }
            )
        }else{
            viewGroup.beGone()
        }
    }

}

