package com.volio.vn.boom_project.utils.tracking

import android.content.Context
import android.os.Bundle
import com.appsflyer.AppsFlyerLib

object AppFlyerUtils {

    fun logEvent(
        context: Context?,
        event: String,
        map: Map<String, String> = HashMap<String, String>()
    ) {
        context?.let {
            AppsFlyerLib.getInstance().logEvent(it, event, map)
        }

    }


    fun logAdRevenue(bundle: Bundle) {
//        val value = bundle.getString("revenue_micros", "0").toInt() / 1000000.0
//        //ad source name
//        val customParams: MutableMap<String, String> = HashMap()
//        customParams[Scheme.AD_UNIT] = bundle.getString("ad_unit_id", "")
//        AppsFlyerAdRevenue.logAdRevenue(
//            bundle.getString("ad_source_name", ""),
//            MediationNetwork.googleadmob,
//            Currency.getInstance(Locale.US),
//            value, customParams
//        )
    }
}