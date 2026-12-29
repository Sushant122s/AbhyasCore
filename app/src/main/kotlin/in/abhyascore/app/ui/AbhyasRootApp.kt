package `in`.abhyascore.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.abhyascore.app.AppContainer
import `in`.abhyascore.app.data.UserPreferences
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.designsystem.*
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Learn : Screen("learn")
    data object Practice : Screen("practice")
    data object Revise : Screen("revise")
    data object More : Screen("more")
    data class ConceptDetail(val conceptId: String) : Screen("concept/$conceptId")
    data class PracticeSession(val mode: PracticeMode) : Screen("practice_session/${mode.name}")
    data object MockSimulator : Screen("mock_sim")
    data object ExamSelector : Screen("exams")
    data object Search : Screen("search")
    data object Analytics : Screen("analytics")
    data object Mistakes : Screen("mistakes")
    data object Weakness : Screen("weakness")
    data object Vault : Screen("vault")
    data object Packs : Screen("packs")
    data object Updates : Screen("updates")
    data object Bookmarks : Screen("bookmarks")
    data object Notes : Screen("notes")
    data object History : Screen("history")
    data object Dispute : Screen("dispute")
    data object Backup : Screen("backup")
    data object Settings : Screen("settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbhyasRootApp(
    container: AppContainer,
    prefs: UserPreferences
) {
    val scope = rememberCoroutineScope()
    val repo = container.studyRepository
    var isSeeding by remember { mutableStateOf(true) }
    var seedError by remember { mutableStateOf<String?>(null) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    val backStack = remember { mutableStateListOf<Screen>() }
    val snackbarHostState = remember { mutableStateOf(SnackbarHostState()) }

    fun navigateTo(screen: Screen, clearStack: Boolean = false) {
        if (clearStack) {
            backStack.clear()
        } else if (currentScreen != screen) {
            backStack.add(currentScreen)
        }
        currentScreen = screen
    }

    fun navigateBack() {
        currentScreen = if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex) else Screen.Home
    }

    fun showMessage(msg: String) {
        scope.launch { snackbarHostState.value.showSnackbar(msg) }
    }

    LaunchedEffect(Unit) {
        isSeeding = true
        repo.ensureDefaultProfile()
        when (val res = container.bundledContentLoader.ensureSeeded()) {
            is AppResult.Success -> seedError = null
            is AppResult.Failure -> seedError = res.error.message
        }
        isSeeding = false
    }

    val strings = remember(prefs.language) { AppStrings.forLanguage(prefs.language) }
    val exams by repo.observeExams().collectAsState(initial = emptyList())
    val concepts by repo.observeConceptsForExam(prefs.activeExamId).collectAsState(initial = emptyList())
    val questions by repo.observeQuestionsForExam(prefs.activeExamId).collectAsState(initial = emptyList())
    val progressList by repo.observeConceptProgress().collectAsState(initial = emptyList())
    val attempts by repo.observeAttempts().collectAsState(initial = emptyList())
    val mistakes by repo.observeMistakes().collectAsState(initial = emptyList())
    val schedules by repo.observeRevisionSchedules().collectAsState(initial = emptyList())
    val bookmarks by repo.observeBookmarks().collectAsState(initial = emptyList())
    val notes by repo.observeNotes().collectAsState(initial = emptyList())
    val cards by repo.observeAllCards().collectAsState(initial = emptyList())
    val packs by repo.observeInstalledPacks().collectAsState(initial = emptyList())
    val testResults by repo.observeTestResults().collectAsState(initial = emptyList())
    val disputes by repo.observeDisputes().collectAsState(initial = emptyList())
    val terminology by repo.observeTerminology().collectAsState(initial = emptyList())

    if (isSeeding) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Initializing offline learning engine...", style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    if (seedError != null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = "Initialization Error",
                body = seedError ?: "Unknown database error",
                actionLabel = "Retry",
                onAction = {
                    scope.launch {
                        isSeeding = true
                        when (val res = container.bundledContentLoader.ensureSeeded()) {
                            is AppResult.Success -> seedError = null
                            is AppResult.Failure -> seedError = res.error.message
                        }
                        isSeeding = false
                    }
                }
            )
        }
        return
    }

    if (!prefs.onboardingComplete) {
        OnboardingScreen(
            exams = exams,
            initialLanguage = prefs.language,
            initialExamId = prefs.activeExamId,
            onFinish = { lang, examId ->
                scope.launch { container.preferencesStore.completeOnboarding(lang, examId) }
            }
        )
        return
    }

    val isTopLevel = currentScreen in setOf(Screen.Home, Screen.Learn, Screen.Practice, Screen.Revise, Screen.More)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState.value) },
        topBar = {
            if (!isTopLevel) {
                TopAppBar(
                    title = { Text(screenTitle(currentScreen)) },
                    navigationIcon = {
                        IconButton(onClick = ::navigateBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (isTopLevel) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentScreen == Screen.Home,
                        onClick = { navigateTo(Screen.Home, clearStack = true) },
                        icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Learn,
                        onClick = { navigateTo(Screen.Learn, clearStack = true) },
                        icon = { Icon(Icons.Outlined.MenuBook, contentDescription = null) },
                        label = { Text("Learn") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Practice,
                        onClick = { navigateTo(Screen.Practice, clearStack = true) },
                        icon = { Icon(Icons.Outlined.Quiz, contentDescription = null) },
                        label = { Text("Practice") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Revise,
                        onClick = { navigateTo(Screen.Revise, clearStack = true) },
                        icon = { Icon(Icons.Outlined.Replay, contentDescription = null) },
                        label = { Text("Revise") }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.More,
                        onClick = { navigateTo(Screen.More, clearStack = true) },
                        icon = { Icon(Icons.Outlined.GridView, contentDescription = null) },
                        label = { Text("More") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                Screen.Home -> HomeScreen(
                    strings = strings,
                    activeExam = exams.firstOrNull { it.examId == prefs.activeExamId },
                    conceptsCount = concepts.size,
                    questionsCount = questions.size,
                    attempts = attempts,
                    dueRevisionsCount = schedules.count { it.dueAt <= System.currentTimeMillis() },
                    weakCount = progressList.count { it.masteryScore in 0.1..64.9 },
                    onNavigate = { navigateTo(it) }
                )
                Screen.Learn -> LearnHubScreen(
                    strings = strings,
                    language = prefs.language,
                    concepts = concepts,
                    progressList = progressList,
                    onOpenConcept = { navigateTo(Screen.ConceptDetail(it)) },
                    onOpenExams = { navigateTo(Screen.ExamSelector) }
                )
                is Screen.ConceptDetail -> ConceptDetailScreen(
                    conceptId = screen.conceptId,
                    language = prefs.language,
                    textScalePct = prefs.readingTextScalePct,
                    quizSize = prefs.microQuizSize,
                    repo = repo,
                    onOpenConcept = { navigateTo(Screen.ConceptDetail(it)) },
                    onMessage = ::showMessage,
                    onReportIssue = { navigateTo(Screen.Dispute) }
                )
                Screen.Practice -> PracticeHubScreen(
                    strings = strings,
                    questionsCount = questions.size,
                    bookmarksCount = bookmarks.count { it.targetType == "QUESTION" },
                    mistakesCount = mistakes.count { !it.resolved },
                    onSelectMode = { navigateTo(Screen.PracticeSession(it)) },
                    onOpenMock = { navigateTo(Screen.MockSimulator) }
                )
                is Screen.PracticeSession -> PracticeSessionScreen(
                    mode = screen.mode,
                    examId = prefs.activeExamId,
                    language = prefs.language,
                    repo = repo,
                    onExit = ::navigateBack,
                    onMessage = ::showMessage,
                    onReport = { navigateTo(Screen.Dispute) }
                )
                Screen.Revise -> RevisionCentreScreen(
                    strings = strings,
                    schedules = schedules,
                    concepts = concepts,
                    repo = repo,
                    onOpenConcept = { navigateTo(Screen.ConceptDetail(it)) },
                    onOpenVault = { navigateTo(Screen.Vault) },
                    onOpenMistakes = { navigateTo(Screen.Mistakes) },
                    onMessage = ::showMessage
                )
                Screen.MockSimulator -> MockSimulatorScreen(
                    exam = exams.firstOrNull { it.examId == prefs.activeExamId },
                    repo = repo,
                    onExit = ::navigateBack,
                    onMessage = ::showMessage
                )
                Screen.More -> MoreHubScreen(
                    strings = strings,
                    onNavigate = { navigateTo(it) }
                )
                Screen.ExamSelector -> ExamSelectorScreen(
                    exams = exams,
                    activeExamId = prefs.activeExamId,
                    onSelect = { examId ->
                        scope.launch {
                            container.preferencesStore.setActiveExam(examId)
                            showMessage("Switched exam configuration")
                            navigateBack()
                        }
                    }
                )
                Screen.Search -> SearchScreen(
                    strings = strings,
                    repo = repo,
                    terminology = terminology,
                    onOpenConcept = { navigateTo(Screen.ConceptDetail(it)) }
                )
                Screen.Analytics -> AnalyticsScreen(
                    concepts = concepts,
                    questions = questions,
                    progressList = progressList,
                    attempts = attempts,
                    testResults = testResults
                )
                Screen.Mistakes -> MistakesScreen(
                    mistakes = mistakes,
                    onReplay = { navigateTo(Screen.PracticeSession(PracticeMode.INCORRECT_REPLAY)) }
                )
                Screen.Weakness -> WeaknessScreen(
                    concepts = concepts,
                    progressList = progressList,
                    onOpenConcept = { navigateTo(Screen.ConceptDetail(it)) },
                    onPracticeWeak = { navigateTo(Screen.PracticeSession(PracticeMode.WEAK_CONCEPT)) }
                )
                Screen.Vault -> VaultScreen(cards = cards, concepts = concepts)
                Screen.Packs -> PackManagerScreen(packs = packs)
                Screen.Updates -> UpdateCentreScreen(
                    packs = packs,
                    hasTrustedKey = false,
                    onCheckContent = { showMessage("Offline build: live remote manifest URL & signing key not yet configured.") },
                    onCheckApp = { showMessage("Current build: 0.1.0-alpha (debug/sideload track). No remote release URL configured.") }
                )
                Screen.Bookmarks -> BookmarksScreen(
                    bookmarks = bookmarks,
                    concepts = concepts,
                    onOpenConcept = { navigateTo(Screen.ConceptDetail(it)) }
                )
                Screen.Notes -> NotesScreen(
                    notes = notes,
                    concepts = concepts,
                    onDelete = { id -> scope.launch { repo.deleteNote(id); showMessage("Note deleted") } }
                )
                Screen.History -> HistoryScreen(attempts = attempts, testResults = testResults)
                Screen.Dispute -> DisputeScreen(
                    disputes = disputes,
                    onSubmit = { type, targetId, desc ->
                        scope.launch {
                            repo.submitDispute("QUESTION", targetId, type, desc)
                            showMessage("Issue queued offline for review")
                        }
                    }
                )
                Screen.Backup -> BackupScreen(
                    repo = repo,
                    onMessage = ::showMessage
                )
                Screen.Settings -> SettingsScreen(
                    prefs = prefs,
                    onLanguage = { lang -> scope.launch { container.preferencesStore.setLanguage(lang) } },
                    onDarkMode = { en -> scope.launch { container.preferencesStore.setDarkMode(en) } },
                    onWifiOnly = { en -> scope.launch { container.preferencesStore.setWifiOnlyDownloads(en) } },
                    onTextScale = { pct -> scope.launch { container.preferencesStore.setTextScalePct(pct) } },
                    onQuizSize = { sz -> scope.launch { container.preferencesStore.setMicroQuizSize(sz) } },
                    onClearData = { scope.launch { repo.clearAllStudentData(); showMessage("All local student data cleared") } }
                )
            }
        }
    }
}

private fun screenTitle(screen: Screen): String = when (screen) {
    is Screen.ConceptDetail -> "Concept Learning"
    is Screen.PracticeSession -> screen.mode.label
    Screen.MockSimulator -> "Exam Simulator"
    Screen.ExamSelector -> "Exam Registry"
    Screen.Search -> "Offline Search"
    Screen.Analytics -> "Study Analytics"
    Screen.Mistakes -> "Mistake Analysis"
    Screen.Weakness -> "Weakness Dashboard"
    Screen.Vault -> "Flashcards & Formula Vault"
    Screen.Packs -> "Content Pack Manager"
    Screen.Updates -> "Update Centre"
    Screen.Bookmarks -> "Bookmarks"
    Screen.Notes -> "Personal Notes"
    Screen.History -> "Study History"
    Screen.Dispute -> "Report Content Issue"
    Screen.Backup -> "Backup & Restore"
    Screen.Settings -> "Settings"
    else -> "AbhyasCore"
}
