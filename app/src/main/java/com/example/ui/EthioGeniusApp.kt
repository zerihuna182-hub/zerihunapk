package com.example.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.firebase.AiLearningRepository
import com.example.firebase.FirestoreRepository
import com.example.firebase.signOutUser
import com.example.i18n.AppThemeMode
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.model.UserProfile
import kotlinx.coroutines.launch
import com.example.ui.components.ErrorRetryCard
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlannerAndAnalyticsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentRegistrationScreen
import com.example.ui.theme.EthioGeniusTheme
import com.example.ui.viewmodel.AppPreferencesViewModel
import com.example.ui.viewmodel.StudentDashboardViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val HOME = "home"
    const val TUTOR = "tutor"
    const val QUIZ = "quiz"
    const val PLANNER = "planner"
    const val LEADERBOARD = "leaderboard"
    const val PROFILE = "profile"
}

@Composable
fun EthioGeniusApp(
    prefsViewModel: AppPreferencesViewModel = viewModel()
) {
    val prefs by prefsViewModel.preferences.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (prefs.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }

    val strings = remember(prefs.language) { stringsFor(prefs.language) }

    var showSplash by rememberSaveable { mutableStateOf(true) }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    CompositionLocalProvider(LocalStrings provides strings) {
        EthioGeniusTheme(darkTheme = isDark) {
            when {
                showSplash -> {
                    SplashScreen(onFinished = { showSplash = false })
                }

                !prefs.onboardingCompleted -> {
                    OnboardingScreen(
                        currentLanguage = prefs.language,
                        onLanguageSelected = { prefsViewModel.setLanguage(it) },
                        onFinishOnboarding = { prefsViewModel.setOnboardingCompleted(true) }
                    )
                }

                currentUser == null -> {
                    AuthScreen(
                        currentLanguage = prefs.language,
                        isDark = isDark,
                        onLanguageSelected = { prefsViewModel.setLanguage(it) },
                        onToggleTheme = {
                            prefsViewModel.setThemeMode(if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
                        },
                        onAuthSuccess = {
                            currentUser = Firebase.auth.currentUser
                        }
                    )
                }

                else -> {
                    val user = currentUser!!
                    key(user.uid) {
                        AuthenticatedStudentShell(
                            currentUser = user,
                            isDark = isDark,
                            prefsViewModel = prefsViewModel
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun AuthenticatedStudentShell(
    currentUser: FirebaseUser,
    isDark: Boolean,
    prefsViewModel: AppPreferencesViewModel
) {
    val strings = LocalStrings.current
    val prefs by prefsViewModel.preferences.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val dashboardVm: StudentDashboardViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudentDashboardViewModel(
                    firestoreRepo = FirestoreRepository(db),
                    aiRepo = AiLearningRepository(),
                    currentUserId = currentUser.uid
                )
            }
        }
    )

    val profileState by dashboardVm.profileState.collectAsStateWithLifecycle()
    val isSavingProfile by dashboardVm.isSavingProfile.collectAsStateWithLifecycle()
    val actionMessage by dashboardVm.actionMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            dashboardVm.clearActionMessage()
        }
    }

    when (val pState = profileState) {
        UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text(strings.loadingLabel, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 480.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ErrorRetryCard(message = pState.message)
                    Button(
                        onClick = { signOutUser(credentialManager, scope) }
                    ) {
                        Text(strings.signOutBtn)
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                StudentRegistrationScreen(
                    initialName = currentUser.displayName.orEmpty(),
                    initialEmail = currentUser.email,
                    currentLanguage = prefs.language,
                    onLanguageSelected = { prefsViewModel.setLanguage(it) },
                    isSaving = isSavingProfile,
                    onSubmitProfile = { name, grade, school, region, goalMin, avatarKey ->
                        dashboardVm.saveStudentProfile(
                            displayName = name,
                            email = currentUser.email,
                            grade = grade,
                            school = school,
                            region = region,
                            language = prefs.language,
                            dailyGoalMinutes = goalMin,
                            avatarKey = avatarKey,
                            avatarUri = currentUser.photoUrl?.toString(),
                            notificationsEnabled = prefs.notificationsEnabled,
                            reminderHour = prefs.reminderHour,
                            reminderMinute = prefs.reminderMinute
                        )
                    }
                )
            } else {
                MainNavScaffold(
                    profile = profile,
                    dashboardVm = dashboardVm,
                    prefsViewModel = prefsViewModel,
                    isDark = isDark,
                    snackbarHostState = snackbarHostState,
                    onSignOut = { signOutUser(credentialManager, scope) }
                )
            }
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun MainNavScaffold(
    profile: UserProfile,
    dashboardVm: StudentDashboardViewModel,
    prefsViewModel: AppPreferencesViewModel,
    isDark: Boolean,
    snackbarHostState: SnackbarHostState,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val prefs by prefsViewModel.preferences.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME

    val quizAttemptsState by dashboardVm.quizAttemptsState.collectAsStateWithLifecycle()
    val studyPlansState by dashboardVm.studyPlansState.collectAsStateWithLifecycle()
    val bookmarksState by dashboardVm.bookmarksState.collectAsStateWithLifecycle()
    val achievementsState by dashboardVm.achievementsState.collectAsStateWithLifecycle()
    val leaderboardState by dashboardVm.leaderboardState.collectAsStateWithLifecycle()

    val quizAttempts = (quizAttemptsState as? UiState.Success)?.data ?: emptyList()
    val studyPlans = (studyPlansState as? UiState.Success)?.data ?: emptyList()
    val bookmarks = (bookmarksState as? UiState.Success)?.data ?: emptyList()
    val achievements = (achievementsState as? UiState.Success)?.data ?: emptyList()
    val leaderboardEntries = (leaderboardState as? UiState.Success)?.data ?: emptyList()

    val tutorSubject by dashboardVm.tutorSubject.collectAsStateWithLifecycle()
    val tutorGrade by dashboardVm.tutorGrade.collectAsStateWithLifecycle()
    val chatMessages by dashboardVm.chatMessages.collectAsStateWithLifecycle()
    val tutorAiState by dashboardVm.tutorAiState.collectAsStateWithLifecycle()

    val quizConfig by dashboardVm.quizConfig.collectAsStateWithLifecycle()
    val quizGenState by dashboardVm.quizGenState.collectAsStateWithLifecycle()
    val activeQuiz by dashboardVm.activeQuiz.collectAsStateWithLifecycle()
    val isGeneratingPlan by dashboardVm.isGeneratingPlan.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navItems = listOf(
        Triple(Routes.HOME, strings.navHome, Icons.Rounded.Home),
        Triple(Routes.TUTOR, strings.navTutor, Icons.Rounded.AutoAwesome),
        Triple(Routes.QUIZ, strings.navQuiz, Icons.Rounded.Quiz),
        Triple(Routes.PLANNER, strings.navPlanner, Icons.Rounded.CalendarMonth),
        Triple(Routes.LEADERBOARD, strings.navRank, Icons.Rounded.EmojiEvents),
        Triple(Routes.PROFILE, strings.navProfile, Icons.Rounded.Person)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { (route, label, icon) ->
                            NavigationBarItem(
                                selected = currentRoute == route,
                                onClick = { navigateTopLevel(route) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_$route")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        navItems.forEach { (route, label, icon) ->
                            NavigationRailItem(
                                selected = currentRoute == route,
                                onClick = { navigateTopLevel(route) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_rail_$route")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            profile = profile,
                            studyPlans = studyPlans,
                            quizAttempts = quizAttempts,
                            currentLanguage = prefs.language,
                            isDark = isDark,
                            onLanguageSelected = { lang ->
                                prefsViewModel.setLanguage(lang)
                                dashboardVm.syncLanguageToProfile(lang)
                            },
                            onToggleTheme = {
                                prefsViewModel.setThemeMode(if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
                            },
                            onOpenAiTutor = { subj ->
                                if (subj != null) {
                                    dashboardVm.setTutorContext(subj, profile.grade)
                                } else {
                                    dashboardVm.setTutorContext(tutorSubject, profile.grade)
                                }
                                navigateTopLevel(Routes.TUTOR)
                            },
                            onOpenQuizForSubject = { subj ->
                                dashboardVm.updateQuizConfig {
                                    it.copy(subject = subj, grade = profile.grade)
                                }
                                navigateTopLevel(Routes.QUIZ)
                            },
                            onOpenPlanner = { navigateTopLevel(Routes.PLANNER) },
                            onTogglePlanComplete = { id, done ->
                                dashboardVm.toggleStudyPlan(id, done)
                            }
                        )
                    }

                    composable(Routes.TUTOR) {
                        AiTutorScreen(
                            selectedSubject = tutorSubject,
                            selectedGrade = tutorGrade,
                            messages = chatMessages,
                            aiState = tutorAiState,
                            bookmarks = bookmarks,
                            currentLanguage = prefs.language,
                            onContextChanged = { subj, grade ->
                                dashboardVm.setTutorContext(subj, grade)
                            },
                            onSendMessage = { question, bmp ->
                                dashboardVm.sendTutorMessage(question, prefs.language, bmp)
                            },
                            onClearChat = { dashboardVm.clearChat() },
                            onSaveBookmark = { q, a ->
                                dashboardVm.saveAiExplanation(q, a, prefs.language)
                            },
                            onDeleteBookmark = { id -> dashboardVm.deleteAiBookmark(id) }
                        )
                    }

                    composable(Routes.QUIZ) {
                        QuizScreen(
                            config = quizConfig,
                            genState = quizGenState,
                            activeSession = activeQuiz,
                            onConfigChange = { transform -> dashboardVm.updateQuizConfig(transform) },
                            onGenerateQuiz = { dashboardVm.generateQuiz(prefs.language) },
                            onSelectAnswer = { qIdx, optIdx ->
                                dashboardVm.selectQuizAnswer(qIdx, optIdx)
                            },
                            onNavigateQuestion = { idx -> dashboardVm.navigateQuizQuestion(idx) },
                            onSubmitQuiz = { dashboardVm.submitActiveQuiz(prefs.language) },
                            onResetSession = { dashboardVm.resetQuizSession() }
                        )
                    }

                    composable(Routes.PLANNER) {
                        PlannerAndAnalyticsScreen(
                            profile = profile,
                            studyPlans = studyPlans,
                            quizAttempts = quizAttempts,
                            isGeneratingPlan = isGeneratingPlan,
                            onAddPlan = { title, subj, grade, unit, day, time, duration, daily ->
                                dashboardVm.addStudyPlan(
                                    title = title,
                                    subject = subj,
                                    grade = grade,
                                    unit = unit,
                                    dayOfWeek = day,
                                    scheduledTime = time,
                                    durationMinutes = duration,
                                    dailyRecurring = daily
                                )
                            },
                            onTogglePlan = { id, done -> dashboardVm.toggleStudyPlan(id, done) },
                            onDeletePlan = { id -> dashboardVm.deleteStudyPlan(id) },
                            onGenerateAiPlan = {
                                dashboardVm.generateAiStudyPlan(profile.grade, prefs.language)
                            }
                        )
                    }

                    composable(Routes.LEADERBOARD) {
                        LeaderboardScreen(
                            entries = leaderboardEntries,
                            currentUserId = profile.userId
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            profile = profile,
                            achievements = achievements,
                            currentLanguage = prefs.language,
                            currentThemeMode = prefs.themeMode,
                            notificationsEnabled = prefs.notificationsEnabled,
                            reminderHour = prefs.reminderHour,
                            reminderMinute = prefs.reminderMinute,
                            onLanguageSelected = { lang ->
                                prefsViewModel.setLanguage(lang)
                                dashboardVm.syncLanguageToProfile(lang)
                            },
                            onThemeModeSelected = { mode -> prefsViewModel.setThemeMode(mode) },
                            onUpdateProfile = { name, grade, school, region, uri ->
                                dashboardVm.saveStudentProfile(
                                    displayName = name,
                                    email = profile.email,
                                    grade = grade,
                                    school = school,
                                    region = region,
                                    language = prefs.language,
                                    dailyGoalMinutes = profile.dailyGoalMinutes,
                                    avatarKey = profile.avatarKey,
                                    avatarUri = uri,
                                    notificationsEnabled = prefs.notificationsEnabled,
                                    reminderHour = prefs.reminderHour,
                                    reminderMinute = prefs.reminderMinute
                                )
                            },
                            onUpdateNotifications = { enabled, hour, min ->
                                prefsViewModel.updateNotifications(enabled, hour, min)
                                dashboardVm.syncNotificationsToProfile(enabled, hour, min)
                            },
                            onShowNotificationFeedback = { msg ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(msg)
                                }
                            },
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}
