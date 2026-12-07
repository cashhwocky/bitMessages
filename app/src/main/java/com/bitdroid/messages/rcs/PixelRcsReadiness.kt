package com.bitdroid.messages.rcs

import android.content.Context
import android.content.pm.PackageManager
import android.telephony.CarrierConfigManager
import android.telephony.SubscriptionManager

/** Reports local prerequisites only. Never overrides carrier policy or starts provisioning. */
object PixelRcsReadiness {
    private const val SINGLE_REG = "ims.ims_single_registration_required_bool"
    private const val SINGLE_REG_PERMISSION = "android.permission.PERFORM_IMS_SINGLE_REGISTRATION"

    fun inspect(context: Context): List<String> = buildList {
        val pm = context.packageManager
        add("Device single registration: " + if (
            pm.hasSystemFeature("android.hardware.telephony.ims.singlereg")
        ) "supported" else "not advertised")
        add("Provisioning permission: " + if (
            context.checkSelfPermission(SINGLE_REG_PERMISSION) == PackageManager.PERMISSION_GRANTED
        ) "granted" else "not granted")
        val subId = SubscriptionManager.getDefaultSmsSubscriptionId()
        if (!SubscriptionManager.isValidSubscriptionId(subId)) {
            add("Carrier single registration: no default SMS subscription")
        } else {
            val config = try {
                context.getSystemService(CarrierConfigManager::class.java)?.getConfigForSubId(subId)
            } catch (_: RuntimeException) {
                null
            }
            add("Carrier single registration: " + when {
                config == null -> "unavailable"
                config.getBoolean(SINGLE_REG, false) -> "enabled"
                else -> "disabled"
            })
        }
        add("Network registration: not tested")
    }
}
