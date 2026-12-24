package com.pixstop.mobile.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pixstop.mobile.domain.model.AccountUser
import com.pixstop.mobile.ui.components.AppIcon
import com.pixstop.mobile.ui.components.AppIconType
import com.pixstop.mobile.ui.components.PixelButton
import com.pixstop.mobile.ui.components.PixelButtonVariant
import com.pixstop.mobile.ui.components.PixelCameraScreen
import com.pixstop.mobile.ui.components.PixelCoin
import com.pixstop.mobile.ui.components.rememberPhotoPicker
import com.pixstop.mobile.ui.theme.PixColors
import com.pixstop.mobile.ui.theme.PixTypography
import com.pixstop.mobile.ui.viewmodel.PixelAvatarViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Uma parada do passeio: a aba, e o que a pessoa encontra nela. O nome da aba
 * vai na fonte pixel, que não tem maiúscula com acento agudo: por isso "INICIO".
 */
data class OnboardingStep(val icon: AppIconType, val tab: String, val title: String, val text: String)

/** O passeio pelas três abas; a quarta parada, o avatar, tem tela própria. */
val welcomeTourSteps = listOf(
    OnboardingStep(
        icon = AppIconType.Home,
        tab = "INICIO",
        title = "Tudo começa aqui",
        text = "Seu saldo de pixels, o pedido que espera por você e o atalho para comprar de novo o que você sempre leva.",
    ),
    OnboardingStep(
        icon = AppIconType.Store,
        tab = "LOJA",
        title = "Escolha, pague e pegue",
        text = "Veja o que tem na geladeira, pague com pixels ou Pix pelo celular e a porta abre para você retirar.",
    ),
    OnboardingStep(
        icon = AppIconType.Person,
        tab = "PERFIL",
        title = "Seu personagem",
        text = "Cada compra rende pixels e experiência. No perfil ficam o seu nível, as suas medalhas e o seu avatar.",
    ),
)

/**
 * O passeio da missão de boas-vindas: Início, Loja, Perfil e, por fim, a foto
 * que vira o avatar em pixel art. O prêmio (a medalha com o seu XP e os
 * pixels que a empresa dá a quem chega) sai ao concluir, e é a conclusão que
 * abre o baú.
 *
 * Quem já tem foto no perfil pode concluir sem tirar outra, e se o desenho
 * falhar a missão não fica presa: o prêmio é da pessoa, o avatar é o
 * convite. "Agora não" fecha o passeio, e o cartão continua no início.
 */
@Composable
fun WelcomeOnboarding(
    prize: String,
    user: AccountUser?,
    isClaiming: Boolean,
    error: String?,
    onAvatarApplied: () -> Unit,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
    avatarViewModel: PixelAvatarViewModel = koinViewModel(),
) {
    val avatar by avatarViewModel.uiState.collectAsState()
    val pickPhoto = rememberPhotoPicker { avatarViewModel.onPhoto(it) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    var avatarApplied by remember { mutableStateOf(false) }
    val lastStep = welcomeTourSteps.size
    val canClaim = avatarApplied || !user?.avatarUrl.isNullOrBlank() || avatar.error != null

    Dialog(
        onDismissRequest = { if (!isClaiming && !avatar.isWorking) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        if (avatar.isCameraOpen) {
            PixelCameraScreen(onPhoto = avatarViewModel::onPhoto, onDismiss = avatarViewModel::closeCamera)

            return@Dialog
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PixColors.Darker)
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().border(2.dp, PixColors.Yellow).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PixelCoin(size = 24.dp, stacked = true)
                Text(
                    text = "Conclua a missão e ganhe $prize",
                    style = PixTypography.bodyRegular,
                    color = PixColors.Yellow,
                )
            }

            StepDots(current = step, total = lastStep + 1)

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                if (step < lastStep) {
                    TourStep(welcomeTourSteps[step])
                } else {
                    Text(
                        text = "Por fim, o seu avatar",
                        style = PixTypography.pageTitle,
                        color = PixColors.Cyan,
                    )
                    AvatarSection(
                        state = avatar,
                        userName = user?.name,
                        avatarUrl = user?.avatarUrl,
                        onOpenCamera = avatarViewModel::openCamera,
                        onPickPhoto = pickPhoto,
                        onApply = {
                            avatarViewModel.apply {
                                avatarApplied = true
                                onAvatarApplied()
                            }
                        },
                        onDiscard = avatarViewModel::discardPreview,
                    )
                }
            }

            if (step < lastStep) {
                PixelButton(text = "Avançar", onClick = { step++ }, modifier = Modifier.fillMaxWidth())
            } else {
                error?.let {
                    Text(text = it, style = PixTypography.caption, color = PixColors.Pink)
                }

                PixelButton(
                    text = "Concluir missão",
                    onClick = onClaim,
                    enabled = canClaim && !avatar.isWorking && !avatar.hasPreview,
                    isLoading = isClaiming,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton(
                    text = "Agora não",
                    onClick = onDismiss,
                    variant = PixelButtonVariant.Secondary,
                    enabled = !isClaiming && !avatar.isWorking,
                    modifier = Modifier.weight(1f),
                )

                if (step > 0) {
                    PixelButton(
                        text = "Voltar",
                        onClick = { step-- },
                        variant = PixelButtonVariant.Secondary,
                        enabled = !isClaiming && !avatar.isWorking,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TourStep(step: OnboardingStep) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier.size(96.dp).border(2.dp, PixColors.Cyan).background(PixColors.Gray800),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(icon = step.icon, contentDescription = null, modifier = Modifier.size(48.dp), tint = PixColors.Cyan)
        }

        Text(text = step.tab, style = PixTypography.sectionTitle, color = PixColors.Yellow)
        Text(text = step.title, style = PixTypography.pageTitle, color = PixColors.Gray100)
        Text(text = step.text, style = PixTypography.bodySecondary)
    }
}

@Composable
private fun StepDots(current: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            Spacer(
                modifier = Modifier
                    .size(width = 28.dp, height = 6.dp)
                    .background(if (index <= current) PixColors.Cyan else PixColors.Gray800),
            )
        }
    }
}
