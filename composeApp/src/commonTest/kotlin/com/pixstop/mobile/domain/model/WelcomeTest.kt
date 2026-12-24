package com.pixstop.mobile.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A missão de boas-vindas só faz festa depois de concluída: prêmio à espera
 * ainda não é cena, e a ordem das cenas vai do menor para o maior.
 */
class WelcomeTest {

    @Test
    fun `os pixels da missao abrem o bau com o valor ganho`() {
        val scene = Welcome(pixels = 200).scenes().single()

        assertEquals(RewardKind.Welcome, scene.kind)
        assertEquals("+200 PIXELS", scene.title)
        assertEquals(200, scene.gain)
        assertEquals(RewardChest.Blue, scene.chest)
        assertFalse(scene.opensByItself)
    }

    @Test
    fun `a medalha abre, os pixels vem no meio e o nivel fecha`() {
        val welcome = Welcome(
            completed = true,
            pixels = 200,
            rewards = OrderRewards(
                level = LevelReward(level = 1, title = "Iniciante", pixels = 200),
                medals = listOf(MedalReward(code = "onboarding", title = "Primeiros passos", xp = 20)),
            ),
        )

        val scenes = welcome.scenes()

        assertEquals(listOf(RewardKind.Medal, RewardKind.Welcome, RewardKind.Level), scenes.map { it.kind })
        assertEquals("Primeiros passos", scenes.first().subtitle)
        assertEquals("+20 XP", scenes.first().prize)
        assertEquals("+200 PIXELS", scenes.last().prize)
    }

    @Test
    fun `so a medalha tambem e festa, quando a empresa nao da pixels`() {
        val welcome = Welcome(
            completed = true,
            rewards = OrderRewards(medals = listOf(MedalReward("onboarding", "Primeiros passos", 20))),
        )

        assertEquals(listOf(RewardKind.Medal), welcome.scenes().map { it.kind })
    }

    @Test
    fun `premio a espera ainda nao tem cena`() {
        val waiting = Welcome(firstAccess = true, available = 200, xp = 20)

        assertTrue(waiting.isOnOffer)
        assertTrue(waiting.scenes().isEmpty())
    }

    @Test
    fun `sem premio a missao nao aparece`() {
        assertFalse(Welcome(firstAccess = true).isOnOffer)
        assertFalse(Welcome(completed = true, pixels = 200).isOnOffer)
        assertTrue(Welcome(xp = 20).isOnOffer)
        assertTrue(Welcome(available = 200).isOnOffer)
    }
}
