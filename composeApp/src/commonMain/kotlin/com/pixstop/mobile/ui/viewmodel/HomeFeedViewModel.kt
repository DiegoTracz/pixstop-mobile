package com.pixstop.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixstop.mobile.core.notification.devicePlatform
import com.pixstop.mobile.core.storage.SessionStore
import com.pixstop.mobile.data.repository.ChallengeRepository
import com.pixstop.mobile.data.repository.PrizeWheelRepository
import com.pixstop.mobile.data.repository.OrderRepository
import com.pixstop.mobile.data.repository.ShopRepository
import com.pixstop.mobile.data.repository.WelcomeRepository
import com.pixstop.mobile.domain.model.Category
import com.pixstop.mobile.domain.model.Challenge
import com.pixstop.mobile.domain.model.PrizeWheel
import com.pixstop.mobile.domain.model.Order
import com.pixstop.mobile.domain.model.Outcome
import com.pixstop.mobile.domain.model.PixelWallet
import com.pixstop.mobile.domain.model.Product
import com.pixstop.mobile.domain.model.RewardScene
import com.pixstop.mobile.domain.model.Welcome
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeFeedUiState(
    val wallet: PixelWallet = PixelWallet.Empty,
    /** Pedido que ainda espera algo de quem comprou: pagar ou retirar. */
    val openOrder: Order? = null,
    val buyAgain: List<Product> = emptyList(),
    val promotions: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    /** O desafio coletivo da empresa, quando há um (docs/plans/CONQUISTAS.md no servidor). */
    val challenge: Challenge? = null,
    /** A roleta de prêmios girando agora (docs/plans/LANCAMENTO_LOCARMAIS.md no servidor). */
    val prizeWheel: PrizeWheel? = null,
    /** A missão de boas-vindas, enquanto houver o que ganhar: o início mostra o cartão. */
    val mission: Welcome? = null,
    /** O passeio da missão aberto por cima do início. */
    val isMissionOpen: Boolean = false,
    val isClaimingWelcome: Boolean = false,
    val missionError: String? = null,
    /** A festa da missão, depois que a pessoa a concluiu. */
    val welcome: List<RewardScene> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
) {
    val hasContent: Boolean
        get() = buyAgain.isNotEmpty() || promotions.isNotEmpty() || categories.isNotEmpty()
}

/**
 * O conteúdo da tela de início.
 *
 * Numa despensa de empresa quase toda compra é repetição — a mesma água, o
 * mesmo café, todo dia. Por isso "comprar de novo" vem antes de qualquer
 * vitrine: o caminho mais curto é o que a pessoa já percorreu.
 */
