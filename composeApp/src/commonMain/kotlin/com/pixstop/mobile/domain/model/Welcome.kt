package com.pixstop.mobile.domain.model

/**
 * A missão de boas-vindas de quem entra na loja de uma empresa.
 *
 * O servidor registra o primeiro acesso de cada pessoa e diz o que a missão
 * ainda paga: os pixels que a empresa dá a quem chega (`available`) e o XP da
 * medalha "Primeiros passos" (`xp`). O app mostra a missão no início; ao
 * concluir o passeio a pessoa recebe tudo de uma vez, e aí `pixels` e
 * `rewards` dizem o que entrou. Uma vez por pessoa.
 */
data class Welcome(
    val firstAccess: Boolean = false,
    /** O passeio já foi feito: o que ainda houver a receber é só resgatar. */
    val completed: Boolean = false,
    val pixels: Int = 0,
    val available: Int = 0,
    val xp: Int = 0,
    val rewards: OrderRewards = OrderRewards.None,
) {

    /** Há o que ganhar: sem prêmio a missão não aparece. */
    val isOnOffer: Boolean get() = available > 0 || xp > 0

    /**
     * As cenas depois de concluir, do menor para o maior: a medalha abre, os
     * pixels de boas-vindas vêm no meio e o nível, quando o XP da medalha
     * bastou para subir, fecha.
     */
    fun scenes(): List<RewardScene> = buildList {
        val earned = rewards.scenes()

        addAll(earned.filter { it.kind != RewardKind.Level })

        if (pixels > 0) {
            add(
                RewardScene(
                    kind = RewardKind.Welcome,
                    tag = "BOAS-VINDAS",
                    title = "+$pixels PIXELS",
                    subtitle = "Presente de boas-vindas. Use no próximo pedido.",
                    prize = "NA CARTEIRA",
                    currency = RewardCurrency.Pixels,
                    gain = pixels,
                    coins = 20,
                    chest = RewardChest.Blue,
                ),
            )
        }

        addAll(earned.filter { it.kind == RewardKind.Level })
    }
}
