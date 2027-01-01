package com.vknxworks.seerrctrl.ui
import com.vknxworks.seerrctrl.ui.components.NoAutofill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import com.vknxworks.seerrctrl.ui.components.OutlinedTextField
import com.vknxworks.seerrctrl.ui.components.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.vknxworks.seerrctrl.data.deepCopy
import com.vknxworks.seerrctrl.data.humanize
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.vknxworks.seerrctrl.R

/** How to show the fields of a settings object. Keys can be dotted paths ("options.webhookUrl"). */
data class FormSpec(
    val labels: Map<String, String> = emptyMap(),
    val help: Map<String, String> = emptyMap(),
    val hide: Set<String> = emptySet(),
    val readOnly: Set<String> = emptySet(),
    /** Fields whose value can be null: "int", "string", "bool" or "intlist". */
    val types: Map<String, String> = emptyMap(),
    val choices: Map<String, List<Pair<String, String>>> = emptyMap(),
    val multiline: Set<String> = emptySet(),
    /** Fields listed here come first, in this order. */
    val order: List<String> = emptyList(),
    /** Shown also when the answer leaves them out (Seerr does while they aren't set), and only sent with a value. */
    val also: List<String> = emptyList(),
)

/** An editable copy of a JSON object. Edits bump [version] so Compose redraws. */
class FormState(initial: JSONObject) {
    var obj: JSONObject = initial.deepCopy()
        private set

    /** What the server has, as far as known: read, or last saved. */
    private var there: JSONObject = initial.deepCopy()
    var version by mutableIntStateOf(0)
        private set
    var dirty by mutableStateOf(false)
        private set

    fun reset(o: JSONObject) { obj = o.deepCopy(); there = o.deepCopy(); version++; dirty = false; unfinished.clear() }

    /** Fields whose text can't be saved: an emptied port, a lone minus. What the server has stays in [obj] meanwhile. */
    private val unfinished = mutableStateMapOf<String, Boolean>()
    val complete: Boolean get() = unfinished.isEmpty()

    fun unfinished(path: String) { unfinished[path] = true }

    fun get(path: String): Any? = at(obj, path).takeIf { it != JSONObject.NULL }

    private fun at(o: JSONObject, path: String): Any? {
        var cur: Any? = o
        for (p in path.split('.')) cur = (cur as? JSONObject)?.opt(p)
        return cur
    }

    /** Whether the server has nothing at [path]. */
    fun hasNothing(path: String): Boolean = at(there, path).let { it == null || it == JSONObject.NULL }

    /** From a field: what the server left out stays left out while nothing is filled in. */
    fun put(path: String, value: Any?) {
        val empty = value == null || value == "" || value is JSONArray && value.length() == 0
        if (!empty || at(there, path) != null) return set(path, value)
        val parent = if ('.' in path) at(obj, path.substringBeforeLast('.')) as? JSONObject else obj
        parent?.remove(path.substringAfterLast('.'))
        unfinished.remove(path)
        version++; dirty = true
    }

    fun set(path: String, value: Any?) {
        val parts = path.split('.')
        var cur = obj
        for (p in parts.dropLast(1)) {
            cur = cur.optJSONObject(p) ?: JSONObject().also { cur.put(p, it) }
        }
        cur.put(parts.last(), value ?: JSONObject.NULL)
        unfinished.remove(path)
        version++; dirty = true
    }

    fun saved() { there = obj.deepCopy(); dirty = false }

    /** The server changed [path], if this form has it. What is typed and not saved stays, and there is nothing more to save than before. */
    fun fromServer(path: String, value: Any?) {
        if (get(path) == null) return
        val before = dirty
        set(path, value)
        dirty = before
    }
}

/**
 * Keys whose values are credentials: passwords (SMTP authPass), API keys, tokens (Telegram botAPI), and
 * webhook URLs that embed a token (Discord/Slack webhookUrl). Masked until "show" is tapped.
 */
private val SECRET = Regex("(?i)((?<!by)pass|password|secret|token|apikey|api_key|botapi|key$|webhook_?url|authheader|authuser|privatekey)")

/** Renders every field of [state] (or of the nested object at [prefix]) as inputs. */
@Composable
fun JsonFields(state: FormState, spec: FormSpec = FormSpec(), prefix: String = "") {
    state.version // subscribe
    val o = (if (prefix.isEmpty()) state.obj else state.get(prefix) as? JSONObject) ?: return
    val keys = o.keys().asSequence().toList().let { k -> k + spec.also.filter { it.substringBeforeLast('.', "") == prefix }.map { it.substringAfterLast('.') }.filter { it !in k } }
    val ordered = spec.order.mapNotNull { k -> k.removePrefix(if (prefix.isEmpty()) "" else "$prefix.").takeIf { it in keys && !it.contains('.') } } +
        keys.filter { k -> (if (prefix.isEmpty()) k else "$prefix.$k") !in spec.order }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ordered.forEach { k ->
            val path = if (prefix.isEmpty()) k else "$prefix.$k"
            if (path in spec.hide || k in spec.hide) return@forEach
            JsonField(state, spec, path, k, o.opt(k))
        }
    }
}

