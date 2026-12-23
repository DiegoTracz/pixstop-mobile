package com.pixstop.mobile.ui.viewmodel

import com.pixstop.mobile.domain.checkout.PaymentMethod
import com.pixstop.mobile.domain.model.Checkout
import com.pixstop.mobile.domain.model.LastPayment
import com.pixstop.mobile.domain.model.SavedCard
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A tela de pagamento só pode oferecer o que o envio consegue cumprir. Uma
 * forma que aparece e falha no fim é pior que uma forma ausente: a pessoa já
 * decidiu quando descobre.
 */
class CheckoutUiStateTest {

    private fun checkout(
        gateway: Boolean = true,
        cards: List<SavedCard> = emptyList(),
        publicKey: Boolean = true,
        lastPayment: LastPayment? = null,
    ) = Checkout(
        productsTotal = 10.0,
        walletPixels = 0,
        walletPixelsAsMoney = 0,
        maxPixels = 0,
        pixelsPerReal = 100,
        minPixelsRedeem = 100,
        maxDiscountPercentage = 50.0,
        pixelsEnabled = true,
        cashbackPercentage = 0.0,
        cardFeePercentage = 4.0,
        cardFeeFixed = 0.5,
        gatewayAvailable = gateway,
        cardTokenizationAvailable = gateway && publicKey,
        savedCards = cards,
        itemCount = 1,
        lastPayment = lastPayment,
    )

    private val cartao = SavedCard(id = 4, lastFour = "1234", brand = "visa", isDefault = false, expires = "12/30")
    private val padrao = SavedCard(id = 7, lastFour = "9999", brand = "master", isDefault = true, expires = null)

    @Test
    fun `sem cartao guardado e sem chave publica a forma cartao nem aparece`() {
        // Sem nenhum dos dois não há o que enviar, e a forma daria 422 depois
        // de a pessoa já ter escolhido — foi exatamente o que existia.
        val state = CheckoutUiState(checkout = checkout(cards = emptyList(), publicKey = false))

        assertFalse(state.availableMethods.contains(PaymentMethod.Card))
    }

    @Test
    fun `so a chave publica ja permite pagar com cartao novo`() {
        val state = CheckoutUiState(checkout = checkout(cards = emptyList(), publicKey = true))

        assertContains(state.availableMethods, PaymentMethod.Card)
        assertEquals(listOf(CardMode.New), state.cardModes)
    }

    @Test
    fun `sem chave publica so resta o cartao guardado`() {
        // A empresa recebe, mas este aparelho não tem como tokenizar: oferecer
        // "novo cartão" seria um formulário que não leva a lugar nenhum.
        val state = CheckoutUiState(checkout = checkout(cards = listOf(cartao), publicKey = false))

        assertEquals(listOf(CardMode.Saved), state.cardModes)
    }

    @Test
    fun `com os dois caminhos a pessoa escolhe`() {
        val state = CheckoutUiState(checkout = checkout(cards = listOf(cartao), publicKey = true))

        assertEquals(listOf(CardMode.Saved, CardMode.New), state.cardModes)
    }

    @Test
    fun `cartao novo nao trava o botao antes de tentar`() {
        // Os erros do formulário aparecem no envio, campo a campo. Segurar o
        // botão até o último dígito esconderia o que falta preencher.
        val state = CheckoutUiState(
            checkout = checkout(cards = emptyList(), publicKey = true),
            method = PaymentMethod.Card,
            cardMode = CardMode.New,
            savedCardId = null,
        )

        assertTrue(state.canPlace)
        assertTrue(state.usingNewCard)
    }

    @Test
    fun `com cartao guardado a forma aparece`() {
        val state = CheckoutUiState(checkout = checkout(cards = listOf(cartao)))

        assertContains(state.availableMethods, PaymentMethod.Card)
    }

    @Test
    fun `sem gateway nao ha PIX nem cartao`() {
        val state = CheckoutUiState(checkout = checkout(gateway = false, cards = listOf(cartao)))

        assertEquals(listOf(PaymentMethod.Pixels), state.availableMethods)
    }

    @Test
    fun `cartao sem escolher qual nao fecha o pedido`() {
        val state = CheckoutUiState(
            checkout = checkout(cards = listOf(cartao)),
            method = PaymentMethod.Card,
            savedCardId = null,
        )

        assertFalse(state.canPlace)
        assertTrue(state.copy(savedCardId = 4).canPlace)
    }

    @Test
    fun `parcelar so faz sentido no cartao e com valor a cobrar`() {
        val comCartao = CheckoutUiState(
            checkout = checkout(cards = listOf(cartao)),
            method = PaymentMethod.Card,
            savedCardId = 4,
        )

        assertTrue(comCartao.canChooseInstallments)
        assertFalse(comCartao.copy(method = PaymentMethod.Money).canChooseInstallments)

        // Pixels cobrindo tudo: não sobra nada para o cartão parcelar.
        val semCobranca = comCartao.copy(pixels = 1_000)

        assertFalse(semCobranca.canChooseInstallments)
    }

