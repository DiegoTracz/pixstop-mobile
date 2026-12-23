package com.pixstop.mobile.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pixstop.mobile.domain.checkout.PaymentMethod
import com.pixstop.mobile.domain.model.MascotState
import com.pixstop.mobile.ui.components.CardForm
import com.pixstop.mobile.ui.components.PixelEmptyState
import com.pixstop.mobile.ui.components.PixelMascot
import com.pixstop.mobile.ui.viewmodel.RemainderOption
import com.pixstop.mobile.ui.components.PixLogo
import com.pixstop.mobile.ui.components.AppIcon
import com.pixstop.mobile.ui.components.AppIconType
import com.pixstop.mobile.domain.model.FridgeLight
import com.pixstop.mobile.ui.components.FridgeLamp
import com.pixstop.mobile.ui.components.PixelButton
import com.pixstop.mobile.ui.components.PixelButtonVariant
import com.pixstop.mobile.ui.components.PixelButtonSize
import com.pixstop.mobile.ui.components.PixelCoin
import com.pixstop.mobile.ui.components.PixelCoinYellow
import com.pixstop.mobile.ui.components.PixelLoader
import com.pixstop.mobile.ui.components.PixelScreenTopBar
import com.pixstop.mobile.ui.components.formatMoney
import com.pixstop.mobile.ui.theme.PixColors
import com.pixstop.mobile.ui.theme.PixTypography
import com.pixstop.mobile.ui.viewmodel.CheckoutViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Fechamento do pedido.
 *
 * Mostra a mesma conta que o servidor vai fazer: pixels viram desconto, o
 * saldo cobre o que sobrou e só o resto é cobrado. Ver um valor aqui e ser
 * cobrado outro seria o pior desfecho possível desta tela.
 */
