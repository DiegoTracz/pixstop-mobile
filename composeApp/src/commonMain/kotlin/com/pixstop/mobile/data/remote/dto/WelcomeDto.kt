package com.pixstop.mobile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A missão de boas-vindas: `POST /welcome` no servidor. `available` e `xp`
 * são o que a missão ainda paga; `pixels` e `rewards` só vêm preenchidos na
 * resposta de quem acabou de concluir.
 */
@Serializable
data class WelcomeDto(
    @SerialName("first_access") val firstAccess: Boolean = false,
    val completed: Boolean = false,
    val pixels: Int = 0,
    val available: Int = 0,
    val xp: Int = 0,
    val rewards: OrderRewardsDto? = null,
)
