package com.yapp.app

import com.yapp.app.domain.model.AppLogo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoSetTest {
    @Test
    fun allNineLogosAreDefinedWithUniqueIdsAndAliases() {
        assertEquals(9, AppLogo.all.size)
        assertEquals(9, AppLogo.all.map { it.id }.toSet().size)
        assertEquals(9, AppLogo.all.map { it.aliasName }.toSet().size)
        assertEquals("Ringo", AppLogo.Main.displayName)
        assertEquals("com.yapp.app.LogoMain", AppLogo.Main.aliasName)
        assertTrue(AppLogo.byId("unknown") == AppLogo.Main)
    }
}