@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onOrderPlaced: (Long) -> Unit,
    viewModel: CheckoutViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.placedOrder?.id) {
        state.placedOrder?.let { onOrderPlaced(it.id) }
    }

    Column(modifier = Modifier.fillMaxSize().background(PixColors.Dark)) {
        PixelScreenTopBar(title = "Fechar pedido", onBack = onBack)

        when {
            state.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PixelLoader()
            }

            state.checkout == null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PixelEmptyState(message = state.error ?: "Não foi possível abrir o fechamento.", isError = true)
            }

            else -> {
                val checkout = state.checkout!!
                val totals = state.breakdown

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    // A geladeira desta compra (Fase 9.7): a mesma cor que a
                    // fita está mostrando, e o aviso quando ela não vai abrir.
                    val appliance = checkout.appliance

                    if (appliance.light != FridgeLight.Off || appliance.blocksPayment) {
                        Section(title = "A geladeira") {
                            FridgeLamp(
                                light = appliance.light,
                                label = appliance.label.ifBlank { "Geladeira" },
                                hint = when {
                                    appliance.blocksPayment && appliance.supportPhone != null ->
                                        "Nada será cobrado enquanto ela estiver assim. Fale com o responsável: ${appliance.supportPhone}."

                                    appliance.blocksPayment ->
                                        "Nada será cobrado enquanto ela estiver assim. Procure o responsável pela empresa."

                                    appliance.bleAvailable && appliance.presence != com.pixstop.mobile.domain.model.Presence.Online ->
                                        "Sem internet, mas você abre por Bluetooth depois de pagar, aqui do lado dela."

                                    else -> null
                                },
                            )
                        }
                    }

                    // A conta numa caixa só, como no carrinho do pixstop: o
                    // total, o que os pixels descontam e o que falta pagar.
                    Column(
                        modifier = Modifier.fillMaxWidth().border(2.dp, PixColors.Gray700).background(PixColors.Darker).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SummaryLine("Total", formatMoney(totals.products))

                        if (state.maxPixels > 0) {
                            PixelsLine(
                                pixels = state.pixels,
                                wallet = checkout.walletPixels,
                                discount = totals.pixelsDiscount,
                                adjusting = state.adjustingPixels,
                                onToggle = viewModel::toggleAdjustPixels,
                            )

                            if (state.adjustingPixels) {
                                PixelsAdjuster(
                                    pixels = state.pixels,
                                    max = state.maxPixels,
                                    hint = if (checkout.walletPixelsAsMoney > 0) {
                                        "Mínimo de ${checkout.minPixelsRedeem} pixels. Os comprados pagam a compra " +
                                            "inteira; o teto de ${checkout.maxDiscountPercentage.toInt()}% vale para os de bônus."
                                    } else {
                                        "Mínimo de ${checkout.minPixelsRedeem} pixels, " +
                                            "até ${checkout.maxDiscountPercentage.toInt()}% da compra."
                                    },
                                    onChange = viewModel::onPixelsChange,
                                )
                            }
                        }

                        if (totals.cardFee > 0) {
                            SummaryLine("Taxa do cartão", "+ ${formatMoney(totals.cardFee)}")
                        }

                        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(PixColors.Gray700))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "FALTA PAGAR", style = PixTypography.sectionTitle, color = PixColors.Gray100)
                            Text(
                                text = formatMoney(totals.charged),
                                style = PixTypography.sectionTitle,
                                color = PixColors.Green,
                            )
                        }
                    }

                    if (state.pixelsCoverAll) {
                        Row(
                            modifier = Modifier.fillMaxWidth().border(2.dp, PixColors.Green).background(PixColors.GreenAlpha20).padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppIcon(icon = AppIconType.Check, contentDescription = null, modifier = Modifier.size(18.dp), tint = PixColors.Green)
                            Text(text = "Seus pixels pagam tudo. Aprovação na hora.", color = PixColors.Gray100)
                        }
                    } else {
                        Section(title = if (state.pixels > 0) "Pagar o resto com" else "Pagar com") {
                            val current = state.currentRemainder

                            when {
                                !checkout.gatewayAvailable -> Text(
                                    text = "Esta empresa ainda não configurou o recebimento de pagamentos, " +
                                        "então só dá para pagar com pixels.",
                                    style = PixTypography.caption,
                                    color = PixColors.Pink,
                                )

                                !state.remainderOpen && current != null -> RemainderRow(
                                    option = current,
                                    selected = true,
                                    trailing = {
                                        if (state.remainderOptions.size > 1) {
                                            PixelButton(
                                                text = "Trocar",
                                                onClick = viewModel::toggleRemainder,
                                                variant = PixelButtonVariant.Secondary,
                                                buttonSize = PixelButtonSize.Small,
                                            )
                                        }
                                    },
                                )

                                else -> state.remainderOptions.forEach { option ->
                                    RemainderRow(
                                        option = option,
                                        selected = option == current,
                                        onClick = { viewModel.onRemainderChange(option) },
                                    )
                                }
                            }
                        }

                        if (state.usingNewCard) {
                            Section(title = "Novo cartão") {
                                CardForm(
                                    card = state.card,
                                    errors = state.cardErrors,
                                    onChange = viewModel::onCardChange,
                                    enabled = !state.isPlacing,
                                )

                                Toggle(
                                    label = "Guardar este cartão para a próxima compra",
                                    checked = state.saveCard,
                                    onToggle = { viewModel.onSaveCardChange(!state.saveCard) },
                                )
                            }
                        }

                        if (state.canChooseInstallments) {
                            Section(title = "Parcelas") {
                                InstallmentsPicker(
                                    value = state.installments,
                                    max = state.maxInstallments,
                                    total = totals.charged,
                                    onChange = viewModel::onInstallmentsChange,
                                )
                            }
                        }
                    }

                    if (state.estimatedCashback > 0) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PixelCoin(size = 14.dp)

                            Text(
                                text = "Você ganha ${state.estimatedCashback} pixels de volta",
                                style = PixTypography.caption,
                                color = PixColors.Yellow,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PixColors.Darker)
                        .navigationBarsPadding()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // A recusa do pagamento: o mascote pisca vermelho três vezes ao lado
                    // da mensagem, e a mensagem é quem diz o que fazer.
                    state.error?.let {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PixelMascot(state = MascotState.Error, size = 40.dp, decorative = true)
                            Text(text = it, style = PixTypography.errorText)
                        }
                    }

                    if (state.missingMoney) {
                        Text(
                            text = "Seu saldo e seus pixels não cobrem ${formatMoney(totals.charged)}. " +
                                "Escolha outra forma de pagamento.",
                            style = PixTypography.caption,
                            color = PixColors.Pink,
                        )
                    }

                    PixelButton(
                        text = state.payButtonLabel,
                        onClick = viewModel::place,
                        enabled = state.canPlace,
                        isLoading = state.isPlacing,
                        loadingText = "Enviando",
                        modifier = Modifier.fillMaxWidth(),
                        icon = when {
                            state.sentMethod == PaymentMethod.Money -> {
                                { PixLogo(size = 18.dp, color = PixColors.White) }
                            }
                            state.sentMethod == PaymentMethod.Card -> {
                                { CardGlyph(size = 18.dp, color = PixColors.White) }
                            }
                            else -> null
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = PixTypography.sectionTitle, color = PixColors.Cyan)

        content()
    }
}

