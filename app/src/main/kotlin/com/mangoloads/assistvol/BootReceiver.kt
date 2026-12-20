/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mangoloads.assistvol.core.feature.FeatureRegistry
import com.mangoloads.assistvol.core.preferences.AppPreferences

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Constants.QUICKBOOT_POWER_ON_ACTION) {
            return
        }

        if (!context.getSharedPreferences("startup", Context.MODE_PRIVATE).getBoolean("restore", true)) return
        AppPreferences.ensureMigration(context)

        FeatureRegistry.all().forEach { controller ->
            runCatching {
                controller.synchronize(context)
            }
        }
    }
}
