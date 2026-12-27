package com.vknxworks.seerrctrl.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** "Permissions for several users" starts from what they all have; it writes the whole value to each of them. */
class PermSharedTest {
    @Test fun `the same for all is the start`() = assertEquals(Perm.REQUEST or Perm.VOTE, Perm.shared(listOf(96L, 96L, 96L)))

    @Test fun `none at all is the same too`() = assertEquals(0L, Perm.shared(listOf(0L, 0L)))

    @Test fun `different ones have no start, also when the first is an administrator`() {
        assertNull(Perm.shared(listOf(32L, 96L)))
        assertNull(Perm.shared(listOf(Perm.ADMIN, 32L)))
    }

    @Test fun `one that isn't known counts as different`() {
        assertNull(Perm.shared(listOf(32L, null)))
        assertNull(Perm.shared(listOf(null, null)))
        assertNull(Perm.shared(emptyList()))
    }
}
