package com.volio.vn.boom_project.utils

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.VideoController
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.volio.vn.boom_project.BuildConfig
import com.volio.vn.boom_project.R
import com.volio.vn.boom_project.databinding.NativeAdsCollapBinding
import com.volio.vn.boom_project.extension.beGone
import com.volio.vn.boom_project.extension.beVisible
import com.volio.vn.boom_project.extension.toast
import com.volio.vn.boom_project.utils.mmkv.MMKVUtils
import kotlinx.coroutines.launch

object AdsUtils {
    private var nativeCollapse: NativeAd? = null
    private var isLoadingAds = false
    const val TAG = "AdsNativeCollapse"

    fun loadNativeCollapsible(activity: Activity?, viewLifecycleOwner: LifecycleOwner, idString: String, viewGroup: ViewGroup, isAllowFill: Boolean = true, onDismiss: () -> Unit) {
        activity?.let {
            val unifiedAdBinding = NativeAdsCollapBinding.inflate(activity.layoutInflater)
            if (!isLoadingAds) {
                if (nativeCollapse != null) {
                    populateNativeAdView(nativeCollapse!!, unifiedAdBinding, onDismiss)
                    viewGroup.removeAllViews()
                    viewGroup.addView(unifiedAdBinding.root)
                    nativeCollapse = null
                    Log.d(TAG, "loadNativeCollapsible hasNative loading false: ")
                    loadNativeCollapsible(activity, viewLifecycleOwner, idString, viewGroup, false, onDismiss)
                    return
                }

                val builder = if (BuildConfig.DEBUG) {
                    AdLoader.Builder(it, idString)
                } else {
                    AdLoader.Builder(it, idString)
                }
                viewLifecycleOwner.lifecycleScope.launch {
                    isLoadingAds = true
                    val adLoader = builder.forNativeAd { nativeAd ->
                        if (it.isDestroyed || it.isFinishing || it.isChangingConfigurations) {
                            nativeAd.destroy()
                            return@forNativeAd
                        }
                        nativeCollapse?.destroy()
                        nativeCollapse = nativeAd
                        isLoadingAds = false
                        Log.d(TAG, "onAdLoaded: Loading success")
                        viewGroup.post {
                            if (isAllowFill) {
                                populateNativeAdView(nativeAd, unifiedAdBinding, onDismiss)
                                viewGroup.removeAllViews()
                                viewGroup.addView(unifiedAdBinding.root)
                                nativeCollapse = null
                                Log.d(TAG, "loadNativeCollapsible: ")
                                loadNativeCollapsible(activity, viewLifecycleOwner, idString, viewGroup, false, onDismiss)
                            }
                        }
                    }.withAdListener(object : AdListener() {

                        override fun onAdClicked() {
                            if (BuildConfig.DEBUG) {
                                it.toast("Id Native: $idString")
                            }
                        }

                        override fun onAdLoaded() {
                            super.onAdLoaded()
                            isLoadingAds = false
                        }

                        override fun onAdFailedToLoad(p0: LoadAdError) {
                            super.onAdFailedToLoad(p0)
                            isLoadingAds = false
                        }

                    }).withNativeAdOptions(
                        NativeAdOptions.Builder()
                            .setVideoOptions(VideoOptions.Builder().setStartMuted(true).build())
                            .build()
                    ).build()
                    adLoader.loadAd(AdRequest.Builder().build())
                }
            } else {
                if (nativeCollapse != null) {
                    Log.d(TAG, "loadNativeCollapsible: isLoading true has ads")
                    populateNativeAdView(nativeCollapse!!, unifiedAdBinding){ }
                    viewGroup.removeAllViews()
                    viewGroup.addView(unifiedAdBinding.root)
//                    nativeCollapse?.destroy()
                    nativeCollapse = null
                    loadNativeCollapsible(activity, viewLifecycleOwner, idString, viewGroup, false, onDismiss)
                    return
                } else {
                    if (viewGroup.childCount > 0){
                        Log.d(TAG, "loadNativeCollapsible: isLoading true no ads")
                        val mediaView: FrameLayout = viewGroup.findViewById(R.id.ad_media_root)
                        val btnClose: ImageView = viewGroup.findViewById(R.id.ivClose)
                        mediaView.beVisible()
                        btnClose.beVisible()
                    }else{}
                }
            }
        }
    }

    private fun populateNativeAdView(nativeAd: NativeAd, unifiedAdBinding: NativeAdsCollapBinding, onDismiss: () -> Unit) {
        val nativeAdView = unifiedAdBinding.root

        // Set the media view.
        nativeAdView.mediaView = unifiedAdBinding.adMedia

        // Set other ad assets.
        nativeAdView.headlineView = unifiedAdBinding.adHeadline
        nativeAdView.bodyView = unifiedAdBinding.adBody
        nativeAdView.callToActionView = unifiedAdBinding.adCallToAction
        nativeAdView.iconView = unifiedAdBinding.adAppIcon

        // The headline and media content are guaranteed to be in every UnifiedNativeAd.
        unifiedAdBinding.adHeadline.text = nativeAd.headline
        nativeAd.mediaContent?.let { unifiedAdBinding.adMedia.setMediaContent(it) }

        // These assets aren't guaranteed to be in every UnifiedNativeAd, so it's important to
        // check before trying to display them.
        if (nativeAd.body == null) {
            unifiedAdBinding.adBody.visibility = View.INVISIBLE
        } else {
            unifiedAdBinding.adBody.visibility = View.VISIBLE
            unifiedAdBinding.adBody.text = nativeAd.body
        }

        unifiedAdBinding.adMediaRoot.visibility = View.VISIBLE
        unifiedAdBinding.ivClose.visibility = View.VISIBLE
        unifiedAdBinding.ivClose.setOnClickListener {
            onDismiss.invoke()
            unifiedAdBinding.adMediaRoot.beGone()
            unifiedAdBinding.ivClose.beGone()
        }

        if (nativeAd.callToAction == null) {
            unifiedAdBinding.adCallToAction.visibility = View.INVISIBLE
        } else {
            unifiedAdBinding.adCallToAction.visibility = View.VISIBLE
            unifiedAdBinding.adCallToAction.text = nativeAd.callToAction
        }

        if (nativeAd.icon == null) {
            unifiedAdBinding.adAppIcon.visibility = View.GONE
        } else {
            unifiedAdBinding.adAppIcon.setImageDrawable(nativeAd.icon?.drawable)
            unifiedAdBinding.adAppIcon.visibility = View.VISIBLE
        }

        nativeAdView.setNativeAd(nativeAd)
        val mediaContent = nativeAd.mediaContent
        val vc = mediaContent?.videoController

        if (vc != null && mediaContent.hasVideoContent()) {
            vc.videoLifecycleCallbacks =
                object : VideoController.VideoLifecycleCallbacks() {
                    override fun onVideoEnd() {
                        // Publishers should allow native ads to complete video playback before
                        // refreshing or replacing them with another ad in the same UI location.
                        "Video status: Video playback has ended."
                        super.onVideoEnd()
                    }
                }
        } else {

        }
    }

}