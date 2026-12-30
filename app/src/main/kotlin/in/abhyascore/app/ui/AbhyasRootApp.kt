package `in`.abhyascore.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.abhyascore.app.AppContainer
import `in`.abhyascore.app.BuildConfig
import `in`.abhyascore.app.data.UserPreferences
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.designsystem.*
import `in`.abhyascore.domain.engines.AdaptiveConceptSnapshot
import `in`.abhyascore.domain.engines.AdaptiveRecommendationEngine
import `in`.abhyascore.domain.engines.StudyPlanActionType
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Learn : Screen("learn")
    data object Practice : Screen("practice")
    data object Revise : Screen("revise")
    data object Profile : Screen("profile")
    data class SubjectDetail(val subjectId: String) : Screen("subject/$subjectId")
    data class ChapterDetail(val chapterId: String) : Screen("chapter/$chapterId")
    data class ConceptDetail(val conceptId: String) : Screen("concept/$conceptId")
    data class PracticeSession(val mode: PracticeMode, val chapterId: String? = null) : Screen("practice_session/${mode.name}/${chapterId ?: "all"}")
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
    data class Dispute(val prefillId: String = "") : Screen("dispute/$prefillId")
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
    val snackbarHostState = remember { SnackbarHostState() }
    var prerequisitesMap by remember { mutableStateOf<Map<String, List<String>>>(emptyMap()) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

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
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    LaunchedEffect(Unit) {
        isSeeding = true
        repo.ensureDefaultProfile()
        when (val res = container.bundledContentLoader.ensureSeeded()) {
            is AppResult.Success -> {
                seedError = null
                prerequisitesMap = repo.getAllPrerequisitesMap()
            }
            is AppResult.Failure -> seedError = res.error.message
        }
        nowMillis = System.currentTimeMillis()
        isSeeding = false
    }

    LaunchedEffect(currentScreen) {
        nowMillis = System.currentTimeMillis()
    }

    val strings = remember(prefs.language) { AppStrings.forLanguage(prefs.language) }
    val exams by repo.observeExams().collectAsState(initial = emptyList())
    val subjects by repo.observeSubjects(prefs.activeExamId).collectAsState(initial = emptyList())
    val allChapters by repo.observeAllChapters().collectAsState(initial = emptyList())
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
    val downloadTasks by repo.observeDownloadTasks().collectAsState(initial = emptyList())
    val updateHistory by repo.observeUpdateHistory().collectAsState(initial = emptyList())

    val subjectIds = remember(subjects) { subjects.map { it.subjectId }.toSet() }
    val chaptersForExam = remember(allChapters, subjectIds) { allChapters.filter { it.subjectId in subjectIds } }
    val progressById = remember(progressList) { progressList.associateBy { it.conceptId } }
    val attemptedConceptIds = remember(attempts) { attempts.map { it.conceptId }.toSet() }

    val dueRevisionsCount = remember(schedules, nowMillis) { schedules.count { it.dueAt <= nowMillis } }
    val unresolvedMistakesCount = remember(mistakes) { mistakes.count { !it.resolved } }

    val adaptivePlan = remember(
        concepts, progressById, attemptedConceptIds, prerequisitesMap, dueRevisionsCount,
        unresolvedMistakesCount, prefs.lastOpenedConceptId, prefs.dailyStudyMinutes, prefs.adaptiveFeedback
    ) {
        val snapshots = concepts.map { c ->
            val p = progressById[c.conceptId]
            val (cTitle, _) = localizedText(prefs.language, c.titleEn, c.titleHi, c.titleHinglish)
            AdaptiveConceptSnapshot(
                conceptId = c.conceptId,
                title = cTitle,
                subjectId = c.subjectId,
                chapterId = c.chapterId,
                difficultyLevel = c.difficultyLevel,
                estimatedMinutes = AdaptiveRecommendationEngine.estimateConceptMinutes(c.detailedExplanation.length, c.difficultyLevel),
                isRead = p?.isRead == true,
                masteryScore = p?.masteryScore ?: 0.0,
                repeatedMistakeCount = p?.repeatedMistakeCount ?: 0,
                unseenAccuracyPct = p?.unseenAccuracyPct ?: 0.0,
                hasAttempts = c.conceptId in attemptedConceptIds,
                prerequisiteIds = prerequisitesMap[c.conceptId].orEmpty()
            )
        }
        AdaptiveRecommendationEngine.buildDailyPlan(
            concepts = snapshots,
            dueRevisionCount = dueRevisionsCount,
            unresolvedMistakeCount = unresolvedMistakesCount,
            lastOpenedConceptId = prefs.lastOpenedConceptId,
            dailyTargetMinutes = prefs.dailyStudyMinutes,
            feedback = prefs.adaptiveFeedback
        )
    }

    if (isSeeding) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Preparing your offline study space...", style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    if (seedError != null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            GuidedEmptyState(
                title = "Could not load offline pack",
                body = seedError ?: "Please try again.",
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
            initialDailyMinutes = prefs.dailyStudyMinutes,
            onFinish = { lang, examId, dailyMin ->
                scope.launch { container.preferencesStore.completeOnboarding(lang, examId, dailyMin) }
            }
        )
        return
    }

    val isTopLevel = currentScreen in setOf(Screen.Home, Screen.Learn, Screen.Practice, Screen.Revise, Screen.Profile)

    BackHandler(enabled = !isTopLevel || backStack.isNotEmpty()) {
        navigateBack()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!isTopLevel) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    title = {
                        Text(
                            screenTitle(currentScreen, strings),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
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
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentScreen == Screen.Home,
                        onClick = { navigateTo(Screen.Home, clearStack = true) },
                        icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                        label = { Text(strings.navHome, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Learn,
                        onClick = { navigateTo(Screen.Learn, clearStack = true) },
                        icon = { Icon(Icons.Outlined.MenuBook, contentDescription = null) },
                        label = { Text(strings.navLearn, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Practice,
                        onClick = { navigateTo(Screen.Practice, clearStack = true) },
                        icon = { Icon(Icons.Outlined.Quiz, contentDescription = null) },
                        label = { Text(strings.navPractice, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Revise,
                        onClick = { navigateTo(Screen.Revise, clearStack = true) },
                        icon = {
                            if (dueRevisionsCount > 0) {
                                BadgedBox(badge = { Badge { Text("$dueRevisionsCount") } }) {
                                    Icon(Icons.Outlined.Replay, contentDescription = null)
                                }
                            } else {
                                Icon(Icons.Outlined.Replay, contentDescription = null)
                            }
                        },
                        label = { Text(strings.navRevise, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Profile,
                        onClick = { navigateTo(Screen.Profile, clearStack = true) },
                        icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        label = { Text(strings.navProfile, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (val screen = currentScreen) {
                Screen.Home -> HomeScreen(
                    strings = strings,
                    activeExam = exams.firstOrNull { it.examId == prefs.activeExamId },
                    plan = adaptivePlan,
                    conceptsCount = concepts.size,
                    completedConceptsCount = concepts.count { progressById[it.conceptId]?.isRead == true },
                    dueRevisionsCount = dueRevisionsCount,
                    attempts = attempts,
                    onOpenExamSelector = { navigateTo(Screen.ExamSelector) },
                    onOpenSearch = { navigateTo(Screen.Search) },
                    onOpenConcept = { cid ->
                        scope.launch { container.preferencesStore.setLastOpenedConcept(cid) }
                        navigateTo(Screen.ConceptDetail(cid))
                    },
                    onOpenLearn = { navigateTo(Screen.Learn, clearStack = true) },
                    onOpenRevision = { navigateTo(Screen.Revise, clearStack = true) },
                    onPlanTaskClick = { task ->
                        when (task.actionType) {
                            StudyPlanActionType.REVISE_DUE -> navigateTo(Screen.Revise, clearStack = true)
                            StudyPlanActionType.REVIEW_MISTAKES -> navigateTo(Screen.Mistakes)
                            StudyPlanActionType.PRACTICE_WEAK -> navigateTo(Screen.PracticeSession(PracticeMode.WEAK_CONCEPT))
                            StudyPlanActionType.PRACTICE_UNSEEN -> navigateTo(Screen.PracticeSession(PracticeMode.UNSEEN_ONLY))
                            StudyPlanActionType.CONTINUE_CONCEPT,
                            StudyPlanActionType.START_FOUNDATION -> {
                                scope.launch { container.preferencesStore.setLastOpenedConcept(task.targetId) }
                                navigateTo(Screen.ConceptDetail(task.targetId))
                            }
                        }
                    }
                )
                Screen.Learn -> LearnHubScreen(
                    strings = strings,
                    language = prefs.language,
                    activeExam = exams.firstOrNull { it.examId == prefs.activeExamId },
                    subjects = subjects,
                    chapters = chaptersForExam,
                    concepts = concepts,
                    progressById = progressById,
                    onOpenSubject = { navigateTo(Screen.SubjectDetail(it)) },
                    onOpenExams = { navigateTo(Screen.ExamSelector) },
                    onOpenSearch = { navigateTo(Screen.Search) }
                )
                is Screen.SubjectDetail -> {
                    val subject = subjects.firstOrNull { it.subjectId == screen.subjectId }
                    val subChapters = chaptersForExam.filter { it.subjectId == screen.subjectId }
                    SubjectDetailScreen(
                        subject = subject,
                        language = prefs.language,
                        chapters = subChapters,
                        concepts = concepts.filter { it.subjectId == screen.subjectId },
                        progressById = progressById,
                        onOpenChapter = { navigateTo(Screen.ChapterDetail(it)) },
                        onPracticeChapter = { chId -> navigateTo(Screen.PracticeSession(PracticeMode.CHAPTER_WISE, chId)) }
                    )
                }
                is Screen.ChapterDetail -> {
                    val chapter = chaptersForExam.firstOrNull { it.chapterId == screen.chapterId }
                    ChapterDetailScreen(
                        chapter = chapter,
                        language = prefs.language,
                        concepts = concepts.filter { it.chapterId == screen.chapterId },
                        progressById = progressById,
                        onOpenConcept = { cid ->
                            scope.launch { container.preferencesStore.setLastOpenedConcept(cid) }
                            navigateTo(Screen.ConceptDetail(cid))
                        },
                        onPracticeChapter = {
                            navigateTo(Screen.PracticeSession(PracticeMode.CHAPTER_WISE, screen.chapterId))
                        }
                    )
                }
                is Screen.ConceptDetail -> {
                    val sameChapter = concepts.filter { it.chapterId == concepts.firstOrNull { c -> c.conceptId == screen.conceptId }?.chapterId }
                    val curIdx = sameChapter.indexOfFirst { it.conceptId == screen.conceptId }
                    val nextConceptId = if (curIdx in 0 until sameChapter.lastIndex) sameChapter[curIdx + 1].conceptId else null
                    ConceptDetailScreen(
                        conceptId = screen.conceptId,
                        language = prefs.language,
                        textScalePct = prefs.readingTextScalePct,
                        quizSize = prefs.microQuizSize,
                        feedback = prefs.adaptiveFeedback,
                        repo = repo,
                        nextConceptId = nextConceptId,
                        onToggleFeedback = { kind ->
                            scope.launch {
                                container.preferencesStore.toggleConceptFeedback(screen.conceptId, kind)
                                val label = when (kind) {
                                    "CONFUSING" -> "Noted — we'll prioritise basics in your plan."
                                    "SIMPLER" -> "Switched to simpler step-by-step view."
                                    "MORE_EXAMPLES" -> "Showing extra worked hint."
                                    "TOO_HARD" -> "Saved — study plan difficulty lowered."
                                    "TOO_EASY" -> "Saved — we'll include tougher patterns."
                                    else -> "Feedback saved offline."
                                }
                                showMessage(label)
                            }
                        },
                        onOpenConcept = { cid ->
                            scope.launch { container.preferencesStore.setLastOpenedConcept(cid) }
                            navigateTo(Screen.ConceptDetail(cid))
                        },
                        onMessage = ::showMessage,
                        onReportIssue = { navigateTo(Screen.Dispute(screen.conceptId)) }
                    )
                }
                Screen.Practice -> PracticeHubScreen(
                    strings = strings,
                    questionsCount = questions.size,
                    chapters = chaptersForExam,
                    language = prefs.language,
                    bookmarksCount = bookmarks.count { it.targetType == "QUESTION" },
                    mistakesCount = unresolvedMistakesCount,
                    difficultyGuidance = adaptivePlan.difficultyGuidance,
                    onSelectMode = { mode, chId -> navigateTo(Screen.PracticeSession(mode, chId)) },
                    onOpenMock = { navigateTo(Screen.MockSimulator) },
                    onOpenExams = { navigateTo(Screen.ExamSelector) }
                )
                is Screen.PracticeSession -> PracticeSessionScreen(
                    mode = screen.mode,
                    chapterId = screen.chapterId,
                    examId = prefs.activeExamId,
                    language = prefs.language,
                    repo = repo,
                    onExit = ::navigateBack,
                    onMessage = ::showMessage,
                    onReport = { qid -> navigateTo(Screen.Dispute(qid)) }
                )
                Screen.Revise -> RevisionCentreScreen(
                    strings = strings,
                    schedules = schedules,
                    concepts = concepts,
                    nowMillis = nowMillis,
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
                    onReviewMistakes = { navigateTo(Screen.PracticeSession(PracticeMode.INCORRECT_REPLAY)) },
                    onMessage = ::showMessage
                )
                Screen.Profile -> ProfileHubScreen(
                    strings = strings,
                    activeExam = exams.firstOrNull { it.examId == prefs.activeExamId },
                    prefs = prefs,
                    onDailyMinutes = { min ->
                        scope.launch {
                            container.preferencesStore.setDailyStudyMinutes(min)
                            showMessage("Daily target updated to $min min")
                        }
                    },
                    onNavigate = { navigateTo(it) }
                )
                Screen.ExamSelector -> ExamSelectorScreen(
                    exams = exams,
                    activeExamId = prefs.activeExamId,
                    onSelect = { examId ->
                        scope.launch {
                            container.preferencesStore.setActiveExam(examId)
                            showMessage("Switched exam")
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
                    subjects = subjects,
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
                    downloadTasks = downloadTasks,
                    updateHistory = updateHistory,
                    appVersionName = BuildConfig.VERSION_NAME,
                    appVersionCode = BuildConfig.VERSION_CODE,
                    hasTrustedKey = container.hasTrustedOtaKey,
                    contentUrlConfigured = container.contentCatalogManifestUrl.isNotBlank(),
                    appUrlConfigured = container.appReleaseManifestUrl.isNotBlank(),
                    onCheckContent = {
                        scope.launch {
                            val res = container.contentManifestClient.fetchAndVerifyCatalog(
                                manifestUrl = container.contentCatalogManifestUrl,
                                appVersionCode = BuildConfig.VERSION_CODE,
                                supportedSchemaVersion = 1,
                                installedVersions = packs.associate { it.packId to it.versionCode },
                                nowEpochMillis = System.currentTimeMillis()
                            )
                            when (res) {
                                is AppResult.Success -> showMessage("Catalog verified: ${res.data.packs.size} pack(s) available.")
                                is AppResult.Failure -> showMessage(res.error.message)
                            }
                        }
                    },
                    onCheckApp = {
                        scope.launch {
                            val res = container.appReleaseClient.fetchReleaseInfo(container.appReleaseManifestUrl)
                            when (res) {
                                is AppResult.Success -> {
                                    val info = res.data
                                    if (container.appReleaseClient.isUpdateAvailable(BuildConfig.VERSION_CODE, info)) {
                                        showMessage("Update available: ${info.latestVersionName}")
                                    } else {
                                        showMessage("You are on the latest version.")
                                    }
                                }
                                is AppResult.Failure -> showMessage(res.error.message)
                            }
                        }
                    }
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
                is Screen.Dispute -> DisputeScreen(
                    prefillTargetId = screen.prefillId,
                    disputes = disputes,
                    onSubmit = { type, targetId, desc ->
                        scope.launch {
                            val packVer = packs.firstOrNull { it.examId == prefs.activeExamId }?.version
                                ?: packs.firstOrNull()?.version
                                ?: "unknown"
                            repo.submitDispute("ITEM", targetId, type, desc, contentVersion = packVer)
                            showMessage("Report saved offline for review")
                        }
                    }
                )
                Screen.Backup -> BackupScreen(repo = repo, onMessage = ::showMessage)
                Screen.Settings -> SettingsScreen(
                    prefs = prefs,
                    onLanguage = { lang -> scope.launch { container.preferencesStore.setLanguage(lang) } },
                    onDarkMode = { en -> scope.launch { container.preferencesStore.setDarkMode(en) } },
                    onWifiOnly = { en -> scope.launch { container.preferencesStore.setWifiOnlyDownloads(en) } },
                    onTextScale = { pct -> scope.launch { container.preferencesStore.setTextScalePct(pct) } },
                    onQuizSize = { sz -> scope.launch { container.preferencesStore.setMicroQuizSize(sz) } },
                    onDailyMinutes = { min -> scope.launch { container.preferencesStore.setDailyStudyMinutes(min) } },
                    onClearData = { scope.launch { repo.clearAllStudentData(); showMessage("All local student data cleared") } }
                )
            }
        }
    }
}

private fun screenTitle(screen: Screen, strings: LocalizedStrings): String = when (screen) {
    is Screen.SubjectDetail -> strings.navLearn
    is Screen.ChapterDetail -> "Chapter"
    is Screen.ConceptDetail -> "Concept"
    is Screen.PracticeSession -> when (screen.mode) {
        PracticeMode.CHAPTER_WISE -> "Chapter Practice"
        PracticeMode.WEAK_CONCEPT -> "Weak Areas"
        PracticeMode.INCORRECT_REPLAY -> "Mistake Review"
        PracticeMode.UNSEEN_ONLY -> "Unseen Questions"
        PracticeMode.BOOKMARKED -> "Saved Questions"
        PracticeMode.MIXED_TOPIC -> "Mixed Practice"
        else -> "Practice"
    }
    Screen.MockSimulator -> "Timed Exam"
    Screen.ExamSelector -> "Choose Exam"
    Screen.Search -> "Search"
    Screen.Analytics -> "Progress & Analytics"
    Screen.Mistakes -> "Mistake Review"
    Screen.Weakness -> "Weak Concepts"
    Screen.Vault -> "Flashcards & Formulas"
    Screen.Packs -> "Content Downloads"
    Screen.Updates -> "Updates"
    Screen.Bookmarks -> "Bookmarks"
    Screen.Notes -> "My Notes"
    Screen.History -> "History"
    is Screen.Dispute -> "Report an Issue"
    Screen.Backup -> "Backup & Restore"
    Screen.Settings -> "Settings"
    else -> "AbhyasCore"
}
