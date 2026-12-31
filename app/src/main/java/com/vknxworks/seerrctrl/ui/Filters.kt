package com.vknxworks.seerrctrl.ui

import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.vknxworks.seerrctrl.ui.components.Button
import com.vknxworks.seerrctrl.ui.components.CtrlExposedDropdownMenu
import com.vknxworks.seerrctrl.ui.components.CtrlMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import com.vknxworks.seerrctrl.ui.components.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import com.vknxworks.seerrctrl.ui.components.ModalBottomSheet
import com.vknxworks.seerrctrl.ui.components.OutlinedButton
import com.vknxworks.seerrctrl.ui.components.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.vknxworks.seerrctrl.App
import com.vknxworks.seerrctrl.data.int
import com.vknxworks.seerrctrl.data.objects
import com.vknxworks.seerrctrl.data.str
import androidx.compose.ui.res.stringResource
import com.vknxworks.seerrctrl.R

// A getter, not a stored value: the labels follow a language change while the app is open.
private val movieSorts: List<Pair<String, String>> get() = listOf(
    "popularity.desc" to App.str(R.string.most_popular), "popularity.asc" to App.str(R.string.least_popular),
    "primary_release_date.desc" to App.str(R.string.newest), "primary_release_date.asc" to App.str(R.string.oldest),
    "vote_average.desc" to App.str(R.string.highest_rated), "vote_average.asc" to App.str(R.string.lowest_rated),
    "vote_count.desc" to App.str(R.string.most_votes), "revenue.desc" to App.str(R.string.highest_revenue),
    "original_title.asc" to App.str(R.string.title_a_z), "original_title.desc" to App.str(R.string.title_z_a),
)
private val tvSorts: List<Pair<String, String>> get() = listOf(
    "popularity.desc" to App.str(R.string.most_popular), "popularity.asc" to App.str(R.string.least_popular),
    "first_air_date.desc" to App.str(R.string.newest), "first_air_date.asc" to App.str(R.string.oldest),
    "vote_average.desc" to App.str(R.string.highest_rated), "vote_average.asc" to App.str(R.string.lowest_rated),
    "vote_count.desc" to App.str(R.string.most_votes), "original_name.asc" to App.str(R.string.title_a_z), "original_name.desc" to App.str(R.string.title_z_a),
)

