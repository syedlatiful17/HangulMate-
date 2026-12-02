package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.seed.CurriculumSeed
import com.example.domain.model.MissionProgressState
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SurvivalPhrase
import com.example.domain.model.SyncStatus
import com.example.domain.model.UserProfileData
import com.example.ui.components.SpeakerButton
import com.example.ui.components.SyncStatusBadge
import com.example.ui.components.TrilingualTextBlock
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.EmeraldForest
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KoreanFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.WarmAmber

@Composable
fun HomeDashboardScreen(
    profile: UserProfileData,
    userPhotoUrl: String?,
    isGuest: Boolean,
    syncStatus: SyncStatus,
    activeMistakes: List<MistakeItem>,
    missionProgress: Map<String, MissionProgressState>,
    dueFlashcardsCount: Int,
    totalPhrasesCount: Int,
    dailyPhrase: SurvivalPhrase?,
    onSpeakDailyPhrase: (String, String, String) -> Unit,
    onOpenSettings: () -> Unit,
    onManualSync: () -> Unit,
    onNavigateToMissions: () -> Unit,
    onStartDailyQuiz: () -> Unit,
    onStartMistakeDnaQuiz: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToAiTutor: () -> Unit,
    isAdmin: Boolean = false,
    onOpenAdminDashboard: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val completedMissions = missionProgress.values.count { it.completed }
    val totalMissions = CurriculumSeed.missions.size
    val goalProgress = (profile.xpPoints % profile.dailyGoalXp.coerceAtLeast(10)) /
        profile.dailyGoalXp.coerceAtLeast(10).toFloat()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    if (!userPhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = userPhotoUrl,
                            contentDescription = "User profile avatar",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(2.dp, PrimaryBlue, CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(SoftSkyContainer)
                                .border(2.dp, PrimaryBlue, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = PrimaryBlueDeep,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "안녕하세요, ${profile.displayName}!",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = KoreanFontFamily,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = when {
                                isGuest && profile.nativeLanguage == NativeLanguage.BN ->
                                    "গেস্ট মোড • সাইন-ইন ছাড়াই চলছে (সিঙ্ক করতে উপরে ট্যাপ করুন)"
                                isGuest ->
                                    "Guest Mode (Local Save) • Tap badge to Sign In"
                                profile.nativeLanguage == NativeLanguage.BN ->
                                    "আজকের কোরিয়ান সারভাইভাল অনুশীলন"
                                else ->
                                    "Ready for today's Korean survival prep"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = BengaliFontFamily,
                            color = if (isGuest) PrimaryBlueDeep else InkSecondary,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (isAdmin) {
                        IconButton(
                            onClick = onOpenAdminDashboard,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_admin_dashboard_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Open Admin Dashboard",
                                tint = RoyalViolet,
                            )
                        }
                    }
                    SyncStatusBadge(syncStatus = syncStatus, onClick = onManualSync)
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Profile and settings",
                            tint = InkPrimary,
                        )
                    }
                }
            }
        }

        // Hero Banner + Streak & XP Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_seoul_daylight),
                            contentDescription = "Seoul sunlit skyline survival banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f)),
                                    ),
                                ),
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatPill(
                                icon = Icons.Default.LocalFireDepartment,
                                value = "${profile.dailyStreak} Day Streak",
                                iconTint = WarmAmber,
                                containerBg = SoftAmberContainer,
                            )
                            StatPill(
                                icon = Icons.Default.Bolt,
                                value = "${profile.xpPoints} XP",
                                iconTint = PrimaryBlueDeep,
                                containerBg = SoftSkyContainer,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Daily XP Goal",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${profile.xpPoints % profile.dailyGoalXp.coerceAtLeast(10)} / ${profile.dailyGoalXp} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryBlueDeep,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { goalProgress.coerceIn(0.08f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = PrimaryBlue,
                            trackColor = SurfaceSubtle,
                        )
                    }
                }
            }
        }

        // Mistake DNA & Review Weaknesses Quick Action
        item {
            val activeCount = activeMistakes.count { !it.resolved }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (activeCount > 0) CrimsonRose.copy(alpha = 0.35f) else EmeraldForest.copy(alpha = 0.35f),
                        RoundedCornerShape(20.dp),
                    )
                    .clickable(onClick = onStartMistakeDnaQuiz)
                    .testTag("home_review_weaknesses_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (activeCount > 0) SoftRoseContainer else SoftEmeraldContainer,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "My Mistake DNA",
                                tint = if (activeCount > 0) CrimsonRose else EmeraldForest,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "My Mistake DNA • ${profile.dnaScore}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (activeCount > 0) {
                                    "$activeCount weak items tracked • Tap for 5-Q micro-quiz"
                                } else {
                                    "100% DNA Health! Tap for adaptive booster quiz"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Useful Phrase of the Day Card
        if (dailyPhrase != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PrimaryBlue.copy(alpha = 0.32f), RoundedCornerShape(20.dp))
                        .testTag("home_daily_phrase_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (profile.nativeLanguage == NativeLanguage.BN) {
                                "আজকের দরকারি কোরিয়ান • Daily Survival Tip"
                            } else {
                                "Phrase of the Day • ${dailyPhrase.category}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryBlueDeep,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TrilingualTextBlock(
                                hangul = dailyPhrase.hangul,
                                romanization = dailyPhrase.romanization,
                                english = dailyPhrase.english,
                                bengali = dailyPhrase.bengali,
                                nativeLanguage = profile.nativeLanguage,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            SpeakerButton(
                                onClick = {
                                    onSpeakDailyPhrase(
                                        dailyPhrase.hangul,
                                        dailyPhrase.english,
                                        dailyPhrase.bengali,
                                    )
                                },
                            )
                        }
                        Text(
                            text = dailyPhrase.etiquetteNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                }
            }
        }

        // Quick Launch Grid (2x2)
        item {
            Text(
                text = "Quick Survival Actions",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickActionTile(
                        title = "Survival Missions",
                        subtitle = "$completedMissions / $totalMissions completed",
                        icon = Icons.Default.Explore,
                        accent = PrimaryBlueDeep,
                        badgeBg = SoftSkyContainer,
                        onClick = onNavigateToMissions,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_missions_tile"),
                    )
                    QuickActionTile(
                        title = "Quiz Arena",
                        subtitle = "10-Q Daily +50 XP",
                        icon = Icons.Default.Quiz,
                        accent = WarmAmber,
                        badgeBg = SoftAmberContainer,
                        onClick = onStartDailyQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quiz_tile"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickActionTile(
                        title = "SRS Flashcards",
                        subtitle = "$dueFlashcardsCount / $totalPhrasesCount ready",
                        icon = Icons.Default.Style,
                        accent = EmeraldForest,
                        badgeBg = SoftEmeraldContainer,
                        onClick = onNavigateToFlashcards,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_flashcards_tile"),
                    )
                    QuickActionTile(
                        title = "AI Voice Tutor",
                        subtitle = "Gemini Live + Chat",
                        icon = Icons.Default.AutoAwesome,
                        accent = RoyalViolet,
                        badgeBg = SoftVioletContainer,
                        onClick = onNavigateToAiTutor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_ai_tutor_tile"),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    value: String,
    iconTint: Color,
    containerBg: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(containerBg.copy(alpha = 0.95f))
            .border(1.dp, iconTint.copy(alpha = 0.3f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badgeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
        }
    }
}
