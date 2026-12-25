package com.vknxworks.seerrctrl
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import com.vknxworks.seerrctrl.ui.components.Button
import com.vknxworks.seerrctrl.data.Secret
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.only

import com.vknxworks.seerrctrl.ui.theme.pulseBackground
import com.vknxworks.seerrctrl.ui.theme.PulseStatusBarHost
import com.vknxworks.seerrctrl.ui.theme.LocalCtrlColors
import com.vknxworks.seerrctrl.ui.lock.GuardWindow
import android.graphics.Color
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.NavGraphBuilder
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.vknxworks.seerrctrl.notify.Notifier
import com.vknxworks.seerrctrl.ui.CalendarScreen
import com.vknxworks.seerrctrl.ui.MainTab
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vknxworks.seerrctrl.data.objs
import com.vknxworks.seerrctrl.ui.AppSettingsScreen
import com.vknxworks.seerrctrl.ui.BlocklistScreen
import com.vknxworks.seerrctrl.ui.BrowseScreen
import com.vknxworks.seerrctrl.ui.CollectionScreen
import com.vknxworks.seerrctrl.ui.IssueScreen
import com.vknxworks.seerrctrl.ui.LocalNav
import com.vknxworks.seerrctrl.ui.YouScreen
import com.vknxworks.seerrctrl.ui.LocalSnackbar
import com.vknxworks.seerrctrl.ui.MainScreen
import com.vknxworks.seerrctrl.ui.MediaScreen
import com.vknxworks.seerrctrl.ui.PersonScreen
import com.vknxworks.seerrctrl.ui.ProfileScreen
import com.vknxworks.seerrctrl.ui.SeerrTheme
import com.vknxworks.seerrctrl.ui.isAppInDarkTheme
import com.vknxworks.seerrctrl.ui.ServerTrustPrompts
import com.vknxworks.seerrctrl.ui.SetupScreen
import com.vknxworks.seerrctrl.ui.UserSettingsScreen
import com.vknxworks.seerrctrl.ui.UsersScreen
import com.vknxworks.seerrctrl.ui.WatchlistScreen
import com.vknxworks.seerrctrl.ui.admin.AdminSettingsScreen
import com.vknxworks.seerrctrl.ui.admin.AdminSectionScreen
import com.vknxworks.seerrctrl.ui.lock.AppLockViewModel
import com.vknxworks.seerrctrl.ui.lock.LockScreen
import com.vknxworks.seerrctrl.ui.lock.PinRequestScreen
import com.vknxworks.seerrctrl.ui.lock.PinRequests
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vknxworks.seerrctrl.ui.lock.expectReturn
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.res.stringResource

