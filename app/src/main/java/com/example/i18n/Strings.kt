package com.example.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.DayOfWeekKey
import com.example.model.Difficulty
import com.example.model.QuestionType
import com.example.model.Subject

data class LocalizedStrings(
    val appTitle: String,
    val appSubtitle: String,
    val developerCredit: String,
    val navHome: String,
    val navTutor: String,
    val navQuiz: String,
    val navPlanner: String,
    val navRank: String,
    val navProfile: String,
    val onboardingSlide1Title: String,
    val onboardingSlide1Body: String,
    val onboardingSlide2Title: String,
    val onboardingSlide2Body: String,
    val onboardingSlide3Title: String,
    val onboardingSlide3Body: String,
    val chooseLanguage: String,
    val next: String,
    val skip: String,
    val getStarted: String,
    val signInTitle: String,
    val signInSubtitle: String,
    val signInWithGoogle: String,
    val signingIn: String,
    val registrationTitle: String,
    val registrationSubtitle: String,
    val fullNameLabel: String,
    val gradeLabel: String,
    val schoolLabel: String,
    val regionLabel: String,
    val dailyGoalLabel: String,
    val chooseAvatar: String,
    val completeRegistration: String,
    val welcomeBack: String,
    val levelLabel: String,
    val xpLabel: String,
    val streakDays: String,
    val dailyGoalProgress: String,
    val subjectsTitle: String,
    val askAiNow: String,
    val askAiCardTitle: String,
    val askAiCardDesc: String,
    val todayPlanTitle: String,
    val noStudyPlanToday: String,
    val recentAccuracy: String,
    val quizzesDone: String,
    val aiTutorTitle: String,
    val aiTutorSubtitle: String,
    val askPlaceholder: String,
    val attachPhoto: String,
    val photoAttached: String,
    val removePhoto: String,
    val send: String,
    val savedAnswers: String,
    val saveAnswer: String,
    val savedSuccess: String,
    val noSavedAnswers: String,
    val clearChat: String,
    val promptExplainUnit: String,
    val promptStepByStep: String,
    val promptExamTips: String,
    val promptRealLife: String,
    val promptSummarize: String,
    val quizGeneratorTitle: String,
    val selectGrade: String,
    val selectSubject: String,
    val selectUnit: String,
    val unitPrefix: String,
    val questionCountLabel: String,
    val selectDifficulty: String,
    val selectQuestionType: String,
    val generateQuizBtn: String,
    val generatingQuizMsg: String,
    val questionProgress: String,
    val previous: String,
    val submitQuiz: String,
    val quizComplete: String,
    val scoreLabel: String,
    val accuracyLabel: String,
    val timeTakenLabel: String,
    val detailedReview: String,
    val yourAnswer: String,
    val correctAnswer: String,
    val explanationLabel: String,
    val newQuizBtn: String,
    val plannerTab: String,
    val analyticsTab: String,
    val dailyFilter: String,
    val weeklyFilter: String,
    val addStudyPlan: String,
    val aiSuggestPlan: String,
    val sessionTitleLabel: String,
    val scheduledTimeLabel: String,
    val durationMinLabel: String,
    val dailyRecurringLabel: String,
    val saveBtn: String,
    val cancelBtn: String,
    val deleteBtn: String,
    val emptyPlannerTip: String,
    val analyticsOverview: String,
    val subjectMastery: String,
    val recentQuizHistory: String,
    val emptyAnalyticsTip: String,
    val leaderboardTitle: String,
    val globalTab: String,
    val weeklyTab: String,
    val monthlyTab: String,
    val emptyLeaderboardTip: String,
    val profileTitle: String,
    val editProfile: String,
    val changePhoto: String,
    val achievementsTitle: String,
    val unlockedLabel: String,
    val lockedLabel: String,
    val languageSetting: String,
    val themeSetting: String,
    val themeDark: String,
    val themeLight: String,
    val themeSystem: String,
    val notificationsTitle: String,
    val studyRemindersLabel: String,
    val reminderTimeLabel: String,
    val testNotificationBtn: String,
    val notificationSentMsg: String,
    val signOutBtn: String,
    val retryBtn: String,
    val loadingLabel: String,
    val gradeWord: String,
    val minutesShort: String,
    val trueWord: String,
    val falseWord: String,
    val subjectName: (Subject) -> String,
    val difficultyName: (Difficulty) -> String,
    val questionTypeName: (QuestionType) -> String,
    val dayName: (DayOfWeekKey) -> String,
    val achievementTitle: (String) -> String,
    val achievementDesc: (String) -> String
)

val LocalStrings = staticCompositionLocalOf { englishStrings() }

