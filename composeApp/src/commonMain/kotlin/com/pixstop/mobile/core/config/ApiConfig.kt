package com.pixstop.mobile.core.config

import com.pixstop.mobile.BuildKonfig

/**
 * ╔════════════════════════════════════════════════════════════════════════════╗
 * ║                    CONFIGURAÇÃO DA API - AMBIENTES                        ║
 * ╠════════════════════════════════════════════════════════════════════════════╣
 * ║  As URLs são configuradas automaticamente via BuildKonfig por ambiente.    ║
 * ║                                                                           ║
 * ║  Android:                                                                 ║
 * ║    - Local:     Build variant "localDebug" ou "localRelease"               ║
 * ║    - Produção:  Build variant "productionDebug" ou "productionRelease"     ║
 * ║                                                                           ║
 * ║  iOS:                                                                     ║
 * ║    - Local:     ./gradlew ... -Penvironment=local                          ║
 * ║    - Produção:  ./gradlew ... -Penvironment=production                    ║
 * ║                                                                           ║
 * ║  URLs configuradas em: composeApp/build.gradle.kts (seção BuildKonfig)    ║
 * ║                                                                           ║
 * ║  Para dev local com ngrok, adicione no local.properties:                  ║
 * ║    NGROK_URL=https://xxxx.ngrok-free.app/api                              ║
 * ╚════════════════════════════════════════════════════════════════════════════╝
 */
object ApiConfig {

    // ══════════════════════════════════════════════════════════════════════════
    // 🌍 AMBIENTE ATUAL (definido em tempo de compilação via BuildKonfig)
    // ══════════════════════════════════════════════════════════════════════════

    enum class Environment {
        LOCAL,
        PRODUCTION;

        val isLocal: Boolean get() = this == LOCAL
        val isProduction: Boolean get() = this == PRODUCTION
    }

    /**
     * Ambiente atual, definido em tempo de compilação.
     */
    val currentEnvironment: Environment = when (BuildKonfig.ENVIRONMENT) {
        "local" -> Environment.LOCAL
        else -> Environment.PRODUCTION
    }

    /** Verifica se está em modo de produção */
    val isProduction: Boolean get() = BuildKonfig.IS_PRODUCTION

    /** Verifica se está em modo local (dev) */
    val isLocal: Boolean get() = currentEnvironment == Environment.LOCAL

    // ══════════════════════════════════════════════════════════════════════════
    // 🔧 URL BASE (definida automaticamente pelo ambiente)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * URL base da API, configurada automaticamente pelo BuildKonfig.
     *
     * ┌─────────────────────┬──────────────────────────────────────────┐
     * │ Ambiente            │ URL                                      │
     * ├─────────────────────┼──────────────────────────────────────────┤
     * │ Local (Android)     │ NGROK_URL, ou http://10.0.2.2:8010/api   │
     * │ Local (iOS)         │ NGROK_URL, ou http://localhost:8010/api  │
     * │ Produção            │ https://pixelstop.com.br/api             │
     * └─────────────────────┴──────────────────────────────────────────┘
     *
     * Para dev local com ngrok, adicione no local.properties:
     *   NGROK_URL=https://xxxx.ngrok-free.app/api
     */
    var baseUrl: String = BuildKonfig.BASE_URL
        private set

    // ══════════════════════════════════════════════════════════════════════════
    // 📡 ENDPOINTS DA API
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Endpoints de autenticação.
     * Altere se sua API Laravel usar rotas diferentes.
     */
    object Endpoints {

        // ── Abertas ───────────────────────────────────────────────────────
        const val CONFIG = "config"
        const val LOGIN = "auth/login"
        const val REGISTER_USER = "auth/register/user"
        const val REGISTER_COMPANY = "auth/register/company"
        const val FORGOT_PASSWORD = "auth/forgot-password"

        // ── Conta ─────────────────────────────────────────────────────────
        const val PROFILE = "me"
        const val LOGOUT = "auth/logout"
        const val REFRESH = "auth/refresh"
        const val DELETE_ACCOUNT = "account"
        const val UPDATE_PROFILE = "me"
        const val UPDATE_PASSWORD = "me/password"

