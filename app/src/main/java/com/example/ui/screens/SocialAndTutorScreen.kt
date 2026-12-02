package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ai.LiveTranscriptItem
import com.example.ai.LiveVoiceOption
import com.example.ai.LiveVoiceUiState
import com.example.audio.AudioHelper
import com.example.data.seed.CurriculumSeed
import com.example.domain.model.AiChatMessage
import com.example.domain.model.AiDecodedResult
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SocialMode
import com.example.domain.model.SurvivalPhrase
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
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.AiTutorUiState
import com.example.ui.viewmodel.PhraseTypeFilter

private val TutorScenarios = listOf(
    "GS25 & Daily Campus Life",
    "Subway Directions",
    "Restaurant Ordering",
    "Immigration Office ARC",
    "Professor Office Hours",
)

@Composable
fun SocialAndTutorScreen(
    initialTab: Int,
    navTrigger: Int = 0,
    nativeLanguage: NativeLanguage,
    phrases: List<SurvivalPhrase>,
    socialMode: SocialMode,
    aiDecodedResult: AiDecodedResult?,
    isDecodingPhrase: Boolean,
    tutorScenario: String,
    tutorMessages: List<AiChatMessage>,
    aiTutorState: AiTutorUiState,
    liveVoiceState: LiveVoiceUiState,
    liveVoiceOption: LiveVoiceOption,
    liveTranscripts: List<LiveTranscriptItem>,
    liveUserBuffer: String,
    liveModelBuffer: String,
    isOnline: Boolean,
    isListening: Boolean,
    audioHelper: AudioHelper,
    onToggleSocialMode: (SocialMode) -> Unit,
    onDecodeCustomPhrase: (String) -> Unit,
    onSelectScenario: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onSelectLiveVoice: (LiveVoiceOption) -> Unit,
    onStartLiveVoice: () -> Unit,
    onStopLiveVoice: () -> Unit,
    onSendLiveQuickPrompt: (String) -> Unit,
    onClearLiveTranscripts: () -> Unit,
    onSpeakKorean: (String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember(initialTab, navTrigger) { mutableIntStateOf(initialTab) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = PureWhite,
            contentColor = PrimaryBlueDeep,
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("AI Voice Tutor") },
                modifier = Modifier.testTag("tab_ai_voice_tutor"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Social Decoder") },
                modifier = Modifier.testTag("tab_social_decoder"),
            )
        }
        HorizontalDivider(color = BorderHairline)

        if (selectedTab == 0) {
            AiVoiceTutorView(
                nativeLanguage = nativeLanguage,
                tutorScenario = tutorScenario,
                tutorMessages = tutorMessages,
                aiTutorState = aiTutorState,
                liveVoiceState = liveVoiceState,
                liveVoiceOption = liveVoiceOption,
                liveTranscripts = liveTranscripts,
                liveUserBuffer = liveUserBuffer,
                liveModelBuffer = liveModelBuffer,
                isOnline = isOnline,
                isListening = isListening,
                audioHelper = audioHelper,
                onSelectScenario = onSelectScenario,
                onSendMessage = onSendMessage,
                onSelectLiveVoice = onSelectLiveVoice,
                onStartLiveVoice = onStartLiveVoice,
                onStopLiveVoice = onStopLiveVoice,
                onSendLiveQuickPrompt = onSendLiveQuickPrompt,
                onClearLiveTranscripts = onClearLiveTranscripts,
                onSpeakKorean = onSpeakKorean,
            )
        } else {
            SocialDecoderView(
                nativeLanguage = nativeLanguage,
                phrases = phrases,
                socialMode = socialMode,
                aiDecodedResult = aiDecodedResult,
                isDecodingPhrase = isDecodingPhrase,
                onToggleSocialMode = onToggleSocialMode,
                onDecodeCustomPhrase = onDecodeCustomPhrase,
                onSpeakKorean = onSpeakKorean,
            )
        }
    }
}

