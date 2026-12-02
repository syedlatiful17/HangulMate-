package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.FlashcardItem
import com.example.domain.model.MistakeCategory
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SrsRating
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
import com.example.ui.theme.SoftAmberContainer
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberButton
import com.example.ui.viewmodel.PhraseTypeFilter
import com.example.ui.viewmodel.QuizSessionState
import kotlin.math.roundToInt

@Composable
fun StudyHubScreen(
    initialTab: Int,
    navTrigger: Int = 0,
    flashcards: List<FlashcardItem>,
    mistakes: List<MistakeItem>,
    dnaScore: Int,
    dnaBreakdown: Map<MistakeCategory, Int>,
    nativeLanguage: NativeLanguage,
    silentSubtitleOverride: Boolean,
    isDeviceSilent: Boolean,
    quizSession: QuizSessionState?,
    onToggleSilentOverride: (Boolean) -> Unit,
    onSpeakKorean: (String, String, String) -> Unit,
    onRateFlashcard: (FlashcardItem, SrsRating) -> Unit,
    onStartMistakeDnaQuiz: () -> Unit,
    onStartDailyQuiz: () -> Unit,
    onAnswerQuizOption: (Int) -> Unit,
    onNextQuizQuestion: () -> Unit,
    onCloseQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember(initialTab, navTrigger) { mutableIntStateOf(initialTab) }

    if (quizSession != null) {
        QuizSessionView(
            session = quizSession,
            onAnswerOption = onAnswerQuizOption,
            onNextQuestion = onNextQuizQuestion,
            onClose = onCloseQuiz,
            modifier = modifier,
        )
        return
    }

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
                text = { Text("SRS Flashcards") },
                modifier = Modifier.testTag("tab_srs_flashcards"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Mistake DNA") },
                modifier = Modifier.testTag("tab_mistake_dna"),
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Quiz Arena") },
                modifier = Modifier.testTag("tab_quiz_arena"),
            )
        }
        HorizontalDivider(color = BorderHairline)

        when (selectedTab) {
            0 -> SrsFlashcardDeckView(
                flashcards = flashcards,
                nativeLanguage = nativeLanguage,
                silentSubtitleOverride = silentSubtitleOverride,
                isDeviceSilent = isDeviceSilent,
                onToggleSilentOverride = onToggleSilentOverride,
                onSpeakKorean = onSpeakKorean,
                onRateFlashcard = onRateFlashcard,
            )
            1 -> MistakeDnaView(
                dnaScore = dnaScore,
                dnaBreakdown = dnaBreakdown,
                mistakes = mistakes,
                onStartReviewQuiz = onStartMistakeDnaQuiz,
            )
            else -> QuizArenaLaunchView(
                onStartDailyQuiz = onStartDailyQuiz,
                onStartMistakeDnaQuiz = onStartMistakeDnaQuiz,
            )
        }
    }
}

private val FlashcardCategories = listOf(
    "All", "Greetings", "Food", "Shopping", "Transit", "Immigration", "Campus", "Emergency", "Numbers", "Custom",
)