fun stringsFor(language: AppLanguage): LocalizedStrings = when (language) {
    AppLanguage.EN -> englishStrings()
    AppLanguage.OM -> afaanOromooStrings()
    AppLanguage.AM -> amharicStrings()
}

private fun englishStrings() = LocalizedStrings(
    appTitle = "ETHIOGENIUS",
    appSubtitle = "AI Smart Learning • Grades 9–12",
    developerCredit = "by Zerihun Alemayehu",
    navHome = "Home",
    navTutor = "AI Tutor",
    navQuiz = "Quiz",
    navPlanner = "Planner",
    navRank = "Rank",
    navProfile = "Profile",
    onboardingSlide1Title = "Your Personal Gemini AI Tutor",
    onboardingSlide1Body = "Master Biology, Chemistry, Physics, Math, and more in Afaan Oromoo, English, or Amharic anytime.",
    onboardingSlide2Title = "Adaptive Grades 9–12 Quizzes",
    onboardingSlide2Body = "Generate custom quizzes across Units 1–10 with instant scoring, step-by-step explanations, and XP rewards.",
    onboardingSlide3Title = "Plan, Track & Compete Nationally",
    onboardingSlide3Body = "Organize daily and weekly study schedules, monitor subject mastery, and climb global leaderboards.",
    chooseLanguage = "Choose Language",
    next = "Next",
    skip = "Skip",
    getStarted = "Get Started",
    signInTitle = "Welcome to EthioGenius",
    signInSubtitle = "Sign in with Google to sync your quizzes, AI sessions, study planner, and leaderboard rank.",
    signInWithGoogle = "Sign in with Google",
    signingIn = "Signing in...",
    registrationTitle = "Student Profile Setup",
    registrationSubtitle = "Personalize your Grades 9–12 curriculum and AI tutor experience.",
    fullNameLabel = "Full Name",
    gradeLabel = "Select Grade",
    schoolLabel = "School Name (Optional)",
    regionLabel = "Region / City (Optional)",
    dailyGoalLabel = "Daily Study Goal",
    chooseAvatar = "Choose Avatar Badge",
    completeRegistration = "Start Learning",
    welcomeBack = "Welcome back,",
    levelLabel = "Level",
    xpLabel = "XP",
    streakDays = "Day Streak",
    dailyGoalProgress = "Daily Goal",
    subjectsTitle = "Grades 9–12 Subjects",
    askAiNow = "Ask Gemini AI",
    askAiCardTitle = "Smart AI Learning Assistant",
    askAiCardDesc = "Ask any question, upload a textbook photo, or explore Unit 1–10 concepts.",
    todayPlanTitle = "Today's Study Plan",
    noStudyPlanToday = "No sessions scheduled today. Tap Planner to add one!",
    recentAccuracy = "Avg Accuracy",
    quizzesDone = "Quizzes Done",
    aiTutorTitle = "Gemini AI Tutor",
    aiTutorSubtitle = "Curriculum Expert • Grades 9–12",
    askPlaceholder = "Ask any topic or problem...",
    attachPhoto = "Attach Problem Photo",
    photoAttached = "Image attached",
    removePhoto = "Remove",
    send = "Send",
    savedAnswers = "Saved Notes",
    saveAnswer = "Save Note",
    savedSuccess = "Saved to your study notes",
    noSavedAnswers = "No saved AI explanations yet.",
    clearChat = "New Chat",
    promptExplainUnit = "Explain Key Concepts",
    promptStepByStep = "Solve Step-by-Step",
    promptExamTips = "National Exam Tips",
    promptRealLife = "Ethiopian Example",
    promptSummarize = "Quick Summary",
    quizGeneratorTitle = "AI Quiz Generator",
    selectGrade = "Grade",
    selectSubject = "Subject",
    selectUnit = "Unit",
    unitPrefix = "Unit",
    questionCountLabel = "Questions",
    selectDifficulty = "Difficulty",
    selectQuestionType = "Question Type",
    generateQuizBtn = "Generate AI Quiz",
    generatingQuizMsg = "Gemini AI is crafting your curriculum quiz...",
    questionProgress = "Question",
    previous = "Previous",
    submitQuiz = "Submit Quiz",
    quizComplete = "Quiz Completed!",
    scoreLabel = "Score",
    accuracyLabel = "Accuracy",
    timeTakenLabel = "Time",
    detailedReview = "Detailed Explanations",
    yourAnswer = "Your answer",
    correctAnswer = "Correct answer",
    explanationLabel = "Explanation",
    newQuizBtn = "Create New Quiz",
    plannerTab = "Study Planner",
    analyticsTab = "Analytics",
    dailyFilter = "Daily",
    weeklyFilter = "Weekly",
    addStudyPlan = "Add Session",
    aiSuggestPlan = "AI Plan",
    sessionTitleLabel = "Session Title",
    scheduledTimeLabel = "Time (e.g. 18:00)",
    durationMinLabel = "Duration (min)",
    dailyRecurringLabel = "Repeat Daily",
    saveBtn = "Save",
    cancelBtn = "Cancel",
    deleteBtn = "Delete",
    emptyPlannerTip = "Your planner is empty. Add a session or generate an AI study plan!",
    analyticsOverview = "Learning Analytics",
    subjectMastery = "Subject Mastery",
    recentQuizHistory = "Quiz History",
    emptyAnalyticsTip = "Complete your first AI quiz to unlock performance analytics!",
    leaderboardTitle = "Leaderboards",
    globalTab = "Global",
    weeklyTab = "Weekly",
    monthlyTab = "Monthly",
    emptyLeaderboardTip = "Complete quizzes to appear on the EthioGenius leaderboard!",
    profileTitle = "Student Profile",
    editProfile = "Edit Profile",
    changePhoto = "Pick Photo",
    achievementsTitle = "Achievements",
    unlockedLabel = "Unlocked",
    lockedLabel = "Locked",
    languageSetting = "App & AI Language",
    themeSetting = "Appearance Theme",
    themeDark = "Dark Navy",
    themeLight = "Light",
    themeSystem = "System",
    notificationsTitle = "Study Notifications",
    studyRemindersLabel = "Daily Study Reminders",
    reminderTimeLabel = "Reminder Time",
    testNotificationBtn = "Send Test Notification",
    notificationSentMsg = "Study reminder notification sent!",
    signOutBtn = "Sign Out",
    retryBtn = "Retry",
    loadingLabel = "Loading...",
    gradeWord = "Grade",
    minutesShort = "min",
    trueWord = "True",
    falseWord = "False",
    subjectName = {
        when (it) {
            Subject.BIOLOGY -> "Biology"
            Subject.CHEMISTRY -> "Chemistry"
            Subject.PHYSICS -> "Physics"
            Subject.MATHEMATICS -> "Mathematics"
            Subject.ENGLISH -> "English"
            Subject.ICT -> "ICT"
            Subject.HISTORY -> "History"
            Subject.GEOGRAPHY -> "Geography"
            Subject.ECONOMICS -> "Economics"
        }
    },
    difficultyName = {
        when (it) {
            Difficulty.EASY -> "Easy"
            Difficulty.MEDIUM -> "Medium"
            Difficulty.HARD -> "Hard"
            Difficulty.VERY_HARD -> "Very Hard"
        }
    },
    questionTypeName = {
        when (it) {
            QuestionType.MULTIPLE_CHOICE -> "Multiple Choice"
            QuestionType.TRUE_FALSE -> "True / False"
            QuestionType.MIXED -> "Mixed"
        }
    },
    dayName = {
        when (it) {
            DayOfWeekKey.MON -> "Mon"
            DayOfWeekKey.TUE -> "Tue"
            DayOfWeekKey.WED -> "Wed"
            DayOfWeekKey.THU -> "Thu"
            DayOfWeekKey.FRI -> "Fri"
            DayOfWeekKey.SAT -> "Sat"
            DayOfWeekKey.SUN -> "Sun"
        }
    },
    achievementTitle = { code ->
        when (code) {
            "FIRST_QUIZ" -> "First Spark"
            "QUIZ_MASTER_10" -> "Quiz Conqueror"
            "PERFECT_SCORE" -> "100% Genius"
            "STREAK_3" -> "3-Day Momentum"
            "STREAK_7" -> "7-Day Scholar"
            "AI_EXPLORER" -> "AI Explorer"
            "PLANNER_PRO" -> "Planner Pro"
            "HIGH_XP_1000" -> "1K XP Legend"
            else -> code
        }
    },
    achievementDesc = { code ->
        when (code) {
            "FIRST_QUIZ" -> "Complete your first AI-generated quiz"
            "QUIZ_MASTER_10" -> "Complete 10 quizzes across subjects"
            "PERFECT_SCORE" -> "Score 100% on any AI quiz"
            "STREAK_3" -> "Maintain a 3-day study streak"
            "STREAK_7" -> "Maintain a 7-day study streak"
            "AI_EXPLORER" -> "Save an AI Tutor explanation"
            "PLANNER_PRO" -> "Complete a scheduled study session"
            "HIGH_XP_1000" -> "Earn 1,000 total XP"
            else -> ""
        }
    }
)

