package com.vknxworks.seerrctrl.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vknxworks.seerrctrl.data.int
import com.vknxworks.seerrctrl.data.obj
import com.vknxworks.seerrctrl.data.objs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import org.json.JSONObject

/**
 * A list from Seerr that loads page by page. Each filter, search or pull has its own (`remember` with those keys),
 * so a load that was replaced can't write into the new list. Within one list, only the load that still counts
 * writes the result, the error and [loading], and one that was ended doesn't hold up the next.
 */
@Stable
class Pages(private val load: suspend (skip: Int) -> JSONObject) {
    val items = mutableStateListOf<JSONObject>()

    /** How many there are at the server; -1 until it has answered. */
    var total by mutableIntStateOf(-1)
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var current: Job? = null

    /** The server's answer is there, and the list is empty. */
    val empty get() = !loading && error == null && total >= 0 && items.isEmpty()

    suspend fun more() {
        if (current?.isActive == true || (total >= 0 && items.size >= total)) return
        val me = currentCoroutineContext().job
        current = me; loading = true; error = null
        try {
            val j = load(items.size)
            if (current !== me) return
            items.addAll(j.objs("results").filter { r -> items.none { it.int("id") == r.int("id") } })
            total = j.obj("pageInfo").int("results", items.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (current === me) error = e.message ?: e.toString()
        } finally {
            if (current === me) { current = null; loading = false }
        }
    }
}
