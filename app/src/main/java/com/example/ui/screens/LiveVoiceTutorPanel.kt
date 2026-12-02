package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.LiveTranscriptItem
import com.example.ai.LiveVoiceOption
import com.example.ai.LiveVoiceUiState
import com.example.domain.model.NativeLanguage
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
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberButton

@Composable
fun LiveVoiceTutorPanel(
    scenarios: List<String>,
    tutorScenario: String,
    nativeLanguage: NativeLanguage,
    liveVoiceState: LiveVoiceUiState,
    liveVoiceOption: LiveVoiceOption,
    liveTranscripts: List<LiveTranscriptItem>,
    liveUserBuffer: String,
    liveModelBuffer: String,
    isOnline: Boolean,
    onSelectScenario: (String) -> Unit,
    onSelectVoice: (LiveVoiceOption) -> Unit,
    onStartLiveCall: () -> Unit,
    onStopLiveCall: () -> Unit,
    onSendQuickPrompt: (String) -> Unit,
    onClearTranscripts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var permissionMessage by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val isLive = liveVoiceState is LiveVoiceUiState.Live
    val isConnecting = liveVoiceState is LiveVoiceUiState.Connecting

    LaunchedEffect(liveTranscripts.size, liveUserBuffer, liveModelBuffer) {
        val totalItems = liveTranscripts.size +
            (if (liveUserBuffer.isNotBlank()) 1 else 0) +
            (if (liveModelBuffer.isNotBlank()) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            permissionMessage = null
            onStartLiveCall()
        } else {
            permissionMessage = "Microphone permission is required for real-time voice conversations."
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "live_orb_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
    ) {
        // Scenario & Voice Selection Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfacePorcelain)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gemini Live Voice Studio",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isOnline) {
                            "gemini-3.8-live • Real-time two-way Korean speech"
                        } else {
                            "Offline • Connect to internet for live voice"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOnline) PrimaryBlueDeep else WarmAmber,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (liveTranscripts.isNotEmpty()) {
                    IconButton(
                        onClick = onClearTranscripts,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear live transcripts",
                            tint = InkSecondary,
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(scenarios) { scenario ->
                    FilterChip(
                        selected = tutorScenario == scenario,
                        enabled = !isLive && !isConnecting,
                        onClick = { onSelectScenario(scenario) },
                        label = { Text(scenario) },
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LiveVoiceOption.entries) { voice ->
                    FilterChip(
                        selected = liveVoiceOption == voice,
                        enabled = !isLive && !isConnecting,
                        onClick = { onSelectVoice(voice) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = { Text("${voice.label} (${voice.description})") },
                    )
                }
            }
        }
        HorizontalDivider(color = BorderHairline)

        // Live Audio Orb + Streaming Transcripts
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PureWhite),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "live_orb_card") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            when (liveVoiceState) {
                                is LiveVoiceUiState.Live -> EmeraldForest.copy(alpha = 0.6f)
                                is LiveVoiceUiState.Connecting -> WarmAmber.copy(alpha = 0.5f)
                                is LiveVoiceUiState.Error -> CrimsonRose.copy(alpha = 0.6f)
                                is LiveVoiceUiState.Idle -> BorderHairline
                            },
                            RoundedCornerShape(22.dp),
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .scale(if (isLive || isConnecting) pulseScale else 1f)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = when {
                                            isLive -> listOf(EmeraldForest, PrimaryBlue)
                                            isConnecting -> listOf(WarmAmberButton, SoftAmberContainer)
                                            else -> listOf(SoftVioletContainer, SoftSkyContainer)
                                        },
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isConnecting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(30.dp),
                                    color = Color.White,
                                    strokeWidth = 3.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = if (isLive) Icons.Default.GraphicEq else Icons.Default.Mic,
                                    contentDescription = "Live voice orb",
                                    tint = if (isLive) Color.White else RoyalViolet,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }

                        Text(
                            text = when (liveVoiceState) {
                                is LiveVoiceUiState.Idle -> "Tap Start Live Call to speak naturally in Korean"
                                is LiveVoiceUiState.Connecting -> "Connecting to Gemini 3.8 Live…"
                                is LiveVoiceUiState.Live -> "Live with ${liveVoiceState.voiceName} • Speak anytime (interruptions supported)"
                                is LiveVoiceUiState.Error -> liveVoiceState.message
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = when (liveVoiceState) {
                                is LiveVoiceUiState.Live -> EmeraldForest
                                is LiveVoiceUiState.Connecting -> WarmAmber
                                is LiveVoiceUiState.Error -> CrimsonRose
                                is LiveVoiceUiState.Idle -> InkSecondary
                            },
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            items(liveTranscripts, key = { it.id }) { item ->
                LiveTranscriptBubble(isUser = item.isUser, text = item.text, isPartial = false)
            }

            if (liveUserBuffer.isNotBlank()) {
                item(key = "live_user_partial") {
                    LiveTranscriptBubble(isUser = true, text = liveUserBuffer, isPartial = true)
                }
            }

            if (liveModelBuffer.isNotBlank()) {
                item(key = "live_model_partial") {
                    LiveTranscriptBubble(isUser = false, text = liveModelBuffer, isPartial = true)
                }
            }
        }

        permissionMessage?.let { msg ->
            Text(
                text = msg,
                color = WarmAmber,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        if (isLive) {
            val explainChip = if (nativeLanguage == NativeLanguage.BN) {
                "বাংলায় বুঝিয়ে দিন (Explain in Bengali)"
            } else {
                "Explain in English"
            }
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfacePorcelain)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    listOf(
                        "안녕하세요! 연습 시작해요",
                        "천천히 다시 말씀해 주세요",
                        explainChip,
                    ),
                ) { prompt ->
                    SuggestionChip(
                        onClick = { onSendQuickPrompt(prompt) },
                        label = { Text(prompt, fontFamily = KoreanFontFamily, color = InkPrimary) },
                    )
                }
            }
        }

        HorizontalDivider(color = BorderHairline)

        // Bottom Call Control Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfacePorcelain)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Button(
                onClick = {
                    if (isLive || isConnecting) {
                        onStopLiveCall()
                    } else {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            permissionMessage = null
                            onStartLiveCall()
                        } else {
                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                enabled = isOnline || isLive || isConnecting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLive || isConnecting) CrimsonRose else PrimaryBlue,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("live_voice_call_button"),
            ) {
                Icon(
                    imageVector = if (isLive || isConnecting) Icons.Default.CallEnd else Icons.Default.Mic,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isConnecting -> "Cancel Connecting"
                        isLive -> "End Live Voice Call"
                        else -> "Start Live Voice Call"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun LiveTranscriptBubble(
    isUser: Boolean,
    text: String,
    isPartial: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) SoftSkyContainer else PureWhite,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 0.dp else 1.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .border(
                    1.dp,
                    if (isUser) PrimaryBlue.copy(alpha = 0.35f) else BorderHairline,
                    RoundedCornerShape(16.dp),
                ),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (isUser) {
                        if (isPartial) "You (speaking…)" else "You"
                    } else {
                        if (isPartial) "Gemini Live (speaking…)" else "Gemini Live"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUser) PrimaryBlueDeep else EmeraldForest,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = KoreanFontFamily,
                    color = InkPrimary,
                )
            }
        }
    }
}