private fun afaanOromooStrings() = LocalizedStrings(
    appTitle = "ETHIOGENIUS",
    appSubtitle = "Barnoota Smart AI • Kutaa 9–12",
    developerCredit = "Qopheessaan: Zerihun Alemayehu",
    navHome = "Fuula Duraa",
    navTutor = "Barsiisaa AI",
    navQuiz = "Qormaata",
    navPlanner = "Karoora",
    navRank = "Sadarkaa",
    navProfile = "Eenyummaa",
    onboardingSlide1Title = "Barsiisaa Dhuunfaa Gemini AI",
    onboardingSlide1Body = "Baayoloojii, Keemistirii, Fiiziksii, Herregaafi kan biroo Afaan Oromoo, Ingiliffaa fi Amaariffaan baradhu.",
    onboardingSlide2Title = "Qormaata Kutaa 9–12 Madaalawaa",
    onboardingSlide2Body = "Boqonnaa 1–10 irraa gaaffilee qopheeffadhu, qabxii battalumaa fi ibsa bal'aa argadhu.",
    onboardingSlide3Title = "Karoorfadhu, Hordofi, Dorgomi",
    onboardingSlide3Body = "Karoora guyyaa fi torbanii qopheessi, guddina kee ilaali, sadarkaa addunyaa irra gahi.",
    chooseLanguage = "Afaan Filadhu",
    next = "Itti Fufi",
    skip = "Darbi",
    getStarted = "Jalqabi",
    signInTitle = "Baga Nagaan EthioGenius Dhuftan",
    signInSubtitle = "Qormaata, yaadannoo AI, karoora qo'annaa fi sadarkaa kee ol kaa'uuf Google tiin seeni.",
    signInWithGoogle = "Google tiin Seeni",
    signingIn = "Seenaa jira...",
    registrationTitle = "Odeeffannoo Barataa",
    registrationSubtitle = "Sirna barnootaa Kutaa 9–12 fi barsiisaa AI kee dhuunfachiisi.",
    fullNameLabel = "Maqaa Guutuu",
    gradeLabel = "Kutaa Filadhu",
    schoolLabel = "Maqaa Mana Barumsaa (Filannoo)",
    regionLabel = "Naannoo / Magaalaa (Filannoo)",
    dailyGoalLabel = "Galma Qo'annaa Guyyaa",
    chooseAvatar = "Mallattoo Filadhu",
    completeRegistration = "Barnoota Jalqabi",
    welcomeBack = "Baga deebite,",
    levelLabel = "Sadarkaa",
    xpLabel = "XP",
    streakDays = "Guyyaa Walitti Fufaa",
    dailyGoalProgress = "Galma Guyyaa",
    subjectsTitle = "Gosa Barnootaa Kutaa 9–12",
    askAiNow = "Gemini AI Gaafadhu",
    askAiCardTitle = "Gargaaraa Barnootaa Smart AI",
    askAiCardDesc = "Gaaffii kamiyyuu gaafadhu, suuraa kitaabaa ergi, ykn yaada Boqonnaa 1–10 hubadhu.",
    todayPlanTitle = "Karoora Qo'annaa Har'aa",
    noStudyPlanToday = "Har'aaf karoorri hin jiru. Dabaluuf Karoora tuqi!",
    recentAccuracy = "Giddugaleessa Qabxii",
    quizzesDone = "Qormaata Xumurame",
    aiTutorTitle = "Barsiisaa Gemini AI",
    aiTutorSubtitle = "Ogeessa Barnootaa • Kutaa 9–12",
    askPlaceholder = "Mata-duree ykn gaaffii barreessi...",
    attachPhoto = "Suuraa Gaaffii Dabali",
    photoAttached = "Suuraan qabameera",
    removePhoto = "Haqi",
    send = "Ergi",
    savedAnswers = "Yaadannoo Olkaa'ame",
    saveAnswer = "Olkaa'i",
    savedSuccess = "Yaadannoo keetti olkaa'ameera",
    noSavedAnswers = "Deebiin AI olkaa'ame hin jiru.",
    clearChat = "Haaraa Jalqabi",
    promptExplainUnit = "Yaada Ijoo Ibsi",
    promptStepByStep = "Tarkaanfiin Furmaata",
    promptExamTips = "Gorsa Qormaata Biyyaalessaa",
    promptRealLife = "Fakkeenya Itoophiyaa",
    promptSummarize = "Cuunfaa Gabaabaa",
    quizGeneratorTitle = "Qopheessaa Qormaata AI",
    selectGrade = "Kutaa",
    selectSubject = "Gosa Barnootaa",
    selectUnit = "Boqonnaa",
    unitPrefix = "Boqonnaa",
    questionCountLabel = "Baay'ina Gaaffii",
    selectDifficulty = "Sadarkaa Ciminaa",
    selectQuestionType = "Gosa Gaaffii",
    generateQuizBtn = "Qormaata AI Uumi",
    generatingQuizMsg = "Gemini AI qormaata sirna barnootaa qopheessaa jira...",
    questionProgress = "Gaaffii",
    previous = "Duuba",
    submitQuiz = "Qormaata Ergi",
    quizComplete = "Qormaanni Xumurameera!",
    scoreLabel = "Qabxii",
    accuracyLabel = "Sirrummaa",
    timeTakenLabel = "Yeroo",
    detailedReview = "Ibsa Bal'aa",
    yourAnswer = "Deebii kee",
    correctAnswer = "Deebii sirrii",
    explanationLabel = "Ibsa",
    newQuizBtn = "Qormaata Haaraa Uumi",
    plannerTab = "Karoora Qo'annaa",
    analyticsTab = "Xiinxala",
    dailyFilter = "Guyyaa",
    weeklyFilter = "Torban",
    addStudyPlan = "Karoora Dabali",
    aiSuggestPlan = "Karoora AI",
    sessionTitleLabel = "Mata-duree Qo'annaa",
    scheduledTimeLabel = "Sa'aatii (fkf. 18:00)",
    durationMinLabel = "Turtii (daqiiqaa)",
    dailyRecurringLabel = "Guyyaa hunda irra deebi'i",
    saveBtn = "Olkaa'i",
    cancelBtn = "Dhiisi",
    deleteBtn = "Haqi",
    emptyPlannerTip = "Karoorri kee duwwaa dha. Karoora dabali ykn AI akka siif uumu godhi!",
    analyticsOverview = "Xiinxala Barnootaa",
    subjectMastery = "Dandeettii Gosa Barnootaa",
    recentQuizHistory = "Seenaa Qormaataa",
    emptyAnalyticsTip = "Xiinxala barnootaa argachuuf qormaata AI jalqabaa xumuri!",
    leaderboardTitle = "Sadarkaa Dorgomtootaa",
    globalTab = "Addunyaa",
    weeklyTab = "Torban",
    monthlyTab = "Ji'a",
    emptyLeaderboardTip = "Sadarkaa EthioGenius irratti mul'achuuf qormaata xumuri!",
    profileTitle = "Eenyummaa Barataa",
    editProfile = "Odeeffannoo Sirreessi",
    changePhoto = "Suuraa Filadhu",
    achievementsTitle = "Badhaasota",
    unlockedLabel = "Baname",
    lockedLabel = "Cufame",
    languageSetting = "Afaan Appii fi AI",
    themeSetting = "Bifa Mul'ataa",
    themeDark = "Dukkana Navy",
    themeLight = "Ifa",
    themeSystem = "Sirna Bilbilaa",
    notificationsTitle = "Beeksisa Qo'annaa",
    studyRemindersLabel = "Yaadachiisa Qo'annaa Guyyaa",
    reminderTimeLabel = "Sa'aatii Yaadachiisaa",
    testNotificationBtn = "Beeksisa Yaalii Ergi",
    notificationSentMsg = "Beeksisni yaadachiisaa ergameera!",
    signOutBtn = "Ba'i",
    retryBtn = "Irra Deebi'i",
    loadingLabel = "Fe'aa jira...",
    gradeWord = "Kutaa",
    minutesShort = "daq",
    trueWord = "Dhugaa",
    falseWord = "Soba",
    subjectName = {
        when (it) {
            Subject.BIOLOGY -> "Baayoloojii"
            Subject.CHEMISTRY -> "Keemistirii"
            Subject.PHYSICS -> "Fiiziksii"
            Subject.MATHEMATICS -> "Herrega"
            Subject.ENGLISH -> "Ingiliffa"
            Subject.ICT -> "ICT"
            Subject.HISTORY -> "Seenaa"
            Subject.GEOGRAPHY -> "Ji'oogiraafii"
            Subject.ECONOMICS -> "Ikoonoomiksii"
        }
    },
    difficultyName = {
        when (it) {
            Difficulty.EASY -> "Salphaa"
            Difficulty.MEDIUM -> "Giddugaleessa"
            Difficulty.HARD -> "Cimaa"
            Difficulty.VERY_HARD -> "Baay'ee Cimaa"
        }
    },
    questionTypeName = {
        when (it) {
            QuestionType.MULTIPLE_CHOICE -> "Filannoo"
            QuestionType.TRUE_FALSE -> "Dhugaa / Soba"
            QuestionType.MIXED -> "Makaa"
        }
    },
    dayName = {
        when (it) {
            DayOfWeekKey.MON -> "Wix"
            DayOfWeekKey.TUE -> "Kib"
            DayOfWeekKey.WED -> "Rob"
            DayOfWeekKey.THU -> "Kam"
            DayOfWeekKey.FRI -> "Jim"
            DayOfWeekKey.SAT -> "San"
            DayOfWeekKey.SUN -> "Dil"
        }
    },
    achievementTitle = { code ->
        when (code) {
            "FIRST_QUIZ" -> "Ifa Jalqabaa"
            "QUIZ_MASTER_10" -> "Injifataa Qormaataa"
            "PERFECT_SCORE" -> "Qabxii 100%"
            "STREAK_3" -> "Guyyaa 3 Walitti Fufaa"
            "STREAK_7" -> "Hayyuu Guyyaa 7"
            "AI_EXPLORER" -> "Qorataa AI"
            "PLANNER_PRO" -> "Ogeessa Karooraa"
            "HIGH_XP_1000" -> "Dorgomaa XP 1K"
            else -> code
        }
    },
    achievementDesc = { code ->
        when (code) {
            "FIRST_QUIZ" -> "Qormaata AI jalqabaa kee xumuri"
            "QUIZ_MASTER_10" -> "Qormaata 10 xumuri"
            "PERFECT_SCORE" -> "Qormaata kamiyyuu irratti %100 argadhu"
            "STREAK_3" -> "Guyyaa 3 walitti fufaan qo'adhu"
            "STREAK_7" -> "Guyyaa 7 walitti fufaan qo'adhu"
            "AI_EXPLORER" -> "Ibsa Barsiisaa AI olkaa'i"
            "PLANNER_PRO" -> "Karoora qo'annaa tokko xumuri"
            "HIGH_XP_1000" -> "XP 1,000 walitti qabadhu"
            else -> ""
        }
    }
)

