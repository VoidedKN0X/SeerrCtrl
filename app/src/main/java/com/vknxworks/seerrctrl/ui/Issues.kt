package com.vknxworks.seerrctrl.ui

import com.vknxworks.seerrctrl.ui.theme.pulseBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.ReportProblem
import com.vknxworks.seerrctrl.ui.components.AlertDialog
import com.vknxworks.seerrctrl.ui.components.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import com.vknxworks.seerrctrl.ui.components.CtrlDropdownMenu
import com.vknxworks.seerrctrl.ui.components.CtrlMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import com.vknxworks.seerrctrl.ui.components.FilledTonalButton
import com.vknxworks.seerrctrl.ui.components.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.vknxworks.seerrctrl.ui.components.OutlinedButton
import com.vknxworks.seerrctrl.ui.components.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.vknxworks.seerrctrl.App
import com.vknxworks.seerrctrl.data.IssueTypes
import com.vknxworks.seerrctrl.data.Perm
import com.vknxworks.seerrctrl.data.int
import com.vknxworks.seerrctrl.data.jsonOf
import com.vknxworks.seerrctrl.data.obj
import com.vknxworks.seerrctrl.data.objs
import com.vknxworks.seerrctrl.data.prettyDateTime
import com.vknxworks.seerrctrl.data.str
import com.vknxworks.seerrctrl.data.timeAgo
import kotlinx.coroutines.launch
import org.json.JSONObject
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.vknxworks.seerrctrl.R
import com.vknxworks.seerrctrl.ui.components.CtrlBottomBarClearance
import com.vknxworks.seerrctrl.ui.theme.CtrlColors
import com.vknxworks.seerrctrl.ui.theme.CtrlShapes

private fun issueWhere(i: JSONObject): String? {
    val s = i.int("problemSeason")
    val e = i.int("problemEpisode")
    return when {
        s > 0 && e > 0 -> App.str(R.string.season_episode, s, e)
        s > 0 -> App.str(R.string.season_2, s)
        else -> null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssuesTab() {
    var filter by rememberSaveable { mutableStateOf("open") }
    var sort by rememberSaveable { mutableStateOf("added") }
    var reloadKey by remember { mutableIntStateOf(0) }
    val items = remember(filter, sort, reloadKey) { mutableStateListOf<JSONObject>() }
    var total by remember(filter, sort, reloadKey) { mutableIntStateOf(-1) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val list = rememberLazyListState()
    ScrollToTopOnReselect(MainTab.ISSUES, list)
    val scope = rememberCoroutineScope()

    suspend fun more() {
        if (loading || (total >= 0 && items.size >= total)) return
        loading = true; error = null
        try {
            val j = App.api.obj("/issue", mapOf("take" to 20, "skip" to items.size, "filter" to filter, "sort" to sort))
            items.addAll(j.objs("results").filter { r -> items.none { it.int("id") == r.int("id") } })
            total = j.obj("pageInfo").int("results", items.size)
        } catch (e: Exception) { error = e.message }
        loading = false
    }
    LaunchedEffect(filter, sort, reloadKey) { more() }
    val nearEnd by remember { derivedStateOf { (list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) >= list.layoutInfo.totalItemsCount - 4 } }
    LaunchedEffect(nearEnd) { if (nearEnd && items.isNotEmpty()) more() }

    Column(Modifier.fillMaxSize()) {
        TabTitle(stringResource(R.string.issues))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("open" to App.str(R.string.open), "resolved" to App.str(R.string.resolved), "all" to App.str(R.string.all)).forEach { (k, l) -> FilterChip(filter == k, { filter = k }, label = { Text(l, maxLines = 1, overflow = TextOverflow.Ellipsis) }) }
            FilterChip(sort == "modified", { sort = if (sort == "added") "modified" else "added" }, label = { Text(stringResource(R.string.recently_changed), maxLines = 1, overflow = TextOverflow.Ellipsis) })
        }
        PullToRefreshBox(false, { reloadKey++ }, Modifier.fillMaxSize()) {
            LazyColumn(state = list, contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = CtrlBottomBarClearance), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.int("id") }) { i -> IssueCard(i) }
                if (loading) item { Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) { CircularProgressIndicator() } }
                if (!loading && items.isEmpty()) {
                    item {
                        if (error != null) ErrorBox(error!!) { scope.launch { more() } }
                        else EmptyBox(Icons.Outlined.CheckCircle, if (filter == "open") stringResource(R.string.no_open_issues) else stringResource(R.string.no_issues))
                    }
                }
            }
        }
    }
}

