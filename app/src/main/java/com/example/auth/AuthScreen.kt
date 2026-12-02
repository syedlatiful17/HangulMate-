package com.example.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KoreanFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.WarmAmber

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, BorderHairline, RoundedCornerShape(24.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_seoul_daylight),
                        contentDescription = "Seoul sunlit skyline hero illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                    ) {
                        Text(
                            text = "한글메이트 • HangulMate",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = KoreanFontFamily,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "দক্ষিণ কোরিয়ায় আপনার ভাষা ও সাংস্কৃতিক সঙ্গী",
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = BengaliFontFamily,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }

                Text(
                    text = "Master everyday Korea survival in Korean, English & বাংলা",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )

                AuthFeatureHighlight(
                    icon = Icons.Default.Explore,
                    accent = PrimaryBlueDeep,
                    badgeBg = SoftSkyContainer,
                    title = "Korea Survival Missions",
                    subtitle = "GS25, Subway, Immigration ARC & Restaurant simulations",
                )
                AuthFeatureHighlight(
                    icon = Icons.Default.Psychology,
                    accent = WarmAmber,
                    badgeBg = SoftAmberContainer,
                    title = "My Mistake DNA & SRS",
                    subtitle = "Adaptive weakness drills synced offline & to Cloud Firestore",
                )
                AuthFeatureHighlight(
                    icon = Icons.Default.AutoAwesome,
                    accent = RoyalViolet,
                    badgeBg = SoftVioletContainer,
                    title = "Gemini AI Voice Tutor & Social Decoder",
                    subtitle = "Switch Formal (존댓말) vs Casual (반말) with live subtitles",
                )
            }

            Column(
                modifier = Modifier.padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                errorMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftRoseContainer),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = msg,
                            color = CrimsonRose,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                GoogleSignInButton(
                    onAuthSuccess = onAuthSuccess,
                    onAuthError = { errorMessage = it },
                )

                OutlinedButton(
                    onClick = onContinueAsGuest,
                    border = BorderStroke(1.5.dp, PrimaryBlue),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("guest_continue_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOutline,
                        contentDescription = "Continue without sign in",
                        tint = PrimaryBlueDeep,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Continue Without Sign-In (Guest)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryBlueDeep,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Text(
                    text = "সাইন-ইন ছাড়াই সব শব্দ, বাক্য ও AI প্র্যাকটিস ব্যবহার করতে পারবেন (অথবা Google দিয়ে ক্লাউড সিঙ্ক করুন)",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = BengaliFontFamily,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfacePorcelain)
                        .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Privacy compliance",
                        tint = PrimaryBlueDeep,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.pipa_notice),
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureHighlight(
    icon: ImageVector,
    accent: Color,
    badgeBg: Color,
    title: String,
    subtitle: String,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderHairline, RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
        }
    }
}
