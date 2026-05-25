package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    // Elegant floating animations for organic liquid shapes
    val infiniteTransition = rememberInfiniteTransition(label = "LiquidGlassAnimations")
    
    val bubbleX1 by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 150f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "X1"
    )
    val bubbleY1 by infiniteTransition.animateFloat(
        initialValue = 100f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Y1"
    )
    
    val bubbleX2 by infiniteTransition.animateFloat(
        initialValue = 400f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "X2"
    )
    val bubbleY2 by infiniteTransition.animateFloat(
        initialValue = 700f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Y2"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepMidnight)
    ) {
        // Draw physical glowing dynamic fluid bubbles in background
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw deep space base gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(DeepMidnight, GlassNavy, DeepMidnight)
                )
            )
            
            // Floating liquid glass bubble 1: Cyan
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LiquidCyan.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(bubbleX1 * density, bubbleY1 * density),
                    radius = 280.dp.toPx()
                ),
                radius = 280.dp.toPx(),
                center = Offset(bubbleX1 * density, bubbleY1 * density)
            )

            // Floating liquid glass bubble 2: Magenta
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LiquidPink.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(bubbleX2 * density, bubbleY2 * density),
                    radius = 320.dp.toPx()
                ),
                radius = 320.dp.toPx(),
                center = Offset(bubbleX2 * density, bubbleY2 * density)
            )

            // Extra accent light violet at top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LiquidViolet.copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.15f),
                    radius = 200.dp.toPx()
                ),
                radius = 200.dp.toPx(),
                center = Offset(size.width * 0.85f, size.height * 0.15f)
            )
        }
        
        // Main content overlay
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

@Composable
fun GlassyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderBrush: Brush = Brush.linearGradient(
        colors = listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.04f))
    ),
    backgroundBrush: Brush = Brush.verticalGradient(
        colors = listOf(GlassCardBg, GlassCardBg.copy(alpha = 0.05f))
    ),
    glowColor: Color = LiquidCyan,
    content: @Composable ColumnScope.() -> Unit
) {
    val roundedShape = RoundedCornerShape(24.dp)
    
    // Draw background glass with a beautiful corner specular glow
    val baseModifier = modifier
        .drawBehind {
            // Background glass base
            drawRoundRect(
                brush = backgroundBrush,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx())
            )
            // Spectacular corner radial glow mimicking liquid glass reflections
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width, 0f),
                    radius = size.width * 0.5f
                ),
                radius = size.width * 0.5f,
                center = Offset(size.width, 0f)
            )
        }
        .border(width = 1.dp, brush = borderBrush, shape = roundedShape)
        
    val clickableModifier = if (onClick != null) {
        baseModifier
            .clip(roundedShape)
            .clickable(onClick = onClick)
    } else {
        baseModifier
    }

    Column(
        modifier = clickableModifier.padding(20.dp),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        Text(
            text = label,
            color = GlassTextSub,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = GlassTextPrincipal,
                unfocusedTextColor = GlassTextPrincipal,
                focusedContainerColor = GlassCardBg.copy(alpha = 0.18f),
                unfocusedContainerColor = GlassCardBg.copy(alpha = 0.08f),
                disabledContainerColor = GlassCardBg.copy(alpha = 0.05f),
                errorContainerColor = GlassCardBg.copy(alpha = 0.05f),
                focusedBorderColor = LiquidCyan,
                unfocusedBorderColor = GlassCardBorder,
                errorBorderColor = GlassAccentRed,
                focusedLeadingIconColor = LiquidCyan,
                unfocusedLeadingIconColor = GlassTextSub,
                focusedTrailingIconColor = LiquidCyan,
                unfocusedTrailingIconColor = GlassTextSub
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun GlassyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glowColor: Color = LiquidCyan
) {
    val roundedShape = RoundedCornerShape(20.dp)
    
    Box(
        modifier = modifier
            .clip(roundedShape)
            .background(
                brush = Brush.linearGradient(
                    colors = if (enabled) {
                        listOf(LiquidIndigo, LiquidViolet)
                    } else {
                        listOf(GlassCardBg, GlassCardBg.copy(alpha = 0.2f))
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = SolidColor(if (enabled) glowColor.copy(alpha = 0.5f) else GlassCardBorder),
                shape = roundedShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) GlassTextPrincipal else GlassTextSub.copy(alpha = 0.5f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
