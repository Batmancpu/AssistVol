/*
 * Copyright 2026 Rajnish Kumar
 * SPDX-License-Identifier: Apache-2.0
 * Modified for AssistVol. All transitions run on the application main thread.
 */
package com.mangoloads.assistvol.features.floating

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.mangoloads.assistvol.R
import com.mangoloads.assistvol.core.block.FeatureBlockResult
import com.mangoloads.assistvol.core.preferences.AppPreferences

object FloatingButtonRuntime {
    enum class State(val text: Int) {
        OFF(R.string.missing), STARTING(R.string.starting), ATTACHED(R.string.attached),
        BLOCKED(R.string.blocked), FAILED(R.string.retry)
    }

    val listeners = mutableSetOf<() -> Unit>()
    private val handler = Handler(Looper.getMainLooper())
    private val timeout = Runnable { if (state == State.STARTING) publish(State.FAILED) }
    private var state = State.OFF

    fun status(context: Context) =
        if (Settings.canDrawOverlays(context)) state else State.BLOCKED

    fun publish(next: State) {
        handler.removeCallbacks(timeout)
        state = next
        if (next == State.STARTING) handler.postDelayed(timeout, 5000)
        listeners.toList().forEach { it() }
    }

    fun restore(context: Context) {
        AppPreferences.ensureMigration(context)
        if (!Settings.canDrawOverlays(context)) {
            stop(context)
            Toast.makeText(context, R.string.blocked, Toast.LENGTH_LONG).show()
            return
        }
        if (!AppPreferences.isFloatingEnabled(context)) AppPreferences.setFloatingEnabled(context, true)
        if (state == State.ATTACHED || state == State.STARTING) return
        sync(context)
        if (state == State.FAILED) Toast.makeText(context, R.string.retry, Toast.LENGTH_SHORT).show()
    }

    fun sync(context: Context) {
        if (!AppPreferences.isFloatingEnabled(context) || !Settings.canDrawOverlays(context) ||
            FloatingButtonFeatureController.blockCondition.evaluate(context) is FeatureBlockResult.Blocked) {
            stop(context)
            return
        }
        if (state != State.ATTACHED) publish(State.STARTING)
        try {
            ContextCompat.startForegroundService(context, Intent(context, FloatingButtonService::class.java))
        } catch (_: RuntimeException) {
            if (state != State.ATTACHED) publish(State.FAILED)
        }
    }

    fun stop(context: Context) {
        try {
            context.stopService(Intent(context, FloatingButtonService::class.java))
            publish(State.OFF)
        } catch (_: SecurityException) {
            publish(State.FAILED)
        }
    }
}
