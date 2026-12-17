package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalRateColors

@Composable
fun CalculatorKeypad(
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onEquals: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rateColors = LocalRateColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            KeypadButton(label = "7", tag = "key_7", modifier = Modifier.weight(1f)) { onDigit("7") }
            KeypadButton(label = "8", tag = "key_8", modifier = Modifier.weight(1f)) { onDigit("8") }
            KeypadButton(label = "9", tag = "key_9", modifier = Modifier.weight(1f)) { onDigit("9") }
            KeypadButton(
                label = "÷",
                tag = "key_div",
                containerColor = rateColors.keypadAction,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            ) { onOperator('÷') }
            KeypadIconButton(
                tag = "key_backspace",
                containerColor = rateColors.keypadAction,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                onClick = onBackspace
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.backspace_cd),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            KeypadButton(label = "4", tag = "key_4", modifier = Modifier.weight(1f)) { onDigit("4") }
            KeypadButton(label = "5", tag = "key_5", modifier = Modifier.weight(1f)) { onDigit("5") }
            KeypadButton(label = "6", tag = "key_6", modifier = Modifier.weight(1f)) { onDigit("6") }
            KeypadButton(
                label = "×",
                tag = "key_mul",
                containerColor = rateColors.keypadAction,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            ) { onOperator('×') }
            KeypadButton(
                label = "C",
                tag = "key_clear",
                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            ) { onClear() }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            KeypadButton(label = "1", tag = "key_1", modifier = Modifier.weight(1f)) { onDigit("1") }
            KeypadButton(label = "2", tag = "key_2", modifier = Modifier.weight(1f)) { onDigit("2") }
            KeypadButton(label = "3", tag = "key_3", modifier = Modifier.weight(1f)) { onDigit("3") }
            KeypadButton(
                label = "-",
                tag = "key_sub",
                containerColor = rateColors.keypadAction,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            ) { onOperator('-') }
            KeypadButton(
                label = "+",
                tag = "key_add",
                containerColor = rateColors.keypadAction,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            ) { onOperator('+') }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            KeypadButton(label = "00", tag = "key_00", modifier = Modifier.weight(1f)) { onDigit("00") }
            KeypadButton(label = "0", tag = "key_0", modifier = Modifier.weight(1f)) { onDigit("0") }
            KeypadButton(label = ",", tag = "key_decimal", modifier = Modifier.weight(1f)) { onDecimal() }
            KeypadButton(
                label = "=",
                tag = "key_equals",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(2f)
            ) { onEquals() }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalRateColors.current.keypadSurface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .height(48.dp)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = contentColor
            )
        }
    }
}

@Composable
private fun KeypadIconButton(
    tag: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .height(48.dp)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            iconContent()
        }
    }
}
