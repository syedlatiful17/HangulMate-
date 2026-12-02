package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.biometric.BiometricHelper
import com.example.domain.model.NativeLanguage
import com.example.domain.model.UserProfileData
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.EmeraldForest
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PrimaryBlueDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.WarmAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsSheet(
    profile: UserProfileData,
    userEmail: String?,
    isGuest: Boolean,
    onDismiss: () -> Unit,
    onSelectLanguage: (NativeLanguage) -> Unit,
    onSelectDailyGoal: (Int) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onTestNotification: () -> Unit,
    onSyncNow: () -> Unit,
    onAuthSuccessInGuest: () -> Unit,
    onSwitchToAuthScreen: () -> Unit,
    onSignOut: () -> Unit,
    isAdmin: Boolean = false,
    onOpenAdminDashboard: () -> Unit = {},
) {
    val context = LocalContext.current
    val biometricSupported = BiometricHelper.isBiometricSupported(context)
    var guestAuthError by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onTestNotification()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )
                if (isGuest) {
                    Text(
                        text = "Guest Mode • Saved Locally (সাইন-ইন ছাড়া মোড)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = PrimaryBlueDeep,
                        fontWeight = FontWeight.Medium,
                    )
                } else if (!userEmail.isNullOrBlank()) {
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryBlueDeep,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            // Native Language Preference (REQ-1.3)
            Text(
                text = "Preferred Translation Language",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NativeLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = profile.nativeLanguage == lang,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(lang.label) },
                        modifier = Modifier.testTag("lang_chip_${lang.code}"),
                    )
                }
            }

            // Daily XP Goal
            Text(
                text = "Daily XP Goal",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(50, 100, 150).forEach { goal ->
                    FilterChip(
                        selected = profile.dailyGoalXp == goal,
                        onClick = { onSelectDailyGoal(goal) },
                        label = { Text("$goal XP") },
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            // Biometric Quick Lock (REQ-SEC2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = PrimaryBlueDeep)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Biometric Quick-Lock", fontWeight = FontWeight.SemiBold, color = InkPrimary)
                        Text(
                            text = if (biometricSupported) "Require Fingerprint / Face Unlock on launch" else "Unavailable on this device",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                }
                Switch(
                    checked = profile.biometricEnabled,
                    onCheckedChange = onToggleBiometric,
                    enabled = biometricSupported,
                    modifier = Modifier.testTag("biometric_toggle"),
                )
            }

            // Daily Streak Reminder Notification (REQ-8.2 / TC-08b)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = WarmAmber)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("24h Streak Reminder", fontWeight = FontWeight.SemiBold, color = InkPrimary)
                        Text(
                            text = "Local push alert if inactive for 24h",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                }
                Switch(
                    checked = profile.reminderEnabled,
                    onCheckedChange = onToggleReminder,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) onTestNotification()
                            else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestNotification()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_notification_button"),
                ) {
                    Text("Preview Alert")
                }
                OutlinedButton(
                    onClick = onSyncNow,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync Cloud")
                }
            }

            // PIPA Compliance Notice (REQ-SEC3)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfacePorcelain)
                    .border(1.dp, BorderHairline, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PrimaryBlueDeep)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.pipa_notice),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                )
            }

            if (isGuest) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SoftSkyContainer.copy(alpha = 0.6f))
                        .border(1.dp, PrimaryBlueDeep.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Sync Across Devices with Google",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "আপনার XP, ফ্ল্যাশকার্ড এবং Mistake DNA ক্লাউডে সংরক্ষণ করতে চাইলে Google দিয়ে সাইন-ইন করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = InkSecondary,
                    )
                    guestAuthError?.let { err ->
                        Text(
                            text = err,
                            color = CrimsonRose,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftRoseContainer)
                                .padding(8.dp),
                        )
                    }
                    GoogleSignInButton(
                        onAuthSuccess = {
                            guestAuthError = null
                            onAuthSuccessInGuest()
                        },
                        onAuthError = { guestAuthError = it },
                    )
                    TextButton(
                        onClick = onSwitchToAuthScreen,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text("Open Welcome / Sign-In Screen", color = PrimaryBlueDeep)
                    }
                }
            } else {
                if (isAdmin) {
                    Button(
                        onClick = onOpenAdminDashboard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalViolet,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_open_admin_button"),
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Admin Dashboard", fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftEmeraldContainer)
                        .border(1.dp, EmeraldForest.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                        .testTag("firestore_sync_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = "Cloud Firestore Sync Active",
                        tint = EmeraldForest,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Cloud Firestore Sync Active",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldForest,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Database: HangulMate Cloud • Record UID: ${profile.userId.take(12)}…",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                }
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonRose,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.sign_out), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
