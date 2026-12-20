package com.mangoloads.assistvol.features.quicktile

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.mangoloads.assistvol.R
import com.mangoloads.assistvol.features.floating.FloatingButtonRuntime
import com.mangoloads.assistvol.features.floating.FloatingButtonRuntime.State

/** Passive tile. SystemUI binds on shade expansion, including after process death. */
class RestoreTileService : TileService() {
    private val refresh: () -> Unit = {
        val health = FloatingButtonRuntime.status(this)
        qsTile?.apply {
            label = getString(R.string.app_name)
            this.state = if (health == State.ATTACHED) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            subtitle = getString(health.text)
            contentDescription = "$label, $subtitle"
            updateTile()
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        FloatingButtonRuntime.listeners.add(refresh)
        refresh()
    }

    override fun onStopListening() {
        FloatingButtonRuntime.listeners.remove(refresh)
        super.onStopListening()
    }

    override fun onDestroy() {
        FloatingButtonRuntime.listeners.remove(refresh)
        super.onDestroy()
    }

    override fun onClick() {
        super.onClick()
        FloatingButtonRuntime.restore(this)
        refresh()
    }
}
