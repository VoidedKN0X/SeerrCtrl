package com.vknxworks.seerrctrl.ui

import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.flow.first

/** Waits until the app is on screen: something that keeps asking the server pauses in the background and goes on at once when you're back. */
suspend fun Lifecycle.awaitOnScreen() {
    currentStateFlow.first { it.isAtLeast(Lifecycle.State.STARTED) }
}
