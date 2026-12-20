/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol.features.edge

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mangoloads.assistvol.Constants
import com.mangoloads.assistvol.core.preferences.AppPreferences
import com.mangoloads.assistvol.databinding.ActivityEdgeSwipeSideSelectorBinding

class EdgeSwipeSideSelectorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEdgeSwipeSideSelectorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEdgeSwipeSideSelectorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.helpButton.setOnClickListener {
            com.mangoloads.assistvol.home.OfflineGuide.show(this)
        }

        val selectedSide = AppPreferences.getEdgeSelectedSide(this)
        if (selectedSide == Constants.SIDE_LEFT) {
            binding.leftSideRadio.isChecked = true
        } else {
            binding.rightSideRadio.isChecked = true
        }

        binding.saveEdgeButton.setOnClickListener {
            val side = if (binding.leftSideRadio.isChecked) {
                Constants.SIDE_LEFT
            } else {
                Constants.SIDE_RIGHT
            }

            AppPreferences.setEdgeSelectedSide(this, side)
            AppPreferences.setEdgeConfigured(this, true)
            EdgeOverlayRuntime.sync(this)
            finish()
        }
    }
}
