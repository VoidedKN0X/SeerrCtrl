package com.vknxworks.seerrctrl.data

import android.content.SharedPreferences
import com.vknxworks.seerrctrl.data.lock.TwicePrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.concurrent.Executor

/** Going on without what can't be read never opens the sign-in to somebody without the PIN. */
class SavedTest {
    @get:Rule val folder = TemporaryFolder()
    private var erased = 0
    private var canErase = true
    private val erase = { if (canErase) erased++; canErase }

    private class Mem : SharedPreferences {
        private var held = mapOf<String, Any?>()
        var full = false
        var onCommit: (Map<String, Any?>) -> Unit = {}
        override fun getAll() = held
        override fun contains(key: String) = key in held
        override fun getString(key: String, d: String?) = held[key] as String? ?: d
        override fun getInt(key: String, d: Int) = held[key] as Int? ?: d
        override fun getLong(key: String, d: Long) = held[key] as Long? ?: d
        override fun getFloat(key: String, d: Float) = held[key] as Float? ?: d
        override fun getBoolean(key: String, d: Boolean) = held[key] as Boolean? ?: d
        override fun getStringSet(key: String, d: Set<String>?): Set<String>? = d
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun edit() = object : SharedPreferences.Editor {
            var next = held
            private fun with(k: String, v: Any?) = apply { next = next + (k to v) }
            override fun putString(k: String, v: String?) = with(k, v)
            override fun putStringSet(k: String, v: Set<String>?) = with(k, v)
            override fun putInt(k: String, v: Int) = with(k, v)
            override fun putLong(k: String, v: Long) = with(k, v)
            override fun putFloat(k: String, v: Float) = with(k, v)
            override fun putBoolean(k: String, v: Boolean) = with(k, v)
            override fun remove(k: String) = apply { next = next - k }
            override fun clear() = apply { next = emptyMap() }
            override fun commit(): Boolean { if (full) return false; held = next; onCommit(next); return true }
            override fun apply() { held = next }
        }
    }

    private lateinit var dir: File
    @Before fun setUp() { dir = folder.newFolder() }
    @org.junit.After fun writable() { dir.walk().forEach { it.setWritable(true) } }

    /** The app starts again with what is on the disk. */
    private fun next() = listOf("a", "b", "c").map { TwicePrefs(mems.getValue(it), File(dir, "$it.xml"), File(place(it), "$it.copy"), null, Executor { r -> r.run() }) }
    private fun full(name: String, on: Boolean) {
        mems.getValue(name).full = on
        place(name).setWritable(!on)
        // As root this would say nothing.
        assertEquals("the folder can be written to", !on, runCatching { File(place(name), "probe").run { createNewFile() && delete() } }.getOrDefault(false))
    }
    private fun lost(p: List<TwicePrefs>) = p[0].getBoolean("settings_lost", false)

    /** As sealWanted counts it. */
    private fun notify(p: List<TwicePrefs>) = p[2].getBoolean("notify_enabled", true) && !lost(p)

    private val mems = mutableMapOf<String, Mem>()
    private fun place(name: String) = File(dir, "$name.d").apply { mkdirs() }
    private fun prefs(name: String, damaged: Boolean): TwicePrefs {
        val file = File(dir, "$name.xml"); val copy = File(place(name), "$name.copy")
        val mem = Mem().also { mems[name] = it }
        if (damaged) { file.writeText("<map"); copy.writeText("x") }
        return TwicePrefs(mem, file, copy, null, Executor { it.run() }).also { assertEquals(damaged, it.unreadable) }
    }
    private fun all(signIn: Boolean = false, lock: Boolean = false, rest: Boolean = false) =
        listOf(prefs("a", signIn), prefs("b", lock), prefs("c", rest))

    @Test fun theLocksSettingsLostWithoutALockTakeTheSignInAlong() {
        val p = all(lock = true)
        assertTrue(Saved.startNew(p, lockOn = false, erase))
        assertEquals(1, erased)
        assertTrue(p.none { it.unreadable })
    }

    @Test fun aSignInThatCannotBeErasedStopsIt() {
        canErase = false
        val p = all(lock = true)
        assertFalse(Saved.startNew(p, lockOn = false, erase))
        assertTrue(p[1].unreadable)
    }

    @Test fun withTheLockOnTheSignInStays() {
        assertTrue(Saved.startNew(all(lock = true), lockOn = true, erase))
        assertEquals(0, erased)
    }

    @Test fun otherSettingsNeverTakeTheSignInAlong() {
        val p = all(rest = true)
        assertTrue(Saved.startNew(p, lockOn = false, erase))
        assertEquals(0, erased)
        assertFalse(p.any { it.unreadable })
    }

    @Test fun aLostSignInIsPutAside() {
        val p = all(signIn = true, lock = true)
        assertTrue(Saved.startNew(p, lockOn = false, erase))
        assertEquals(0, erased)
        assertTrue(p[0].hasAside)
        p[0].dropAsides()
        assertFalse(p[0].hasAside)
    }

    @Test fun lostSettingsNeverTakeTheLockOffTheSignIn() {
        for (lockOn in listOf(true, false)) {
            setUp()
            val p = all(rest = true)
            assertTrue(Saved.startNew(p, lockOn, erase))
            assertEquals(!lockOn, p[2].getBoolean("notify_enabled", true))
        }
    }

    @Test fun offCannotBeSavedAfterTheSettingsStartedAnew() {
        val p = all(rest = true)
        // The settings start anew, and from then on that place is full.
        mems.getValue("c").onCommit = { full("c", true) }
        assertTrue(Saved.startNew(p, lockOn = true, erase))
        assertFalse(p[2].unreadable)
        assertTrue(lost(p))
        assertFalse(notify(p))
        // Start over once more, now with settings that can be read, and the next start: still off.
        assertTrue(Saved.startNew(p, lockOn = true, erase))
        assertFalse(notify(p))
        val q = next()
        Saved.finishLost(q)
        assertTrue(lost(q))
        assertFalse(notify(q))
        // There is room again: the start after that saves it, and only then the note goes.
        mems.getValue("c").onCommit = {}
        full("c", false)
        val r = next()
        Saved.finishLost(r)
        assertFalse(lost(r))
        assertFalse(r[2].getBoolean("notify_enabled", true))
    }

    @Test fun stoppedAfterTheSettingsStartedAnewTheyAreStillOff() {
        val p = all(rest = true)
        var stopped: List<TwicePrefs>? = null
        // What is on the disk at the very moment the new settings are there.
        mems.getValue("c").onCommit = { if (stopped == null && "notify_enabled" !in it) stopped = next() }
        assertTrue(Saved.startNew(p, lockOn = true, erase))
        val q = stopped!!
        assertFalse(q[2].contains("notify_enabled"))
        assertTrue(lost(q))
        assertFalse(notify(q))
        Saved.finishLost(q)
        assertFalse(q[2].getBoolean("notify_enabled", true))
        assertFalse(lost(q))
    }

    @Test fun withoutTheNoteTheSettingsStayUnreadable() {
        val p = all(rest = true)
        full("a", true)
        assertFalse(Saved.startNew(p, lockOn = true, erase))
        assertTrue(p[2].unreadable)
    }
}
