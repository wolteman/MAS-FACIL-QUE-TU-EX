package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Euro
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.calc.CurrencyFormatter
import com.example.domain.model.RateKind
import com.example.domain.model.RateOrigin
import com.example.ui.ConvertedRateCardModel
import com.example.ui.theme.LocalRateColors

@Composable
fun RateConversionList(
    cards: List<ConvertedRateCardModel>,
    includeEuroInAverage: Boolean,
    onCardClick: (ConvertedRateCardModel) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cards.forEach { card ->
            RateConversionCard(
                card = card,
                includeEuroInAverage = includeEuroInAverage,
                onClick = { onCardClick(card) }
            )
        }
    }
}

@Composable
fun RateConversionCard(
    card: ConvertedRateCardModel,
    includeEuroInAverage: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rateColors = LocalRateColors.current
    val haptics = LocalHapticFeedback.current
    val isAverage = card.kind == RateKind.AVERAGE

    val accentColor: Color
    val iconContainerColor: Color
    val icon: ImageVector
    val title: String
    val unitLabel: String
    val cardTag: String

    when (card.kind) {
        RateKind.BCV -> {
            accentColor = rateColors.bcvAccent
            iconContainerColor = rateColors.bcvContainer
            icon = Icons.Rounded.AccountBalance
            title = stringResource(R.string.rate_bcv_name)
            unitLabel = "USD"
            cardTag = "bcv_rate_card"
        }
        RateKind.BINANCE -> {
            accentColor = rateColors.binanceAccent
            iconContainerColor = rateColors.binanceContainer
            icon = Icons.Rounded.CurrencyExchange
            title = stringResource(R.string.rate_binance_name)
            unitLabel = "USDT"
            cardTag = "binance_rate_card"
        }
        RateKind.EURO -> {
            accentColor = rateColors.euroAccent
            iconContainerColor = rateColors.euroContainer
            icon = Icons.Rounded.Euro
            title = stringResource(R.string.rate_euro_name)
            unitLabel = "EUR"
            cardTag = "euro_rate_card"
        }
        RateKind.AVERAGE -> {
            accentColor = rateColors.averageAccent
            iconContainerColor = rateColors.averageAccent.copy(alpha = 0.16f)
            icon = Icons.Rounded.AutoGraph
            title = stringResource(R.string.rate_average_name)
            unitLabel = "PROM"
            cardTag = "average_rate_card"
        }
    }

    val containerColor = if (isAverage) {
        rateColors.averageCard
    } else {
        MaterialTheme.colorScheme.surface
    }
    val primaryTextColor = if (isAverage) {
        rateColors.averageCardContent
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val secondaryTextColor = if (isAverage) {
        rateColors.averageCardContent.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val originLabel = when (card.origin) {
        RateOrigin.LIVE -> stringResource(R.string.badge_live)
        RateOrigin.MANUAL -> stringResource(R.string.badge_manual)
        RateOrigin.FALLBACK -> stringResource(R.string.badge_fallback)
        RateOrigin.CACHED -> stringResource(R.string.badge_cached)
    }

    val formattedConverted = card.convertedAmount?.let {
        CurrencyFormatter.formatAmount(it, card.currencySymbol)
    } ?: "--"

    val formattedRateText = card.rateInVes?.let {
        stringResource(R.string.rate_per_unit, unitLabel, CurrencyFormatter.formatRate(it))
    } ?: stringResource(R.string.loading_rates)

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag(cardTag),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        tonalElevation = if (isAverage) 4.dp else 1.dp,
        shadowElevation = if (isAverage) 3.dp else 0.dp,
        border = if (isAverage) {
            BorderStroke(1.dp, rateColors.averageAccent.copy(alpha = 0.45f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (card.rateInVes != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(accentColor.copy(alpha = if (isAverage) 0.22f else 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = originLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isAverage) {
                            val scope = if (includeEuroInAverage) "BCV+Binance+Euro" else "BCV+Binance"
                            "$formattedRateText · $scope"
                        } else {
                            formattedRateText
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formattedConverted,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = when {
                            formattedConverted.length > 14 -> 16.sp
                            formattedConverted.length > 11 -> 18.sp
                            else -> 20.sp
                        }
                    ),
                    color = if (isAverage) rateColors.averageAccent else primaryTextColor,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.copy_result_cd),
                    tint = secondaryTextColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