// FragmentActivity (a ComponentActivity) is required by the fingerprint prompt.
class MainActivity : FragmentActivity() {
    private val handledIntents = HandledIntents()

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        handledIntents.save(outState)
    }
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        handledIntents.taken(intent)
        takeRoute(intent)
    }

    /**
     * Notifications open a specific screen ("movie/123", "issue/4", "requests"). This activity is exported (it's
     * the launcher), so only routes carrying this install's secret token are taken, and only a few route shapes.
     */
    private fun takeRoute(intent: android.content.Intent?) {
        // Exported: an intent from another app with extras that can't be read must not crash the app.
        try { readRoute(intent) } catch (_: Exception) {}
    }

    private fun readRoute(intent: android.content.Intent?) {
        // seerrctrl://movie/{tmdbId} and seerrctrl://tv/{tmdbId}, from the other Ctrl apps (e.g. ArrCtrl's
        // "Open in SeerrCtrl"). They only open a movie or series page, so they need no token, but only those
        // two shapes with a plain number are accepted.
        val link = intent?.data
        if (intent != null && link != null && intent.action == android.content.Intent.ACTION_VIEW && link.scheme == "seerrctrl") {
            val kind = link.host
            val id = link.pathSegments.singleOrNull()?.toLongOrNull()
            intent.data = null
            if ((kind == "movie" || kind == "tv") && id != null && id > 0) DeepLink.route = "$kind/$id"
            return
        }
        // A link shared to SeerrCtrl from a browser or another app (share sheet): a themoviedb.org or imdb.com
        // page opens that title here, ready to request. Only the link is read; nothing else in the text is used,
        // and nothing is requested without a tap.
        if (intent != null && intent.action == android.content.Intent.ACTION_SEND && intent.type == "text/plain") {
            val text = intent.getStringExtra(android.content.Intent.EXTRA_TEXT)
            intent.removeExtra(android.content.Intent.EXTRA_TEXT)
            when (val shared = com.vknxworks.seerrctrl.data.SharedLink.parse(text)) {
                is com.vknxworks.seerrctrl.data.SharedLink.Tmdb -> DeepLink.route = shared.route
                is com.vknxworks.seerrctrl.data.SharedLink.Imdb -> DeepLink.imdb = shared.id
                null -> DeepLink.note = getString(R.string.shared_no_link)
            }
            return
        }
        val r = intent?.getStringExtra(EXTRA_ROUTE) ?: return
        val token = intent.getStringExtra(EXTRA_TOKEN)
        intent.removeExtra(EXTRA_ROUTE)
        intent.removeExtra(EXTRA_TOKEN)
        if (!ALLOWED_ROUTE.matches(r) || !Notifier.checkRouteToken(this, token)) return
        if (r == "requests") MainTab.selected = MainTab.REQUESTS else DeepLink.route = r
    }

    companion object {
        const val EXTRA_ROUTE = "route"
        const val EXTRA_TOKEN = "route_token"
        private val ALLOWED_ROUTE = Regex("""^(movie|tv|issue)/\d+$|^requests$""")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Debug builds only (QA on a phone with a password manager): no autofill pop-ups over the test's fields.
        // Release builds keep the normal autofill behaviour.
        if (BuildConfig.DEBUG) window.decorView.importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        App.init(this)
        // "Forgot PIN?" was cut off (the app was closed): finish it before anything is shown.
        if (App.prefs.resetStarted) finishPinReset(this)
        // Not again after a rotation; an intent that reopened the app after Android ended its process is taken.
        if (handledIntents.shouldTake(savedInstanceState, intent)) {
            handledIntents.taken(intent)
            takeRoute(intent)
        }
        enableEdgeToEdge()
        setContent {
            SeerrTheme {
                PulseStatusBarHost(LocalCtrlColors.current.isDark) {
                    // Follows the device theme: edge to edge over the app's background, with light bar icons in dark
                    // mode and dark ones in light mode.
                    val dark = isAppInDarkTheme()
                    LaunchedEffect(dark) {
                        val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                        window.isNavigationBarContrastEnforced = false
                    }
                    // "Hide in screenshots"; sign-in, the lock and PIN screens and admin settings (API keys, passwords)
                    // are always protected.
                    val secure = App.lock.hideScreenshots || SecureScreen.active > 0
                    // "Hide in recent apps", and always with the app lock on: a blank card instead of a snapshot.
                    val blankRecents = App.lock.hideRecents || App.lock.pinSet
                    LaunchedEffect(blankRecents) { setRecentsScreenshotEnabled(!blankRecents) }
                    LaunchedEffect(secure) {
                        if (secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                    Surface(Modifier.fillMaxSize().pulseBackground(), color = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) { Root(this) }
                }
            }
        }
    }
}

private fun NavBackStackEntry.intArg(name: String) = arguments?.getString(name)?.toIntOrNull() ?: 0

/** Screens that must never be captured (admin settings) bump [active] while shown. */
object SecureScreen {
    var active by mutableIntStateOf(0)
}

/**
 * Keeps FLAG_SECURE on while the calling screen is showing, whatever the user's setting. The same screens (sign-in,
 * the lock and PIN screens, and screens with API keys, passwords and tokens) also hide other apps' overlays while
 * they show ([GuardWindow], counted per window). Only the lock and PIN screens are also marked as sensitive for
 * accessibility, so password managers that fill through accessibility keep working at sign-in.
 */
@Composable
fun SecureWindow() {
    DisposableEffect(Unit) {
        SecureScreen.active++
        onDispose { SecureScreen.active-- }
    }
    GuardWindow()
}

/**
 * Signed out or the session ended: background checks, posted notifications, cached title details and cached
 * images (posters, avatars) of this account are removed from the phone.
 */
private fun forgetAccountData(ctx: android.content.Context, wait: Boolean = false) {
    Notifier.signOut(ctx)
    com.vknxworks.seerrctrl.ui.MediaCache.clear()
    com.vknxworks.seerrctrl.data.DiscoverCache.clear(ctx)
    val images = coil3.SingletonImageLoader.get(ctx)
    images.memoryCache?.clear()
    Thread { runCatching { images.diskCache?.clear() } }.apply { start(); if (wait) join(3_000) }
}

/**
 * "Forgot PIN?" from here on needs nothing any more: the sign-in and what came with it go first, the app lock last.
 * Cut off halfway, or when the sign-in can't be deleted (false), the lock is still on and the next start does this again.
 */
private fun finishPinReset(ctx: android.content.Context): Boolean {
    if (!App.prefs.clearSession() || !com.vknxworks.seerrctrl.data.Saved.forgetUnreadable()) return false
    com.vknxworks.seerrctrl.data.Saved.dropAsides()
    App.session.clear()
    App.api.reload()
    Notifier.dropPush(ctx)
    forgetAccountData(ctx, wait = true)
    // The note stays: the next start does the rest.
    if (runCatching { App.lock.disable() }.isFailure) return false
    App.prefs.noteReset(false)
    return true
}

/** Where a notification asked to go; picked up by whichever layout is showing. */
object DeepLink {
    var route by mutableStateOf<String?>(null)

    /** An IMDb id from a shared link, waiting to be looked up on the server (signed in and unlocked). */
    var imdb by mutableStateOf<String?>(null)

    /** A line to show once, about a shared link that couldn't be used. */
    var note by mutableStateOf<String?>(null)
}

@Composable
private fun Root(activity: FragmentActivity, lockVm: AppLockViewModel = viewModel()) {
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var signedIn by remember { mutableStateOf(App.prefs.isConfigured) }
    // What the saved session says. When the phone can't read it, that is said instead of asking the server without it.
    var saved by remember { mutableStateOf(App.prefs.session()) }
    var signInAgain by remember { mutableStateOf(false) }

    fun logout() {
        // Leave the account's screens straight away: nothing may show while the server is being told (up to 4 s).
        signedIn = false
        scope.launch {
            // On the phone first, and only then at the server: the other way round, a sign-in that can't be deleted would
            // stay here and be worth nothing.
            val gone = withContext(Dispatchers.IO) { App.api.startSignOut(); App.prefs.clearSession() }
            if (!gone) {
                App.api.endSignOut()
                signedIn = true
                android.widget.Toast.makeText(activity, R.string.sign_in_not_deleted, android.widget.Toast.LENGTH_LONG).show()
                return@launch
            }
            com.vknxworks.seerrctrl.data.Saved.dropAsides()
            App.session.clear()
            Notifier.dropPush(activity)
            forgetAccountData(activity)
            MainTab.selected = MainTab.DISCOVER
            // Best effort: without an answer you're still signed out here.
            try { withTimeout(4000) { App.api.post("/auth/logout") } } catch (_: Exception) {}
            App.api.endSignOut()
        }
    }

    /** Reads the saved sign-in once more, after it couldn't be read. */
    suspend fun readAgain() {
        saved = withContext(Dispatchers.IO) { App.prefs.sealIfNeeded(); App.prefs.session(wait = true) }
        if (saved is Secret.Unreadable) return
        App.api.reload()
        // On its own: what called this may end as soon as [saved] changes.
        scope.launch { try { App.session.refresh() } catch (_: Exception) {} }
    }

    /** "Forgot PIN?": the sign-in can't be decrypted without it, so log out and turn the lock off, in that order. */
    fun forgetPin() {
        fun failed() = android.widget.Toast.makeText(activity, R.string.settings_unreadable_failed, android.widget.Toast.LENGTH_LONG).show()
        // Noted before anything else goes: settings that are gone look like the standard ones, with the lock still on.
        if (!com.vknxworks.seerrctrl.data.Saved.forgetSignInIfUnreadable() || !App.prefs.noteReset(true)) return failed()
        scope.launch {
            // The lock screen stays until everything is gone. A sign-in the lock doesn't seal is ended on the server too.
            // On the phone first, then at the server; the lock comes off last.
            val known = withContext(Dispatchers.IO) { App.prefs.sessionCookie }.isNotBlank()
            if (!withContext(Dispatchers.IO) { App.api.startSignOut(); App.prefs.clearSession() }) {
                App.api.endSignOut()
                return@launch failed()
            }
            if (known) try { withTimeout(4000) { App.api.post("/auth/logout") } } catch (_: Exception) {}
            App.api.endSignOut()
            if (!finishPinReset(activity)) return@launch failed()
            MainTab.selected = MainTab.DISCOVER
            signedIn = false
            lockVm.reset()
        }
    }

    // Lock when the app goes to the background (immediately, or after the chosen delay).
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> if (!activity.isChangingConfigurations) lockVm.onBackground()
                Lifecycle.Event.ON_START -> lockVm.onForeground()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    // The settings, the server or the sign-in can't be read: nothing else until that is solved.
    if (com.vknxworks.seerrctrl.data.Saved.unreadable) {
        if (lockVm.locked) LockScreen(vm = lockVm, onForgot = { forgetPin() })
        else com.vknxworks.seerrctrl.ui.SettingsNotice({}, { com.vknxworks.seerrctrl.data.Saved.tryAgain(activity) }) { com.vknxworks.seerrctrl.data.Saved.startOver(activity, App.lock.pinSet, App.prefs::clearSession) }
        return
    }

    // Session ended on the server (expired, revoked, password changed): sign in again.
    LaunchedEffect(App.api.sessionExpired) {
        if (App.api.sessionExpired) {
            val gone = App.prefs.clearSession()
            App.session.clear()
            forgetAccountData(activity)
            signedIn = false
            if (!gone) android.widget.Toast.makeText(activity, R.string.sign_in_not_deleted, android.widget.Toast.LENGTH_LONG).show()
            snack.showSnackbar(App.str(R.string.your_session_ended_please_sign_in))
        }
    }

    // Ask once for permission to post notifications (Android 13+), when the app's own screens are first shown:
    // signed in, unlocked and no PIN screen on top, so the dialog isn't hidden behind (or dropped by) the lock.
    // Settings → Notifications can ask again or open Android's settings afterwards.
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) Notifier.schedule(activity)
    }
    LaunchedEffect(signedIn, lockVm.locked, PinRequests.request) {
        if (signedIn && !lockVm.locked && PinRequests.request == null && App.settings.notifyEnabled &&
            !App.settings.askedNotificationPermission && !Notifier.hasPermission(activity)
        ) {
            App.settings.askedNotificationPermission = true
            expectReturn()
            permLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Load who we are on start (once unlocked: the sign-in may be sealed by the app lock), and keep
    // background checks scheduled.
    LaunchedEffect(signedIn, lockVm.locked) {
        if (signedIn && !lockVm.locked) saved = withContext(Dispatchers.IO) { App.prefs.session(wait = true) }
        if (signedIn && !lockVm.locked && saved !is Secret.Unreadable && App.session.me == null) {
            try { App.session.refresh() } catch (_: Exception) {}
        }
        if (signedIn) Notifier.schedule(activity) else Notifier.cancel(activity)
    }

    // The secure storage may only have been busy: asked again a few times, and the sign-in comes back by itself.
    LaunchedEffect(saved, lockVm.locked, signInAgain) {
        if (!signedIn || lockVm.locked || signInAgain || saved !is Secret.Unreadable) return@LaunchedEffect
        for (wait in longArrayOf(2_000, 10_000, 60_000)) {
            delay(wait)
            readAgain()
        }
    }

    // A shared IMDb link: ask Seerr which title it is (GET /search?query=imdb:tt…), then open that page.
    LaunchedEffect(DeepLink.imdb, signedIn, lockVm.locked) {
        val id = DeepLink.imdb ?: return@LaunchedEffect
        if (!signedIn) { DeepLink.imdb = null; return@LaunchedEffect }
        if (lockVm.locked) return@LaunchedEffect
        DeepLink.imdb = null
        try {
            val results = App.api.obj("/search", mapOf("query" to "imdb:$id", "page" to 1)).objs("results")
            val route = com.vknxworks.seerrctrl.data.SharedLink.routeFromSearch(results)
            if (route != null) DeepLink.route = route else DeepLink.note = App.str(R.string.shared_imdb_not_found, id)
        } catch (e: Exception) {
            DeepLink.note = e.message ?: App.str(R.string.something_went_wrong)
        }
    }
    LaunchedEffect(DeepLink.note, lockVm.locked) {
        val note = DeepLink.note ?: return@LaunchedEffect
        if (lockVm.locked) return@LaunchedEffect
        DeepLink.note = null
        snack.showSnackbar(note)
    }

    // Whatever can or can't be read of the sign-in: the lock itself decides.
    val showLock = lockVm.locked
    // Before the first unlock nothing of the account is shown. After that, the screens stay open underneath
    // the lock (hidden and unreachable), so a half-written request or issue is still there after unlocking.
    if (showLock && !lockVm.everUnlocked) {
        LockScreen(vm = lockVm, onForgot = { forgetPin() })
        return
    }

    CompositionLocalProvider(LocalSnackbar provides snack) {
        Box(Modifier.fillMaxSize().then(if (showLock) Modifier.clearAndSetSemantics { } else Modifier)) {
            if (!signedIn) {
                SetupScreen(onDone = { saved = App.prefs.session(); signedIn = true }, onCancel = null)
            } else if (signInAgain) {
                fun back() { signInAgain = false; App.api.reload() }
                androidx.activity.compose.BackHandler { back() }
                SetupScreen(onDone = { signInAgain = false; saved = App.prefs.session() }, onCancel = ::back)
            } else if (saved is Secret.Unreadable) {
                SignInUnreadable(
                    busy = (saved as Secret.Unreadable).busy,
                    onAgain = { readAgain() },
                    onSignIn = { signInAgain = true },
                )
            } else {
                AdaptiveShell(activity, ::logout)
                ServerTrustPrompts(onLogout = ::logout)
            }
            SnackbarHost(snack, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 88.dp)) { data ->
                androidx.compose.material3.Snackbar(
                    data,
                    shape = com.vknxworks.seerrctrl.ui.theme.CtrlShapes.Control,
                    containerColor = com.vknxworks.seerrctrl.ui.theme.CtrlColors.Raised,
                    contentColor = com.vknxworks.seerrctrl.ui.theme.CtrlColors.Text,
                    actionColor = com.vknxworks.seerrctrl.ui.theme.CtrlColors.AccentText,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }
    }
    // Turning the lock on or off, or changing the PIN (from Settings), on top of the app.
    val request = PinRequests.request
    if (!showLock && request != null) PinRequestScreen(request)
    if (showLock) {
        // Opaque cover in the app's own window (also behind the system bars).
        Surface(Modifier.fillMaxSize().clearAndSetSemantics { }.pulseBackground(), color = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground) {}
        // The lock itself is a full-screen window of its own. Dialogs, menus and sheets that were open when the
        // app locked are separate windows above the app's window, so the lock has to be one too to cover them.
        // Not while the activity is closing (swiped away from recent apps, for example): a new window for an
        // activity that's going away can't be added.
        if (!activity.isFinishing && !activity.isDestroyed) Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                // Its own window, so it needs its own FLAG_SECURE: never in screenshots or recordings.
                securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn,
            ),
        ) {
            LockScreen(vm = lockVm, onForgot = { forgetPin() })
        }
    }
}

