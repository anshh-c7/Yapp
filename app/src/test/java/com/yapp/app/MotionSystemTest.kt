package com.yapp.app

import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.motion.WipeController
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionSystemTest {
    @Test
    fun motionTokensMatchSpec() {
        assertEquals(120, MotionTokens.Micro)
        assertEquals(280, MotionTokens.Standard)
        assertEquals(450, MotionTokens.Emphasis)
        assertEquals(700, MotionTokens.Hero)
        assertEquals(60, MotionTokens.StaggerStep)
    }

    @Test
    fun wipeControllerSwapsImmediatelyWhenReducedMotionIsOn() = runTest {
        val controller = WipeController(scope = this, isReducedMotion = { true })
        var swapped = false
        controller.navigateWithWipe { swapped = true }
        assertTrue(swapped)
        assertFalse(controller.isWiping)
    }
}
