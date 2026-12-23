package com.mahmutalperenunal.adaptivehz.ui.components

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.mahmutalperenunal.adaptivehz.core.system.CustomRefreshRateController
import com.mahmutalperenunal.adaptivehz.core.system.RefreshRateCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.withContext

private const val MIN_REFRESH_INTERVAL_MS = 500L

/**
 * Rates of the display while the screen is visible. A phone may report only a part of them under
 * the current refresh policy, so the list is read again whenever the display changes.
 */
@Composable
fun rememberRefreshRateCapabilities(): RefreshRateCapabilities {
    val context = LocalContext.current.applicationContext
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val capabilities by produceState(RefreshRateCapabilities(), context, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            displayChanges(context).conflate().collect {
                value = withContext(Dispatchers.IO) {
                    CustomRefreshRateController.resolveCapabilities(context)
                }
                delay(MIN_REFRESH_INTERVAL_MS)
            }
        }
    }
    return capabilities
}

/** Emits once at the start and after every change of a display. */
private fun displayChanges(context: Context): Flow<Unit> = callbackFlow {
    val displayManager = context.getSystemService(DisplayManager::class.java)
    val listener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) {
            trySend(Unit)
        }
    }
    displayManager?.registerDisplayListener(listener, Handler(Looper.getMainLooper()))
    trySend(Unit)
    awaitClose { displayManager?.unregisterDisplayListener(listener) }
}
