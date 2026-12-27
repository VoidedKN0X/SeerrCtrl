package com.vknxworks.seerrctrl.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vknxworks.seerrctrl.ui.theme.CtrlColors
import com.vknxworks.seerrctrl.ui.theme.CtrlShapes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The app's short messages. [scope] belongs to the whole app, so a message stays when the page or sheet that said it
 * closes. While a sheet is open it shows them itself: the usual place is behind it, and why something was refused was
 * never seen there.
 */
@Stable
class PageMessages(private val scope: CoroutineScope) {
    private val state = SnackbarHostState()
    private var over by mutableIntStateOf(0)

    fun say(text: String) { scope.launch { state.showSnackbar(text) } }

    /** The usual place, over the bottom bar; [modifier] gives it the whole page without what the phone or the keyboard covers. */
    @Composable
    fun Host(modifier: Modifier = Modifier) { if (over == 0) Shown(modifier.overBar(88.dp)) }

    /** The place inside a sheet that is open over the page. */
    @Composable
    fun Over(modifier: Modifier = Modifier) {
        DisposableEffect(this) {
            over++
            onDispose { over-- }
        }
        Shown(modifier)
    }

    @Composable
    private fun Shown(modifier: Modifier) {
        SnackbarHost(state, modifier) { data ->
            Snackbar(
                data,
                shape = CtrlShapes.Control,
                containerColor = CtrlColors.Raised,
                contentColor = CtrlColors.Text,
                actionColor = CtrlColors.AccentText,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

/** At the bottom, [bar] above it; lower when there is too little height, as with the phone sideways and the keyboard open. */
private fun Modifier.overBar(bar: Dp) = layout { message, room ->
    val m = message.measure(room.copy(minWidth = 0, minHeight = 0))
    layout(room.maxWidth, room.maxHeight) {
        m.place((room.maxWidth - m.width) / 2, (room.maxHeight - bar.roundToPx() - m.height).coerceAtLeast(0))
    }
}

/** Null where there is no page behind: before the app is set up, and in the lock's own pages. */
val LocalMessages = staticCompositionLocalOf<PageMessages?> { null }
