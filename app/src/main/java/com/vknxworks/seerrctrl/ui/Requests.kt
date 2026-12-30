package com.vknxworks.seerrctrl.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Theaters
import androidx.compose.ui.platform.LocalConfiguration
import com.vknxworks.seerrctrl.ui.components.AlertDialog
import com.vknxworks.seerrctrl.ui.components.Card
import androidx.compose.material3.Checkbox
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import com.vknxworks.seerrctrl.ui.components.FilledTonalButton
import com.vknxworks.seerrctrl.ui.components.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.vknxworks.seerrctrl.ui.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.vknxworks.seerrctrl.App
import com.vknxworks.seerrctrl.data.MediaStatus
import com.vknxworks.seerrctrl.data.Perm
import com.vknxworks.seerrctrl.data.RequestStatus
import com.vknxworks.seerrctrl.data.bool
import com.vknxworks.seerrctrl.data.int
import com.vknxworks.seerrctrl.data.intOrNull
import com.vknxworks.seerrctrl.data.obj
import com.vknxworks.seerrctrl.data.objs
import com.vknxworks.seerrctrl.data.str
import com.vknxworks.seerrctrl.data.timeAgo
import com.vknxworks.seerrctrl.data.year
import kotlinx.coroutines.launch
import org.json.JSONObject
import androidx.compose.ui.res.stringResource
import com.vknxworks.seerrctrl.R
import com.vknxworks.seerrctrl.ui.components.CtrlBottomBarClearance
import com.vknxworks.seerrctrl.ui.theme.CtrlColors
import com.vknxworks.seerrctrl.ui.theme.CtrlShapes
import com.vknxworks.seerrctrl.ui.theme.CtrlType

// A getter, not a stored list: the labels follow a language change while the app is open.
private val requestFilters: List<Pair<String, String>> get() = listOf(
    "all" to App.str(R.string.all), "pending" to App.str(R.string.pending), "approved" to App.str(R.string.approved), "processing" to App.str(R.string.processing),
    "available" to App.str(R.string.available), "unavailable" to App.str(R.string.unavailable), "failed" to App.str(R.string.failed), "deleted" to App.str(R.string.deleted), "completed" to App.str(R.string.completed),
)