@Composable
private fun SrsFlashcardDeckView(
    flashcards: List<FlashcardItem>,
    nativeLanguage: NativeLanguage,
    silentSubtitleOverride: Boolean,
    isDeviceSilent: Boolean,
    onToggleSilentOverride: (Boolean) -> Unit,
    onSpeakKorean: (String, String, String) -> Unit,
    onRateFlashcard: (FlashcardItem, SrsRating) -> Unit,
) {
    if (flashcards.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading survival flashcards…", color = InkSecondary)
        }
        return
    }

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedType by remember { mutableStateOf(PhraseTypeFilter.ALL) }
    val filteredDeck = remember(flashcards, selectedCategory, selectedType) {
        flashcards.filter { item ->
            val catOk = selectedCategory == "All" || item.phrase.category.equals(selectedCategory, ignoreCase = true)
            val typeOk = when (selectedType) {
                PhraseTypeFilter.ALL -> true
                PhraseTypeFilter.WORDS -> !item.phrase.isSentence
                PhraseTypeFilter.SENTENCES -> item.phrase.isSentence
            }
            catOk && typeOk
        }
    }

    var cardIndex by remember(selectedCategory, selectedType) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FlashcardCategories) { cat ->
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

        if (filteredDeck.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderHairline, RoundedCornerShape(18.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "No flashcards in this filter yet.",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    OutlinedButton(onClick = {
                        selectedCategory = "All"
                        selectedType = PhraseTypeFilter.ALL
                    }) {
                        Text("Show All ${flashcards.size} Flashcards")
                    }
                }
            }
            return
        }

        val safeIndex = cardIndex % filteredDeck.size
        val current = filteredDeck[safeIndex]
        var isFlipped by remember(safeIndex, selectedCategory, selectedType) { mutableStateOf(false) }
        var dragOffsetX by remember(safeIndex, selectedCategory, selectedType) { mutableFloatStateOf(0f) }

        val rotationY by animateFloatAsState(
            targetValue = if (isFlipped) 180f else 0f,
            animationSpec = tween(durationMillis = 320),
            label = "flashcard_flip",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Card ${safeIndex + 1} / ${filteredDeck.size} • ${current.progress.intervalDays}d",
                    style = MaterialTheme.typography.labelLarge,
                    color = PrimaryBlueDeep,
                    fontWeight = FontWeight.Bold,
                )
                if (cardIndex > 0) {
                    TextButton(
                        onClick = { cardIndex -= 1 },
                        modifier = Modifier.testTag("flashcard_prev_button"),
                    ) {
                        Text("← Prev", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.VolumeOff,
                    contentDescription = "Silent subtitle toggle",
                    tint = if (isDeviceSilent || silentSubtitleOverride) WarmAmber else InkSecondary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Subtitles", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = silentSubtitleOverride || isDeviceSilent,
                    onCheckedChange = onToggleSilentOverride,
                )
            }
        }

        // Swipeable 3D Flip Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
                .graphicsLayer {
                    this.rotationY = rotationY
                    cameraDistance = 12f * density
                }
                .border(
                    width = 1.5.dp,
                    color = when {
                        dragOffsetX < -60f -> CrimsonRose
                        dragOffsetX > 60f -> EmeraldForest
                        else -> BorderHairline
                    },
                    shape = RoundedCornerShape(24.dp),
                )
                .pointerInput(safeIndex) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                dragOffsetX < -140f -> {
                                    onRateFlashcard(current, SrsRating.HARD)
                                    cardIndex += 1
                                }
                                dragOffsetX > 140f -> {
                                    onRateFlashcard(current, SrsRating.EASY)
                                    cardIndex += 1
                                }
                            }
                            dragOffsetX = 0f
                        },
                        onDragCancel = { dragOffsetX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragOffsetX += dragAmount
                        },
                    )
                }
                .clickable { isFlipped = !isFlipped }
                .testTag("srs_flashcard_card"),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (rotationY <= 90f) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(SoftSkyContainer)
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = current.phrase.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrimaryBlueDeep,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (current.phrase.isSentence) SoftVioletContainer else SoftEmeraldContainer,
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = if (current.phrase.isSentence) "Sentence • বাক্য" else "Word • শব্দ",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = BengaliFontFamily,
                                    color = if (current.phrase.isSentence) RoyalViolet else EmeraldForest,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Text(
                            text = current.phrase.hangul,
                            fontFamily = KoreanFontFamily,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = InkPrimary,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Flip,
                                contentDescription = null,
                                tint = InkSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Tap card to reveal Trilingual back • Swipe ← Hard / Easy →",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.graphicsLayer { this.rotationY = 180f },
                    ) {
                        Text(
                            text = current.phrase.hangul,
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = KoreanFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Text(
                            text = current.phrase.romanization,
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryBlueDeep,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = current.phrase.bengali,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmber,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = current.phrase.english,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkPrimary,
                            textAlign = TextAlign.Center,
                        )
                        SpeakerButton(
                            onClick = {
                                onSpeakKorean(
                                    current.phrase.hangul,
                                    current.phrase.english,
                                    current.phrase.bengali,
                                )
                            },
                            modifier = Modifier.testTag("flashcard_speaker_button"),
                        )
                    }
                }
            }
        }

        // Silent mode prominent pronunciation strip (TC-05b)
        if (isDeviceSilent || silentSubtitleOverride) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftAmberContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, WarmAmber.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Visual Silent Subtitle Mode Active",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmAmber,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${current.phrase.romanization} • ${
                            if (nativeLanguage == NativeLanguage.BN) current.phrase.bengali else current.phrase.english
                        }",
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = BengaliFontFamily,
                        color = InkPrimary,
                    )
                }
            }
        }

        // SRS Rating Buttons (Hard / Good / Easy)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = {
                    onRateFlashcard(current, SrsRating.HARD)
                    cardIndex += 1
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonRose,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("srs_hard_button"),
            ) {
                Text("Hard", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = {
                    onRateFlashcard(current, SrsRating.GOOD)
                    cardIndex += 1
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmAmberButton,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("srs_good_button"),
            ) {
                Text("Good", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = {
                    onRateFlashcard(current, SrsRating.EASY)
                    cardIndex += 1
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldForest,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("srs_easy_button"),
            ) {
                Text("Easy", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MistakeDnaView(
    dnaScore: Int,
    dnaBreakdown: Map<MistakeCategory, Int>,
    mistakes: List<MistakeItem>,
    onStartReviewQuiz: () -> Unit,
) {
    val activeMistakes = mistakes.filter { !it.resolved }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "DNA Weakness Health",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${activeMistakes.size} active weakness items tracked",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                            )
                        }
                        Text(
                            text = "$dnaScore%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (dnaScore >= 85) EmeraldForest else CrimsonRose,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    MistakeCategory.entries.forEach { category ->
                        val score = dnaBreakdown[category] ?: 100
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(category.title, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                                Text(
                                    text = "$score%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (score >= 85) PrimaryBlueDeep else CrimsonRose,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { score / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (score >= 85) PrimaryBlue else CrimsonRose,
                                trackColor = SurfaceSubtle,
                            )
                        }
                    }

                    Button(
                        onClick = onStartReviewQuiz,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("review_weaknesses_button"),
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Review My Weaknesses (5-Q Drill)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (activeMistakes.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftEmeraldContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EmeraldForest.copy(alpha = 0.3f), RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldForest)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "No active mistakes! Score 100% on any weakness drill to keep your DNA at 100%.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                        )
                    }
                }
            }
        } else {
            items(activeMistakes, key = { it.phraseId }) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CrimsonRose.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.hangul,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = KoreanFontFamily,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${item.bengali} • ${item.english}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = BengaliFontFamily,
                                color = InkSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(SoftRoseContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "${item.errorCount}x missed",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrimsonRose,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizArenaLaunchView(
    onStartDailyQuiz: () -> Unit,
    onStartMistakeDnaQuiz: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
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
                        .height(144.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_study_cards),
                        contentDescription = "Korean quiz & flashcard desk illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Quiz,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Daily Korean Quiz Arena",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "10-Question Daily Challenge",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Score 70%+ to earn +50 XP and extend your daily streak! Wrong answers automatically train your Mistake DNA.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                    Button(
                        onClick = onStartDailyQuiz,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmAmberButton,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_daily_quiz_button"),
                    ) {
                        Text("Start Daily Quiz (+50 XP)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onStartMistakeDnaQuiz,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text("Launch 5-Question Mistake DNA Drill", color = PrimaryBlueDeep, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun QuizSessionView(
    session: QuizSessionState,
    onAnswerOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    if (session.questions.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PureWhite),
            contentAlignment = Alignment.Center,
        ) {
            Button(onClick = onClose) { Text("Back") }
        }
        return
    }

    if (session.finished) {
        val total = session.questions.size
        val pct = ((session.correctCount * 100.0) / total).toInt()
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
                        contentDescription = "Quiz finished",
                        tint = WarmAmber,
                        modifier = Modifier.size(64.dp),
                    )
                    Text(
                        text = if (pct == 100 && session.quizType == "MISTAKE_DNA") {
                            "Mistakes Mastered! DNA Restored"
                        } else {
                            "Quiz Complete!"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "${session.correctCount} / $total Correct ($pct%)",
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryBlueDeep,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (pct >= 70) "+50 XP & Streak Updated 🔥" else "Keep practicing — wrong items added to Mistake DNA",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldForest,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quiz_finish_done_button"),
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val question = session.questions[session.currentIndex]
    val answered = session.selectedOptionIndex != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Question ${session.currentIndex + 1} / ${session.questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = PrimaryBlueDeep,
                fontWeight = FontWeight.Bold,
            )
            FilterChip(
                selected = false,
                onClick = onClose,
                label = { Text("Exit") },
            )
        }

        LinearProgressIndicator(
            progress = { (session.currentIndex + 1) / session.questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = PrimaryBlue,
            trackColor = SurfaceSubtle,
        )

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfacePorcelain),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = question.promptHangul,
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = KoreanFontFamily,
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = question.promptSubtext,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryBlueDeep,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }

        question.options.forEachIndexed { idx, option ->
            val bgColor = when {
                !answered -> PureWhite
                idx == question.correctIndex -> SoftEmeraldContainer
                idx == session.selectedOptionIndex -> SoftRoseContainer
                else -> PureWhite
            }
            val borderColor = when {
                !answered -> BorderHairline
                idx == question.correctIndex -> EmeraldForest
                idx == session.selectedOptionIndex -> CrimsonRose
                else -> BorderHairline
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                elevation = CardDefaults.cardElevation(defaultElevation = if (!answered) 1.dp else 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                    .clickable(enabled = !answered) { onAnswerOption(idx) }
                    .testTag("quiz_option_$idx"),
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = BengaliFontFamily,
                    color = InkPrimary,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        if (answered) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SoftSkyContainer),
            ) {
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = BengaliFontFamily,
                    color = InkPrimary,
                    modifier = Modifier.padding(14.dp),
                )
            }
            Button(
                onClick = onNextQuestion,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("quiz_next_button"),
            ) {
                Text(
                    text = if (session.currentIndex + 1 >= session.questions.size) "Finish Quiz" else "Next Question",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
