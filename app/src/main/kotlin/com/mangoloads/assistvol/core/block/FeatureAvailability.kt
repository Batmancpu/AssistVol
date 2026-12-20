/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol.core.block

import com.mangoloads.assistvol.core.feature.PermissionRequirement

data class FeatureAvailability(
    val blockResult: FeatureBlockResult,
    val missingPermissions: Set<PermissionRequirement>
) {
    val isAvailable: Boolean
        get() = blockResult is FeatureBlockResult.NotBlocked && missingPermissions.isEmpty()
}
