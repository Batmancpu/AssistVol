/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 */
package com.mangoloads.assistvol.features.quicktile

import android.media.AudioManager
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.mangoloads.assistvol.R

class VolumePanelTileService : TileService() {

    private val audioManager by lazy {
        getSystemService(AUDIO_SERVICE) as AudioManager
    }

    override fun onStartListening() {
        super.onStartListening()

        qsTile?.apply {
            label = getString(R.string.quick_tile_label)
            state = Tile.STATE_ACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()

        runCatching {
            audioManager.adjustVolume(AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
        }
    }
}
