/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol.features.quicktile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.mangoloads.assistvol.Constants
import com.mangoloads.assistvol.R
import com.mangoloads.assistvol.core.feature.FeatureController
import com.mangoloads.assistvol.core.feature.FeatureSpec

object QuickSettingsFeatureController : FeatureController {

    override val spec = FeatureSpec(
        featureId = Constants.FEATURE_ID_QUICK_TILE,
        nameRes = R.string.feature_quick_tile_title,
        summaryRes = R.string.feature_quick_tile_description,
        supportsToggle = false,
        supportsConfig = true,
        configActionRes = R.string.add_tiles,
        requiredPermissions = emptySet(),
        displayOrder = 1
    )

    override fun isConfigured(context: Context): Boolean {
        return true
    }

    override fun isEnabled(context: Context): Boolean {
        return true
    }

    override fun setEnabled(context: Context, enabled: Boolean) {
        // This feature intentionally has no on/off state.
    }

    override fun openConfig(activity: Activity) {
        com.mangoloads.assistvol.home.OfflineGuide.tiles(activity)
    }

    override fun synchronize(context: Context) {
        // No background state to synchronize.
    }
}