        /** A foto vira retrato 8-bit e espera aprovação. */
        const val GENERATE_PIXEL_AVATAR = "me/avatar/pixel"
        const val APPLY_PIXEL_AVATAR = "me/avatar/pixel/apply"

        // ── Empresa ───────────────────────────────────────────────────────
        const val SWITCH_TENANT = "tenant/switch"
        const val JOIN_TENANT = "tenant/join"
        const val TENANT_INVITE = "tenant/invite"

        /** O convite com pixels (Fase 14): público antes do aceite. */
        fun pixelInvite(code: String) = "invites/$code"

        fun pixelInviteAccept(code: String) = "invites/$code/accept"

        /** O balcão (Fase 14). */
        const val STAFF_MEMBERS = "staff/members"
        const val STAFF_CHECKINS = "staff/checkins"
        const val STAFF_VOUCHER_VALIDATE = "staff/vouchers/validate"

        /** Recompensas por voucher (Fase 14). */
        const val REWARDS = "rewards"

        fun rewardRedeem(id: Long) = "rewards/$id/redeem"

        /** Indicação (Fase 14): o meu link e quem veio por ele. */
        const val REFERRALS = "referrals"

        // ── Operador de geladeiras (Fase 16) ──────────────────────────────
        /** Todas as portas de todas as empresas numa lista só. */
        const val OPERATOR_ROUND = "operator/round"

        /** As empresas dele, com o que está fora do ar e o que está acabando. */
        const val OPERATOR_COMPANIES = "operator/companies"

        /** O que comprar para todas as empresas dele, numa ida só ao atacado. */
        const val OPERATOR_SHOPPING_LIST = "operator/shopping-list"

        /** A visão geral: a tela inicial de quem opera (PAINEL_ESTOQUE.md, D1). */
        const val OPERATOR_INSIGHTS = "operator/insights"

        // ── Notificações e push ───────────────────────────────────────────
        const val NOTIFICATIONS = "notifications"
        const val NOTIFICATIONS_READ_ALL = "notifications/read-all"

        fun notificationRead(id: String) = "notifications/$id/read"

        const val DEVICES = "devices"

        fun device(token: String) = "devices/$token"

        // ── Documentos legais ─────────────────────────────────────────────
        const val LEGAL_DOCUMENTS = "legal/documents"
        const val LEGAL_CONSENT = "legal/consent"

        // ── Loja ──────────────────────────────────────────────────────────
        const val SHOP_CATEGORIES = "shop/categories"
        const val SHOP_PRODUCTS = "shop/products"

        /** As geladeiras entre as quais escolher, quando há mais de uma. */
        const val SHOP_APPLIANCES = "shop/appliances"

        fun shopProduct(id: Long) = "shop/products/$id"

        // ── Carrinho ──────────────────────────────────────────────────────
        const val CART = "cart"
        const val CART_ADD = "cart/add"

        fun cartItem(id: Long) = "cart/$id"

        // ── Checkout e pedidos ────────────────────────────────────────────
        const val CHECKOUT = "checkout"
        const val ORDERS = "orders"

        fun order(id: Long) = "orders/$id"

        fun orderStatus(id: Long) = "orders/$id/status"

        fun orderCancel(id: Long) = "orders/$id/cancel"

        /** "Abrir a geladeira" (Fase 9.8) e o bilhete de Bluetooth (Fase 9.7). */
        fun orderUnlock(id: Long) = "orders/$id/unlock"

        fun orderUnlockTicket(id: Long) = "orders/$id/unlock-ticket"

        // ── Pagamento ─────────────────────────────────────────────────────
        const val PAYMENT_CARDS = "payment/cards"
        const val PAYMENT_CONFIG = "payment/config"

        fun paymentCard(id: Long) = "payment/cards/$id"

        fun paymentCardDefault(id: Long) = "payment/cards/$id/default"

        // ── Pixels ────────────────────────────────────────────────────────
        const val PIXELS_BALANCE = "pixels/balance"

