package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.TaskViewModel

@Composable
fun LoginScreen(
    viewModel: TaskViewModel,
    onLoginSuccess: () -> Unit
) {
    var isLoginMode by remember { mutableStateOf(true) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val authSuccess by viewModel.authSuccess.collectAsState()
    val authError by viewModel.authError.collectAsState()

    // Trigger navigation on success
    LaunchedEffect(authSuccess) {
        if (authSuccess) {
            onLoginSuccess()
            viewModel.clearAuthStates()
        }
    }

    // Clear error state on toggle
    LaunchedEffect(isLoginMode) {
        viewModel.clearAuthStates()
        username = ""
        password = ""
        fullName = ""
    }

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Beautiful Crystal Logo Icon
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(LiquidCyan.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(LiquidCyan, LiquidViolet)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle, 
                    contentDescription = "Logo", 
                    modifier = Modifier.size(46.dp),
                    tint = LiquidCyan
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main App Name (Arabic & English Hybrid Design)
            Text(
                text = "بِلَّوْر",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "مُنظّم المهام اليومية الذكي",
                color = GlassTextSub,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Main Glassmorphism Form Card
            GlassyCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Selector Switch Tab inside Glass
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassCardBg.copy(alpha = 0.12f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (isLoginMode) GlassCardBg.copy(alpha = 0.4f) else Color.Transparent
                            )
                            .clickable { isLoginMode = true }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "تسجيل الدخول",
                            color = if (isLoginMode) LiquidCyan else GlassTextSub,
                            fontWeight = if (isLoginMode) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                color = if (!isLoginMode) GlassCardBg.copy(alpha = 0.4f) else Color.Transparent
                            )
                            .clickable { isLoginMode = false }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "حساب جديد",
                            color = if (!isLoginMode) LiquidCyan else GlassTextSub,
                            fontWeight = if (!isLoginMode) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Conditionally show Full Name
                AnimatedVisibility(
                    visible = !isLoginMode,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        GlassyTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = "الاسم الكامل",
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = LiquidCyan)
                            },
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                }

                // Username field (Styled Glass)
                GlassyTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = "اسم المستخدم",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    leadingIcon = {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = LiquidCyan)
                    },
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Password field (Styled Glass)
                GlassyTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "كلمة المرور",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = LiquidCyan)
                    },
                    trailingIcon = {
                        val revealText = if (passwordVisible) "إخفاء" else "عرض"
                        Text(
                            text = revealText,
                            color = LiquidCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { passwordVisible = !passwordVisible }
                                .padding(end = 12.dp)
                        )
                    },
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Error Message Card
                if (authError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassAccentRed.copy(alpha = 0.15f))
                            .border(1.dp, GlassAccentRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = authError ?: "",
                                color = GlassAccentRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.Warning, contentDescription = null, tint = GlassAccentRed)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Submit Action Button
                GlassyButton(
                    text = if (isLoginMode) "دخول" else "تسجيل حساب جديد",
                    onClick = {
                        if (isLoginMode) {
                            viewModel.login(username, password)
                        } else {
                            viewModel.signup(username, password, fullName)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sub-text info
            Text(
                text = "جميع بياناتك محفوظة محلياً ومشفرة لضمان أمانك الكامل وخصوصيتك الفائقة",
                color = GlassTextSub.copy(alpha = 0.6f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