/**
 * The request list (everyone's for managers, your own otherwise), with filters and approve/decline.
 * [top] stands above it on a person's page and scrolls away with the list, and so do the filters in a low window or
 * with large text: standing still, they would leave no room for the requests.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RequestsTab(onChanged: () -> Unit = {}, userId: Int? = null, top: (@Composable () -> Unit)? = null) {
    var filter by rememberSaveable { mutableStateOf(if (App.session.can(Perm.MANAGE_REQUESTS) && userId == null) "pending" else "all") }
    var sort by rememberSaveable { mutableStateOf("added") }
    var mediaType by rememberSaveable { mutableStateOf("all") }
    var reloadKey by remember { mutableIntStateOf(0) }
    // One per filter, order and pull: a newer one starts at once and doesn't wait for the one it replaces.
    val pages = remember(filter, sort, mediaType, reloadKey) {
        Pages { skip ->
            App.api.obj(
                "/request",
                mapOf("take" to 20, "skip" to skip, "filter" to filter, "sort" to sort, "mediaType" to mediaType, "requestedBy" to userId),
            )
        }
    }
    val items = pages.items
    var refreshing by remember { mutableStateOf(false) }
    val list = rememberLazyListState()
    // Only the tab itself: the same list also shows one person's requests on their page.
    if (userId == null) ScrollToTopOnReselect(MainTab.REQUESTS, list)
    val scope = rememberCoroutineScope()
    val swipeActs = rememberActions()
    // Swiped, and not refused since: a second swipe would send it again.
    val decided = remember { mutableStateListOf<Int>() }
    // Picking several pending requests to approve or decline together (managers only).
    val manager = App.session.can(Perm.MANAGE_REQUESTS)
    var selecting by remember { mutableStateOf(false) }
    val picked = remember { mutableStateListOf<Int>() }
    var confirmBulk by remember { mutableStateOf<Boolean?>(null) } // approve?
    val bulkActs = rememberActions()
    fun stopSelecting() { selecting = false; picked.clear() }
    // A different list (filter, type, sort or refresh): start picking again.
    LaunchedEffect(filter, sort, mediaType, reloadKey) { picked.clear() }

    LaunchedEffect(pages) { pages.more(); refreshing = false }
    val nearEnd by remember { derivedStateOf { (list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) >= list.layoutInfo.totalItemsCount - 4 } }
    LaunchedEffect(nearEnd) { if (nearEnd && items.isNotEmpty()) pages.more() }

    fun changed() { reloadKey++; onChanged() }

    val big = bigText()
    val low = LocalConfiguration.current.screenHeightDp < 480
    val scrolls = top != null || low || big
    val filters = @Composable {
        if (userId == null) TabTitle(stringResource(R.string.requests))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            requestFilters.forEach { (k, l) -> FilterChip(filter == k, { filter = k }, label = { Text(l, maxLines = 1, overflow = TextOverflow.Ellipsis) }) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to App.str(R.string.movies_series), "movie" to App.str(R.string.movies), "tv" to App.str(R.string.series_2)).forEach { (k, l) ->
                FilterChip(mediaType == k, { mediaType = k }, label = { Text(l, maxLines = 1, overflow = TextOverflow.Ellipsis) })
            }
            FilterChip(sort == "modified", { sort = if (sort == "added") "modified" else "added" }, label = { Text(stringResource(R.string.recently_changed), maxLines = 1, overflow = TextOverflow.Ellipsis) })
            if (manager && (selecting || items.any { RequestStatus.of(it.int("status")) == RequestStatus.Pending })) {
                FilterChip(selecting, { if (selecting) stopSelecting() else selecting = true }, label = { Text(stringResource(R.string.select_several), maxLines = 1, overflow = TextOverflow.Ellipsis) })
            }
        }
    }
    val selection = @Composable {
        val pendingIds = items.filter { RequestStatus.of(it.int("status")) == RequestStatus.Pending }.map { it.int("id") }
        val chosen = picked.filter { it in pendingIds }
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                pluralStringResource(R.plurals.requests_selected, chosen.size, chosen.size),
                style = CtrlType.Data, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            TextButton({
                if (chosen.size == pendingIds.size) picked.clear() else { picked.clear(); picked.addAll(pendingIds) }
            }, enabled = pendingIds.isNotEmpty() && !bulkActs.busy) {
                Text(stringResource(if (chosen.size == pendingIds.size && pendingIds.isNotEmpty()) R.string.select_none else R.string.select_all_loaded))
            }
            FilledTonalButton(enabled = chosen.isNotEmpty() && !bulkActs.busy, onClick = { confirmBulk = true }) {
                Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.approve))
            }
            OutlinedButton(enabled = chosen.isNotEmpty() && !bulkActs.busy, onClick = { confirmBulk = false }) {
                Icon(Icons.Outlined.Close, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.decline))
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        if (!scrolls) { filters(); if (selecting) selection() }
        PullToRefreshBox(refreshing, { refreshing = true; scope.launch { changed() } }, Modifier.fillMaxSize()) {
            LazyColumn(state = list, contentPadding = PaddingValues(top = if (scrolls) 0.dp else 10.dp, bottom = CtrlBottomBarClearance), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (scrolls) {
                    item(key = "top") { Column { top?.invoke(); filters() } }
                    // In reach while you pick further down, where there is room for it.
                    if (selecting && !low && !big) stickyHeader(key = "selection") { Box(Modifier.background(MaterialTheme.colorScheme.background)) { selection() } }
                    else if (selecting) item(key = "selection") { selection() }
                }
                if (!selecting && App.session.can(Perm.MANAGE_REQUESTS) && items.any { RequestStatus.of(it.int("status")) == RequestStatus.Pending }) {
                    item(key = "hint") {
                        Text(
                            stringResource(R.string.swipe_a_pending_request_right_to),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
                items(items, key = { it.int("id") }) { r ->
                    if (selecting) {
                        // While picking, cards don't swipe; a pending one gets a checkbox and is picked by tapping it.
                        val id = r.int("id")
                        val pending = RequestStatus.of(r.int("status")) == RequestStatus.Pending
                        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (pending) {
                                Checkbox(id in picked, { if (it) { if (id !in picked) picked.add(id) } else picked.remove(id) }, enabled = !bulkActs.busy)
                            }
                            Box(Modifier.weight(1f)) {
                                RequestCard(
                                    r, onChanged = ::changed,
                                    onTap = if (pending && !bulkActs.busy) ({ if (id in picked) picked.remove(id) else picked.add(id) }) else null,
                                )
                            }
                        }
                    } else {
                        Box(Modifier.padding(horizontal = 20.dp)) { SwipeToDecide(
                            r, swipeActs, decided,
                            onDecided = { approved ->
                                // Drop it straight away from the pending list; elsewhere refresh to show the new status.
                                if (filter == "pending") { items.remove(r); pages.total = (pages.total - 1).coerceAtLeast(0); onChanged() }
                                else changed()
                            },
                            onFailed = ::changed,
                        ) { RequestCard(r, onChanged = ::changed) } }
                    }
                }
                if (pages.loading) item { Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) { CircularProgressIndicator() } }
                if (!pages.loading && items.isEmpty()) {
                    item {
                        val error = pages.error
                        if (error != null) ErrorBox(error) { scope.launch { pages.more() } }
                        else if (pages.empty) EmptyBox(Icons.Outlined.Theaters, stringResource(R.string.no_requests_here))
                    }
                }
            }
        }
    }

    confirmBulk?.let { approve ->
        val pendingIds = items.filter { RequestStatus.of(it.int("status")) == RequestStatus.Pending }.map { it.int("id") }
        val ids = picked.filter { it in pendingIds }
        AlertDialog(
            onDismissRequest = { confirmBulk = null },
            guard = !approve,
            title = { Text(pluralStringResource(if (approve) R.plurals.approve_requests_title else R.plurals.decline_requests_title, ids.size, ids.size)) },
            text = { Text(stringResource(if (approve) R.string.approve_requests_body else R.string.decline_requests_body)) },
            confirmButton = {
                TextButton({
                    confirmBulk = null
                    bulkActs.run(onOk = { stopSelecting(); changed() }) {
                        val ok = decideRequests(ids, approve)
                        val failed = ids.size - ok
                        bulkActs.say(
                            if (failed == 0) App.plural(if (approve) R.plurals.requests_approved else R.plurals.requests_declined, ok, ok)
                            else App.str(if (approve) R.string.requests_approved_some else R.string.requests_declined_some, ok, failed)
                        )
                    }
                }, enabled = ids.isNotEmpty()) {
                    Text(stringResource(if (approve) R.string.approve else R.string.decline), color = if (approve) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton({ confirmBulk = null }) { Text(stringResource(R.string.lock_cancel)) } },
        )
    }
}

/**
 * Approves or declines the requests [ids], one after the other with POST /request/{id}/approve or /decline
 * (Seerr has no call for several at once). Returns how many worked; one that fails doesn't stop the rest.
 */