@Composable
private fun JsonField(state: FormState, spec: FormSpec, path: String, key: String, raw: Any?) {
    val label = spec.labels[path] ?: spec.labels[key] ?: humanize(key)
    val help = spec.help[path] ?: spec.help[key]
    val ro = path in spec.readOnly || key in spec.readOnly
    val forced = spec.types[path] ?: spec.types[key]
    val value = if (raw == JSONObject.NULL) null else raw
    val choices = spec.choices[path] ?: spec.choices[key]

    val kind = SettingKinds.of(key, value, forced)
    when {
        choices != null -> {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                Dropdown(label, choices, value?.toString() ?: "", enabled = !ro) { v ->
                    val asInt = (value is Number || forced == "int") && v.toIntOrNull() != null
                    state.put(path, if (asInt) v.toInt() else v)
                }
                help?.let { HelpText(it) }
            }
        }
        kind == SettingKind.SWITCH -> {
            val b = value as? Boolean ?: false
            ListItem(
                headlineContent = { Text(label) },
                supportingContent = help?.let { { Text(it) } },
                trailingContent = { Switch(b, { state.set(path, it) }, enabled = !ro) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
        kind == SettingKind.GROUP -> {
            Text(
                label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 2.dp),
            )
            JsonFields(state, spec, path)
        }
        kind == SettingKind.LIST -> {
            val list = value as? JSONArray ?: JSONArray()
            val objects = (0 until list.length()).any { list.opt(it) is JSONObject || list.opt(it) is JSONArray }
            if (objects) {
                ListItem(
                    headlineContent = { Text(label) },
                    supportingContent = { Text(stringResource(R.string.entries_edit_in_the_web_ui, list.length())) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
            } else {
                val numeric = list.length() > 0 && list.opt(0) is Number || forced == "intlist"
                val text = (0 until list.length()).joinToString(", ") { list.opt(it).toString() }
                TypedInput(
                    state, path, label, help, text, ro, number = false,
                    taken = { !numeric || TypedNumbers.mayBeList(it) },
                    worth = { if (numeric) TypedNumbers.list(it) else TypedNumbers.words(it) },
                ) { state.put(path, JSONArray(it)) }
            }
        }
        kind == SettingKind.NUMBER -> {
            val text = when (value) {
                null -> ""
                is Double -> if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
                else -> value.toString()
            }
            // Only a number that is known to be optional, or that the server has nothing for, may be left empty.
            TypedInput(
                state, path, label, help, text, ro, number = true,
                taken = TypedNumbers::mayBeOne, worth = TypedNumbers::one,
                finished = { TypedNumbers.one(it) != null || it.isEmpty() && (forced != null || state.hasNothing(path)) },
            ) { state.put(path, it) }
        }
        kind == SettingKind.UNSET -> ListItem(
            headlineContent = { Text(label) },
            supportingContent = { Text(stringResource(R.string.setting_not_set)) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        else -> {
            TextInput(
                label, help, value?.toString() ?: "", ro,
                multiline = path in spec.multiline || key in spec.multiline,
                secret = SECRET.containsMatchIn(key) && !key.contains("Enabled") && !key.endsWith("Id"),
                number = false,
                email = key.contains("email", ignoreCase = true),
            ) { state.put(path, it) }
        }
    }
}

@Composable
private fun HelpText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
}

/**
 * A field whose value isn't its text. The text stands as it was typed until the value changes from elsewhere.
 * One that isn't [finished] is marked, and nothing can be saved until it is.
 */
@Composable
private fun <T> TypedInput(
    state: FormState, path: String, label: String, help: String?, value: String, readOnly: Boolean, number: Boolean,
    taken: (String) -> Boolean, worth: (String) -> T, finished: (String) -> Boolean = { true }, onChange: (T) -> Unit,
) {
    var typed by remember(state) { mutableStateOf<String?>(null) }
    var sent by remember(state) { mutableStateOf(worth(value)) }
    if (sent != worth(value)) { typed = null; sent = worth(value) } // changed from elsewhere
    val text = typed ?: value
    TextInput(label, help, text, readOnly, multiline = false, secret = false, number = number, wrong = typed != null && !finished(text)) { t ->
        val line = t.trimStart().let { if (number) it.trimEnd() else it.replace('\n', ' ') }
        if (taken(line)) {
            typed = line
            if (finished(line)) { sent = worth(line); onChange(worth(line)) } else state.unfinished(path)
        }
    }
}

@Composable
private fun TextInput(
    label: String, help: String?, value: String, readOnly: Boolean,
    multiline: Boolean, secret: Boolean, number: Boolean, wrong: Boolean = false, email: Boolean = false, onChange: (String) -> Unit,
) {
    var show by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        NoAutofill(enabled = secret) // A service's API key isn't a login to save in a password manager.
        OutlinedTextField(
            value = value, onValueChange = onChange, label = { Text(label) }, readOnly = readOnly, enabled = !readOnly, isError = wrong,
            singleLine = !multiline, minLines = if (multiline) 3 else 1,
            visualTransformation = if (secret && !show) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (secret) ({
                Row {
                    IconButton({ show = !show }) { Icon(if (show) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, stringResource(R.string.show)) }
                    // Text in a switched-off field can't be selected.
                    if (readOnly && value.isNotEmpty()) {
                        IconButton({ copySensitive(context, value) }) { Icon(Icons.Outlined.ContentCopy, stringResource(R.string.push_copy)) }
                    }
                }
            }) else null,
            keyboardOptions = KeyboardOptions(
                keyboardType = when {
                    number -> KeyboardType.Number
                    secret -> KeyboardType.Password
                    email -> KeyboardType.Email
                    else -> KeyboardType.Text
                },
                // Addresses, names and codes: the keyboard mustn't turn them into words it knows.
                autoCorrectEnabled = false,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        help?.let { HelpText(it) }
    }
}