        /** Comprar pixels para a carteira (docs/plans/CARTEIRA_PIXELS.md no servidor). */
        const val PIXELS_TOPUPS = "pixels/topups"
        fun pixelTopup(id: Long) = "pixels/topups/$id"
        const val PIXELS_HISTORY = "pixels/history"
        const val PIXELS_PROGRESS = "pixels/progress"
        const val PIXELS_XP_HISTORY = "pixels/xp-history"

        /** O desafio coletivo e as medalhas (docs/plans/CONQUISTAS.md no servidor). */
        const val CHALLENGE_CURRENT = "challenges/current"
        fun challengeVisibility(id: Long) = "challenges/$id/visibility"

        /** Roleta de prêmios (docs/plans/LANCAMENTO_LOCARMAIS.md no servidor). */
        const val PRIZE_WHEEL = "prize-wheel"
        const val PRIZE_WHEEL_SPIN = "prize-wheel/spin"

        /** Boas-vindas: registra o primeiro acesso e entrega os pixels da empresa. */
        const val WELCOME = "welcome"

        // ── Gestor ────────────────────────────────────────────────────────
        const val TEAM = "team"

        // ── Geladeiras (Fase 9.3) ────────────────────────────────────────
        const val COMPANY_DEVICES = "company/devices"

        fun companyDeviceCode(id: Long) = "company/devices/$id/code"

        fun companyDeviceStatus(id: Long) = "company/devices/$id/status"

        /** A fita LED pelo celular (Fase 9.10): a cor e o controle. */
        fun companyDeviceLed(id: Long) = "company/devices/$id/led"

        /** Uma tecla do controle, apertada no app. */
        fun companyDeviceIrSend(id: Long) = "company/devices/$id/ir-send"

        /** Abrir a geladeira como admin (Fase 9.10, etapa B). */
        fun companyDeviceUnlock(id: Long) = "company/devices/$id/unlock"

        /** A janela da câmera e o quadro de agora (etapa D). */
        fun companyDeviceLive(id: Long) = "company/devices/$id/live"

        fun companyDeviceFrame(id: Long) = "company/devices/$id/live.jpg"

        /** As últimas aberturas da geladeira (etapa C). */
        fun companyApplianceSessions(id: Long) = "company/appliances/$id/sessions"

        // ── A visita do repositor (docs/plans/CONCILIACAO_MOBILE.md) ──────

        /**
         * A lista para contar, **sem o saldo esperado**: a cegueira é do
         * contrato, não do layout. Vem junto o que há no depósito, porque o
         * passo seguinte da visita é abastecer.
         */
        fun companyCountSheet(applianceId: Long) = "company/appliances/$applianceId/count-sheet"

        /** O envio da contagem. Idempotente pelo `client_id`. */
        fun companyStockCounts(applianceId: Long) = "company/appliances/$applianceId/stock-counts"

        /** Cadastrar produto pelo app (APP_OPERADOR_PRODUTOS.md, G4). */
        const val COMPANY_CATEGORIES = "company/categories"
        const val COMPANY_PRODUCTS = "company/products"
        const val COMPANY_PRODUCT_PHOTO = "company/products/analyze-photo"
        const val COMPANY_PRODUCT_SUGGESTIONS = "company/products/suggestions"
        const val COMPANY_PRODUCT_BATCH = "company/products/analyze-batch"
        const val COMPANY_PRODUCT_ENHANCE = "company/products/enhance-photo"

        /** Os produtos de uma geladeira, com o saldo (G2). */
        fun companyApplianceProducts(applianceId: Long) = "company/appliances/$applianceId/products"

        /** A validade de cada produto (V5 d): ler a lista e gravar um. */
        const val COMPANY_PRODUCTS_EXPIRY = "company/products/expiry"
        fun companyProductExpiry(productId: Long) = "company/products/$productId/expiry"

        /** A validade por lugar (VALIDADE.md, V5 c). */
        const val COMPANY_EXPIRY = "company/expiry"

        /** "Tirei os vencidos": baixa só do que venceu, naquele lugar. */
        const val COMPANY_EXPIRY_REMOVE = "company/expiry/remove"