private fun amharicStrings() = LocalizedStrings(
    appTitle = "ETHIOGENIUS",
    appSubtitle = "AI ስማርት መማሪያ • ከ9–12ኛ ክፍል",
    developerCredit = "በዘሪሁን አለማየሁ",
    navHome = "መነሻ",
    navTutor = "AI አስተማሪ",
    navQuiz = "ፈተና",
    navPlanner = "እቅድ",
    navRank = "ደረጃ",
    navProfile = "መገለጫ",
    onboardingSlide1Title = "የግል Gemini AI አስተማሪዎ",
    onboardingSlide1Body = "ባዮሎጂ፣ ኬሚስትሪ፣ ፊዚክስ፣ ሂሳብ እና ሌሎችንም በአፋን ኦሮሞ፣ በእንግሊዝኛ ወይም በአማርኛ ይማሩ።",
    onboardingSlide2Title = "ከ9–12ኛ ክፍል ዘመናዊ ፈተናዎች",
    onboardingSlide2Body = "ከምዕራፍ 1–10 ብጁ ፈተናዎችን ያዘጋጁ፣ ፈጣን ውጤት፣ ዝርዝር ማብራሪያ እና XP ያግኙ።",
    onboardingSlide3Title = "ያቅዱ፣ ይከታተሉ፣ ይወዳደሩ",
    onboardingSlide3Body = "የዕለት እና የሳምንት የጥናት መርሃ ግብር ያውጡ፣ እድገትዎን ይከታተሉ እና በደረጃ ሰንጠረዥ ይውጡ።",
    chooseLanguage = "ቋንቋ ይምረጡ",
    next = "ቀጣይ",
    skip = "ዝለል",
    getStarted = "ይጀምሩ",
    signInTitle = "ወደ EthioGenius እንኳን በደህና መጡ",
    signInSubtitle = "ፈተናዎችዎን፣ የAI ማስታወሻዎችን፣ የጥናት እቅድዎን እና ደረጃዎን ለማስቀመጥ በGoogle ይግቡ።",
    signInWithGoogle = "በGoogle ይግቡ",
    signingIn = "በመግባት ላይ...",
    registrationTitle = "የተማሪ መረጃ ምዝገባ",
    registrationSubtitle = "ከ9–12ኛ ክፍል ትምህርትዎን እና የAI አስተማሪዎን ያስተካክሉ።",
    fullNameLabel = "ሙሉ ስም",
    gradeLabel = "ክፍል ይምረጡ",
    schoolLabel = "የትምህርት ቤት ስም (አማራጭ)",
    regionLabel = "ክልል / ከተማ (አማራጭ)",
    dailyGoalLabel = "የዕለት የጥናት ግብ",
    chooseAvatar = "ምልክት ይምረጡ",
    completeRegistration = "መማር ይጀምሩ",
    welcomeBack = "እንኳን ደህና መጡ፣",
    levelLabel = "ደረጃ",
    xpLabel = "XP",
    streakDays = "ተከታታይ ቀናት",
    dailyGoalProgress = "የዕለት ግብ",
    subjectsTitle = "የ9–12ኛ ክፍል ትምህርቶች",
    askAiNow = "Gemini AI ይጠይቁ",
    askAiCardTitle = "ብልህ የAI መማሪያ ረዳት",
    askAiCardDesc = "ማንኛውንም ጥያቄ ይጠይቁ፣ የመጽሐፍ ፎቶ ያያይዙ ወይም ከምዕራፍ 1–10 ይማሩ።",
    todayPlanTitle = "የዛሬ የጥናት እቅድ",
    noStudyPlanToday = "ለዛሬ የታቀደ ጥናት የለም። ለመጨመር እቅድን ይንኩ!",
    recentAccuracy = "አማካይ ውጤት",
    quizzesDone = "የተሰሩ ፈተናዎች",
    aiTutorTitle = "Gemini AI አስተማሪ",
    aiTutorSubtitle = "የስርዓተ ትምህርት ባለሙያ • 9–12ኛ ክፍል",
    askPlaceholder = "ጥያቄ ወይም ርዕስ ይጻፉ...",
    attachPhoto = "የጥያቄ ፎቶ ያያይዙ",
    photoAttached = "ፎቶ ተያይዟል",
    removePhoto = "አስወግድ",
    send = "ላክ",
    savedAnswers = "የተቀመጡ ማስታወሻዎች",
    saveAnswer = "አስቀምጥ",
    savedSuccess = "ወደ ማስታወሻዎ ተቀምጧል",
    noSavedAnswers = "እስካሁን የተቀመጠ የAI ማብራሪያ የለም።",
    clearChat = "አዲስ ውይይት",
    promptExplainUnit = "ዋና ሀሳቦችን አብራራ",
    promptStepByStep = "በደረጃ አስላ",
    promptExamTips = "የብሔራዊ ፈተና ምክር",
    promptRealLife = "የኢትዮጵያ ምሳሌ",
    promptSummarize = "አጭር ማጠቃለያ",
    quizGeneratorTitle = "የAI ፈተና አዘጋጅ",
    selectGrade = "ክፍል",
    selectSubject = "ትምህርት",
    selectUnit = "ምዕራፍ",
    unitPrefix = "ምዕራፍ",
    questionCountLabel = "የጥያቄ ብዛት",
    selectDifficulty = "የክብደት ደረጃ",
    selectQuestionType = "የጥያቄ አይነት",
    generateQuizBtn = "AI ፈተና አዘጋጅ",
    generatingQuizMsg = "Gemini AI ፈተናዎን እያዘጋጀ ነው...",
    questionProgress = "ጥያቄ",
    previous = "ቀዳሚ",
    submitQuiz = "ፈተናውን ጨርስ",
    quizComplete = "ፈተናው ተጠናቋል!",
    scoreLabel = "ውጤት",
    accuracyLabel = "ትክክለኛነት",
    timeTakenLabel = "ጊዜ",
    detailedReview = "ዝርዝር ማብራሪያዎች",
    yourAnswer = "የእርስዎ መልስ",
    correctAnswer = "ትክክለኛ መልስ",
    explanationLabel = "ማብራሪያ",
    newQuizBtn = "አዲስ ፈተና ስራ",
    plannerTab = "የጥናት እቅድ",
    analyticsTab = "ትንታኔ",
    dailyFilter = "ዕለታዊ",
    weeklyFilter = "ሳምንታዊ",
    addStudyPlan = "እቅድ ጨምር",
    aiSuggestPlan = "AI እቅድ",
    sessionTitleLabel = "የጥናት ርዕስ",
    scheduledTimeLabel = "ሰዓት (ለምሳሌ 18:00)",
    durationMinLabel = "ቆይታ (ደቂቃ)",
    dailyRecurringLabel = "በየቀኑ ይደገም",
    saveBtn = "አስቀምጥ",
    cancelBtn = "ሰርዝ",
    deleteBtn = "አጥፋ",
    emptyPlannerTip = "የጥናት እቅድዎ ባዶ ነው። አዲስ እቅድ ይጨምሩ ወይም በAI ያዘጋጁ!",
    analyticsOverview = "የመማር ትንታኔ",
    subjectMastery = "የትምህርት ብቃት",
    recentQuizHistory = "የፈተና ታሪክ",
    emptyAnalyticsTip = "ትንታኔዎችን ለማየት የመጀመሪያውን የAI ፈተና ይጨርሱ!",
    leaderboardTitle = "የደረጃ ሰንጠረዥ",
    globalTab = "ዓለም አቀፍ",
    weeklyTab = "ሳምንታዊ",
    monthlyTab = "ወርሃዊ",
    emptyLeaderboardTip = "በደረጃ ሰንጠረዥ ላይ ለመታየት ፈተናዎችን ይስሩ!",
    profileTitle = "የተማሪ መገለጫ",
    editProfile = "መረጃ አስተካክል",
    changePhoto = "ፎቶ ምረጥ",
    achievementsTitle = "ሽልማቶች",
    unlockedLabel = "ተከፍቷል",
    lockedLabel = "ተቆልፏል",
    languageSetting = "የመተግበሪያ እና AI ቋንቋ",
    themeSetting = "ገጽታ (Theme)",
    themeDark = "ጥቁር ሰማያዊ",
    themeLight = "ብሩህ",
    themeSystem = "ሲስተም",
    notificationsTitle = "የጥናት ማሳወቂያዎች",
    studyRemindersLabel = "ዕለታዊ የጥናት ማስታወሻ",
    reminderTimeLabel = "የማስታወሻ ሰዓት",
    testNotificationBtn = "የሙከራ ማሳወቂያ ላክ",
    notificationSentMsg = "የጥናት ማሳወቂያ ተልኳል!",
    signOutBtn = "ውጣ",
    retryBtn = "እንደገና ሞክር",
    loadingLabel = "በመጫን ላይ...",
    gradeWord = "ክፍል",
    minutesShort = "ደቂቃ",
    trueWord = "እውነት",
    falseWord = "ሐሰት",
    subjectName = {
        when (it) {
            Subject.BIOLOGY -> "ባዮሎጂ"
            Subject.CHEMISTRY -> "ኬሚስትሪ"
            Subject.PHYSICS -> "ፊዚክስ"
            Subject.MATHEMATICS -> "ሂሳብ"
            Subject.ENGLISH -> "እንግሊዝኛ"
            Subject.ICT -> "ICT"
            Subject.HISTORY -> "ታሪክ"
            Subject.GEOGRAPHY -> "ጂኦግራፊ"
            Subject.ECONOMICS -> "ኢኮኖሚክስ"
        }
    },
    difficultyName = {
        when (it) {
            Difficulty.EASY -> "ቀላል"
            Difficulty.MEDIUM -> "መካከለኛ"
            Difficulty.HARD -> "ከባድ"
            Difficulty.VERY_HARD -> "በጣም ከባድ"
        }
    },
    questionTypeName = {
        when (it) {
            QuestionType.MULTIPLE_CHOICE -> "ምርጫ"
            QuestionType.TRUE_FALSE -> "እውነት / ሐሰት"
            QuestionType.MIXED -> "ድብልቅ"
        }
    },
    dayName = {
        when (it) {
            DayOfWeekKey.MON -> "ሰኞ"
            DayOfWeekKey.TUE -> "ማክሰ"
            DayOfWeekKey.WED -> "ረቡዕ"
            DayOfWeekKey.THU -> "ሐሙስ"
            DayOfWeekKey.FRI -> "ዓርብ"
            DayOfWeekKey.SAT -> "ቅዳሜ"
            DayOfWeekKey.SUN -> "እሁድ"
        }
    },
    achievementTitle = { code ->
        when (code) {
            "FIRST_QUIZ" -> "የመጀመሪያ ብልጭታ"
            "QUIZ_MASTER_10" -> "የፈተና ሻምፒዮን"
            "PERFECT_SCORE" -> "100% ሊቅ"
            "STREAK_3" -> "የ3 ቀን ተከታታይ"
            "STREAK_7" -> "የ7 ቀን ምሁር"
            "AI_EXPLORER" -> "የAI ተመራማሪ"
            "PLANNER_PRO" -> "የእቅድ ባለሙያ"
            "HIGH_XP_1000" -> "የ1K XP ኮከብ"
            else -> code
        }
    },
    achievementDesc = { code ->
        when (code) {
            "FIRST_QUIZ" -> "የመጀመሪያውን የAI ፈተና ይጨርሱ"
            "QUIZ_MASTER_10" -> "10 ፈተናዎችን ይጨርሱ"
            "PERFECT_SCORE" -> "በማንኛውም ፈተና 100% ያግኙ"
            "STREAK_3" -> "ለ3 ተከታታይ ቀናት ያጥኑ"
            "STREAK_7" -> "ለ7 ተከታታይ ቀናት ያጥኑ"
            "AI_EXPLORER" -> "የAI አስተማሪ ማብራሪያ ያስቀምጡ"
            "PLANNER_PRO" -> "የታቀደ የጥናት ክፍለ ጊዜ ይጨርሱ"
            "HIGH_XP_1000" -> "1,000 XP ይሰብስቡ"
            else -> ""
        }
    }
)