class HomeFeedViewModel(
    private val shop: ShopRepository,
    private val orders: OrderRepository,
    private val session: SessionStore,
    private val challenges: ChallengeRepository,
    private val prizeWheels: PrizeWheelRepository,
    private val welcomes: WelcomeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeFeedUiState())
    val uiState: StateFlow<HomeFeedUiState> = _uiState.asStateFlow()

    init {
        if (session.isLoggedIn()) {
            load()
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) {
            return
        }

        load(isRefresh = true)
    }

    /**
     * O toque no cartão da missão. Quem já fez o passeio e só não recebeu
     * (a empresa ligou os pixels depois) resgata direto, sem repeti-lo.
     */
    fun startMission() {
        val mission = _uiState.value.mission ?: return

        if (mission.completed) {
            claimWelcome()
            return
        }

        _uiState.value = _uiState.value.copy(isMissionOpen = true, missionError = null)
    }

    /** "Agora não": o passeio fecha e o cartão continua no início. */
    fun closeMission() {
        _uiState.value = _uiState.value.copy(isMissionOpen = false, missionError = null)
    }

    fun claimWelcome() {
        if (_uiState.value.isClaimingWelcome) {
            return
        }
        _uiState.value = _uiState.value.copy(isClaimingWelcome = true, missionError = null)

        viewModelScope.launch {
            val claimed = (welcomes.claim(devicePlatform) as? Outcome.Success)?.value

            if (claimed == null) {
                _uiState.value = _uiState.value.copy(isClaimingWelcome = false, missionError = MISSION_FAILED)
                return@launch
            }

            val scenes = claimed.scenes()
            val wallet = if (scenes.isNotEmpty()) (shop.pixelWallet() as? Outcome.Success)?.value else null

            _uiState.value = _uiState.value.copy(
                isClaimingWelcome = false,
                isMissionOpen = false,
                mission = claimed.takeIf { it.isOnOffer },
                missionError = MISSION_WAITING.takeIf { scenes.isEmpty() && claimed.isOnOffer },
                welcome = scenes,
                wallet = wallet ?: _uiState.value.wallet,
            )
        }
    }

    fun dismissWelcome() {
        _uiState.value = _uiState.value.copy(welcome = emptyList())
    }

    /**
     * A missão acompanha cada carga do início, e não só a primeira: trocar de
     * empresa recarrega a tela, e cada empresa tem a sua. Aqui só se registra
     * o acesso e se pergunta o que a missão ainda paga.
     */
    private fun openWelcome() {
        viewModelScope.launch {
            val welcome = (welcomes.open(devicePlatform) as? Outcome.Success)?.value ?: return@launch

            _uiState.value = _uiState.value.copy(mission = welcome.takeIf { it.isOnOffer })
        }
    }

    private fun load(isRefresh: Boolean = false) {
        openWelcome()

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = !isRefresh && !_uiState.value.hasContent,
                isRefreshing = isRefresh,
                error = null,
            )

            // As chamadas não dependem umas das outras; em série a tela
            // levaria quatro idas e voltas para aparecer.
            coroutineScope {
                val wallet = async { shop.pixelWallet() }
                val recentOrders = async { orders.orders() }
                val promotions = async { shop.products(perPage = PROMO_LIMIT, onlyDiscounted = true) }
                val categories = async { shop.categories() }
                val challenge = async { challenges.current() }
                val prizeWheel = async { prizeWheels.current() }

                val walletResult = wallet.await()
                val ordersResult = recentOrders.await()
                val promotionsResult = promotions.await()
                val categoriesResult = categories.await()
                val challengeResult = challenge.await()
                val prizeWheelResult = prizeWheel.await()

                val openOrder = (ordersResult as? Outcome.Success)?.value?.items?.firstOrNull { it.isPending }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    wallet = (walletResult as? Outcome.Success)?.value ?: _uiState.value.wallet,
                    openOrder = openOrder,
                    promotions = (promotionsResult as? Outcome.Success)?.value?.items.orEmpty(),
                    categories = (categoriesResult as? Outcome.Success)?.value
                        ?.filter { it.productsCount > 0 }
                        .orEmpty(),
                    challenge = (challengeResult as? Outcome.Success)?.value?.challenge,
                    prizeWheel = (prizeWheelResult as? Outcome.Success)?.value,
                    // Só é erro quando nada carregou: uma seção vazia é um
                    // detalhe, a tela inteira em branco é um problema.
                    error = (walletResult as? Outcome.Failure)?.error?.message
                        ?.takeIf { promotionsResult is Outcome.Failure && categoriesResult is Outcome.Failure },
                )

                val boughtBefore = (ordersResult as? Outcome.Success)?.value?.items.orEmpty()
                loadBuyAgain(boughtBefore)
            }
        }
    }

    /**
     * Os produtos das últimas compras, relidos da vitrine.
     *
     * O pedido guarda o preço da época; o que a tela precisa mostrar é o preço
     * e o estoque de hoje. Produto que saiu de linha some da lista sozinho,
     * porque a vitrine deixa de devolvê-lo.
     */
    private suspend fun loadBuyAgain(recentOrders: List<Order>) {
        val productIds = buyAgainIdsFrom(recentOrders)

        if (productIds.isEmpty()) {
            _uiState.value = _uiState.value.copy(buyAgain = emptyList())
            return
        }

        val products = coroutineScope {
            productIds.map { id -> async { shop.product(id) } }.awaitAll()
        }

        _uiState.value = _uiState.value.copy(
            buyAgain = products.filterIsInstance<Outcome.Success<Product>>().map { it.value },
        )
    }

    companion object {
        /** Poucos e recentes: a lista é um atalho, não um catálogo. */
        const val BUY_AGAIN_LIMIT = 6
        const val PROMO_LIMIT = 10
        const val MISSION_FAILED = "Não deu para concluir agora. Tente de novo em instantes."
        const val MISSION_WAITING = "Missão concluída. Os pixels chegam assim que a empresa liberar."
    }
}

/**
 * Quais produtos entram no "comprar de novo".
 *
 * Os pedidos chegam do mais recente para o mais antigo, e a ordem é preservada
 * — o que foi comprado ontem interessa mais do que o do mês passado. Repetido
 * conta uma vez só: a prateleira é um atalho, e o mesmo produto duas vezes
 * ocuparia o lugar de outro.
 */
fun buyAgainIdsFrom(
    orders: List<Order>,
    limit: Int = HomeFeedViewModel.BUY_AGAIN_LIMIT,
): List<Long> = orders
    .flatMap { it.items }
    .mapNotNull { it.productId }
    .distinct()
    .take(limit)
