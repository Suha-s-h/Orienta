package com.example

import com.example.model.ImmersiveMode
import com.example.service.ScreenDeckController
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenDeckControllerToggleTest {

    @Test
    fun `toggling off from any active immersive mode returns NORMAL`() {
        assertEquals(
            ImmersiveMode.NORMAL,
            ScreenDeckController.resolveToggledImmersiveMode(
                current = ImmersiveMode.FULL_IMMERSIVE,
                preferred = ImmersiveMode.FULL_IMMERSIVE
            )
        )
        assertEquals(
            ImmersiveMode.NORMAL,
            ScreenDeckController.resolveToggledImmersiveMode(
                current = ImmersiveMode.HIDE_STATUS,
                preferred = ImmersiveMode.HIDE_STATUS
            )
        )
        assertEquals(
            ImmersiveMode.NORMAL,
            ScreenDeckController.resolveToggledImmersiveMode(
                current = ImmersiveMode.HIDE_NAVIGATION,
                preferred = ImmersiveMode.HIDE_NAVIGATION
            )
        )
    }

    @Test
    fun `toggling on from NORMAL activates preferred immersive mode or defaults to FULL_IMMERSIVE`() {
        assertEquals(
            ImmersiveMode.FULL_IMMERSIVE,
            ScreenDeckController.resolveToggledImmersiveMode(
                current = ImmersiveMode.NORMAL,
                preferred = ImmersiveMode.FULL_IMMERSIVE
            )
        )
        assertEquals(
            ImmersiveMode.HIDE_STATUS,
            ScreenDeckController.resolveToggledImmersiveMode(
                current = ImmersiveMode.NORMAL,
                preferred = ImmersiveMode.HIDE_STATUS
            )
        )
        assertEquals(
            ImmersiveMode.FULL_IMMERSIVE,
            ScreenDeckController.resolveToggledImmersiveMode(
                current = ImmersiveMode.NORMAL,
                preferred = ImmersiveMode.NORMAL
            )
        )
    }
}
