package com.pixstop.mobile.data.repository

import com.pixstop.mobile.core.config.ApiConfig
import com.pixstop.mobile.core.network.safeCall
import com.pixstop.mobile.data.mapper.toDomain
import com.pixstop.mobile.data.remote.dto.WelcomeDto
import com.pixstop.mobile.domain.model.OrderRewards
import com.pixstop.mobile.domain.model.Outcome
import com.pixstop.mobile.domain.model.Welcome
import com.pixstop.mobile.domain.model.map
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * A missão de boas-vindas da empresa ativa. O servidor guarda o primeiro
 * acesso e paga a missão uma vez por pessoa; repetir a chamada é inofensivo.
 */
class WelcomeRepository(private val client: HttpClient) {

    /** Registra o acesso e diz o que a missão ainda paga, sem entregar nada. */
    suspend fun open(platform: String): Outcome<Welcome> = call(platform, claim = false)

    /** A pessoa concluiu a missão: entrega a medalha e os pixels, e diz o que entrou. */
    suspend fun claim(platform: String): Outcome<Welcome> = call(platform, claim = true)

    private suspend fun call(platform: String, claim: Boolean): Outcome<Welcome> =
        safeCall<WelcomeDto>(TAG) {
            client.post(ApiConfig.Endpoints.WELCOME) {
                setBody(buildJsonObject {
                    put("platform", platform)
                    put("claim", claim)
                })
            }
        }.map {
            Welcome(
                firstAccess = it.firstAccess,
                completed = it.completed,
                pixels = it.pixels,
                available = it.available,
                xp = it.xp,
                rewards = it.rewards?.toDomain() ?: OrderRewards.None,
            )
        }

    private companion object {
        const val TAG = "Welcome"
    }
}