/** The discover filters from the web UI: sort, genres, dates, language, runtime, rating, streaming services. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverFilterSheet(tv: Boolean, current: Map<String, Any?>, onDismiss: () -> Unit, onApply: (Map<String, Any?>) -> Unit) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFrom = if (tv) "firstAirDateGte" else "primaryReleaseDateGte"
    val dateTo = if (tv) "firstAirDateLte" else "primaryReleaseDateLte"
    val region = App.session.streamingRegion

    var sort by remember { mutableStateOf(current["sortBy"]?.toString() ?: "popularity.desc") }
    val genres = remember { mutableStateListOf<Int>().apply { addAll(current["genre"]?.toString()?.split(',')?.mapNotNull { it.toIntOrNull() }.orEmpty()) } }
    var from by remember { mutableStateOf(current[dateFrom]?.toString()?.take(4).orEmpty()) }
    var to by remember { mutableStateOf(current[dateTo]?.toString()?.take(4).orEmpty()) }
    var lang by remember { mutableStateOf(current["language"]?.toString().orEmpty()) }
    var runtime by remember {
        mutableStateOf(
            (current["withRuntimeGte"]?.toString()?.toFloatOrNull() ?: 0f)..(current["withRuntimeLte"]?.toString()?.toFloatOrNull() ?: 400f)
        )
    }
    var rating by remember {
        mutableStateOf((current["voteAverageGte"]?.toString()?.toFloatOrNull() ?: 0f)..(current["voteAverageLte"]?.toString()?.toFloatOrNull() ?: 10f))
    }
    var minVotes by remember { mutableStateOf(current["voteCountGte"]?.toString().orEmpty()) }
    val providers = remember { mutableStateListOf<Int>().apply { addAll(current["watchProviders"]?.toString()?.split('|', ',')?.mapNotNull { it.toIntOrNull() }.orEmpty()) } }

    val genreList = rememberLoad(tv, "genres") { App.api.arr(if (tv) "/genres/tv" else "/genres/movie").objects() }
    val langList = rememberLoad("languages") { App.api.arr("/languages").objects().sortedBy { it.str("english_name") } }
    val providerList = rememberLoad(tv, region, "providers") {
        App.api.arr(if (tv) "/watchproviders/tv" else "/watchproviders/movies", mapOf("watchRegion" to region)).objects()
    }

    ModalBottomSheet(onDismiss, sheetState = sheet) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.filters), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            Dropdown(stringResource(R.string.sort_by), (if (tv) tvSorts else movieSorts), sort) { sort = it }

            Label(stringResource(R.string.release_year))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    from, { from = it.filter(Char::isDigit).take(4) }, label = { Text(stringResource(R.string.from)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    to, { to = it.filter(Char::isDigit).take(4) }, label = { Text(stringResource(R.string.to)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                )
            }

            genreList.value?.let { list ->
                Label(stringResource(R.string.genres))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    list.forEach { g ->
                        val id = g.int("id")
                        FilterChip(id in genres, { if (id in genres) genres.remove(id) else genres.add(id) }, label = { Text(g.str("name") ?: "") })
                    }
                }
            }

            langList.value?.let { list ->
                Dropdown(
                    stringResource(R.string.original_language),
                    listOf("" to App.str(R.string.any)) + list.map { (it.str("iso_639_1") ?: "") to (it.str("english_name") ?: it.str("iso_639_1") ?: "") },
                    lang,
                ) { lang = it }
            }

            Label(stringResource(R.string.runtime_min, runtime.start.toInt(), runtime.endInclusive.toInt()))
            RangeSlider(runtime, { runtime = it }, valueRange = 0f..400f, steps = 39, modifier = Modifier.edgeToItself())

            Label(stringResource(R.string.tmdb_rating, "%.1f".format(rating.start), "%.1f".format(rating.endInclusive)))
            RangeSlider(rating, { rating = it }, valueRange = 0f..10f, steps = 19, modifier = Modifier.edgeToItself())

            OutlinedTextField(
                minVotes, { minVotes = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.minimum_number_of_votes)) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(),
            )

            providerList.value?.takeIf { it.isNotEmpty() }?.let { list ->
                Label(stringResource(R.string.streaming_services, region))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    list.take(60).forEach { p ->
                        val id = p.int("id")
                        FilterChip(
                            id in providers, { if (id in providers) providers.remove(id) else providers.add(id) },
                            label = { Text(p.str("name") ?: "") },
                            leadingIcon = p.str("logoPath")?.let { logo -> { AsyncImage(App.session.tmdb(logo, "w92"), null, Modifier.size(18.dp)) } },
                        )
                    }
                }
            }

            val reset = @Composable { m: Modifier ->
                OutlinedButton(
                    onClick = {
                        onApply(current.filterKeys { it in setOf("keywords", "studio", "network") })
                    },
                    modifier = m,
                ) { Text(stringResource(R.string.reset)) }
            }
            val apply = @Composable { m: Modifier ->
                Button(
                    onClick = {
                        val m = current.toMutableMap()
                        fun set(k: String, v: Any?) { if (v == null || v.toString().isEmpty()) m.remove(k) else m[k] = v }
                        set("sortBy", sort.takeIf { it != "popularity.desc" })
                        set("genre", genres.joinToString(","))
                        set(dateFrom, from.takeIf { it.length == 4 }?.let { "$it-01-01" })
                        set(dateTo, to.takeIf { it.length == 4 }?.let { "$it-12-31" })
                        set("language", lang)
                        set("withRuntimeGte", runtime.start.toInt().takeIf { it > 0 })
                        set("withRuntimeLte", runtime.endInclusive.toInt().takeIf { it < 400 })
                        set("voteAverageGte", rating.start.takeIf { it > 0f })
                        set("voteAverageLte", rating.endInclusive.takeIf { it < 10f })
                        set("voteCountGte", minVotes)
                        set("watchProviders", providers.joinToString("|"))
                        set("watchRegion", region.takeIf { providers.isNotEmpty() })
                        onApply(m)
                    },
                    modifier = m,
                ) { Text(stringResource(R.string.apply)) }
            }
            // Side by side, large words would break in the middle.
            if (bigText()) Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { reset(Modifier.fillMaxWidth()); apply(Modifier.fillMaxWidth()) }
            else Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) { reset(Modifier.weight(1f)); apply(Modifier.weight(1f)) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Label(text: String) = Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

/** A read-only dropdown over (value, label) pairs. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dropdown(label: String, options: List<Pair<String, String>>, selected: String, modifier: Modifier = Modifier, enabled: Boolean = true, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(open, { if (enabled) open = it }, modifier) {
        OutlinedTextField(
            value = options.firstOrNull { it.first == selected }?.second ?: selected,
            onValueChange = {}, readOnly = true, enabled = enabled, label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
        )
        CtrlExposedDropdownMenu(open, { open = false }) {
            options.forEach { (v, l) -> CtrlMenuItem(text = { Text(l) }, onClick = { onSelect(v); open = false }) }
        }
    }
}

/**
 * Keeps Android's Back gesture off a slider that starts near the edge. A handle at its end sticks out
 * of the slider, so the strip is wider than the slider itself.
 */
private fun Modifier.edgeToItself(): Modifier = systemGestureExclusion { c ->
    Rect(-c.size.width / 4f, 0f, c.size.width * 1.25f, c.size.height.toFloat())
}
