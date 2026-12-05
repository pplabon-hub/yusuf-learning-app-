package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.components.Plasmorphic3DCharacterOrb
import com.example.ui.components.PlasmorphicBackdrop
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.StaggeredPlasmaAppear
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PlasmaCyan
import com.example.ui.theme.PlasmaGold
import com.example.ui.theme.PlasmaMint
import com.example.ui.theme.PlasmaOrange
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.PlasmaViolet

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val ext = LocalEditorialColors.current

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { },
            scope = scope
        )
    }

    PlasmorphicBackdrop(isDark = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                StaggeredPlasmaAppear(delayMillis = 0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(1.5.dp, PlasmaPink.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = PlasmaPink,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "3D PLASMA AI LEARNING STUDIO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Dual Interactive 3D Superhero Characters Portal
                StaggeredPlasmaAppear(delayMillis = 90) {
                    PlasmorphicCard(
                        gradientColors = listOf(Color(0xFF1F1147), Color(0xFF4A1878), Color(0xFFE0488A)),
                        cornerRadius = 30.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp, horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Plasmorphic3DCharacterOrb(
                                drawableRes = R.drawable.img_spider_buddy_card_1796497934738,
                                contentDescription = "3D Spidey Hero",
                                sizeDp = 128.dp,
                                onTap = {}
                            )
                            Plasmorphic3DCharacterOrb(
                                drawableRes = R.drawable.img_3d_hero_classroom_1796500517345,
                                contentDescription = "3D Spidey Didi Teacher",
                                sizeDp = 128.dp,
                                onTap = {}
                            )
                        }
                    }
                }

                StaggeredPlasmaAppear(delayMillis = 160) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Yusuf's Learning World",
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "ইউসুফ দেওয়ানের আনন্দময় থ্রি-ডি শেখার জগৎ",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PlasmaPink,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "English ABC, বাংলা বর্ণমালা, Arabic الحروف, Rainbow Tracing, 3D AI Talk-Back, Songs & Turbo Racing!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                StaggeredPlasmaAppear(delayMillis = 220) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AuthHighlightPill(
                            icon = Icons.Default.CloudDone,
                            title = "Cloud Sync",
                            subtitle = "Parent Dashboard",
                            accentColors = listOf(PlasmaCyan, PlasmaMint),
                            modifier = Modifier.weight(1f)
                        )
                        AuthHighlightPill(
                            icon = Icons.Default.Shield,
                            title = "Safe & Fun",
                            subtitle = "Built for Age 5",
                            accentColors = listOf(PlasmaViolet, PlasmaPink),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                StaggeredPlasmaAppear(delayMillis = 280) {
                    PlasmorphicBouncyButton(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading,
                        gradientColors = listOf(PlasmaPink, PlasmaOrange, PlasmaGold),
                        minHeight = 58.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Signing in...",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "🚀 Sign in with Google to Start",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }

                Text(
                    text = "Parent Google account keeps Yusuf's stars, unlocked Spider-Hero suits, evolved AI lessons, and streak synced across devices.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthHighlightPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColors: List<Color>,
    modifier: Modifier = Modifier
) {
    val ext = LocalEditorialColors.current
    PlasmorphicCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        animateBorder = false
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(accentColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        }
    }
}
