package `in`.abhyascore.app.ui

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.abhyascore.app.data.ConceptDetailBundle
import `in`.abhyascore.app.data.QuestionWithOptions
import `in`.abhyascore.app.data.StudyRepository
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.core.designsystem.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.Locale

@Composable
fun HomeScreen(
    strings: LocalizedStrings,
    activeExam: ExamEntity?,
    conceptsCount: Int,
    questionsCount: Int,
    attempts: List<AttemptEntity>,
    dueRevisionsCount: Int,
    weakCount: Int,
    onNavigate: (Screen) -> Unit
) {
    val unseenAttempts = attempts.filter { it.isUnseen }
    val unseenAcc = if (unseenAttempts.isNotEmpty()) {
        "${(unseenAttempts.count { it.isCorrect } * 100 / unseenAttempts.size)}%"
    } else "—"

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("AbhyasCore", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    Text(strings.homeGreeting, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OfflineReadyChip(strings.offlineReady)
            }
        }
        item {
            DraftContentBanner(strings.draftBanner)
        }
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().clickable { onNavigate(Screen.ExamSelector) },
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(activeExam?.officialName ?: "Select Exam", style = MaterialTheme.typography.titleMedium)
                        StatusPill(activeExam?.verificationStatus ?: "NEEDS_VERIFICATION")
                    }
                    Text(strings.learnCycleSubtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    if (activeExam?.contentAvailable == false) {
                        Text(
                            "Schema registered; content pack not released yet for this exam.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    } else {
                        Text("$conceptsCount concepts • $questionsCount questions (Draft)", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Unseen Accuracy", unseenAcc, Modifier.weight(1f))
                MetricTile("Due Revisions", "$dueRevisionsCount", Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Total Attempts", "${attempts.size}", Modifier.weight(1f))
                MetricTile("Weak Concepts", "$weakCount", Modifier.weight(1f))
            }
        }
        item { SectionHeader("Core Mastery Actions") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onNavigate(Screen.Learn) }, modifier = Modifier.weight(1f)) {
                    Text(strings.startLearning)
                }
                FilledTonalButton(onClick = { onNavigate(Screen.Practice) }, modifier = Modifier.weight(1f)) {
                    Text(strings.startPractice)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onNavigate(Screen.MockSimulator) }, modifier = Modifier.weight(1f)) {
                    Text(strings.takeMockTest)
                }
                OutlinedButton(onClick = { onNavigate(Screen.Search) }, modifier = Modifier.weight(1f)) {
                    Text("Search")
                }
            }
        }
        item {
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Honest Measurement Policy", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Progress tracks real attempts, archetype coverage, unseen-question accuracy, and spaced recall — never streaks, ads, or fake rank promises.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun LearnHubScreen(
    strings: LocalizedStrings,
    language: LanguageCode,
    concepts: List<ConceptEntity>,
    progressList: List<ConceptProgressEntity>,
    onOpenConcept: (String) -> Unit,
    onOpenExams: () -> Unit
) {
    val progressById = remember(progressList) { progressList.associateBy { it.conceptId } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Learn Concepts", "Prerequisite-ordered offline self-study") }
        item { DraftContentBanner(strings.draftBanner) }
        if (concepts.isEmpty()) {
            item {
                EmptyStateCard(
                    title = strings.noContentTitle,
                    body = strings.noContentBody,
                    actionLabel = "Switch Exam",
                    onAction = onOpenExams
                )
            }
        } else {
            items(concepts, key = { it.conceptId }) { c ->
                val p = progressById[c.conceptId]
                val (title, usedFallback) = localizedText(language, c.titleEn, c.titleHi, c.titleHinglish)
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenConcept(c.conceptId) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            StatusPill(if (p?.isRead == true) "Read" else "L${c.difficultyLevel}")
                        }
                        Text(c.learningObjective, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill("Mastery: ${p?.masteryLevel ?: "NOT_STARTED"}")
                            StatusPill(c.approvalStatus, containerColor = AbhyasWarningBg, contentColor = AbhyasWarningText)
                        }
                        if (usedFallback) {
                            Text("Showing English text (translation pending review).", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConceptDetailScreen(
    conceptId: String,
    language: LanguageCode,
    textScalePct: Int,
    quizSize: Int,
    repo: StudyRepository,
    onOpenConcept: (String) -> Unit,
    onMessage: (String) -> Unit,
    onReportIssue: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val json = remember { Json { ignoreUnknownKeys = true } }
    var bundle by remember(conceptId) { mutableStateOf<ConceptDetailBundle?>(null) }
    var noteInput by remember { mutableStateOf("") }
    var selectedAnswers by remember(conceptId) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        onDispose { tts?.shutdown() }
    }

    LaunchedEffect(conceptId) {
        bundle = repo.getConceptDetail(conceptId, quizSize)
    }

    val data = bundle
    if (data == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val c = data.concept
    val (title, fallback) = localizedText(language, c.titleEn, c.titleHi, c.titleHinglish)
    val scale = textScalePct / 100f
    val facts = remember(c.importantFactsJson) {
        runCatching { json.decodeFromString<List<String>>(c.importantFactsJson) }.getOrDefault(emptyList())
    }
    val diagram = remember(c.diagramSpecJson) {
        if (c.diagramSpecJson.isBlank()) null else runCatching { json.decodeFromString<PackDiagramSpec>(c.diagramSpecJson) }.getOrNull()
    }
    val table = remember(c.tableSpecJson) {
        if (c.tableSpecJson.isBlank()) null else runCatching { json.decodeFromString<PackTableSpec>(c.tableSpecJson) }.getOrNull()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { DraftContentBanner("DRAFT (${c.approvalStatus}) • Expert Review: ${c.expertReviewStatus}") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                if (fallback) {
                    Text("Full translation pending review; showing English explanation.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = {
                        scope.launch {
                            repo.toggleBookmark("CONCEPT", c.conceptId, data.isBookmarked)
                            bundle = repo.getConceptDetail(conceptId, quizSize)
                            onMessage(if (data.isBookmarked) "Bookmark removed" else "Concept bookmarked")
                        }
                    }) {
                        Icon(if (data.isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (data.isBookmarked) "Saved" else "Bookmark")
                    }
                    OutlinedButton(onClick = {
                        tts = TextToSpeech(context) { status ->
                            if (status == TextToSpeech.SUCCESS) {
                                val locale = if (language == LanguageCode.HI) Locale("hi", "IN") else Locale.ENGLISH
                                val avail = tts?.setLanguage(locale)
                                if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
                                    scope.launch { onMessage("Offline voice not installed for this language on device.") }
                                } else {
                                    tts?.speak("$title. ${c.basicExplanation}", TextToSpeech.QUEUE_FLUSH, null, c.conceptId)
                                }
                            } else {
                                scope.launch { onMessage("Device TTS engine unavailable.") }
                            }
                        }
                    }) {
                        Icon(Icons.Outlined.VolumeUp, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Listen")
                    }
                }
            }
        }
        if (data.prerequisites.isNotEmpty()) {
            item {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Prerequisites", style = MaterialTheme.typography.titleMedium)
                        data.prerequisites.forEach { pre ->
                            TextButton(onClick = { onOpenConcept(pre.conceptId) }) {
                                Text("→ ${pre.titleEn}")
                            }
                        }
                    }
                }
            }
        }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Learning Objective", style = MaterialTheme.typography.titleMedium)
                    Text(c.learningObjective, fontSize = (14 * scale).sp)
                    HorizontalDivider()
                    Text("Core Explanation", style = MaterialTheme.typography.titleMedium)
                    Text(c.basicExplanation, fontSize = (15 * scale).sp)
                    Text(c.detailedExplanation, fontSize = (14 * scale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (c.analogy.isNotBlank()) {
                        HorizontalDivider()
                        Text("Real-Life Analogy", style = MaterialTheme.typography.titleMedium)
                        Text(c.analogy, fontSize = (14 * scale).sp)
                    }
                    if (c.formulaSummary.isNotBlank()) {
                        HorizontalDivider()
                        Text("Formula / Key Rule", style = MaterialTheme.typography.titleMedium)
                        Text(c.formulaSummary, fontSize = (14 * scale).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        if (facts.isNotEmpty()) {
            item {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Important Facts", style = MaterialTheme.typography.titleMedium)
                        facts.forEach { Text("• $it", fontSize = (14 * scale).sp) }
                    }
                }
            }
        }
        if (diagram != null) {
            item {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Diagram: ${diagram.title}", style = MaterialTheme.typography.titleMedium)
                        diagram.lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
                        if (diagram.caption.isNotBlank()) Text(diagram.caption, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        if (table != null && table.rows.isNotEmpty()) {
            item {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(table.title, style = MaterialTheme.typography.titleMedium)
                        Text(table.headers.joinToString(" | "), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        HorizontalDivider()
                        table.rows.forEach { row -> Text(row.joinToString(" | "), style = MaterialTheme.typography.bodyMedium) }
                    }
                }
            }
        }
        if (c.commonConfusion.isNotBlank() || c.examinerTraps.isNotBlank() || c.exceptions.isNotBlank()) {
            item {
                OutlinedCard(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, AbhyasWarningBorder)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (c.commonConfusion.isNotBlank()) {
                            Text("Common Confusion", style = MaterialTheme.typography.titleMedium)
                            Text(c.commonConfusion, fontSize = (14 * scale).sp)
                        }
                        if (c.examinerTraps.isNotBlank()) {
                            Text("Examiner Trap", style = MaterialTheme.typography.titleMedium, color = AbhyasWarningText)
                            Text(c.examinerTraps, fontSize = (14 * scale).sp)
                        }
                        if (c.exceptions.isNotBlank()) {
                            Text("Exceptions", style = MaterialTheme.typography.titleMedium)
                            Text(c.exceptions, fontSize = (14 * scale).sp)
                        }
                    }
                }
            }
        }
        if (c.quickRecap.isNotBlank()) {
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Quick Recap", style = MaterialTheme.typography.titleMedium)
                        Text(c.quickRecap, fontSize = (14 * scale).sp)
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = {
                            scope.launch {
                                repo.markConceptRead(c.conceptId)
                                bundle = repo.getConceptDetail(conceptId, quizSize)
                                onMessage("Marked read & scheduled Day 1 spaced revision")
                            }
                        }) {
                            Text(if (data.progress?.isRead == true) "Completed (In Revision Queue)" else "Mark Complete & Schedule Revision")
                        }
                    }
                }
            }
        }
        if (data.microQuizQuestions.isNotEmpty()) {
            item { SectionHeader("Active Recall Micro-Quiz (${data.microQuizQuestions.size} Qs)") }
            items(data.microQuizQuestions, key = { it.question.questionId }) { qwo ->
                val chosen = selectedAnswers[qwo.question.questionId]
                InlineQuestionCard(
                    qwo = qwo,
                    selectedOptionId = chosen,
                    onSelect = { optId ->
                        selectedAnswers = selectedAnswers + (qwo.question.questionId to optId)
                        scope.launch {
                            repo.recordAttempt(qwo.question, optId, 12_000L, ConfidenceLevel.NOT_PROVIDED, PracticeMode.TOPIC_WISE)
                        }
                    }
                )
            }
        }
        item {
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Personal Notes", style = MaterialTheme.typography.titleMedium)
                    data.notes.forEach { n -> Text("• ${n.body}", style = MaterialTheme.typography.bodyMedium) }
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Add offline note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            if (noteInput.isNotBlank()) {
                                scope.launch {
                                    repo.saveNote(c.conceptId, noteInput)
                                    noteInput = ""
                                    bundle = repo.getConceptDetail(conceptId, quizSize)
                                    onMessage("Note saved locally")
                                }
                            }
                        }) { Text("Save Note") }
                        OutlinedButton(onClick = onReportIssue) { Text("Report Error") }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineQuestionCard(
    qwo: QuestionWithOptions,
    selectedOptionId: String?,
    onSelect: (String) -> Unit
) {
    val q = qwo.question
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(q.archetype)
                StatusPill("L${q.difficultyLevel}")
            }
            Text(q.bodyEn, style = MaterialTheme.typography.bodyLarge)
            qwo.options.forEach { opt ->
                val isSelected = selectedOptionId == opt.optionId
                val isCorrect = opt.optionId == q.correctOptionId
                val border = when {
                    selectedOptionId == null -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    isCorrect -> BorderStroke(2.dp, AbhyasSuccess)
                    isSelected && !isCorrect -> BorderStroke(2.dp, AbhyasError)
                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                }
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = selectedOptionId == null) { onSelect(opt.optionId) },
                    border = border
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text("${opt.optionId}. ${opt.textEn}", fontWeight = if (isSelected || (selectedOptionId != null && isCorrect)) FontWeight.SemiBold else FontWeight.Normal)
                        if (selectedOptionId != null && !isCorrect && opt.incorrectExplanation.isNotBlank()) {
                            Text("Why wrong: ${opt.incorrectExplanation}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (selectedOptionId != null) {
                Text(
                    if (selectedOptionId == q.correctOptionId) "Correct! ${q.correctExplanation}" else "Incorrect (Ans: ${q.correctOptionId}). ${q.correctExplanation}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selectedOptionId == q.correctOptionId) AbhyasSuccess else AbhyasError
                )
                if (q.commonTrap.isNotBlank()) {
                    Text("Trap: ${q.commonTrap}", style = MaterialTheme.typography.labelMedium, color = AbhyasWarningText)
                }
            }
        }
    }
}

