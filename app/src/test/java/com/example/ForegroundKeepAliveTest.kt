package com.example

import com.example.model.DeckPreferences
import com.example.model.DeckRuntimeState
import com.example.model.ImmersiveMode
import com.example.service.BootCompletedReceiver
import com.example.service.ScreenDeckController
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForegroundKeepAliveTest {

    @Test
    fun `keeps service alive in standby when master and notification bar are enabled`() {
        val state = DeckRuntimeState(
            preferences = DeckPreferences(
                masterEnabled = true,
                notificationBarEnabled = true,
                guardEnabled = false,
                globalImmersiveMode = ImmersiveMode.NORMAL,
                floatingDeckEnabled = false
            ),
            effectiveImmersiveMode = ImmersiveMode.NORMAL,
            activeAppRulePackage = null
        )

        assertTrue(ScreenDeckController.shouldKeepForegroundServiceAlive(state))
    }

    @Test
    fun `stops service when master is disabled even if notification bar is enabled`() {
        val state = DeckRuntimeState(
            preferences = DeckPreferences(
                masterEnabled = false,
                notificationBarEnabled = true,
                guardEnabled = true,
                globalImmersiveMode = ImmersiveMode.FULL_IMMERSIVE,
                floatingDeckEnabled = true
            ),
            effectiveImmersiveMode = ImmersiveMode.FULL_IMMERSIVE,
            activeAppRulePackage = "com.example.other"
        )

        assertFalse(ScreenDeckController.shouldKeepForegroundServiceAlive(state))
    }

    @Test
    fun `stops service when notification bar and all overrides are off`() {
        val state = DeckRuntimeState(
            preferences = DeckPreferences(
                masterEnabled = true,
                notificationBarEnabled = false,
                guardEnabled = false,
                globalImmersiveMode = ImmersiveMode.NORMAL,
                floatingDeckEnabled = false
            ),
            effectiveImmersiveMode = ImmersiveMode.NORMAL,
            activeAppRulePackage = null
        )

        assertFalse(ScreenDeckController.shouldKeepForegroundServiceAlive(state))
    }

    @Test
    fun `keeps service alive when notification bar is off but immersive or guard is active`() {
        val immersiveState = DeckRuntimeState(
            preferences = DeckPreferences(
                masterEnabled = true,
                notificationBarEnabled = false,
                guardEnabled = false,
                globalImmersiveMode = ImmersiveMode.FULL_IMMERSIVE
            ),
            effectiveImmersiveMode = ImmersiveMode.FULL_IMMERSIVE
        )
        val guardState = DeckRuntimeState(
            preferences = DeckPreferences(
                masterEnabled = true,
                notificationBarEnabled = false,
                guardEnabled = true
            )
        )

        assertTrue(ScreenDeckController.shouldKeepForegroundServiceAlive(immersiveState))
        assertTrue(ScreenDeckController.shouldKeepForegroundServiceAlive(guardState))
    }

    @Test
    fun `boot receiver restores persistent notification when startOnBoot and master are enabled`() {
        assertTrue(
            BootCompletedReceiver.shouldStartOnBoot(
                DeckPreferences(
                    startOnBoot = true,
                    masterEnabled = true,
                    notificationBarEnabled = true,
                    guardEnabled = false
                )
            )
        )
        assertFalse(
            BootCompletedReceiver.shouldStartOnBoot(
                DeckPreferences(
                    startOnBoot = true,
                    masterEnabled = false,
                    notificationBarEnabled = true,
                    guardEnabled = true
                )
            )
        )
        assertFalse(
            BootCompletedReceiver.shouldStartOnBoot(
                DeckPreferences(
                    startOnBoot = false,
                    masterEnabled = true,
                    notificationBarEnabled = true,
                    guardEnabled = true
                )
            )
        )
        assertFalse(
            BootCompletedReceiver.shouldStartOnBoot(
                DeckPreferences(
                    startOnBoot = true,
                    masterEnabled = true,
                    notificationBarEnabled = false,
                    guardEnabled = false,
                    globalImmersiveMode = ImmersiveMode.NORMAL,
                    floatingDeckEnabled = false
                )
            )
        )
    }
}