/** The saved sign-in is still there, but the phone can't read it: says so, and what can be done. */
@Composable
private fun SignInUnreadable(busy: Boolean, onAgain: suspend () -> Unit, onSignIn: () -> Unit) {
    val scope = rememberCoroutineScope()
    var asking by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        Text(
            stringResource(if (busy) R.string.sign_in_busy_title else R.string.sign_in_lost_title),
            style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center,
        )
        Text(
            stringResource(if (busy) R.string.sign_in_busy else R.string.sign_in_lost),
            color = com.vknxworks.seerrctrl.ui.theme.CtrlColors.Muted, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 360.dp),
        )
        val again = { scope.launch { asking = true; onAgain(); asking = false }; Unit }
        val wide = Modifier.widthIn(max = 360.dp).fillMaxWidth()
        // First what most likely helps.
        if (busy) {
            Button(again, wide, enabled = !asking) { Text(stringResource(R.string.try_again)) }
            TextButton(onSignIn) { Text(stringResource(R.string.sign_in_again)) }
        } else {
            Button(onSignIn, wide) { Text(stringResource(R.string.sign_in_again)) }
            TextButton(again, enabled = !asking) { Text(stringResource(R.string.try_again)) }
        }
    }
}

/**
 * Phones get one stack of screens with a bottom bar. Wide windows (tablets, unfolded foldables, landscape)
 * get a navigation rail, and from 700 dp the tabs stay on the left while details open on the right —
 * split along the hinge when the phone has one.
 */