@Composable
fun PracticeHubScreen(
    strings: LocalizedStrings,
    questionsCount: Int,
    bookmarksCount: Int,
    mistakesCount: Int,
    onSelectMode: (PracticeMode) -> Unit,
    onOpenMock: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Practice & Question Mastery", "$questionsCount offline questions available") }
        item { DraftContentBanner(strings.draftBanner) }
        item {
            ElevatedCard(Modifier.fillMaxWidth().clickable { onOpenMock() }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Outlined.Timer, null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text("Exam Simulator (Timed)", style = MaterialTheme.typography.titleMedium)
                        Text("Versioned scoring, negative marking, auto-recovery", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        items(PracticeMode.entries) { mode ->
            OutlinedCard(Modifier.fillMaxWidth().clickable { onSelectMode(mode) }) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(mode.label, style = MaterialTheme.typography.titleMedium)
                    val meta = when (mode) {
                        PracticeMode.BOOKMARKED -> "$bookmarksCount saved"
                        PracticeMode.INCORRECT_REPLAY -> "$mistakesCount mistakes"
                        else -> "Start →"
                    }
                    StatusPill(meta)
                }
            }
        }
    }
}

@Composable
fun PracticeSessionScreen(
    mode: PracticeMode,
    examId: String,
    language: LanguageCode,
    repo: StudyRepository,
    onExit: () -> Unit,
    onMessage: (String) -> Unit,
    onReport: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var sessionQs by remember { mutableStateOf<List<QuestionWithOptions>?>(null) }
    var index by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var confidence by remember { mutableStateOf(ConfidenceLevel.NOT_PROVIDED) }
    var startMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var lastDiag by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(mode, examId) {
        sessionQs = repo.buildPracticeSession(examId, mode, count = 10)
        startMs = System.currentTimeMillis()
    }

    val list = sessionQs
    if (list == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (list.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = "No questions match this mode yet",
                body = "Try Adaptive or Randomized practice first to build history, bookmarks, or mistake records.",
                actionLabel = "Go Back",
                onAction = onExit
            )
        }
        return
    }

    val qwo = list[index]
    val (qBody, _) = localizedText(language, qwo.question.bodyEn, qwo.question.bodyHi, qwo.question.bodyHinglish)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Question ${index + 1} / ${list.size}", style = MaterialTheme.typography.titleMedium)
                StatusPill(qwo.question.archetype)
            }
            LinearProgressIndicator(progress = { (index + 1).toFloat() / list.size }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
        }
        item {
            Text("Confidence (optional):", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(ConfidenceLevel.LOW, ConfidenceLevel.MEDIUM, ConfidenceLevel.HIGH).forEach { lvl ->
                    FilterChip(
                        selected = confidence == lvl,
                        onClick = { confidence = lvl },
                        label = { Text(lvl.name) }
                    )
                }
            }
        }
        item { Text(qBody, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium) }
        items(qwo.options, key = { it.optionId }) { opt ->
            val isSel = selected == opt.optionId
            val isRight = opt.optionId == qwo.question.correctOptionId
            val border = when {
                selected == null -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                isRight -> BorderStroke(2.dp, AbhyasSuccess)
                isSel -> BorderStroke(2.dp, AbhyasError)
                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            }
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().clickable(enabled = selected == null) {
                    selected = opt.optionId
                    val elapsed = System.currentTimeMillis() - startMs
                    scope.launch {
                        val att = repo.recordAttempt(qwo.question, opt.optionId, elapsed, confidence, mode)
                        lastDiag = att.mistakeCategory
                    }
                },
                border = border
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${opt.optionId}. ${opt.textEn}")
                    if (selected != null && !isRight && opt.incorrectExplanation.isNotBlank()) {
                        Text("Why wrong: ${opt.incorrectExplanation}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (selected != null) {
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (selected == qwo.question.correctOptionId) "Correct Answer!" else "Incorrect (Correct: ${qwo.question.correctOptionId})",
                            fontWeight = FontWeight.Bold,
                            color = if (selected == qwo.question.correctOptionId) AbhyasSuccess else AbhyasError
                        )
                        Text(qwo.question.correctExplanation, style = MaterialTheme.typography.bodyMedium)
                        if (qwo.question.commonTrap.isNotBlank()) {
                            Text("Common Trap: ${qwo.question.commonTrap}", style = MaterialTheme.typography.labelMedium, color = AbhyasWarningText)
                        }
                        if (lastDiag != null) {
                            Text("Diagnosed cause: $lastDiag", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        scope.launch {
                            repo.toggleBookmark("QUESTION", qwo.question.questionId, false)
                            onMessage("Question bookmarked")
                        }
                    }) { Text("Bookmark") }
                    OutlinedButton(onClick = onReport) { Text("Report") }
                    Button(
                        onClick = {
                            if (index < list.lastIndex) {
                                index++
                                selected = null
                                confidence = ConfidenceLevel.NOT_PROVIDED
                                lastDiag = null
                                startMs = System.currentTimeMillis()
                            } else {
                                onMessage("Practice session complete!")
                                onExit()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (index < list.lastIndex) "Next →" else "Finish")
                    }
                }
            }
        }
    }
}
