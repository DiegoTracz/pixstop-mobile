package com.pixstop.mobile.core.di

import com.pixstop.mobile.core.network.GatewayClientFactory
import com.pixstop.mobile.core.network.HttpClientFactory
import com.pixstop.mobile.BuildKonfig
import com.pixstop.mobile.core.notification.NotificationEventBus
import com.pixstop.mobile.core.notification.PushTokenRegistry
import com.pixstop.mobile.core.storage.CountDraftStore
import com.pixstop.mobile.core.storage.SessionStore
import com.pixstop.mobile.core.storage.TokenManager
import com.pixstop.mobile.data.payment.CardTokenizer
import com.pixstop.mobile.data.repository.AccountRepository
import com.pixstop.mobile.data.repository.AppConfigRepository
import com.pixstop.mobile.data.repository.AuthRepository
import com.pixstop.mobile.data.repository.LegalRepository
import com.pixstop.mobile.data.repository.CartRepository
import com.pixstop.mobile.data.remote.SetupPortalClient
import com.pixstop.mobile.data.repository.CompanyRepository
import com.pixstop.mobile.core.storage.ThemeStore
import com.pixstop.mobile.data.repository.AvatarRepository
import com.pixstop.mobile.data.repository.FridgeRepository
import com.pixstop.mobile.data.repository.OperatorRepository
import com.pixstop.mobile.data.repository.VisitRepository
import com.pixstop.mobile.data.repository.AssistantRepository
import com.pixstop.mobile.data.repository.PurchaseRepository
import com.pixstop.mobile.data.repository.ShoppingListRepository
import com.pixstop.mobile.data.repository.NotificationRepository
import com.pixstop.mobile.data.repository.OrderRepository
import com.pixstop.mobile.data.repository.ProfileRepository
import com.pixstop.mobile.data.repository.ShopRepository
import com.pixstop.mobile.data.repository.CardRepository
import com.pixstop.mobile.data.repository.PixelInviteRepository
import com.pixstop.mobile.data.repository.RewardRepository
import com.pixstop.mobile.data.repository.StaffRepository
import com.pixstop.mobile.core.storage.CelebratedOrders
import com.pixstop.mobile.data.repository.ChallengeRepository
import com.pixstop.mobile.data.repository.PrizeWheelRepository
import com.pixstop.mobile.data.repository.WelcomeRepository
import com.pixstop.mobile.data.repository.ProgressRepository
import com.pixstop.mobile.data.repository.TeamRepository
import com.pixstop.mobile.ui.viewmodel.BuyPixelsViewModel
import com.pixstop.mobile.ui.viewmodel.LegalConsentViewModel
import com.pixstop.mobile.ui.viewmodel.CartViewModel
import com.pixstop.mobile.ui.viewmodel.CheckoutViewModel
import com.pixstop.mobile.ui.viewmodel.HomeFeedViewModel
import com.pixstop.mobile.ui.viewmodel.CompanyViewModel
import com.pixstop.mobile.ui.viewmodel.ConnectFridgeViewModel
import com.pixstop.mobile.ui.viewmodel.OperatorHomeViewModel
import com.pixstop.mobile.ui.viewmodel.OperatorViewModel
import com.pixstop.mobile.ui.viewmodel.VisitViewModel
import com.pixstop.mobile.ui.viewmodel.AssistantViewModel
import com.pixstop.mobile.ui.viewmodel.PurchaseViewModel
import com.pixstop.mobile.ui.viewmodel.PurchasesViewModel
import com.pixstop.mobile.ui.viewmodel.ShoppingListViewModel
import com.pixstop.mobile.ui.viewmodel.PixelAvatarViewModel
import com.pixstop.mobile.ui.viewmodel.NotificationsViewModel
import com.pixstop.mobile.ui.viewmodel.OrderViewModel
import com.pixstop.mobile.ui.viewmodel.OrdersViewModel
import com.pixstop.mobile.ui.viewmodel.PixelHistoryViewModel
import com.pixstop.mobile.ui.viewmodel.CardsViewModel
import com.pixstop.mobile.ui.viewmodel.PixelInviteViewModel
import com.pixstop.mobile.ui.viewmodel.RewardsViewModel
import com.pixstop.mobile.ui.viewmodel.StaffCheckinViewModel
import com.pixstop.mobile.ui.viewmodel.PrizeWheelViewModel
import com.pixstop.mobile.ui.viewmodel.ProgressViewModel
import com.pixstop.mobile.ui.viewmodel.TeamViewModel
import com.pixstop.mobile.ui.viewmodel.ProductDetailViewModel
import com.pixstop.mobile.ui.viewmodel.ProfileViewModel
import com.pixstop.mobile.ui.viewmodel.ShopViewModel
import com.pixstop.mobile.ui.viewmodel.ForgotPasswordViewModel
import com.pixstop.mobile.ui.viewmodel.LoginViewModel
import com.pixstop.mobile.ui.viewmodel.RegisterCompanyViewModel
import com.pixstop.mobile.ui.viewmodel.RegisterViewModel
import com.pixstop.mobile.ui.viewmodel.SessionViewModel
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Qualificador do cliente que fala com o gateway de pagamento. */
const val GATEWAY_CLIENT = "gateway-client"

/**
 * Infraestrutura: armazenamento, sessão e cliente HTTP.
 *
 * Tudo aqui é `single` porque é caro de criar e precisa ser o mesmo em todo o
 * app — em especial o `HttpClient`, que antes era recriado a cada login.
 */
