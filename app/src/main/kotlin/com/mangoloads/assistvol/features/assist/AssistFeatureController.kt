/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol.features.assist

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import com.mangoloads.assistvol.Constants
import com.mangoloads.assistvol.R
import com.mangoloads.assistvol.core.feature.FeatureController
import com.mangoloads.assistvol.core.feature.FeatureSpec

object AssistFeatureController : FeatureController {

    override val spec = FeatureSpec(
        featureId = Constants.FEATURE_ID_ASSIST,
        nameRes = R.string.feature_assist_title,
        summaryRes = R.string.feature_assist_description,
        supportsToggle = true,
        supportsConfig = true,
        configActionRes = R.string.home_need_help,
        requiredPermissions = emptySet(),
        displayOrder = 3
    )

    override fun isConfigured(context: Context): Boolean {
        return true
    }

    override fun isEnabled(context: Context): Boolean {
        return AssistantRoleChecker.isDefaultAssistant(context)
    }

    override fun setEnabled(context: Context, enabled: Boolean) {
        val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, R.string.feature_action_failed, Toast.LENGTH_SHORT).show()
        }
    }

    override fun openConfig(activity: Activity) {
        com.mangoloads.assistvol.home.OfflineGuide.show(activity)
    }

    override fun synchronize(context: Context) {
        // Handled automatically via AssistantRoleChecker when queried
    }
}
