package com.vknxworks.seerrctrl.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.workDataOf
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.vknxworks.seerrctrl.App
import com.vknxworks.seerrctrl.MainActivity
import com.vknxworks.seerrctrl.R
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

/** Schedules the background check and posts notifications. */
object Notifier {
    const val CH_MINE = "my_requests"
    const val CH_PENDING = "pending_requests"
    const val CH_ISSUES = "issues"
    private const val WORK = "seerr-check"
    private const val REFUSED_ID = 1

    /** Bumped after each check so open screens (tab badges) refresh. */
    var version by mutableIntStateOf(0)
        private set

    fun bump() = Handler(Looper.getMainLooper()).post { version++ }

    fun channels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannels(
            listOf(
                NotificationChannel(CH_MINE, App.str(R.string.your_requests), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = App.str(R.string.when_your_requests_are_approved)
                },
                NotificationChannel(CH_PENDING, App.str(R.string.requests_to_approve), NotificationManager.IMPORTANCE_HIGH).apply {
                    description = App.str(R.string.new_requests_waiting_for_approval)
                },
                NotificationChannel(CH_ISSUES, App.str(R.string.issues), NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = App.str(R.string.new_issues_and_replies_or_fixes_on)
                },
            )
        )
    }

    // Also a Wi-Fi without internet: Seerr is often at home. NetworkType.CONNECTED alone waits until Android has reached the internet.
    private val online = Constraints.Builder().setRequiredNetworkRequest(
        NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN).build(),
        NetworkType.CONNECTED,
    ).build()

    /** A Wi-Fi that wants you to sign in on its own page first: only that page would answer there. */
    fun behindSignInPage(context: Context): Boolean = context.getSystemService(ConnectivityManager::class.java)
        ?.run { getNetworkCapabilities(activeNetwork) }?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) == true

    fun schedule(ctx: Context) {
        val s = App.settings
        if (!s.notifyEnabled || !App.prefs.isConfigured) { cancel(ctx); return }
        channels(ctx)
        val req = PeriodicWorkRequestBuilder<CheckWorker>(s.notifyEveryMinutes.coerceAtLeast(15).toLong(), TimeUnit.MINUTES)
            .setConstraints(online)
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.UPDATE, req)
        // Registering again at start-up recovers from a reinstalled ntfy; with the same token ntfy keeps the address.
        if (s.pushEnabled) runCatching { UnifiedPush.register(ctx, App.str(R.string.app_name)) }
    }

    /** A push from Seerr's webhook arrived: check now, only the part it's about. Pushes queue up rather than cancel each other. */
    fun checkNow(ctx: Context, event: PushEvent) {
        channels(ctx)
        WorkManager.getInstance(ctx).enqueueUniqueWork(
            "$WORK-push", ExistingWorkPolicy.APPEND_OR_REPLACE,
            OneTimeWorkRequestBuilder<CheckWorker>()
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .setInputData(workDataOf(CheckWorker.KEY_PUSH_TYPE to event.type))
                .setConstraints(online)
                .build(),
        )
    }

    fun checkNow(ctx: Context) {
        channels(ctx)
        WorkManager.getInstance(ctx).enqueueUniqueWork(
            "$WORK-now", ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<CheckWorker>()
                .setConstraints(online)
                .build(),
        )
    }

    fun cancel(ctx: Context) {
        WorkManager.getInstance(ctx).cancelUniqueWork(WORK)
    }

    /**
     * Signed out (or the session ended): stop all checks, take down posted notifications so their Approve/Decline
     * buttons can't act on a later sign-in, and forget which requests and issues were already seen.
     */
    fun signOut(ctx: Context) {
        val wm = WorkManager.getInstance(ctx)
        wm.cancelUniqueWork(WORK)
        wm.cancelUniqueWork("$WORK-now")
        wm.cancelUniqueWork("$WORK-push")
        NotificationManagerCompat.from(ctx).cancelAll()
        ctx.getSharedPreferences("notify_state", Context.MODE_PRIVATE).edit().clear().apply()
        CheckWorker.Refused.end(ctx)
        // Approve/Decline buttons handed out for this sign-in stop working, even if another app kept a copy.
        ctx.getSharedPreferences("notify_state_token", Context.MODE_PRIVATE).edit().remove(KEY_ACTION).commit()
    }

    /**
     * You signed out: drop the registration with ntfy, so a webhook left on that server can never wake the app
     * again. Kept when only the session ended, because you'll sign in to the same server again.
     */
    fun dropPush(ctx: Context) {
        if (App.settings.pushEnabled || UnifiedPush.token(ctx) != null) {
            UnifiedPush.unregister(ctx)
            App.settings.pushEnabled = false
            App.settings.pushEndpoint = null
        }
    }

    private const val KEY_ACTION = "action"

    /**
     * Random secret for the current sign-in, carried by Approve/Decline buttons. It is replaced on sign-out,
     * so a button from an earlier sign-in can't act with whichever account is signed in later.
     */
    @Synchronized
    fun actionToken(ctx: Context): String {
        val sp = ctx.getSharedPreferences("notify_state_token", Context.MODE_PRIVATE)
        return sp.getString(KEY_ACTION, null) ?: ByteArray(32).also { SecureRandom().nextBytes(it) }
            .joinToString("") { "%02x".format(it) }
            .also { sp.edit().putString(KEY_ACTION, it).commit() }
    }

    /** True only for the current sign-in's token; never creates one. */
    fun checkActionToken(ctx: Context, token: String?): Boolean {
        val current = ctx.getSharedPreferences("notify_state_token", Context.MODE_PRIVATE).getString(KEY_ACTION, null)
        return token != null && current != null && MessageDigest.isEqual(token.toByteArray(), current.toByteArray())
    }

    /** Android 13+ asks for this at runtime; without it nothing the app posts is shown. */
    fun hasPermission(ctx: Context): Boolean =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Notifications can actually be shown: permission granted and not switched off in Android's settings. */
    fun canPost(ctx: Context): Boolean =
        hasPermission(ctx) && NotificationManagerCompat.from(ctx).areNotificationsEnabled()

    /** Random per-install secret that notification taps carry, so other apps can't drive navigation. */
    private fun routeToken(ctx: Context): String {
        val sp = ctx.getSharedPreferences("notify_state_token", Context.MODE_PRIVATE)
        return sp.getString("token", null) ?: ByteArray(32).also { SecureRandom().nextBytes(it) }
            .joinToString("") { "%02x".format(it) }
            .also { sp.edit().putString("token", it).apply() }
    }

    fun checkRouteToken(ctx: Context, token: String?): Boolean =
        token != null && MessageDigest.isEqual(token.toByteArray(), routeToken(ctx).toByteArray())

    fun openIntent(ctx: Context, route: String, code: Int): PendingIntent {
        val i = Intent(ctx, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_ROUTE, route)
            .putExtra(MainActivity.EXTRA_TOKEN, routeToken(ctx))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    @Suppress("MissingPermission")
    fun post(
        ctx: Context,
        id: Int,
        channel: String,
        title: String,
        text: String,
        route: String,
        poster: Bitmap? = null,
        actions: List<NotificationCompat.Action> = emptyList(),
        publicTitle: String = publicTitleFor(channel),
    ) {
        if (!canPost(ctx)) return
        // With the app lock on, the shade shows no titles, names, comments or posters either, and there are no
        // buttons: tapping still opens the item, behind the lock.
        val locked = App.lock.pinSet
        val shownTitle = if (locked) publicTitle else title
        val shownText = if (locked) App.str(R.string.notify_locked_text) else text
        val b = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_seerr)
            .setContentTitle(shownTitle)
            .setContentText(shownText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(shownText))
            .setContentIntent(openIntent(ctx, route, id))
            .setAutoCancel(true)
            .setGroup(channel)
            // Titles, usernames and comments stay off the lock screen; it only says what kind of news this is.
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion(ctx, channel, publicTitle))
        if (!locked) {
            poster?.let { b.setLargeIcon(it) }
            actions.forEach { b.addAction(it) }
        }
        NotificationManagerCompat.from(ctx).notify(id, b.build())
    }

    /** Seerr refused the saved sign-in, so no news comes any more. No name of anybody or a server in it. False: it couldn't be shown. */
    @Suppress("MissingPermission")
    fun postRefused(ctx: Context): Boolean {
        if (!canPost(ctx)) return false
        channels(ctx)
        val open = Intent(ctx, MainActivity::class.java).setAction(Intent.ACTION_MAIN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val text = App.str(R.string.notify_refused_text)
        val n = NotificationCompat.Builder(ctx, CH_MINE)
            .setSmallIcon(R.drawable.ic_stat_seerr)
            .setContentTitle(App.str(R.string.notify_refused_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(PendingIntent.getActivity(ctx, REFUSED_ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            .build()
        return runCatching { NotificationManagerCompat.from(ctx).notify(REFUSED_ID, n) }.isSuccess
    }

    fun cancelRefused(ctx: Context) {
        runCatching { NotificationManagerCompat.from(ctx).cancel(REFUSED_ID) }
    }

    /**
     * The app lock was just turned on: notifications already in the shade are posted again without their details,
     * posters or Approve/Decline buttons. Tapping one still opens the same item, behind the lock.
     */
    @Suppress("MissingPermission")
    fun hideDetails(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
        val active = runCatching { nm.activeNotifications }.getOrNull() ?: return
        for (sbn in active) {
            if (sbn.packageName != ctx.packageName || sbn.id == REFUSED_ID) continue
            val n = sbn.notification
            val channel = n.channelId ?: CH_MINE
            if (!canPost(ctx)) { nm.cancel(sbn.tag, sbn.id); continue }
            val b = NotificationCompat.Builder(ctx, channel)
                .setSmallIcon(R.drawable.ic_stat_seerr)
                .setContentTitle(publicTitleFor(channel))
                .setContentText(App.str(R.string.notify_locked_text))
                .setAutoCancel(true)
                .setGroup(channel)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(publicVersion(ctx, channel, publicTitleFor(channel)))
            n.contentIntent?.let { b.setContentIntent(it) }
            NotificationManagerCompat.from(ctx).notify(sbn.tag, sbn.id, b.build())
        }
    }

    @Suppress("MissingPermission")
    fun replace(ctx: Context, id: Int, channel: String, title: String, text: String) {
        if (!canPost(ctx)) return
        val b = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_seerr)
            .setContentTitle(if (App.lock.pinSet) publicTitleFor(channel) else title)
            .setContentText(text)
            .setAutoCancel(true)
            .setTimeoutAfter(8000)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion(ctx, channel, publicTitleFor(channel)))
        NotificationManagerCompat.from(ctx).notify(id, b.build())
    }

    fun publicTitleFor(channel: String): String = when (channel) {
        CH_PENDING -> App.str(R.string.new_request)
        CH_ISSUES -> App.str(R.string.issue_update)
        else -> App.str(R.string.request_update)
    }

    private fun publicVersion(ctx: Context, channel: String, title: String) =
        NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_seerr)
            .setContentTitle(title)
            .setContentText(App.str(R.string.unlock_to_see_details))
            .build()
}
