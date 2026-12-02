package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.AudioHelper
import com.example.data.seed.CurriculumSeed
import com.example.domain.model.MissionProgressState
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SpeechEvalResult
import com.example.domain.model.SurvivalMission
import com.example.ui.components.SpeakerButton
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
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.WarmAmber

@Composable
fun MissionsScreen(
    nativeLanguage: NativeLanguage,
    missionProgress: Map<String, MissionProgressState>,
    audioHelper: AudioHelper,
    isListening: Boolean,
    isEvaluatingSpeech: Boolean,
    speechEvalResult: SpeechEvalResult?,
    onSpeakKorean: (String, String, String) -> Unit,
    onStepCompleted: (SurvivalMission, Int) -> Unit,
    onWrongChoice: (String) -> Unit,
    onEvaluateVoice: (String, String, String) -> Unit,
    onClearSpeechEval: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeMission by remember { mutableStateOf<SurvivalMission?>(null) }

    val currentMission = activeMission
    if (currentMission != null) {
        MissionDetailScreen(
            mission = currentMission,
            nativeLanguage = nativeLanguage,
            audioHelper = audioHelper,
            isListening = isListening,
            isEvaluatingSpeech = isEvaluatingSpeech,
            speechEvalResult = speechEvalResult,
            onSpeakKorean = onSpeakKorean,
            onStepCompleted = { stepsDone -> onStepCompleted(currentMission, stepsDone) },
            onWrongChoice = onWrongChoice,
            onEvaluateVoice = { spoken, expected ->
                onEvaluateVoice(spoken, expected, currentMission.title)
            },
            onClearSpeechEval = onClearSpeechEval,
            onBack = {
                onClearSpeechEval()
                activeMission = null
            },
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_korea_missions_day),
                    contentDescription = "Korea Survival Missions sunlit street scene",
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
                        .padding(16.dp),
                ) {
                    Text(
                        text = "Korea Survival Missions",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Practice real GS25, Subway, Immigration & Restaurant dialogues",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }
        }

        items(CurriculumSeed.missions, key = { it.id }) { mission ->
            val prog = missionProgress[mission.id]
            val doneSteps = prog?.completedSteps ?: 0
            val totalSteps = mission.steps.size.coerceAtLeast(1)
            val isCompleted = prog?.completed == true

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isCompleted) EmeraldForest.copy(alpha = 0.45f) else BorderHairline,
                        RoundedCornerShape(20.dp),
                    )
                    .clickable { activeMission = mission }
                    .testTag("mission_card_${mission.id}"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mission.koreanLocation,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = KoreanFontFamily,
                                color = PrimaryBlueDeep,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = mission.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isCompleted) SoftEmeraldContainer else SoftAmberContainer,
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = if (isCompleted) "Mastered ✓" else "+${mission.xpReward} XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCompleted) EmeraldForest else WarmAmber,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Text(
                        text = if (nativeLanguage == NativeLanguage.BN) mission.bengaliSubtitle else mission.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = InkSecondary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { (doneSteps / totalSteps.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (isCompleted) EmeraldForest else PrimaryBlue,
                            trackColor = SurfaceSubtle,
                        )
                        Text(
                            text = "$doneSteps/$totalSteps",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionDetailScreen(
    mission: SurvivalMission,
    nativeLanguage: NativeLanguage,
    audioHelper: AudioHelper,
    isListening: Boolean,
    isEvaluatingSpeech: Boolean,
    speechEvalResult: SpeechEvalResult?,
    onSpeakKorean: (String, String, String) -> Unit,
    onStepCompleted: (Int) -> Unit,
    onWrongChoice: (String) -> Unit,
    onEvaluateVoice: (String, String) -> Unit,
    onClearSpeechEval: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var stepIndex by remember(mission.id) { mutableIntStateOf(0) }
    var feedbackText by remember(mission.id) { mutableStateOf<String?>(null) }
    var stepCleared by remember(mission.id) { mutableStateOf(false) }
    var missionCompleted by remember(mission.id) { mutableStateOf(false) }
    var spokenPreview by remember(mission.id) { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val step = mission.steps.getOrNull(stepIndex)
        if (granted && step != null) {
            audioHelper.startKoreanListening(
                onResult = { spoken ->
                    spokenPreview = spoken
                    onEvaluateVoice(spoken, step.expectedHangul)
                },
                onError = { err -> feedbackText = err },
            )
        } else {
            feedbackText = "Microphone permission is required for voice check. You can also tap a dialogue choice below."
        }
    }

    if (missionCompleted) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, EmeraldForest, RoundedCornerShape(24.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Mission Complete",
                        tint = WarmAmber,
                        modifier = Modifier.size(64.dp),
                    )
                    Text(
                        text = "Mission Accomplished!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${mission.title} (${mission.koreanLocation})",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = KoreanFontFamily,
                        color = PrimaryBlueDeep,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "+${mission.xpReward} XP Badge Earned • Synced Offline & Cloud",
                        style = MaterialTheme.typography.bodyLarge,
                        color = EmeraldForest,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("mission_done_back_button"),
                    ) {
                        Text("Back to Missions", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val step = mission.steps[stepIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to missions",
                        tint = InkPrimary,
                    )
                }
                Column {
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Step ${stepIndex + 1} of ${mission.steps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryBlueDeep,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (stepIndex + 1) / mission.steps.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = PrimaryBlue,
            trackColor = SurfaceSubtle,
        )

        // NPC Dialogue Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderHairline, RoundedCornerShape(20.dp)),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = step.npcRole,
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmAmber,
                        fontWeight = FontWeight.Bold,
                    )
                    SpeakerButton(
                        onClick = { onSpeakKorean(step.npcHangul, step.npcEnglish, step.npcBengali) },
                    )
                }
                Text(
                    text = step.npcHangul,
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = KoreanFontFamily,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = step.npcRomanization,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryBlueDeep,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = if (nativeLanguage == NativeLanguage.BN) {
                        "${step.npcBengali}\n${step.npcEnglish}"
                    } else {
                        "${step.npcEnglish}\n${step.npcBengali}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = BengaliFontFamily,
                    color = InkSecondary,
                )
            }
        }

        // Voice Practice Card (STT + Gemini Eval)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderHairline, RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Speak Target Phrase (STT + AI Check)",
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryBlueDeep,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${step.expectedHangul} (${step.expectedRomanization})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = KoreanFontFamily,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    SpeakerButton(
                        onClick = {
                            onSpeakKorean(step.expectedHangul, step.expectedEnglish, step.expectedBengali)
                        },
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (isListening) {
                            audioHelper.stopListening()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                audioHelper.startKoreanListening(
                                    onResult = { spoken ->
                                        spokenPreview = spoken
                                        onEvaluateVoice(spoken, step.expectedHangul)
                                    },
                                    onError = { err -> feedbackText = err },
                                )
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("mission_mic_button"),
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Speak Korean phrase",
                        tint = if (isListening) CrimsonRose else PrimaryBlueDeep,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isListening) "Listening… Tap to Stop" else "Speak Korean Phrase",
                        color = InkPrimary,
                    )
                }

                spokenPreview?.let {
                    Text(
                        text = "Heard: \"$it\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = KoreanFontFamily,
                        color = WarmAmber,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (isEvaluatingSpeech) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Evaluating pronunciation…", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    }
                }
                LaunchedEffect(speechEvalResult, stepIndex) {
                    val eval = speechEvalResult
                    if (eval != null && eval.passed && !stepCleared) {
                        stepCleared = true
                        onStepCompleted(stepIndex + 1)
                    }
                }
                speechEvalResult?.let { eval ->
                    Text(
                        text = "Accuracy: ${eval.accuracyScore}% • ${eval.feedbackEnglish} (${eval.feedbackBengali})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = if (eval.passed) EmeraldForest else CrimsonRose,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Multiple-Choice Dialogue Responses
        Text(
            text = "Or tap the polite Korean response:",
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold,
        )

        step.choices.forEachIndexed { idx, choice ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
                    .clickable {
                        if (choice.isCorrect) {
                            if (!stepCleared) {
                                stepCleared = true
                                onStepCompleted(stepIndex + 1)
                            }
                            feedbackText = "✓ ${choice.feedback}"
                            onSpeakKorean(choice.hangul, choice.english, choice.bengali)
                        } else {
                            feedbackText = "✗ ${choice.feedback}"
                            onWrongChoice(step.expectedHangul)
                        }
                    }
                    .testTag("mission_choice_$idx"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = choice.hangul,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = KoreanFontFamily,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${choice.romanization} • ${
                            if (nativeLanguage == NativeLanguage.BN) choice.bengali else choice.english
                        }",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = InkSecondary,
                    )
                }
            }
        }

        feedbackText?.let { msg ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (msg.startsWith("✓")) SoftEmeraldContainer else SoftRoseContainer,
                ),
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (msg.startsWith("✓")) EmeraldForest else CrimsonRose,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SoftAmberContainer),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Cultural Tip: ${step.culturalTip}",
                style = MaterialTheme.typography.labelLarge,
                color = WarmAmber,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(12.dp),
            )
        }

        if (stepCleared) {
            Button(
                onClick = {
                    onClearSpeechEval()
                    feedbackText = null
                    spokenPreview = null
                    stepCleared = false
                    if (stepIndex + 1 >= mission.steps.size) {
                        missionCompleted = true
                    } else {
                        stepIndex += 1
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("mission_next_step_button"),
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (stepIndex + 1 >= mission.steps.size) "Complete Mission (+${mission.xpReward} XP)" else "Next Step",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