/** "Seus pixels · 925 de 1.240 · ajustar", com o desconto à direita. */
@Composable
private fun PixelsLine(pixels: Int, wallet: Int, discount: Double, adjusting: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            PixelCoin(size = 20.dp)

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = "Seus pixels", style = PixTypography.bodySecondary, color = PixColors.Yellow)
                Text(text = "$pixels de $wallet", style = PixTypography.caption, color = PixColors.Gray400)
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(text = "−${formatMoney(discount)}", style = PixTypography.bodySecondary, color = PixColors.Yellow)
            Text(
                text = if (adjusting) "fechar" else "ajustar",
                style = PixTypography.caption,
                color = PixColors.Cyan,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onToggle).padding(start = 12.dp, top = 6.dp, bottom = 6.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PixelsAdjuster(pixels: Int, max: Int, hint: String, onChange: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().border(2.dp, PixColors.Gray700).background(PixColors.Dark).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Trilho fino e pegador quadrado no amarelo do pixel: a barra é
        // "quantos pixels", então tem a cor deles nos dois temas.
        Slider(
            value = pixels.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 0f..max.toFloat(),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(PixelCoinYellow)
                        .border(2.dp, PixColors.Gray900),
                )
            },
            track = { sliderState ->
                val range = sliderState.valueRange
                val fraction = if (range.endInclusive > range.start) {
                    (sliderState.value - range.start) / (range.endInclusive - range.start)
                } else {
                    0f
                }

                val rail = PixColors.Gray700

                Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
                    drawRect(color = rail)
                    drawRect(color = PixelCoinYellow, size = Size(this.size.width * fraction, this.size.height))
                }
            },
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelButton(
                text = "Usar todos",
                onClick = { onChange(max) },
                variant = PixelButtonVariant.Secondary,
                buttonSize = PixelButtonSize.Small,
                modifier = Modifier.weight(1f),
            )
            PixelButton(
                text = "Guardar",
                onClick = { onChange(0) },
                variant = PixelButtonVariant.Secondary,
                buttonSize = PixelButtonSize.Small,
                modifier = Modifier.weight(1f),
            )
        }

        Text(text = hint, style = PixTypography.caption, color = PixColors.Gray400)
    }
}

/** Uma forma de pagar o resto, com o ícone dela: PIX, um cartão guardado ou um novo. */
@Composable
private fun RemainderRow(
    option: RemainderOption,
    selected: Boolean,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val (label, hint) = when (option) {
        RemainderOption.Pix -> "PIX" to "Aprovação na hora"
        is RemainderOption.Saved -> "${option.card.brand?.replaceFirstChar { it.uppercase() } ?: "Cartão"} •••• ${option.card.lastFour}" to
            (option.card.expires?.let { "Crédito, vence em $it" } ?: "Crédito")
        RemainderOption.New -> "Novo cartão" to "Crédito, parcelável"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, if (selected) PixColors.Cyan else PixColors.Gray600)
            .background(if (selected) PixColors.CyanAlpha10 else PixColors.Darker)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(40.dp).border(2.dp, PixColors.Gray700).background(PixColors.Dark),
            contentAlignment = Alignment.Center,
        ) {
            when (option) {
                RemainderOption.Pix -> PixLogo(size = 22.dp)
                is RemainderOption.Saved -> CardGlyph(size = 22.dp, color = PixColors.Cyan)
                RemainderOption.New -> AppIcon(
                    icon = AppIconType.Add,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = PixColors.Gray400,
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, color = PixColors.Gray100)
            Text(text = hint, style = PixTypography.caption, color = PixColors.Gray400)
        }

        when {
            trailing != null -> trailing()
            selected -> AppIcon(icon = AppIconType.Check, contentDescription = null, modifier = Modifier.size(20.dp), tint = PixColors.Cyan)
        }
    }
}

/** Um cartão de crédito em traço, sem marca: o ícone de "no cartão". */
@Composable
private fun CardGlyph(size: Dp, color: Color) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = this.size.width / 12
        val top = this.size.height * 0.2f
        val height = this.size.height * 0.6f

        drawRect(
            color = color,
            topLeft = Offset(stroke / 2, top),
            size = Size(this.size.width - stroke, height),
            style = Stroke(width = stroke),
        )
        drawRect(color = color, topLeft = Offset(0f, top + height * 0.3f), size = Size(this.size.width, stroke))
        drawRect(
            color = color,
            topLeft = Offset(this.size.width * 0.2f, top + height * 0.68f),
            size = Size(this.size.width * 0.25f, stroke),
        )
    }
}

/**
 * Parcelamento.
 *
 * Mostra o valor de cada parcela porque é isso que a pessoa decide — o número
 * de vezes sozinho não diz nada sobre o que vai cair na fatura.
 */
@Composable
private fun InstallmentsPicker(value: Int, max: Int, total: Double, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (1..max).forEach { times ->
            val selected = times == value

            Column(
                modifier = Modifier
                    .border(2.dp, if (selected) PixColors.Cyan else PixColors.Gray600)
                    .background(if (selected) PixColors.CyanAlpha10 else PixColors.Darker)
                    .clickable { onChange(times) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(text = "${times}x", color = if (selected) PixColors.Cyan else PixColors.Gray100)

                Text(
                    text = formatMoney(total / times),
                    style = PixTypography.caption,
                    color = PixColors.Gray400,
                )
            }
        }
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(2.dp, if (checked) PixColors.Cyan else PixColors.Gray500)
                .background(if (checked) PixColors.Cyan else PixColors.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                AppIcon(
                    icon = AppIconType.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = PixColors.Dark,
                )
            }
        }

        Text(text = label, color = PixColors.Gray100)
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color = PixColors.Gray100,
    emphasis: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (emphasis) PixTypography.sectionTitle else PixTypography.bodySecondary,
            color = if (emphasis) color else PixColors.Gray300,
        )

        Text(
            text = value,
            style = if (emphasis) PixTypography.sectionTitle else PixTypography.bodyRegular,
            color = color,
        )
    }
}