val coreModule: Module = module {
    single { TokenManager(settings = Settings(), secure = get(named(SECURE_SETTINGS))) }
    single { SessionStore(get()) }
    single<HttpClient> { HttpClientFactory.create(get()) }
    // Cliente à parte para o gateway: sem o nosso token e sem log de corpo,
    // porque o corpo é o cartão.
    single(named(GATEWAY_CLIENT)) { GatewayClientFactory.create() }
    // Um só barramento: quem publica um alvo e quem navega até ele nunca se
    // encontram, mas precisam do mesmo canal.
    single { NotificationEventBus() }
}

/** Repositórios: a fronteira entre a API e o resto do app. */
val dataModule: Module = module {
    single { AuthRepository(get(), get(), get()) }
    single { AccountRepository(get()) }
    single { AppConfigRepository(get()) }
    single { LegalRepository(get()) }
    single { ProfileRepository(get()) }
    single { NotificationRepository(get()) }
    single { PushTokenRegistry(get(), get(), BuildKonfig.APP_VERSION_NAME) }
    single { ShopRepository(get()) }
    single { CartRepository(get()) }
    single { OrderRepository(get()) }
    single { TeamRepository(get()) }
    single { ProgressRepository(get()) }
    single { ChallengeRepository(get()) }
    single { PrizeWheelRepository(get()) }
    single { WelcomeRepository(get()) }
    single { CelebratedOrders(Settings()) }
    single { CardRepository(get()) }
    single { PixelInviteRepository(get()) }
    single { StaffRepository(get()) }
    single { RewardRepository(get()) }
    single { CompanyRepository(get()) }
    single { FridgeRepository(get()) }
    single { OperatorRepository(get()) }
    single { VisitRepository(get()) }
    single { ShoppingListRepository(get()) }
    single { com.pixstop.mobile.data.repository.ExpiryRepository(get()) }
    single { PurchaseRepository(get()) }
    single { com.pixstop.mobile.data.repository.ProductRepository(get()) }
    single { AssistantRepository(get()) }
    // O rascunho da contagem vive no armazenamento comum: é conveniência, não
    // credencial, e perdê-lo custa trinta linhas digitadas, não segurança.
    single { CountDraftStore(Settings()) }
    single { AvatarRepository(get()) }
    // O `Settings` comum não está no grafo: quem precisa dele o constrói,
    // como o TokenManager faz logo acima.
    single { ThemeStore(Settings()) }
    // O portal da geladeira fala sem token e sem log de corpo: o mesmo
    // cliente cru do gateway de pagamento serve.
    single { SetupPortalClient(get(named(GATEWAY_CLIENT))) }
    single { CardTokenizer(get(named(GATEWAY_CLIENT)), get()) }
}

/** ViewModels, criados a cada tela. */
val viewModelModule: Module = module {
    viewModel { LoginViewModel(get()) }
    viewModel { ForgotPasswordViewModel(get<AuthRepository>()::forgotPassword) }
    viewModel { RegisterViewModel(get()) }
    viewModel { RegisterCompanyViewModel(get()) }
    viewModel { SessionViewModel(get(), get(), get(), get()) }
    viewModel { LegalConsentViewModel(get()) }
    viewModel { ProfileViewModel(get(), get()) }
    viewModel { NotificationsViewModel(get(), get()) }
    viewModel { ShopViewModel(get()) }
    viewModel { HomeFeedViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { PrizeWheelViewModel(get()) }
    viewModel { ProductDetailViewModel(get()) }
    viewModel { CartViewModel(get(), get()) }
    viewModel { CheckoutViewModel(get(), get(), get()) }
    viewModel { OrderViewModel(get(), get(), get(), get()) }
    viewModel { OrdersViewModel(get()) }
    viewModel { PixelHistoryViewModel(get(), get(), get()) }
    viewModel { BuyPixelsViewModel(get(), get()) }
    viewModel { ProgressViewModel(get(), get()) }
    viewModel { CardsViewModel(get()) }
    viewModel { (code: String) -> PixelInviteViewModel(code, get()) }
    viewModel { StaffCheckinViewModel(get()) }
    viewModel { RewardsViewModel(get()) }
    viewModel { TeamViewModel(get()) }
    viewModel { CompanyViewModel(get()) }
    viewModel { ConnectFridgeViewModel(get(), get(), get()) }
    viewModel { OperatorViewModel(get()) }
    viewModel { OperatorHomeViewModel(get()) }
    viewModel { VisitViewModel(get(), get()) }
    viewModel { ShoppingListViewModel(get()) }
    viewModel { com.pixstop.mobile.ui.viewmodel.ExpiryViewModel(get()) }
    viewModel { com.pixstop.mobile.ui.viewmodel.ExpirySettingsViewModel(get()) }
    viewModel { PurchasesViewModel(get()) }
    viewModel { PurchaseViewModel(get(), products = get()) }
    viewModel { com.pixstop.mobile.ui.viewmodel.ProductFormViewModel(get()) }
    viewModel { com.pixstop.mobile.ui.viewmodel.BatchProductsViewModel(get()) }
    viewModel { com.pixstop.mobile.ui.viewmodel.FridgeProductsViewModel(get(), get()) }
    viewModel { AssistantViewModel(get()) }
    viewModel { PixelAvatarViewModel(get()) }
}

/** Tudo que o `startKoin` precisa carregar. */
val appModules: List<Module> = listOf(platformModule, coreModule, dataModule, viewModelModule)
