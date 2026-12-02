package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SyncStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldForest
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KoreanFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.WarmAmber

@Composable
fun SyncStatusBadge(
    syncStatus: SyncStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, label, color, bg) = when (syncStatus) {
        SyncStatus.SYNCED -> Quad(Icons.Default.CloudDone, "Synced", EmeraldForest, SoftEmeraldContainer)
        SyncStatus.SYNCING -> Quad(Icons.Default.CloudSync, "Syncing", WarmAmber, SoftAmberContainer)
        SyncStatus.OFFLINE_CACHED -> Quad(Icons.Default.CloudOff, "Offline", WarmAmber, SoftAmberContainer)
        SyncStatus.GUEST_LOCAL -> Quad(Icons.Default.Person, "Guest • Local", PrimaryBlueDeep, SoftSkyContainer)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("sync_status_badge"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Sync status: $label",
            tint = color,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun SpeakerButton(
    onClick: () -> Unit,
    contentDescription: String = "Play Korean pronunciation",
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .background(SoftSkyContainer)
            .border(1.dp, PrimaryBlue.copy(alpha = 0.35f), CircleShape),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = contentDescription,
            tint = PrimaryBlueDeep,
        )
    }
}

@Composable
fun SilentSubtitleBanner(
    subtitle: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(visible = !subtitle.isNullOrBlank(), modifier = modifier) {
        if (!subtitle.isNullOrBlank()) {
            Surface(
                color = SoftSkyContainer,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PrimaryBlue.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .testTag("silent_subtitle_banner"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = "Visual audio subtitle",
                        tint = PrimaryBlueDeep,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = InkPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss subtitle",
                            tint = InkSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrilingualTextBlock(
    hangul: String,
    romanization: String,
    english: String,
    bengali: String,
    nativeLanguage: NativeLanguage,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = hangul,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = KoreanFontFamily,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
        )
        if (romanization.isNotBlank()) {
            Text(
                text = romanization,
                style = MaterialTheme.typography.labelMedium,
                color = PrimaryBlueDeep,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (nativeLanguage == NativeLanguage.BN) {
            Text(
                text = bengali,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                color = WarmAmber,
            )
            Text(
                text = english,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
        } else {
            Text(
                text = english,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
            )
            Text(
                text = bengali,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = BengaliFontFamily,
                color = WarmAmber,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun BiometricLockOverlay(
    onUnlockClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite.copy(alpha = 0.96f))
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = PureWhite,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 6.dp,
            modifier = Modifier.border(1.dp, BorderHairline, RoundedCornerShape(24.dp)),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(28.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SoftSkyContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Biometric Lock",
                        tint = PrimaryBlueDeep,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Text(
                    text = "HangulMate Locked",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Verify your fingerprint or face unlock to access your study profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onUnlockClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("biometric_unlock_button"),
                ) {
                    Text("Unlock with Biometrics", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
