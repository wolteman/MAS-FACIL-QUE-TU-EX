package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.calc.CurrencyFormatter
import com.example.ui.components.AdjustRatesBottomSheet
import com.example.ui.components.AmountHeroCard
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.RateConversionList

@Composable
fun CambioVeScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                CalculatorUiEvent.RatesUpdated -> {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.rates_updated_snackbar)
                    )
                }
                CalculatorUiEvent.InvalidPaste -> {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.invalid_paste_snackbar)
                    )
                }
                is CalculatorUiEvent.Copied -> {
                    clipboardManager.setText(AnnotatedString(event.formattedText))
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.copied_snackbar, event.formattedText)
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp)
        ) {
            CambioVeHeader(
                isRefreshing = state.isRefreshing,
                lastSyncedEpochMillis = state.snapshot.lastSyncedEpochMillis,
                onEditClick = viewModel::openAdjustSheet,
                onRefreshClick = { viewModel.refreshRates(showFeedback = true) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideLayout = maxWidth >= 680.dp

                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            AmountHeroCard(
                                inputExpression = state.inputExpression,
                                evaluatedInput = state.evaluatedInput,
                                hasOperator = state.hasOperator,
                                isPreviewValue = state.isPreviewValue,
                                direction = state.direction,
                                onSwapDirection = viewModel::onSwapDirection,
                                onPasteClick = {
                                    viewModel.onPasteText(clipboardManager.getText()?.text)
                                },
                                onQuickPresetClick = viewModel::onQuickPresetTap
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            CalculatorKeypad(
                                onDigit = viewModel::onDigitTap,
                                onDecimal = viewModel::onDecimalTap,
                                onOperator = viewModel::onOperatorTap,
                                onEquals = viewModel::onEqualsTap,
                                onBackspace = viewModel::onBackspaceTap,
                                onClear = viewModel::onClearTap
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusNoticeBanner(
                                isOffline = state.isOfflineNotice,
                                isPartial = state.isPartialNotice
                            )
                            RateConversionList(
                                cards = state.rateCards,
                                includeEuroInAverage = state.snapshot.includeEuroInAverage,
                                onCardClick = viewModel::onCopyCardResult
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AmountHeroCard(
                            inputExpression = state.inputExpression,
                            evaluatedInput = state.evaluatedInput,
                            hasOperator = state.hasOperator,
                            isPreviewValue = state.isPreviewValue,
                            direction = state.direction,
                            onSwapDirection = viewModel::onSwapDirection,
                            onPasteClick = {
                                viewModel.onPasteText(clipboardManager.getText()?.text)
                            },
                            onQuickPresetClick = viewModel::onQuickPresetTap
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        StatusNoticeBanner(
                            isOffline = state.isOfflineNotice,
                            isPartial = state.isPartialNotice
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center
                        ) {
                            RateConversionList(
                                cards = state.rateCards,
                                includeEuroInAverage = state.snapshot.includeEuroInAverage,
                                onCardClick = viewModel::onCopyCardResult
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        CalculatorKeypad(
                            onDigit = viewModel::onDigitTap,
                            onDecimal = viewModel::onDecimalTap,
                            onOperator = viewModel::onOperatorTap,
                            onEquals = viewModel::onEqualsTap,
                            onBackspace = viewModel::onBackspaceTap,
                            onClear = viewModel::onClearTap
                        )
                    }
                }
            }
        }
    }

    if (state.isAdjustSheetOpen) {
        AdjustRatesBottomSheet(
            snapshot = state.snapshot,
            onDismiss = viewModel::closeAdjustSheet,
            onSave = viewModel::saveManualAdjustments,
            onResetLive = viewModel::resetToLiveRates
        )
    }
}

@Composable
private fun CambioVeHeader(
    isRefreshing: Boolean,
    lastSyncedEpochMillis: Long?,
    onEditClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refresh_rotation"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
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
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CurrencyExchange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                val subtitleText = when {
                    isRefreshing -> stringResource(R.string.loading_rates)
                    lastSyncedEpochMillis != null -> stringResource(
                        R.string.last_updated_prefix,
                        CurrencyFormatter.formatSyncTime(lastSyncedEpochMillis)
                    )
                    else -> stringResource(R.string.no_rates_yet)
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.testTag("edit_rates_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.edit_rates_cd),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onRefreshClick,
                modifier = Modifier.testTag("refresh_rates_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.refresh_rates_cd),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(23.dp)
                        .rotate(if (isRefreshing) rotation else 0f)
                )
            }
        }
    }
}

@Composable
private fun StatusNoticeBanner(
    isOffline: Boolean,
    isPartial: Boolean
) {
    AnimatedVisibility(visible = isOffline || isPartial) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(12.dp),
            color = if (isOffline) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = if (isOffline) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isOffline) {
                        stringResource(R.string.rates_offline_notice)
                    } else {
                        stringResource(R.string.rates_partial_notice)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isOffline) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
            }
        }
    }
}