@Composable
private fun AiVoiceTutorView(
    nativeLanguage: NativeLanguage,
    tutorScenario: String,
    tutorMessages: List<AiChatMessage>,
    aiTutorState: AiTutorUiState,
    liveVoiceState: LiveVoiceUiState,
    liveVoiceOption: LiveVoiceOption,
    liveTranscripts: List<LiveTranscriptItem>,
    liveUserBuffer: String,
    liveModelBuffer: String,
    isOnline: Boolean,
    isListening: Boolean,
    audioHelper: AudioHelper,
    onSelectScenario: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onSelectLiveVoice: (LiveVoiceOption) -> Unit,
    onStartLiveVoice: () -> Unit,
    onStopLiveVoice: () -> Unit,
    onSendLiveQuickPrompt: (String) -> Unit,
    onClearLiveTranscripts: () -> Unit,
    onSpeakKorean: (String, String, String) -> Unit,
) {
    var useLiveApiMode by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfacePorcelain)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = useLiveApiMode,
                onClick = { useLiveApiMode = true },
                label = { Text("Live Voice (3.8 Live)") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_live_voice_chip"),
            )
            FilterChip(
                selected = !useLiveApiMode,
                onClick = { useLiveApiMode = false },
                label = { Text("Bilingual Text Chat") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mode_text_chat_chip"),
            )
        }

        if (useLiveApiMode) {
            LiveVoiceTutorPanel(
                scenarios = TutorScenarios,
                tutorScenario = tutorScenario,
                nativeLanguage = nativeLanguage,
                liveVoiceState = liveVoiceState,
                liveVoiceOption = liveVoiceOption,
                liveTranscripts = liveTranscripts,
                liveUserBuffer = liveUserBuffer,
                liveModelBuffer = liveModelBuffer,
                isOnline = isOnline,
                onSelectScenario = onSelectScenario,
                onSelectVoice = onSelectLiveVoice,
                onStartLiveCall = onStartLiveVoice,
                onStopLiveCall = onStopLiveVoice,
                onSendQuickPrompt = onSendLiveQuickPrompt,
                onClearTranscripts = onClearLiveTranscripts,
                modifier = Modifier.weight(1f),
            )
        } else {
            BilingualTextTutorPanel(
                tutorScenario = tutorScenario,
                tutorMessages = tutorMessages,
                aiTutorState = aiTutorState,
                isOnline = isOnline,
                isListening = isListening,
                audioHelper = audioHelper,
                onSelectScenario = onSelectScenario,
                onSendMessage = onSendMessage,
                onSpeakKorean = onSpeakKorean,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BilingualTextTutorPanel(
    tutorScenario: String,
    tutorMessages: List<AiChatMessage>,
    aiTutorState: AiTutorUiState,
    isOnline: Boolean,
    isListening: Boolean,
    audioHelper: AudioHelper,
    onSelectScenario: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onSpeakKorean: (String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(tutorMessages.size) {
        if (tutorMessages.isNotEmpty()) {
            listState.animateScrollToItem(tutorMessages.lastIndex)
        }
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            audioHelper.startKoreanListening(
                onResult = { spoken ->
                    voiceError = null
                    onSendMessage(spoken)
                },
                onError = { err -> voiceError = err },
            )
        } else {
            voiceError = "Microphone permission denied. Type your Korean message below."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
    ) {
        // Tutor Header + Scenarios
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfacePorcelain)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ai_tutor_avatar),
                    contentDescription = "HangulMate AI Tutor avatar",
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, PrimaryBlue, CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gemini Korean Voice & Text Tutor",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isOnline) "Connected • Instant EN & বাংলা subtitles" else "Offline • Messages buffered until reconnected",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOnline) PrimaryBlueDeep else WarmAmber,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TutorScenarios) { scenario ->
                    FilterChip(
                        selected = tutorScenario == scenario,
                        onClick = { onSelectScenario(scenario) },
                        label = { Text(scenario) },
                    )
                }
            }
        }
        HorizontalDivider(color = BorderHairline)

        // Chat Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PureWhite),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(tutorMessages, key = { it.id }) { msg ->
                TutorChatBubble(
                    message = msg,
                    onSpeakKorean = {
                        onSpeakKorean(msg.koreanText, msg.englishSubtitle, msg.bengaliSubtitle)
                    },
                    onQuickReply = onSendMessage,
                )
            }

            if (aiTutorState is AiTutorUiState.Loading) {
                item {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Tutor is replying…", color = PrimaryBlueDeep, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (aiTutorState is AiTutorUiState.Error) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftRoseContainer),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = aiTutorState.message,
                            color = CrimsonRose,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }

        voiceError?.let {
            Text(
                text = it,
                color = WarmAmber,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        HorizontalDivider(color = BorderHairline)

        // Voice + Text Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfacePorcelain)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = {
                    if (isListening) {
                        audioHelper.stopListening()
                    } else {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            audioHelper.startKoreanListening(
                                onResult = { spoken ->
                                    voiceError = null
                                    onSendMessage(spoken)
                                },
                                onError = { err -> voiceError = err },
                            )
                        } else {
                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isListening) SoftRoseContainer else SurfaceSubtle)
                    .border(1.dp, BorderHairline, CircleShape)
                    .testTag("ai_tutor_mic_button"),
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = "Voice input",
                    tint = if (isListening) CrimsonRose else PrimaryBlueDeep,
                )
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Speak or type Korean / English…") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .background(PureWhite, RoundedCornerShape(24.dp))
                    .testTag("ai_tutor_text_input"),
            )

            IconButton(
                onClick = {
                    val toSend = inputText
                    inputText = ""
                    onSendMessage(toSend)
                },
                enabled = inputText.isNotBlank() && aiTutorState !is AiTutorUiState.Loading,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue)
                    .testTag("ai_tutor_send_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message",
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun TutorChatBubble(
    message: AiChatMessage,
    onSpeakKorean: () -> Unit,
    onQuickReply: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isUser) SoftSkyContainer else PureWhite,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (message.isUser) 0.dp else 2.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .border(
                    1.dp,
                    if (message.isUser) PrimaryBlue.copy(alpha = 0.35f) else BorderHairline,
                    RoundedCornerShape(18.dp),
                ),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = message.koreanText,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = KoreanFontFamily,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (!message.isUser) {
                        SpeakerButton(onClick = onSpeakKorean)
                    }
                }

                if (message.romanization.isNotBlank()) {
                    Text(
                        text = message.romanization,
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryBlueDeep,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (message.englishSubtitle.isNotBlank()) {
                    Text(
                        text = "EN: ${message.englishSubtitle}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                    )
                }
                if (message.bengaliSubtitle.isNotBlank()) {
                    Text(
                        text = "বাংলা: ${message.bengaliSubtitle}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = WarmAmber,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (message.grammarTip.isNotBlank()) {
                    Text(
                        text = "Tip: ${message.grammarTip}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldForest,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (message.bufferedOffline) {
                    Text(
                        text = "Buffered offline — will send automatically",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmber,
                    )
                }
            }
        }

        if (!message.isUser && message.quickReplies.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(message.quickReplies) { chip ->
                    SuggestionChip(
                        onClick = { onQuickReply(chip) },
                        label = {
                            Text(
                                text = chip,
                                fontFamily = KoreanFontFamily,
                                color = InkPrimary,
                            )
                        },
                    )
                }
            }
        }
    }
}