suspend fun decideRequests(ids: List<Int>, approve: Boolean): Int =
    // The whole batch is sent even if you leave the Requests tab meanwhile, so it is never half applied
    // without a result; the answer only shows if the screen is still there.
    kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
        var ok = 0
        for (id in ids) {
            try {
                App.api.post("/request/$id/${if (approve) "approve" else "decline"}")
                ok++
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {}
        }
        ok
    }

/** Movie/series details for a request's media, from the shared cache. */
@Composable
fun rememberMediaFor(r: JSONObject): JSONObject? {
    val media = r.obj("media")
    val type = media.str("mediaType") ?: r.str("type") ?: "movie"
    val tmdbId = media.int("tmdbId")
    val d by produceState(MediaCache.peek(type, tmdbId), tmdbId) {
        if (value == null) value = try { MediaCache.get(type, tmdbId) } catch (_: Exception) { null }
    }
    return d
}

/** Says whether a card is too narrow for large text: then the poster goes above the words, and the buttons lose their pictures. */
@Composable
private fun WithWidth(content: @Composable (narrow: Boolean) -> Unit) {
    if (!bigText()) content(false)
    else BoxWithConstraints { val narrow = maxWidth < 320.dp; Column { content(narrow) } }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RequestCard(r: JSONObject, onChanged: () -> Unit, onTap: (() -> Unit)? = null) {
    val nav = LocalNav.current
    val s = App.session
    val act = rememberActions()
    val media = r.obj("media")
    val type = media.str("mediaType") ?: r.str("type") ?: "movie"
    val tmdbId = media.int("tmdbId")
    val d = rememberMediaFor(r)
    val status = RequestStatus.of(r.int("status"))
    val is4k = r.bool("is4k")
    val avail = MediaStatus.of(media.intOrNull(if (is4k) "status4k" else "status"))
    val by = r.obj("requestedBy")
    val mine = by.int("id") == s.userId
    val manage = s.can(Perm.MANAGE_REQUESTS)
    var edit by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().clickable { if (onTap != null) onTap() else nav.openMedia(type, tmdbId) },
    ) {
        WithWidth { narrow ->
            val poster = @Composable {
                Box(Modifier.width(76.dp).aspectRatio(2f / 3f).clip(CtrlShapes.Poster).background(CtrlColors.Raised)) {
                    s.tmdb(d.str("posterPath"), "w185")?.let { AsyncImage(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                }
            }
            val words = @Composable {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        d.str("title") ?: d.str("name") ?: stringResource(R.string.loading), style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        listOfNotNull(year(d.str("releaseDate") ?: d.str("firstAirDate")), if (type == "tv") App.str(R.string.series_2) else App.str(R.string.movie_2)).joinToString(App.str(R.string.list_separator)),
                        style = CtrlType.Data, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (is4k) Pill("4K", MaterialTheme.colorScheme.tertiary)
                        RequestPill(status)
                        if (status == RequestStatus.Approved || status == RequestStatus.Completed) MediaStatusPill(avail)
                    }
                    val seasons = r.objs("seasons").map { it.int("seasonNumber") }.sorted()
                    if (type == "tv" && seasons.isNotEmpty()) {
                        Text(
                            stringResource(R.string.seasons_list, seasons.joinToString(", ")), style = MaterialTheme.typography.bodySmall,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(by.str("avatar"), by.str("displayName") ?: "?", 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.requested_by_time, by.str("displayName") ?: stringResource(R.string.someone), timeAgo(r.str("createdAt")).orEmpty()),
                            style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { nav.go("user/${by.int("id")}") },
                        )
                    }
                    r.obj("modifiedBy")?.let { m ->
                        if (status != RequestStatus.Pending) {
                            Text(
                                stringResource(if (status == RequestStatus.Declined) R.string.declined_by else R.string.approved_by, m.str("displayName") ?: "?", timeAgo(r.str("updatedAt")) ?: ""),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (narrow) Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { poster(); words() }
            else Row(Modifier.padding(12.dp)) { poster(); Spacer(Modifier.width(12.dp)); Box(Modifier.weight(1f)) { words() } }
            val canEdit = status == RequestStatus.Pending && (manage || mine)
            val canDelete = manage || (mine && status == RequestStatus.Pending)
            if ((manage && (status == RequestStatus.Pending || status == RequestStatus.Failed)) || canEdit || canDelete) {
                FlowRow(
                    Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (manage && status == RequestStatus.Pending) {
                        FilledTonalButton(enabled = !act.busy, onClick = {
                            act.run(App.str(R.string.approved), onOk = { onChanged() }) { App.api.post("/request/${r.int("id")}/approve") }
                        }) { if (!narrow) { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }; Text(stringResource(R.string.approve)) }
                        OutlinedButton(enabled = !act.busy, onClick = {
                            act.run(App.str(R.string.declined), onOk = { onChanged() }) { App.api.post("/request/${r.int("id")}/decline") }
                        }) { if (!narrow) { Icon(Icons.Outlined.Close, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }; Text(stringResource(R.string.decline)) }
                    }
                    if (manage && status == RequestStatus.Failed) {
                        FilledTonalButton(enabled = !act.busy, onClick = {
                            act.run(App.str(R.string.retrying), onOk = { onChanged() }) { App.api.post("/request/${r.int("id")}/retry") }
                        }) { if (!narrow) { Icon(Icons.Outlined.Refresh, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }; Text(stringResource(R.string.retry)) }
                    }
                    if (canEdit && d != null) {
                        OutlinedButton({ edit = true }) { if (!narrow) { Icon(Icons.Outlined.Edit, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }; Text(stringResource(R.string.edit)) }
                    }
                    if (canDelete) {
                        TextButton({ confirmDelete = true }) {
                            if (!narrow) { Icon(Icons.Outlined.Delete, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
                            Text(if (mine && status == RequestStatus.Pending && !manage) stringResource(R.string.cancel_request) else stringResource(R.string.lock_delete))
                        }
                    }
                }
            }
        }
    }

    if (edit && d != null) {
        RequestDialog(type, d, is4k, r, onDismiss = { edit = false }, onDone = { edit = false; onChanged() })
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            guard = true,
            title = { Text(stringResource(R.string.delete_this_request)) },
            text = { Text(stringResource(R.string.the_request_is_removed_from_seerr)) },
            confirmButton = {
                TextButton({
                    confirmDelete = false
                    act.run(App.str(R.string.request_deleted), onOk = { MediaCache.invalidate(type, tmdbId); onChanged() }) { App.api.delete("/request/${r.int("id")}") }
                }) { Text(stringResource(R.string.lock_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton({ confirmDelete = false }) { Text(stringResource(R.string.keep)) } },
        )
    }
}

/** Compact request row on a media page (no poster). */
@Composable
fun RequestInline(r: JSONObject, onChanged: () -> Unit, onEdit: () -> Unit) {
    val s = App.session
    val act = rememberActions()
    val status = RequestStatus.of(r.int("status"))
    val by = r.obj("requestedBy")
    val manage = s.can(Perm.MANAGE_REQUESTS)
    val mine = by.int("id") == s.userId
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth(),
    ) {
        val below = bigText()
        val state = @Composable {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (r.bool("is4k")) { Pill("4K", MaterialTheme.colorScheme.tertiary); Spacer(Modifier.width(6.dp)) }
                RequestPill(status)
            }
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(by.str("avatar"), by.str("displayName") ?: "?", 28.dp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(by.str("displayName") ?: stringResource(R.string.someone), fontWeight = FontWeight.SemiBold)
                    Text(timeAgo(r.str("createdAt")) ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!below) state()
            }
            if (below) state()
            val seasons = r.objs("seasons").map { it.int("seasonNumber") }.sorted()
            if (seasons.isNotEmpty()) Text(stringResource(R.string.seasons_list, seasons.joinToString(", ")), style = MaterialTheme.typography.bodySmall)
            if (status == RequestStatus.Pending && (manage || mine) || manage && status == RequestStatus.Failed) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                    if (manage && status == RequestStatus.Pending) {
                        FilledTonalButton({ act.run(App.str(R.string.approved), onOk = { onChanged() }) { App.api.post("/request/${r.int("id")}/approve") } }) { Text(stringResource(R.string.approve)) }
                        OutlinedButton({ act.run(App.str(R.string.declined), onOk = { onChanged() }) { App.api.post("/request/${r.int("id")}/decline") } }) { Text(stringResource(R.string.decline)) }
                    }
                    if (manage && status == RequestStatus.Failed) {
                        FilledTonalButton({ act.run(App.str(R.string.retrying), onOk = { onChanged() }) { App.api.post("/request/${r.int("id")}/retry") } }) { Text(stringResource(R.string.retry)) }
                    }
                    if (status == RequestStatus.Pending) TextButton(onEdit) { Text(stringResource(R.string.edit)) }
                }
            }
        }
    }
}

/** Small card for the "Recent requests" row on Discover. */
@Composable
fun RequestMiniCard(r: JSONObject) {
    val nav = LocalNav.current
    val d = rememberMediaFor(r)
    val media = r.obj("media")
    val type = media.str("mediaType") ?: "movie"
    val src = remember { MutableInteractionSource() }
    val by = r.obj("requestedBy")
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.width(280.dp).pressScale(src).clickable(src, null) { nav.openMedia(type, media.int("tmdbId")) },
    ) {
        Row(Modifier.padding(14.dp)) {
            Box(Modifier.width(56.dp).aspectRatio(2f / 3f).clip(CtrlShapes.Chip).background(CtrlColors.Raised)) {
                App.session.tmdb(d.str("posterPath"), "w154")?.let { AsyncImage(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(d.str("title") ?: d.str("name") ?: "…", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(by.str("displayName") ?: "", style = CtrlType.Data, color = CtrlColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                RequestPill(RequestStatus.of(r.int("status")))
            }
        }
    }
}

/** Pending requests can be swiped: right approves, left declines. Other cards don't move. */
@Composable
fun SwipeToDecide(
    r: JSONObject,
    act: Actions,
    decided: MutableList<Int>,
    onDecided: (Boolean) -> Unit,
    onFailed: () -> Unit,
    content: @Composable () -> Unit,
) {
    val canSwipe = App.session.can(Perm.MANAGE_REQUESTS) && RequestStatus.of(r.int("status")) == RequestStatus.Pending
    if (!canSwipe) { content(); return }
    val haptics = LocalHapticFeedback.current
    val id = r.int("id")
    val state = remember(r) { SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled) { it * 0.35f } }
    val decide by rememberUpdatedState { approve: Boolean ->
        if (id !in decided) {
            decided.add(id)
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            act.run(if (approve) App.str(R.string.approved) else App.str(R.string.declined), onOk = { onDecided(approve) }) {
                try { App.api.post("/request/$id/${if (approve) "approve" else "decline"}") }
                catch (e: Exception) { decided.remove(id); state.reset(); onFailed(); throw e }
            }
        }
    }
    // Only once the finger is lifted and the card has gone to a side: before that it can still be taken back.
    LaunchedEffect(state) {
        snapshotFlow { state.settledValue }.collect { if (it != SwipeToDismissBoxValue.Settled) decide(it == SwipeToDismissBoxValue.StartToEnd) }
    }
    SwipeToDismissBox(
        state = state,
        gesturesEnabled = id !in decided,
        backgroundContent = {
            val dir = state.dismissDirection
            val approve = dir == SwipeToDismissBoxValue.StartToEnd
            val color = when (dir) {
                SwipeToDismissBoxValue.StartToEnd -> CtrlColors.Accent
                SwipeToDismissBoxValue.EndToStart -> CtrlColors.Error
                else -> Color.Transparent
            }
            val onColor = if (approve) CtrlColors.OnAccent else CtrlColors.OnError
            Box(
                Modifier.fillMaxSize().clip(CtrlShapes.Card).background(color).padding(horizontal = 24.dp),
                contentAlignment = if (approve) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                if (dir != SwipeToDismissBoxValue.Settled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (approve) Icons.Outlined.Check else Icons.Outlined.Close, null, tint = onColor)
                        Spacer(Modifier.width(8.dp))
                        Text((if (approve) stringResource(R.string.approve) else stringResource(R.string.decline)).uppercase(), style = CtrlType.LabelStrong, color = onColor)
                    }
                }
            }
        },
    ) { content() }
}