@Composable
private fun IssueCard(i: JSONObject) {
    val nav = LocalNav.current
    val fake = JSONObject().put("media", i.obj("media"))
    val d = rememberMediaFor(fake)
    val open = i.int("status") == 1
    val by = i.obj("createdBy")
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().clickable { nav.go("issue/${i.int("id")}") },
    ) {
        Row(Modifier.padding(12.dp)) {
            Box(Modifier.width(64.dp).aspectRatio(2f / 3f).clip(CtrlShapes.Poster).background(CtrlColors.Raised)) {
                App.session.tmdb(d.str("posterPath"), "w154")?.let { AsyncImage(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(d.str("title") ?: d.str("name") ?: "…", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Pill(IssueTypes.name(i.int("issueType")), CtrlColors.Muted)
                    Pill(if (open) stringResource(R.string.open) else stringResource(R.string.resolved), if (open) CtrlColors.AccentText else CtrlColors.Inactive)
                }
                issueWhere(i)?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                i.objs("comments").firstOrNull()?.str("message")?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    pluralStringResource(R.plurals.issue_byline, i.objs("comments").size, i.objs("comments").size, by.str("displayName") ?: stringResource(R.string.someone), timeAgo(i.str("createdAt")) ?: ""),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** One issue with its comment thread; managers (and the reporter) can resolve, reopen or delete it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueScreen(id: Int) {
    val nav = LocalNav.current
    val closeScreen = rememberCloseScreen()
    val s = App.session
    val act = rememberActions()
    val load = rememberLoad(id) { App.api.obj("/issue/$id") }
    var reply by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<JSONObject?>(null) }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.pulseBackground(),
        topBar = {
            BackBar(stringResource(R.string.issue_2, id), { nav.back() }) {
                val i = load.value
                if (i != null && (s.can(Perm.MANAGE_ISSUES) || i.obj("createdBy").int("id") == s.userId)) {
                    IconButton({ confirmDelete = true }) { Icon(Icons.Outlined.Delete, stringResource(R.string.delete_issue)) }
                }
            }
        },
        bottomBar = {
            val i = load.value
            if (i != null) Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(reply, { reply = it }, placeholder = { Text(stringResource(R.string.add_a_comment)) }, modifier = Modifier.weight(1f), maxLines = 4)
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        enabled = reply.isNotBlank() && !act.busy,
                        onClick = {
                            val sent = reply
                            // What was typed while Seerr answered stays.
                            act.run(onOk = { if (reply == sent) reply = ""; load.reload(silent = true) }) {
                                App.api.post("/issue/${i.int("id")}/comment", jsonOf("message" to sent.trim()))
                            }
                        },
                    ) { Icon(Icons.AutoMirrored.Outlined.Send, stringResource(R.string.send)) }
                }
            }
        },
    ) { pad ->
        Loaded(load, Modifier.padding(pad)) { i ->
            val media = i.obj("media")
            val type = media.str("mediaType") ?: "movie"
            val d = rememberMediaFor(JSONObject().put("media", media))
            val open = i.int("status") == 1
            val canManage = s.can(Perm.MANAGE_ISSUES) || i.obj("createdBy").int("id") == s.userId
            LazyColumn(Modifier.padding(pad), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(Modifier.clickable { nav.openMedia(type, media.int("tmdbId")) }) {
                        Box(Modifier.width(80.dp).aspectRatio(2f / 3f).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            s.tmdb(d.str("posterPath"), "w185")?.let { AsyncImage(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(d.str("title") ?: d.str("name") ?: "…", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Pill(stringResource(R.string.issue_title, IssueTypes.name(i.int("issueType"))), MaterialTheme.colorScheme.secondary)
                                Pill(if (open) stringResource(R.string.open) else stringResource(R.string.resolved), if (open) Status.pending else Status.available)
                            }
                            issueWhere(i)?.let { Text(it) }
                            Text(
                                stringResource(R.string.reported_by, i.obj("createdBy").str("displayName") ?: "?", prettyDateTime(i.str("createdAt")) ?: ""),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (canManage) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (open) {
                                FilledTonalButton({
                                    act.run(App.str(R.string.marked_as_resolved), onOk = { load.reload(silent = true) }) { App.api.post("/issue/${i.int("id")}/resolved") }
                                }) { Icon(Icons.Outlined.CheckCircle, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.resolve)) }
                            } else {
                                OutlinedButton({
                                    act.run(App.str(R.string.reopened), onOk = { load.reload(silent = true) }) { App.api.post("/issue/${i.int("id")}/open") }
                                }) { Icon(Icons.AutoMirrored.Outlined.Undo, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.reopen)) }
                            }
                        }
                    }
                }
                items(i.objs("comments"), key = { it.int("id") }) { c ->
                    Comment(c, onEdit = { editing = c }, onDelete = {
                        act.run(App.str(R.string.comment_deleted), onOk = { load.reload(silent = true) }) { App.api.delete("/issueComment/${c.int("id")}") }
                    })
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            guard = true,
            title = { Text(stringResource(R.string.delete_this_issue)) },
            confirmButton = {
                TextButton({
                    confirmDelete = false
                    act.run(App.str(R.string.issue_deleted), onOk = { closeScreen() }) { App.api.delete("/issue/$id") }
                }) { Text(stringResource(R.string.lock_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton({ confirmDelete = false }) { Text(stringResource(R.string.lock_cancel)) } },
        )
    }
    editing?.let { c ->
        var text by remember(c) { mutableStateOf(c.str("message") ?: "") }
        var refused by remember(c) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(stringResource(R.string.edit_comment)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(text, { text = it }, minLines = 3, enabled = !act.busy, modifier = Modifier.fillMaxWidth())
                    DialogState(act, refused)
                }
            },
            confirmButton = {
                TextButton({
                    act.run(
                        onOk = { if (editing === c) editing = null; load.reload(silent = true) },
                        onRefused = { if (editing === c) refused = it else act.say(it) },
                    ) { App.api.put("/issueComment/${c.int("id")}", jsonOf("message" to text.trim())) }
                }, enabled = !act.busy) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton({ editing = null }) { Text(stringResource(R.string.lock_cancel)) } },
        )
    }
}

@Composable
private fun Comment(c: JSONObject, onEdit: () -> Unit, onDelete: () -> Unit) {
    val s = App.session
    val user = c.obj("user")
    val mine = user.int("id") == s.userId
    var menu by remember { mutableStateOf(false) }
    Row {
        Avatar(user.str("avatar"), user.str("displayName") ?: "?", 36.dp)
        Spacer(Modifier.width(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh), modifier = Modifier.weight(1f)) {
            Column(Modifier.padding(start = 12.dp, top = 4.dp, bottom = 12.dp, end = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(user.str("displayName") ?: stringResource(R.string.someone), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(timeAgo(c.str("createdAt")) ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (mine || s.can(Perm.MANAGE_ISSUES)) {
                        Box {
                            IconButton({ menu = true }) { Icon(Icons.Outlined.MoreVert, stringResource(R.string.tab_more)) }
                            CtrlDropdownMenu(menu, { menu = false }) {
                                if (mine) CtrlMenuItem({ Text(stringResource(R.string.edit)) }, { menu = false; onEdit() }, leadingIcon = { Icon(Icons.Outlined.Edit, null) })
                                CtrlMenuItem({ Text(stringResource(R.string.lock_delete)) }, { menu = false; onDelete() }, leadingIcon = { Icon(Icons.Outlined.Delete, null) }, destructive = true)
                            }
                        }
                    }
                }
                Text(c.str("message") ?: "", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