    @Test
    fun `a lista de cartoes vem do fechamento`() {
        val state = CheckoutUiState(checkout = checkout(cards = listOf(cartao, padrao)))

        assertEquals(listOf(cartao, padrao), state.savedCards)
        assertEquals(emptyList(), CheckoutUiState().savedCards)
    }

    /* ── Pixels primeiro, o resto no PIX com "Trocar" (CHECKOUT_RAPIDO.md) ── */

    @Test
    fun `parte do cartao da ultima vez com a lista fechada`() {
        val state = CheckoutUiState(
            checkout = checkout(cards = listOf(padrao), lastPayment = LastPayment(PaymentMethod.Card, 0)),
            savedCardId = padrao.id,
            cardMode = CardMode.Saved,
        ).withRememberedPayment()

        assertEquals(PaymentMethod.Card, state.method)
        assertFalse(state.remainderOpen)
        assertEquals(RemainderOption.Saved(padrao), state.currentRemainder)
        // O botão diz com qual cartão: 10,00 + 4% + 0,50 = 10,90.
        assertEquals("Pagar R$ 10,90 no cartão •••• 9999", state.payButtonLabel)
    }

    @Test
    fun `cartao lembrado que a empresa nao aceita mais volta ao PIX`() {
        val state = CheckoutUiState(
            checkout = checkout(cards = emptyList(), publicKey = false, lastPayment = LastPayment(PaymentMethod.Card, 0)),
        ).withRememberedPayment()

        assertEquals(PaymentMethod.Money, state.method)
        assertEquals(RemainderOption.Pix, state.currentRemainder)
        assertFalse(state.remainderOpen)
    }

    @Test
    fun `sem lembranca o resto vai no PIX com a lista fechada`() {
        val state = CheckoutUiState(checkout = checkout()).withRememberedPayment()

        assertFalse(state.remainderOpen)
        assertEquals(RemainderOption.Pix, state.currentRemainder)
        assertEquals("Pagar R$ 10,00 com PIX", state.payButtonLabel)
    }

    @Test
    fun `os pixels partem do maximo de hoje e nao da compra anterior`() {
        // Carteira com 300 pixels, teto de 50% de R$ 10,00 = 500 pixels: o teto é a carteira.
        val base = checkout(lastPayment = LastPayment(PaymentMethod.Mixed, 120)).copy(walletPixels = 300, maxPixels = 300)
        val state = CheckoutUiState(checkout = base).withRememberedPayment()

        assertEquals(PaymentMethod.Money, state.method)
        assertEquals(300, state.pixels)
        assertEquals("Pagar R$ 7,00 com PIX", state.payButtonLabel)
        assertEquals(PaymentMethod.Money, state.sentMethod)
    }

    @Test
    fun `sem lembranca nenhuma os pixels ja vem todos aplicados`() {
        val base = checkout().copy(walletPixels = 300, maxPixels = 300)
        val state = CheckoutUiState(checkout = base).withRememberedPayment()

        assertEquals(300, state.pixels)
        assertFalse(state.adjustingPixels)
    }

    @Test
    fun `pixels que pagam tudo viram so pixels no envio`() {
        val base = checkout(lastPayment = LastPayment(PaymentMethod.Pixels, 300))
            .copy(walletPixels = 5000, walletPixelsAsMoney = 5000, maxPixels = 1000, maxDiscountPercentage = 100.0)
        val state = CheckoutUiState(checkout = base).withRememberedPayment()

        assertEquals(1000, state.pixels)
        assertTrue(state.pixelsCoverAll)
        assertEquals(PaymentMethod.Pixels, state.sentMethod)
        assertEquals("Concluir pedido", state.payButtonLabel)
    }

    @Test
    fun `cartao escolhido com os pixels cobrindo tudo nao cobra taxa nem pede cartao`() {
        val base = checkout(cards = listOf(padrao))
            .copy(walletPixels = 1000, walletPixelsAsMoney = 1000, maxPixels = 1000, maxDiscountPercentage = 100.0)
        val state = CheckoutUiState(checkout = base, method = PaymentMethod.Card, cardMode = CardMode.New, pixels = 1000)

        assertEquals(PaymentMethod.Pixels, state.sentMethod)
        assertFalse(state.usingNewCard)
        assertFalse(state.canChooseInstallments)
        assertTrue(state.canPlace)
    }

    @Test
    fun `sem gateway o resto nao tem como ser pago`() {
        val base = checkout(gateway = false).copy(walletPixels = 300, maxPixels = 300)
        val state = CheckoutUiState(checkout = base).withRememberedPayment()

        assertEquals(PaymentMethod.Pixels, state.method)
        assertEquals(emptyList(), state.remainderOptions)
        assertTrue(state.missingMoney)
        assertFalse(state.canPlace)
    }

    @Test
    fun `trocar lista PIX cada cartao guardado e o cartao novo`() {
        val state = CheckoutUiState(checkout = checkout(cards = listOf(cartao, padrao)))

        assertEquals(
            listOf(RemainderOption.Pix, RemainderOption.Saved(cartao), RemainderOption.Saved(padrao), RemainderOption.New),
            state.remainderOptions,
        )
    }
}