        /** Abastecer na visita: depósito → geladeira. Idempotente pelo `client_id`. */
        fun companyRestocks(applianceId: Long) = "company/appliances/$applianceId/restocks"

        /** A sugestão de motivo, ou o "contei errado" de uma linha. */
        fun companyStockCountItem(countId: Long, productId: Long) = "company/stock-counts/$countId/items/$productId"

        // ── Compras (docs/plans/COMPRAS_MOBILE.md) ────────────────────────
        /** A lista de compras da semana; `?appliance=` para uma geladeira. */
        const val COMPANY_SHOPPING_LIST = "company/shopping-list"

        /** O ritmo de compra da empresa: cobertura, folga e dia do aviso. */
        const val COMPANY_SHOPPING_LIST_SETTINGS = "company/shopping-list/settings"

        /** As compras da empresa, e abrir uma em branco ou a partir da lista. */
        const val COMPANY_PURCHASES = "company/purchases"

        /** A foto da nota: responde 202 com o id e a IA lê na fila. */
        const val COMPANY_PURCHASE_RECEIPT_UPLOAD = "company/purchases/receipt"

        fun companyPurchase(id: Long) = "company/purchases/$id"

        fun companyPurchaseReceipt(id: Long) = "company/purchases/$id/receipt"

        fun companyPurchaseConfirm(id: Long) = "company/purchases/$id/confirm"

        /** O chat do assistente de IA (ASSISTENTE_IA.md, A8): o mesmo do painel. */
        const val COMPANY_ASSISTANT_CONVERSATIONS = "company/assistant/conversations"

        const val COMPANY_ASSISTANT_MESSAGES = "company/assistant/messages"

        /** A foto do produto sobe antes da mensagem; a mensagem leva só o id. */
        const val COMPANY_ASSISTANT_ATTACHMENTS = "company/assistant/attachments"

        fun companyAssistantConversation(id: Long) = "company/assistant/conversations/$id"

        fun companyAssistantDecide(id: Long) = "company/assistant/conversations/$id/decide"

        fun companyPurchaseDiscard(id: Long) = "company/purchases/$id/discard"

        fun teamMembers(departmentId: Long) = "team/$departmentId/members"

        fun teamHistory(departmentId: Long) = "team/$departmentId/history"

        fun teamDistribute(departmentId: Long) = "team/$departmentId/distribute"

        // ── Admin da empresa ──────────────────────────────────────────────
        const val COMPANY_DASHBOARD = "company/dashboard"
        const val COMPANY_ORDERS = "company/orders"
        const val COMPANY_USERS = "company/users"
        const val COMPANY_DEPARTMENTS = "company/departments"
        const val COMPANY_PIXELS_DISTRIBUTE = "company/pixels/distribute"
        const val COMPANY_PIXELS_HISTORY = "company/pixels/history"

        fun companyOrderStatus(id: Long) = "company/orders/$id/status"

        fun companyUserToggle(id: Long) = "company/users/$id/toggle"

        fun companyDepartmentAllocate(id: Long) = "company/departments/$id/allocate"
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ⏱️ CONFIGURAÇÕES DE TIMEOUT
    // ══════════════════════════════════════════════════════════════════════════

    /** Timeout de conexão em milissegundos (padrão: 30 segundos) */
    const val CONNECTION_TIMEOUT_MS = 30_000L

    /** Timeout de requisição em milissegundos (padrão: 30 segundos) */
    const val REQUEST_TIMEOUT_MS = 30_000L

    // ══════════════════════════════════════════════════════════════════════════
    // 🔒 CONFIGURAÇÕES INTERNAS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Configura a URL base da API em runtime.
     * Útil para testes ou override manual.
     *
     * @param url URL base da API (ex: "https://api.exemplo.com/api")
     */
    fun configure(url: String) {
        baseUrl = url.trimEnd('/')
    }

    /**
     * Reseta a URL para o valor padrão do ambiente atual (definido pelo BuildKonfig).
     */
    fun reset() {
        baseUrl = BuildKonfig.BASE_URL
    }
}
