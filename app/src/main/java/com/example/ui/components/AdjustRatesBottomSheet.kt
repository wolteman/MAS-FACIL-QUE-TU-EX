package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Euro
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.calc.CalculatorEngine
import com.example.domain.model.MarketRatesSnapshot
import com.example.domain.model.RateOrigin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdjustRatesBottomSheet(
    snapshot: MarketRatesSnapshot,
    onDismiss: () -> Unit,
    onSave: (bcvText: String, binanceText: String, euroText: String, includeEuro: Boolean) -> Unit,
    onResetLive: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var bcvText by remember(snapshot) {
        mutableStateOf(snapshot.bcv.rateInVes?.let { CalculatorEngine.formatPlainNumber(it) } ?: "")
    }
    var bcvEdited by remember(snapshot) {
        mutableStateOf(snapshot.bcv.origin == RateOrigin.MANUAL)
    }

    var binanceText by remember(snapshot) {
        mutableStateOf(snapshot.binance.rateInVes?.let { CalculatorEngine.formatPlainNumber(it) } ?: "")
    }
    var binanceEdited by remember(snapshot) {
        mutableStateOf(snapshot.binance.origin == RateOrigin.MANUAL)
    }

    var euroText by remember(snapshot) {
        mutableStateOf(snapshot.euro.rateInVes?.let { CalculatorEngine.formatPlainNumber(it) } ?: "")
    }
    var euroEdited by remember(snapshot) {
        mutableStateOf(snapshot.euro.origin == RateOrigin.MANUAL)
    }

    var includeEuro by remember(snapshot) {
        mutableStateOf(snapshot.includeEuroInAverage)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.sheet_title_rates),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(R.string.sheet_desc_rates),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = bcvText,
                onValueChange = {
                    bcvText = it
                    bcvEdited = true
                },
                label = { Text(stringResource(R.string.rate_bcv_name) + " (Bs.)") },
                leadingIcon = {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_bcv_input")
            )

            OutlinedTextField(
                value = binanceText,
                onValueChange = {
                    binanceText = it
                    binanceEdited = true
                },
                label = { Text(stringResource(R.string.rate_binance_name) + " (Bs.)") },
                leadingIcon = {
                    Icon(Icons.Rounded.CurrencyExchange, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_binance_input")
            )

            OutlinedTextField(
                value = euroText,
                onValueChange = {
                    euroText = it
                    euroEdited = true
                },
                label = { Text(stringResource(R.string.rate_euro_name) + " (Bs.)") },
                leadingIcon = {
                    Icon(Icons.Rounded.Euro, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_euro_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = stringResource(R.string.sheet_include_euro_label),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.sheet_include_euro_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = includeEuro,
                    onCheckedChange = { includeEuro = it },
                    modifier = Modifier.testTag("include_euro_switch")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onResetLive,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("reset_live_rates_button")
                ) {
                    Text(stringResource(R.string.sheet_reset_live_button))
                }

                Button(
                    onClick = {
                        onSave(
                            if (bcvEdited) bcvText else "",
                            if (binanceEdited) binanceText else "",
                            if (euroEdited) euroText else "",
                            includeEuro
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("save_rates_button")
                ) {
                    Text(stringResource(R.string.sheet_save_button))
                }
            }
        }
    }
}