@Composable
private fun AdaptiveShell(activity: FragmentActivity, logout: () -> Unit) {
    val layoutInfo by remember(activity) { WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity) }
        .collectAsState(initial = null)
    val density = LocalDensity.current
    val hinge = layoutInfo?.displayFeatures?.filterIsInstance<FoldingFeature>()
        ?.firstOrNull { it.orientation == FoldingFeature.Orientation.VERTICAL && it.isSeparating }

    // Sideways, the navigation buttons and the camera cutout sit at the left or right edge: the screens keep clear of
    // them (the background still runs edge to edge).
    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(sideInsets())) {
        val width = maxWidth
        val twoPane = width >= 700.dp
        MainTab.rail = width >= 600.dp
        key(twoPane) {
            val nav = rememberNavController()
            LaunchedEffect(DeepLink.route) {
                DeepLink.route?.let { r -> DeepLink.route = null; nav.navigate(r) }
            }
            CompositionLocalProvider(LocalNav provides nav) {
                if (!twoPane) {
                    NavHost(nav, startDestination = "main", enterTransition = enter, exitTransition = exit, popEnterTransition = popEnter, popExitTransition = popExit) {
                        composable("main") { MainScreen() }
                        detailRoutes(logout)
                    }
                } else {
                    val hingeStart = hinge?.let { with(density) { it.bounds.left.toDp() } }
                    val hingeEnd = hinge?.let { with(density) { it.bounds.right.toDp() } }
                    val listWidth = if (hingeStart != null && hingeStart > 280.dp && hingeStart < width - 280.dp) hingeStart
                    else (width * 0.42f).coerceIn(360.dp, 480.dp)
                    val gap = if (hingeStart != null && hingeEnd != null && hingeStart == listWidth) hingeEnd - hingeStart else 0.dp
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.width(listWidth).fillMaxHeight()) { MainScreen() }
                        if (gap > 0.dp) Spacer(Modifier.width(gap)) else VerticalDivider()
                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            NavHost(nav, startDestination = "empty", enterTransition = enter, exitTransition = exit, popEnterTransition = popEnter, popExitTransition = popExit) {
                                composable("empty") { EmptyPane() }
                                detailRoutes(logout)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
    { slideInHorizontally(tween(300)) { it / 5 } + fadeIn(tween(220)) }
private val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
    { slideOutHorizontally(tween(300)) { -it / 8 } + fadeOut(tween(160)) }
private val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
    { slideInHorizontally(tween(300)) { -it / 5 } + fadeIn(tween(220)) }
private val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
    { slideOutHorizontally(tween(300)) { it / 8 } + fadeOut(tween(160)) }

private fun NavGraphBuilder.detailRoutes(logout: () -> Unit) {
    composable("movie/{id}") { MediaScreen("movie", it.intArg("id")) }
    composable("tv/{id}") { MediaScreen("tv", it.intArg("id")) }
    composable("person/{id}") { PersonScreen(it.intArg("id")) }
    composable("collection/{id}") { CollectionScreen(it.intArg("id")) }
    composable("browse/{key}") { BrowseScreen(it.arguments?.getString("key").orEmpty()) }
    composable("issue/{id}") { IssueScreen(it.intArg("id")) }
    composable("user/{id}") { ProfileScreen(it.intArg("id")) }
    composable("user/{id}/settings") { UserSettingsScreen(it.intArg("id")) }
    composable("users") { UsersScreen() }
    composable("watchlist/{id}") { WatchlistScreen(it.intArg("id")) }
    composable("blocklist") { BlocklistScreen() }
    composable("calendar") { CalendarScreen() }
    composable("admin") { AdminSettingsScreen() }
    composable("admin/{section}") { AdminSectionScreen(it.arguments?.getString("section").orEmpty()) }
    composable("you") { YouScreen(onLogout = logout) }
    composable("appsettings") { AppSettingsScreen() }
    composable("pushsetup") { com.vknxworks.seerrctrl.ui.PushSetupScreen() }
}

@Composable
private fun EmptyPane() {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Outlined.Movie, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.pick_something_on_the_left), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun sideInsets(): androidx.compose.foundation.layout.WindowInsets =
    androidx.compose.foundation.layout.WindowInsets.navigationBars.union(androidx.compose.foundation.layout.WindowInsets.displayCutout)
        .only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal)
