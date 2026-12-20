/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol.core.feature

import android.app.Activity
import android.content.Context
import com.mangoloads.assistvol.core.block.FeatureBlockCondition
import com.mangoloads.assistvol.core.block.FeatureBlockResult

interface FeatureController {
    val spec: FeatureSpec

    val blockCondition: FeatureBlockCondition
        get() = FeatureBlockCondition { FeatureBlockResult.NotBlocked }

    fun isConfigured(context: Context): Boolean

    fun isEnabled(context: Context): Boolean

    fun setEnabled(context: Context, enabled: Boolean)

    fun openConfig(activity: Activity)

    fun synchronize(context: Context)
}
