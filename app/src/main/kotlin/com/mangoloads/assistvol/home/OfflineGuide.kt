package com.mangoloads.assistvol.home

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Build
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mangoloads.assistvol.R
import com.mangoloads.assistvol.features.floating.FloatingButtonRuntime
import com.mangoloads.assistvol.features.quicktile.RestoreTileService
import com.mangoloads.assistvol.features.quicktile.VolumePanelTileService

object OfflineGuide {
    fun show(a: Activity) {
        MaterialAlertDialogBuilder(a).setTitle(R.string.app_name)
            .setMessage(R.string.guide)
            .setPositiveButton(android.R.string.ok, null)
            .setNegativeButton(R.string.add_tiles) { _, _ -> tiles(a) }
            .setNeutralButton(R.string.restore) { _, _ -> FloatingButtonRuntime.restore(a) }
            .show()
    }

    fun about(a: Activity) {
        val version = a.packageManager.getPackageInfo(a.packageName, 0).versionName
        MaterialAlertDialogBuilder(a).setTitle(R.string.menu_about)
            .setMessage(a.getString(R.string.credits, version))
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(R.string.license) { _, _ ->
                val license = a.resources.openRawResource(R.raw.license).bufferedReader().use { it.readText() }
                MaterialAlertDialogBuilder(a).setMessage(license)
                    .setPositiveButton(android.R.string.ok, null).show()
            }.show()
    }

    fun tiles(a: Activity) {
        fun message(id: Int) = Toast.makeText(a, id, Toast.LENGTH_LONG).show()
        if (Build.VERSION.SDK_INT < 33) return message(R.string.manual_tile)
        val names = arrayOf(a.getString(R.string.app_name), a.getString(R.string.quick_tile_label))
        MaterialAlertDialogBuilder(a).setTitle(R.string.add_tiles).setItems(names) { _, index ->
            val service = if (index == 0) RestoreTileService::class.java else VolumePanelTileService::class.java
            val icon = if (index == 0) R.drawable.ic_restore else R.drawable.ic_notification
            try {
                a.getSystemService(StatusBarManager::class.java)!!.requestAddTileService(
                    ComponentName(a, service), names[index], Icon.createWithResource(a, icon), a.mainExecutor
                ) { result ->
                    message(when (result) {
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED,
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> R.string.tile_added
                        else -> R.string.manual_tile
                    })
                }
            } catch (_: RuntimeException) {
                message(R.string.manual_tile)
            }
        }.show()
    }
}