private val SocialCategories = listOf(
    "All", "Greetings", "Food", "Shopping", "Transit", "Immigration", "Campus", "Emergency", "Numbers", "Custom",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SocialDecoderView(
    nativeLanguage: NativeLanguage,
    phrases: List<SurvivalPhrase>,
    socialMode: SocialMode,
    aiDecodedResult: AiDecodedResult?,
    isDecodingPhrase: Boolean,
    onToggleSocialMode: (SocialMode) -> Unit,
    onDecodeCustomPhrase: (String) -> Unit,
    onSpeakKorean: (String, String, String) -> Unit,
) {
    var customInput by remember { mutableStateOf("") }
    var showEtiquetteSheet by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedType by remember { mutableStateOf(PhraseTypeFilter.ALL) }

    val filteredSocialPhrases = remember(phrases, selectedCategory, selectedType) {
        phrases.filter { phrase ->
            val catOk = selectedCategory == "All" || phrase.category.equals(selectedCategory, ignoreCase = true)
            val typeOk = when (selectedType) {
                PhraseTypeFilter.ALL -> true
                PhraseTypeFilter.WORDS -> !phrase.isSentence
                PhraseTypeFilter.SENTENCES -> phrase.isSentence
            }
            catOk && typeOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Formal vs Informal Toggle Card (REQ-4.1 / TC-04a)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PrimaryBlue.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${socialMode.label} (${socialMode.hangulTag})",
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = KoreanFontFamily,
                                color = PrimaryBlueDeep,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (socialMode == SocialMode.FORMAL) {
                                    "Safe for professors, strangers, GS25 & immigration"
                                } else {
                                    "Only for close same-age friends (반말)"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                            )
                        }
                        Switch(
                            checked = socialMode == SocialMode.CASUAL,
                            onCheckedChange = { isCasual ->
                                onToggleSocialMode(if (isCasual) SocialMode.CASUAL else SocialMode.FORMAL)
                            },
                            modifier = Modifier.testTag("social_mode_toggle"),
                        )
                    }

                    OutlinedButton(
                        onClick = { showEtiquetteSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("campus_etiquette_tip_button"),
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = WarmAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.campus_etiquette_tip), color = InkPrimary)
                    }
                }
            }
        }

        // AI Live Phrase Social Decoder
        item {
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
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryBlueDeep)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Social Tone Converter",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        placeholder = { Text("Enter Korean, English, or Bengali phrase…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { onDecodeCustomPhrase(customInput) },
                        enabled = customInput.isNotBlank() && !isDecodingPhrase,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        if (isDecodingPhrase) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White,
                            )
                        } else {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Convert Formal ↔ Casual", fontWeight = FontWeight.Bold)
                        }
                    }

                    aiDecodedResult?.let { res ->
                        val activeText = if (socialMode == SocialMode.FORMAL) res.formalKorean else res.casualKorean
                        val activeRom = if (socialMode == SocialMode.FORMAL) res.romanizationFormal else res.romanizationCasual
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.border(1.dp, BorderHairline, RoundedCornerShape(14.dp)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = activeText,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = KoreanFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryBlueDeep,
                                    )
                                    SpeakerButton(
                                        onClick = { onSpeakKorean(activeText, res.englishMeaning, res.bengaliMeaning) },
                                    )
                                }
                                Text(activeRom, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                Text(res.englishMeaning, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                                Text(
                                    res.bengaliMeaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = BengaliFontFamily,
                                    color = WarmAmber,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(res.etiquetteNote, style = MaterialTheme.typography.labelMedium, color = EmeraldForest)
                            }
                        }
                    }
                }
            }
        }

        // Category & Words/Sentences Filters for all 320+ phrases
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SocialCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhraseTypeFilter.entries.forEach { typeFilter ->
                        FilterChip(
                            selected = selectedType == typeFilter,
                            onClick = { selectedType = typeFilter },
                            label = { Text(typeFilter.label, fontFamily = BengaliFontFamily) },
                        )
                    }
                }
                Text(
                    text = "Showing ${filteredSocialPhrases.size} items in ${socialMode.label} (${socialMode.hangulTag})",
                    style = MaterialTheme.typography.labelLarge,
                    color = PrimaryBlueDeep,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Instant Re-rendering Phrase List (TC-04a)
        items(filteredSocialPhrases, key = { it.id }) { phrase ->
            val displayedKorean = if (socialMode == SocialMode.FORMAL) phrase.hangul else phrase.casualHangul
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = phrase.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryBlueDeep,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SoftSkyContainer)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                            Text(
                                text = if (phrase.isSentence) "Sentence • বাক্য" else "Word • শব্দ",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = BengaliFontFamily,
                                color = if (phrase.isSentence) RoyalViolet else EmeraldForest,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (phrase.isSentence) SoftVioletContainer else SoftEmeraldContainer)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = displayedKorean,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = KoreanFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (socialMode == SocialMode.FORMAL) PrimaryBlueDeep else WarmAmber,
                        )
                        Text(
                            text = if (nativeLanguage == NativeLanguage.BN) {
                                "${phrase.bengali} • ${phrase.english}"
                            } else {
                                "${phrase.english} • ${phrase.bengali}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = BengaliFontFamily,
                            color = InkPrimary,
                        )
                        Text(
                            text = phrase.etiquetteNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SpeakerButton(
                        onClick = { onSpeakKorean(displayedKorean, phrase.english, phrase.bengali) },
                    )
                }
            }
        }
    }

    if (showEtiquetteSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEtiquetteSheet = false },
            containerColor = PureWhite,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Text(
                        text = "Korean Campus & Cultural Etiquette",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlueDeep,
                    )
                }
                items(CurriculumSeed.etiquetteTips, key = { it.id }) { tip ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
                        modifier = Modifier.border(1.dp, BorderHairline, RoundedCornerShape(16.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = tip.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = tip.koreanTerm,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = KoreanFontFamily,
                                color = PrimaryBlueDeep,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (nativeLanguage == NativeLanguage.BN) tip.bengaliSummary else tip.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = BengaliFontFamily,
                                color = InkSecondary,
                            )
                            tip.doList.forEach { d ->
                                Text("✓ $d", style = MaterialTheme.typography.bodyMedium, color = EmeraldForest)
                            }
                            tip.avoidList.forEach { a ->
                                Text("✗ $a", style = MaterialTheme.typography.bodyMedium, color = CrimsonRose)
                            }
                        }
                    }
                }
            }
        }
    }
}
