package com.vknxworks.seerrctrl.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermTest {
    @Test fun adminMayDoEverything() {
        assertTrue(Perm.has(Perm.ADMIN, Perm.MANAGE_USERS, Perm.MANAGE_ISSUES))
        assertTrue(Perm.has(Perm.ADMIN or Perm.REQUEST, Perm.MANAGE_SETTINGS))
    }

    @Test fun everyPermissionIsNeededUnlessAnyWillDo() {
        val user = Perm.REQUEST or Perm.VIEW_ISSUES
        assertTrue(Perm.has(user, Perm.REQUEST))
        assertTrue(Perm.has(user, Perm.REQUEST, Perm.VIEW_ISSUES))
        assertFalse(Perm.has(user, Perm.REQUEST, Perm.MANAGE_REQUESTS))
        assertTrue(Perm.has(user, Perm.MANAGE_ISSUES, Perm.VIEW_ISSUES, Perm.CREATE_ISSUES, any = true))
        assertFalse(Perm.has(user, Perm.MANAGE_ISSUES, Perm.CREATE_ISSUES, any = true))
    }

    @Test fun nothingAskedIsAllowedAndNothingGrantedIsRefused() {
        assertTrue(Perm.has(0))
        assertFalse(Perm.has(0, Perm.REQUEST))
        assertFalse(Perm.has(0, Perm.REQUEST, any = true))
    }

    @Test fun theHighestBitIsNotMistakenForAnother() {
        assertTrue(Perm.has(Perm.VIEW_BLOCKLIST, Perm.VIEW_BLOCKLIST))
        assertFalse(Perm.has(Perm.VIEW_BLOCKLIST, Perm.MANAGE_BLOCKLIST))
    }
}
