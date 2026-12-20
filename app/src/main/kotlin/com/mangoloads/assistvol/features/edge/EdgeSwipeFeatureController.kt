/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol.features.edge

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.mangoloads.assistvol.Constants
import com.mangoloads.assistvol.R
import com.mangoloads.assistvol.core.block.FeatureBlockCondition
import com.mangoloads.assistvol.core.feature.FeatureController
import com.mangoloads.assistvol.core.feature.FeatureSpec
import com.mangoloads.assistvol.core.feature.PermissionRequirement
import com.mangoloads.assistvol.core.preferences.AppPreferences

object EdgeSwipeFeatureController : FeatureController {

    override val blockCondition: FeatureBlockCondition = EdgeSwipeBlockCondition

    override val spec = FeatureSpec(
        featureId = Constants.FEATURE_ID_EDGE_SWIPE,
        nameRes = R.string.feature_edge_title,
        summaryRes = R.string.feature_edge_description,
        supportsToggle = true,
        supportsConfig = true,
        requiredPermissions = setOf(
            PermissionRequirement.Overlay,
        ),
        displayOrder = 4
    )

    override fun isConfigured(context: Context): Boolean {
        return AppPreferences.isEdgeConfigured(context)
    }

    override fun isEnabled(context: Context): Boolean {
        return AppPreferences.isEdgeEnabled(context)
    }

    override fun setEnabled(context: Context, enabled: Boolean) {
        AppPreferences.setEdgeEnabled(context, enabled)
        EdgeOverlayRuntime.sync(context)
    }

    override fun openConfig(activity: Activity) {
        val target = if (AppPreferences.isEdgeConfigured(activity)) {
            EdgeSwipeSideSelectorActivity::class.java
        } else {
            EdgeSwipeSetupActivity::class.java
        }
        activity.startActivity(Intent(activity, target))
    }

    override fun synchronize(context: Context) {
        EdgeOverlayRuntime.sync(context)
    }
}
