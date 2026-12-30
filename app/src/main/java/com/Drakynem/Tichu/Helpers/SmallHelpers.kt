//
//SmallHelpers.kt
//TichuStats
//
//Created by Leon on 29.12.2026
//

package com.Drakynem.Tichu.Helpers

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp


enum class CodeType(val length: Int) { Four(4), Six(6) }
enum class TypingState { Typing, Valid, Invalid }
enum class OtpStyle { RoundedBorder, Underlined }

@Composable
fun VerificationField(
    type: CodeType,
    value: String,
    onValueChange: (String) -> Unit,
    onChange: suspend (String) -> TypingState,
    modifier: Modifier = Modifier,
    style: OtpStyle = OtpStyle.RoundedBorder
) {
    var state by remember { mutableStateOf(TypingState.Typing) }
    var isActive by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // A new digit cancels the check still running for the old value
    LaunchedEffect(value) {
        state = if (value.isEmpty()) TypingState.Typing else onChange(value)
        when (state) {
            TypingState.Valid -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            TypingState.Invalid -> haptics.performHapticFeedback(HapticFeedbackType.Reject)
            TypingState.Typing -> Unit
        }
    }

    BasicTextField(
        // Keeps the hidden cursor at the end
        value = TextFieldValue(value, TextRange(value.length)),
        onValueChange = { input ->
            val digits = input.text.filter(Char::isDigit).take(type.length)
            if (digits != value) onValueChange(digits)
        },
        modifier = modifier
            .focusRequester(focusRequester)
            .onFocusChanged { isActive = it.isFocused }
            .semantics { contentType = ContentType.SmsOtpCode },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        decorationBox = {
            val rounded = style == OtpStyle.RoundedBorder
            Row(horizontalArrangement = Arrangement.spacedBy(if (rounded) 6.dp else 10.dp)) {
                repeat(type.length) { index ->
                    val color = when (state) {
                        TypingState.Typing ->
                            if (value.length == index && isActive) MaterialTheme.colorScheme.onSurface
                            else Color.Gray
                        TypingState.Valid -> MaterialTheme.colorScheme.primary
                        TypingState.Invalid -> MaterialTheme.colorScheme.error
                    }
                    CharacterBox(value.getOrNull(index)?.toString().orEmpty(), color, rounded)
                }
            }
        }
    )
}

@Composable
private fun CharacterBox(digit: String, color: Color, rounded: Boolean) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .size(width = if (rounded) 50.dp else 40.dp, height = 50.dp)
            .then(if (rounded) Modifier.border(2.dp, color, shape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (!rounded) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(color)
            )
        }
        AnimatedContent(
            targetState = digit,
            transitionSpec = {
                val spec = tween<Float>(durationMillis = 50)
                fadeIn(spec) + scaleIn(spec) togetherWith fadeOut(spec) + scaleOut(spec)
            },
            label = "digit"
        ) {
            Text(it, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}


@Composable
fun OtpTextField(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        modifier = modifier,
        value = otpValue,
        onValueChange = {
            if (it.length <= 6) {
                onOtpChange(it)
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword
        ),
        decorationBox = {
            Row(horizontalArrangement = Arrangement.Center) {
                repeat(6) { index ->
                    val char = when {
                        index >= otpValue.length -> ""
                        else -> otpValue[index].toString()
                    }
                    val isFocused = otpValue.length == index
                    Text(
                        modifier = Modifier
                            .width(40.dp)
                            .border(
                                if (isFocused) 2.dp else 1.dp,
                                if (isFocused) Color.Black else Color.Gray,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(2.dp),
                        text = char,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    )
}

