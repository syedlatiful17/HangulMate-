package com.example.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.biometric.BiometricHelper
import com.example.data.local.PreferencesManager
import com.example.data.repository.HangulMateRepository
import com.example.domain.model.AccountStatus
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.components.BiometricLockOverlay
import com.example.ui.components.SilentSubtitleBanner
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.ProfileSettingsSheet
import com.example.ui.screens.SocialAndTutorScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftRoseContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

enum class HangulTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    MISSIONS("Missions", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_missions"),
    STUDY("Study", Icons.Filled.Style, Icons.Outlined.Style, "nav_study"),
    DICTIONARY("Dict", Icons.Filled.Translate, Icons.Outlined.Translate, "nav_dictionary"),
    AI_SOCIAL("AI & Social", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_social"),
}

@Composable
fun HangulMateApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { PreferencesManager(context.applicationContext) }
    val isGuestMode by prefs.guestModeFlow.collectAsStateWithLifecycle(initialValue = false)
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null && !isGuestMode) {
        AuthScreen(
            onAuthSuccess = {
                scope.launch { prefs.setGuestMode(false) }
                currentUser = Firebase.auth.currentUser
            },
            onContinueAsGuest = {
                scope.launch { prefs.setGuestMode(true) }
            },
        )
    } else {
        val activeUserId = user?.uid ?: HangulMateRepository.GUEST_USER_ID
        val isGuest = user == null
        val resolvedDisplayName = if (user != null) {
            user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore('@')?.takeIf { it.isNotBlank() }
                ?: "Scholar"
        } else {
            "Guest Scholar"
        }
        key(activeUserId) {
            AuthenticatedHangulMateShell(
                userId = activeUserId,
                displayName = resolvedDisplayName,
                userEmail = user?.email,
                userPhotoUrl = user?.photoUrl?.toString(),
                isGuest = isGuest,
                onExitGuestToAuth = {
                    scope.launch { prefs.setGuestMode(false) }
                },
                onUpgradeGuestToSignedIn = {
                    scope.launch { prefs.setGuestMode(false) }
                    currentUser = Firebase.auth.currentUser
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedHangulMateShell(
    userId: String,
    displayName: String,
    userEmail: String?,
    userPhotoUrl: String?,
    isGuest: Boolean,
    onExitGuestToAuth: () -> Unit,
    onUpgradeGuestToSignedIn: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = userId,
        factory = MainViewModel.factory(context, userId, displayName),
    )

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val allPhrases by viewModel.allPhrases.collectAsStateWithLifecycle()
    val filteredPhrases by viewModel.filteredPhrases.collectAsStateWithLifecycle()
    val flashcards by viewModel.flashcards.collectAsStateWithLifecycle()
    val mistakes by viewModel.mistakes.collectAsStateWithLifecycle()
    val missionProgress by viewModel.missionProgress.collectAsStateWithLifecycle()
    val dnaBreakdown by viewModel.dnaBreakdown.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDictCategory by viewModel.selectedDictCategory.collectAsStateWithLifecycle()
    val selectedPhraseType by viewModel.selectedPhraseType.collectAsStateWithLifecycle()
    val socialMode by viewModel.socialMode.collectAsStateWithLifecycle()
    val aiDecodedResult by viewModel.aiDecodedResult.collectAsStateWithLifecycle()
    val isDecodingPhrase by viewModel.isDecodingPhrase.collectAsStateWithLifecycle()
    val tutorScenario by viewModel.tutorScenario.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val aiTutorState by viewModel.aiTutorState.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val speechEvalResult by viewModel.speechEvalResult.collectAsStateWithLifecycle()
    val isEvaluatingSpeech by viewModel.isEvaluatingSpeech.collectAsStateWithLifecycle()
    val silentSubtitleOverride by viewModel.silentSubtitleOverride.collectAsStateWithLifecycle()
    val isBiometricLocked by viewModel.isBiometricLocked.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val isListening by viewModel.audioHelper.isListening.collectAsStateWithLifecycle()
    val isDeviceSilent by viewModel.audioHelper.isDeviceSilent.collectAsStateWithLifecycle()
    val lastVisualSubtitle by viewModel.audioHelper.lastVisualSubtitle.collectAsStateWithLifecycle()

    val liveVoiceState by viewModel.liveVoiceState.collectAsStateWithLifecycle()
    val liveVoiceOption by viewModel.liveVoiceOption.collectAsStateWithLifecycle()
    val liveTranscripts by viewModel.liveTranscripts.collectAsStateWithLifecycle()
    val liveUserBuffer by viewModel.liveUserBuffer.collectAsStateWithLifecycle()
    val liveModelBuffer by viewModel.liveModelBuffer.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(HangulTab.HOME) }
    var studyInitialSubTab by remember { mutableIntStateOf(0) }
    var studyNavTrigger by remember { mutableIntStateOf(0) }
    var aiSocialInitialSubTab by remember { mutableIntStateOf(0) }
    var aiSocialNavTrigger by remember { mutableIntStateOf(0) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAdminDashboard by remember(userId) { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(profile.biometricEnabled) {
        if (profile.biometricEnabled && BiometricHelper.isBiometricSupported(context)) {
            viewModel.setBiometricLocked(true)
            BiometricHelper.authenticate(
                context = context,
                onSuccess = { viewModel.setBiometricLocked(false) },
                onError = {},
            )
        }
    }

    if (!isGuest && !isAdmin && profile.accountStatus == AccountStatus.DEACTIVATED) {
        AccountDeactivatedScreen(
            userEmail = userEmail ?: profile.email,
            onSignOut = {
                signOutUser(
                    credentialManager = credentialManager,
                    scope = scope,
                    onBeforeSignOut = {
                        viewModel.clearLocalBeforeSignOut()
                        onExitGuestToAuth()
                    },
                )
            },
        )
        return
    }

    if (!isGuest && isAdmin && showAdminDashboard) {
        AdminDashboardScreen(
            currentAdminUid = userId,
            currentAdminEmail = userEmail ?: profile.email,
            onBackToLearnerApp = { showAdminDashboard = false },
            onSignOut = {
                showAdminDashboard = false
                signOutUser(
                    credentialManager = credentialManager,
                    scope = scope,
                    onBeforeSignOut = {
                        viewModel.clearLocalBeforeSignOut()
                        onExitGuestToAuth()
                    },
                )
            },
        )
        return
    }

    if (selectedTab != HangulTab.HOME) {
        BackHandler { selectedTab = HangulTab.HOME }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = PureWhite,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BorderHairline)
                                    .padding(top = 1.dp),
                            )
                            NavigationBar(
                                containerColor = PureWhite,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                HangulTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { selectedTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PrimaryBlueDeep,
                                            selectedTextColor = PrimaryBlueDeep,
                                            indicatorColor = SoftSkyContainer,
                                            unselectedIconColor = InkMuted,
                                            unselectedTextColor = InkMuted,
                                        ),
                                        modifier = Modifier.testTag(tab.tag),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = SurfacePorcelain,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            HangulTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.tag),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp),
                        ) {
                            SilentSubtitleBanner(
                                subtitle = lastVisualSubtitle,
                                onDismiss = { viewModel.audioHelper.clearVisualSubtitle() },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )

                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when (selectedTab) {
                                    HangulTab.HOME -> HomeDashboardScreen(
                                        profile = profile,
                                        userPhotoUrl = userPhotoUrl,
                                        isGuest = isGuest,
                                        syncStatus = syncStatus,
                                        activeMistakes = mistakes,
                                        missionProgress = missionProgress,
                                        dueFlashcardsCount = flashcards.count { !it.progress.mastered },
                                        totalPhrasesCount = allPhrases.size,
                                        dailyPhrase = allPhrases.firstOrNull(),
                                        onSpeakDailyPhrase = viewModel::speakKoreanPhrase,
                                        onOpenSettings = { showSettingsSheet = true },
                                        onManualSync = {
                                            if (isGuest) showSettingsSheet = true else viewModel.forceManualSync()
                                        },
                                        onNavigateToMissions = { selectedTab = HangulTab.MISSIONS },
                                        onStartDailyQuiz = {
                                            studyInitialSubTab = 2
                                            studyNavTrigger += 1
                                            viewModel.startDailyQuizArena()
                                            selectedTab = HangulTab.STUDY
                                        },
                                        onStartMistakeDnaQuiz = {
                                            studyInitialSubTab = 1
                                            studyNavTrigger += 1
                                            viewModel.startMistakeDnaReviewQuiz()
                                            selectedTab = HangulTab.STUDY
                                        },
                                        onNavigateToFlashcards = {
                                            studyInitialSubTab = 0
                                            studyNavTrigger += 1
                                            selectedTab = HangulTab.STUDY
                                        },
                                        onNavigateToAiTutor = {
                                            aiSocialInitialSubTab = 0
                                            aiSocialNavTrigger += 1
                                            selectedTab = HangulTab.AI_SOCIAL
                                        },
                                        isAdmin = !isGuest && isAdmin,
                                        onOpenAdminDashboard = { showAdminDashboard = true },
                                    )

                                    HangulTab.MISSIONS -> MissionsScreen(
                                        nativeLanguage = profile.nativeLanguage,
                                        missionProgress = missionProgress,
                                        audioHelper = viewModel.audioHelper,
                                        isListening = isListening,
                                        isEvaluatingSpeech = isEvaluatingSpeech,
                                        speechEvalResult = speechEvalResult,
                                        onSpeakKorean = viewModel::speakKoreanPhrase,
                                        onStepCompleted = viewModel::recordMissionStep,
                                        onWrongChoice = viewModel::recordWrongMissionAttempt,
                                        onEvaluateVoice = viewModel::evaluateMissionVoice,
                                        onClearSpeechEval = viewModel::clearSpeechEval,
                                    )

                                    HangulTab.STUDY -> StudyHubScreen(
                                        initialTab = studyInitialSubTab,
                                        navTrigger = studyNavTrigger,
                                        flashcards = flashcards,
                                        mistakes = mistakes,
                                        dnaScore = profile.dnaScore,
                                        dnaBreakdown = dnaBreakdown,
                                        nativeLanguage = profile.nativeLanguage,
                                        silentSubtitleOverride = silentSubtitleOverride,
                                        isDeviceSilent = isDeviceSilent,
                                        quizSession = quizSession,
                                        onToggleSilentOverride = viewModel::toggleSilentSubtitleOverride,
                                        onSpeakKorean = viewModel::speakKoreanPhrase,
                                        onRateFlashcard = viewModel::rateFlashcard,
                                        onStartMistakeDnaQuiz = viewModel::startMistakeDnaReviewQuiz,
                                        onStartDailyQuiz = viewModel::startDailyQuizArena,
                                        onAnswerQuizOption = viewModel::answerQuizOption,
                                        onNextQuizQuestion = viewModel::advanceQuizQuestion,
                                        onCloseQuiz = viewModel::closeQuizSession,
                                    )

                                    HangulTab.DICTIONARY -> DictionaryScreen(
                                        searchQuery = searchQuery,
                                        selectedCategory = selectedDictCategory,
                                        selectedPhraseType = selectedPhraseType,
                                        phrases = filteredPhrases,
                                        totalPhrasesCount = allPhrases.size,
                                        nativeLanguage = profile.nativeLanguage,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onCategorySelect = viewModel::selectDictCategory,
                                        onPhraseTypeSelect = viewModel::selectPhraseType,
                                        onSpeakKorean = viewModel::speakKoreanPhrase,
                                        onSuggestWord = viewModel::suggestCustomWord,
                                    )

                                    HangulTab.AI_SOCIAL -> SocialAndTutorScreen(
                                        initialTab = aiSocialInitialSubTab,
                                        navTrigger = aiSocialNavTrigger,
                                        nativeLanguage = profile.nativeLanguage,
                                        phrases = allPhrases,
                                        socialMode = socialMode,
                                        aiDecodedResult = aiDecodedResult,
                                        isDecodingPhrase = isDecodingPhrase,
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
                                        audioHelper = viewModel.audioHelper,
                                        onToggleSocialMode = viewModel::toggleSocialMode,
                                        onDecodeCustomPhrase = viewModel::decodeCustomSocialPhrase,
                                        onSelectScenario = viewModel::updateTutorScenario,
                                        onSendMessage = viewModel::sendTutorMessage,
                                        onSelectLiveVoice = viewModel::selectLiveVoiceOption,
                                        onStartLiveVoice = viewModel::startLiveVoiceConversation,
                                        onStopLiveVoice = viewModel::stopLiveVoiceConversation,
                                        onSendLiveQuickPrompt = viewModel::sendLiveQuickPrompt,
                                        onClearLiveTranscripts = viewModel::clearLiveTranscripts,
                                        onSpeakKorean = viewModel::speakKoreanPhrase,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showSettingsSheet) {
            ProfileSettingsSheet(
                profile = profile,
                userEmail = userEmail,
                isGuest = isGuest,
                onDismiss = { showSettingsSheet = false },
                onSelectLanguage = viewModel::updateLanguage,
                onSelectDailyGoal = viewModel::updateDailyGoal,
                onToggleBiometric = viewModel::toggleBiometricLock,
                onToggleReminder = viewModel::toggleReminder,
                onTestNotification = viewModel::sendTestStreakNotification,
                onSyncNow = viewModel::forceManualSync,
                onAuthSuccessInGuest = {
                    showSettingsSheet = false
                    onUpgradeGuestToSignedIn()
                },
                onSwitchToAuthScreen = {
                    showSettingsSheet = false
                    onExitGuestToAuth()
                },
                onSignOut = {
                    showSettingsSheet = false
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onBeforeSignOut = {
                            viewModel.clearLocalBeforeSignOut()
                            onExitGuestToAuth()
                        },
                    )
                },
                isAdmin = !isGuest && isAdmin,
                onOpenAdminDashboard = {
                    showSettingsSheet = false
                    showAdminDashboard = true
                },
            )
        }

        if (isBiometricLocked) {
            BiometricLockOverlay(
                onUnlockClick = {
                    BiometricHelper.authenticate(
                        context = context,
                        onSuccess = { viewModel.setBiometricLocked(false) },
                        onError = {},
                    )
                },
            )
        }
    }
}

@Composable
private fun AccountDeactivatedScreen(
    userEmail: String,
    onSignOut: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(SoftRoseContainer, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Account deactivated",
                        tint = CrimsonRose,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Text(
                    text = "Account Deactivated",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "This account (${userEmail.ifBlank { "signed-in user" }}) has been deactivated by an administrator. Contact your administrator to reactivate access.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonRose,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("deactivated_sign_out_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
