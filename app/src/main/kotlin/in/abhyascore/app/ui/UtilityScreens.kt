package `in`.abhyascore.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import `in`.abhyascore.app.data.StudyRepository
import `in`.abhyascore.app.data.UserPreferences
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.core.designsystem.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun OnboardingScreen(
    exams: List<ExamEntity>,
    initialLanguage: LanguageCode,
    initialExamId: String,
    initialDailyMinutes: Int,
    onFinish: (LanguageCode, String, Int) -> Unit
) {
    var lang by remember { mutableStateOf(initialLanguage) }
    var examId by remember { mutableStateOf(initialExamId) }
    var dailyMin by remember { mutableIntStateOf(initialDailyMinutes) }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        item {
            Spacer(Modifier.height(AbhyasSpacing.sm))
            Text("AbhyasCore", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("Your calm, offline-first study companion. No account, no ads, no clutter.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { SectionHeader("1. Choose language") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(LanguageCode.EN, LanguageCode.HI, LanguageCode.HINGLISH).forEach { code ->
                    FilterChip(selected = lang == code, onClick = { lang = code }, label = { Text(code.nativeLabel) })
                }
            }
        }
        item { SectionHeader("2. Daily study time") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 45, 60).forEach { m ->
                    FilterChip(selected = dailyMin == m, onClick = { dailyMin = m }, label = { Text("${m}m") })
                }
            }
        }
        item { SectionHeader("3. Target examination") }
        items(exams.take(8), key = { it.examId }) { e ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { examId = e.examId },
                shape = RoundedCornerShape(AbhyasRadius.card),
                color = if (examId == e.examId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.officialName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (e.contentAvailable) "Draft demo pack ready offline" else "Coming later — exam registered",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RadioButton(selected = examId == e.examId, onClick = { examId = e.examId })
                }
            }
        }
        item {
            Button(onClick = { onFinish(lang, examId, dailyMin) }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                Text("Start Learning")
            }
            GentleDraftNotice("Current SSC CGL Tier-I demo content is draft and awaiting expert review.")
        }
    }
}

@Composable
fun ProfileHubScreen(
    strings: LocalizedStrings,
    activeExam: ExamEntity?,
    prefs: UserPreferences,
    onDailyMinutes: (Int) -> Unit,
    onNavigate: (Screen) -> Unit
) {
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.lg)) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AbhyasRadius.hero),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(Modifier.padding(AbhyasSpacing.lg), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Self-Study Learner", style = MaterialTheme.typography.titleLarge)
                            Text(activeExam?.officialName ?: "No exam selected", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OfflineReadyChip(strings.offlineReady)
                    }
                    HorizontalDivider(thickness = 0.5.dp)
                    Text("Daily study target: ${prefs.dailyStudyMinutes} min", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 45, 60).forEach { m ->
                            FilterChip(selected = prefs.dailyStudyMinutes == m, onClick = { onDailyMinutes(m) }, label = { Text("${m}m") })
                        }
                    }
                }
            }
        }
        item {
            GroupedMenuSection(
                title = "Progress & Insights",
                rows = listOf(
                    MenuRowData(Icons.Outlined.Insights, "Performance & analytics", "Unseen accuracy & subject progress") { onNavigate(Screen.Analytics) },
                    MenuRowData(Icons.Outlined.WarningAmber, "Mistake analysis", "Patterns behind missed answers") { onNavigate(Screen.Mistakes) },
                    MenuRowData(Icons.Outlined.TrackChanges, "Weak concepts", "Topics needing extra focus") { onNavigate(Screen.Weakness) },
                    MenuRowData(Icons.Outlined.History, "Mock-test history", "Past scores & attempt log") { onNavigate(Screen.History) }
                )
            )
        }
        item {
            GroupedMenuSection(
                title = "Study Vault",
                rows = listOf(
                    MenuRowData(Icons.Outlined.Style, "Flashcards & formulas", "Quick recall deck") { onNavigate(Screen.Vault) },
                    MenuRowData(Icons.Outlined.Bookmark, "Bookmarks", "Saved concepts & questions") { onNavigate(Screen.Bookmarks) },
                    MenuRowData(Icons.Outlined.EditNote, "Personal notes", "Stored offline on device") { onNavigate(Screen.Notes) }
                )
            )
        }
        item {
            GroupedMenuSection(
                title = "Exam & Content",
                rows = listOf(
                    MenuRowData(Icons.Outlined.School, "Switch exam", "21 Indian examinations") { onNavigate(Screen.ExamSelector) },
                    MenuRowData(Icons.Outlined.Download, "Content downloads", "Installed offline packs") { onNavigate(Screen.Packs) },
                    MenuRowData(Icons.Outlined.SystemUpdate, "Updates", "Content packs & app updates") { onNavigate(Screen.Updates) },
                    MenuRowData(Icons.Outlined.Flag, "Report content issue", "Offline review queue") { onNavigate(Screen.Dispute()) }
                )
            )
        }
        item {
            GroupedMenuSection(
                title = "App & Data",
                rows = listOf(
                    MenuRowData(Icons.Outlined.Search, "Search everything", "Concepts, formulas, questions") { onNavigate(Screen.Search) },
                    MenuRowData(Icons.Outlined.Backup, "Backup & restore", "Local SHA-256 JSON export") { onNavigate(Screen.Backup) },
                    MenuRowData(Icons.Outlined.Settings, "Settings", "Language, theme, text size") { onNavigate(Screen.Settings) }
                )
            )
        }
    }
}

@Composable
fun ExamSelectorScreen(exams: List<ExamEntity>, activeExamId: String, onSelect: (String) -> Unit) {
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
        item { SectionHeader("Choose your exam", "Shared engine supporting ${exams.size} Indian exams") }
        items(exams, key = { it.examId }) { e ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onSelect(e.examId) },
                shape = RoundedCornerShape(AbhyasRadius.card),
                color = if (e.examId == activeExamId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Row(Modifier.padding(AbhyasSpacing.md), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(e.officialName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (e.contentAvailable) "Draft demo pack installed" else "Content pack coming later",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val ruleMeta = buildString {
                            append(e.verificationStatus.replace("_", " "))
                            if (e.lastVerifiedAt.isNotBlank()) append(" · Checked ${e.lastVerifiedAt}")
                            if (e.validUntil.isNotBlank()) append(" · Valid until ${e.validUntil}")
                        }
                        Text(
                            ruleMeta,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (e.verificationStatus == "VERIFIED_OFFICIAL") AbhyasTheme.colors.success else AbhyasTheme.colors.warningText
                        )
                    }
                    if (e.examId == activeExamId) StatusPill("Active", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    strings: LocalizedStrings,
    repo: StudyRepository,
    terminology: List<TerminologyEntity>,
    onOpenConcept: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var conceptHits by remember { mutableStateOf<List<ConceptEntity>>(emptyList()) }
    var questionHits by remember { mutableStateOf<List<QuestionEntity>>(emptyList()) }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    scope.launch {
                        val (c, q) = repo.searchAll(it)
                        conceptHits = c
                        questionHits = q
                    }
                },
                label = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Try: pratishat, percentage, maulik adhikar, profit, writ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (conceptHits.isNotEmpty()) {
            item { SectionHeader("Concepts (${conceptHits.size})") }
            items(conceptHits, key = { it.conceptId }) { c ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenConcept(c.conceptId) },
                    shape = RoundedCornerShape(AbhyasRadius.card),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(c.titleEn, style = MaterialTheme.typography.titleMedium)
                        if (c.titleHi.isNotBlank()) Text(c.titleHi, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (questionHits.isNotEmpty()) {
            item { SectionHeader("Questions (${questionHits.size})") }
            items(questionHits, key = { it.questionId }) { q ->
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Text(q.bodyEn, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (query.isBlank() && terminology.isNotEmpty()) {
            item { SectionHeader("Key Terms (EN / HI / Hinglish)") }
            items(terminology.take(14), key = { it.termId }) { t ->
                Surface(
                    shape = RoundedCornerShape(AbhyasRadius.card),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${t.termEn} · ${t.termHi} (${t.termHinglish})", style = MaterialTheme.typography.titleMedium)
                        Text(t.definition, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    subjects: List<SubjectEntity>,
    concepts: List<ConceptEntity>,
    questions: List<QuestionEntity>,
    progressList: List<ConceptProgressEntity>,
    attempts: List<AttemptEntity>,
    testResults: List<TestResultEntity>
) {
    val pMap = remember(progressList) { progressList.associateBy { it.conceptId } }
    val unseen = attempts.filter { it.isUnseen }
    val unseenAcc = if (unseen.isNotEmpty()) "${unseen.count { it.isCorrect } * 100 / unseen.size}%" else "—"
    val overallAcc = if (attempts.isNotEmpty()) "${attempts.count { it.isCorrect } * 100 / attempts.size}%" else "—"
    val avgMastery = if (progressList.isNotEmpty()) String.format(Locale.US, "%.0f", progressList.map { it.masteryScore }.average()) else "0"

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        item { SectionHeader("Preparation Progress", "Based strictly on your real offline attempts") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Unseen Accuracy", unseenAcc, Modifier.weight(1f))
                MetricTile("Overall Accuracy", overallAcc, Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Avg Mastery Est.", "$avgMastery/100", Modifier.weight(1f))
                MetricTile("Timed Exams", "${testResults.size}", Modifier.weight(1f))
            }
        }
        if (subjects.isNotEmpty()) {
            item { SectionHeader("By Subject") }
            items(subjects, key = { it.subjectId }) { sub ->
                val sc = concepts.filter { it.subjectId == sub.subjectId }
                val done = sc.count { pMap[it.conceptId]?.isRead == true }
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sub.nameEn, style = MaterialTheme.typography.titleMedium)
                            Text("$done / ${sc.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        CompactProgressBar(if (sc.isNotEmpty()) done.toFloat() / sc.size else 0f)
                    }
                }
            }
        }
        item {
            GentleDraftNotice("Mastery scores are local learning heuristics across ${questions.size} offline questions — never guaranteed exam predictions.")
        }
    }
}

@Composable
fun PackManagerScreen(packs: List<InstalledPackEntity>) {
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item { SectionHeader("Content Downloads", "Offline data packs installed on this device") }
        items(packs, key = { it.packId }) { p ->
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface, border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(p.title, style = MaterialTheme.typography.titleMedium)
                    Text("${p.conceptCount} concepts · ${p.questionCount} questions · v${p.version}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Signature: ${p.signatureStatus} · SHA-256: ${p.sha256.take(12).ifBlank { "missing" }}…",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusPill(p.approvalStatus, containerColor = AbhyasTheme.colors.warningBg, contentColor = AbhyasTheme.colors.warningText)
                }
            }
        }
    }
}

@Composable
fun UpdateCentreScreen(
    packs: List<InstalledPackEntity>,
    downloadTasks: List<DownloadTaskEntity>,
    updateHistory: List<UpdateHistoryEntity>,
    appVersionName: String,
    appVersionCode: Int,
    hasTrustedKey: Boolean,
    contentUrlConfigured: Boolean,
    appUrlConfigured: Boolean,
    onCheckContent: () -> Unit,
    onCheckApp: () -> Unit
) {
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        item {
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Content Packs (Data Only)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${packs.size} installed · ${if (hasTrustedKey) "Signature key pinned" else "Fail-closed (no signing key set)"} · ${if (contentUrlConfigured) "HTTPS URL set" else "No remote URL set"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onCheckContent, modifier = Modifier.heightIn(min = 48.dp)) { Text("Check content updates") }
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("App Version", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "v$appVersionName (build $appVersionCode) · ${if (appUrlConfigured) "HTTPS release URL set" else "No remote release URL set"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onCheckApp, modifier = Modifier.heightIn(min = 48.dp)) { Text("Check app updates") }
                }
            }
        }
        if (downloadTasks.isNotEmpty()) {
            item { SectionHeader("Download Queue (${downloadTasks.size})") }
            items(downloadTasks, key = { it.taskId }) { t ->
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${t.packId} v${t.version}", style = MaterialTheme.typography.titleMedium)
                            StatusPill(t.status)
                        }
                        if (!t.errorMessage.isNullOrBlank()) {
                            Text(t.errorMessage!!, style = MaterialTheme.typography.labelMedium, color = AbhyasError)
                        }
                    }
                }
            }
        }
        if (updateHistory.isNotEmpty()) {
            item { SectionHeader("Update History (${updateHistory.size})") }
            items(updateHistory.take(15), key = { it.historyId }) { h ->
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${h.updateType} · ${h.targetId}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            StatusPill(h.outcome)
                        }
                        Text(h.details, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(bookmarks: List<BookmarkEntity>, concepts: List<ConceptEntity>, onOpenConcept: (String) -> Unit) {
    val cMap = remember(concepts) { concepts.associateBy { it.conceptId } }
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
        if (bookmarks.isEmpty()) {
            item { GuidedEmptyState("No bookmarks yet", "Save any concept or question to revisit it quickly from here.", Icons.Outlined.BookmarkBorder) }
        } else {
            items(bookmarks, key = { it.bookmarkId }) { b ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = b.targetType == "CONCEPT") { onOpenConcept(b.targetId) },
                    shape = RoundedCornerShape(AbhyasRadius.card),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(cMap[b.targetId]?.titleEn ?: b.targetId, style = MaterialTheme.typography.titleMedium)
                            Text(b.targetType.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (b.targetType == "CONCEPT") Icon(Icons.Outlined.ChevronRight, null)
                    }
                }
            }
        }
    }
}

@Composable
fun NotesScreen(notes: List<NoteEntity>, concepts: List<ConceptEntity>, onDelete: (String) -> Unit) {
    val cMap = remember(concepts) { concepts.associateBy { it.conceptId } }
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
        if (notes.isEmpty()) {
            item { GuidedEmptyState("No personal notes yet", "Write notes inside any concept to keep your own offline summary.", Icons.Outlined.EditNote) }
        } else {
            items(notes, key = { it.noteId }) { n ->
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(cMap[n.conceptId]?.titleEn ?: "Concept", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(n.body, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { onDelete(n.noteId) }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete note") }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(attempts: List<AttemptEntity>, testResults: List<TestResultEntity>) {
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
        item { SectionHeader("Timed exams (${testResults.size})") }
        if (testResults.isEmpty()) {
            item { Text("No completed timed exams yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(testResults, key = { it.sessionId }) { r ->
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Score ${r.score} / ${r.maxMarks}", style = MaterialTheme.typography.titleMedium)
                        StatusPill("${r.accuracyPct}% acc")
                    }
                }
            }
        }
        item { SectionHeader("Recent practice (${attempts.size} total)") }
        items(attempts.take(30), key = { it.attemptId }) { a ->
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(a.questionId, style = MaterialTheme.typography.bodyMedium)
                    StatusPill(
                        if (a.isCorrect) "Correct" else "Wrong",
                        containerColor = if (a.isCorrect) AbhyasTheme.colors.successBg else AbhyasTheme.colors.errorBg,
                        contentColor = if (a.isCorrect) AbhyasTheme.colors.success else AbhyasTheme.colors.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisputeScreen(
    prefillTargetId: String,
    disputes: List<ContentDisputeEntity>,
    onSubmit: (DisputeIssueType, String, String) -> Unit
) {
    var targetId by remember(prefillTargetId) { mutableStateOf(prefillTargetId) }
    var desc by remember { mutableStateOf("") }
    var issue by remember { mutableStateOf(DisputeIssueType.WRONG_ANSWER) }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item { SectionHeader("Report an issue", "Saved offline so nothing is lost without internet") }
        item { OutlinedTextField(value = targetId, onValueChange = { targetId = it }, label = { Text("Item ID (optional)") }, modifier = Modifier.fillMaxWidth()) }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(DisputeIssueType.WRONG_ANSWER, DisputeIssueType.AMBIGUOUS_QUESTION, DisputeIssueType.WRONG_EXPLANATION, DisputeIssueType.TYPO).forEach { t ->
                    FilterChip(selected = issue == t, onClick = { issue = t }, label = { Text(t.label) })
                }
            }
        }
        item { OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("What looks wrong?") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
        item {
            Button(
                onClick = {
                    if (desc.isNotBlank()) {
                        onSubmit(issue, targetId.ifBlank { "general" }, desc)
                        targetId = ""
                        desc = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Save report offline") }
        }
        if (disputes.isNotEmpty()) {
            item { SectionHeader("Saved reports (${disputes.size})") }
            items(disputes, key = { it.disputeId }) { d ->
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(d.issueType.replace("_", " "), fontWeight = FontWeight.SemiBold)
                        Text(d.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun BackupScreen(repo: StudyRepository, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var jsonText by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<String?>(null) }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            when (val res = repo.exportBackupJson()) {
                is AppResult.Success -> {
                    val data = res.data
                    jsonText = data
                    val written = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(data.toByteArray(Charsets.UTF_8))
                            } ?: error("Could not open selected file for writing.")
                        }
                    }
                    written.fold(
                        onSuccess = {
                            preview = "Saved backup file (${data.length} bytes, SHA-256 verified)."
                            onMessage("Backup file exported")
                        },
                        onFailure = { onMessage("Export failed: ${it.message}") }
                    )
                }
                is AppResult.Failure -> onMessage(res.error.message)
            }
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() } ?: error("Could not open selected file.")
                }
            }
            loaded.fold(
                onSuccess = { text ->
                    jsonText = text
                    when (val v = repo.validateBackupJson(text)) {
                        is AppResult.Success -> {
                            val p = v.data.payload
                            preview = "Loaded valid v${v.data.backupSchemaVersion}: ${p.attemptCount} attempts, ${p.noteCount} notes, ${p.bookmarkCount} bookmarks, ${p.mistakeCount} mistakes, ${p.revisionScheduleCount} schedules, ${p.testSessionCount} mock sessions, ${p.disputeCount} reports."
                            onMessage("Backup file loaded — tap Restore to apply")
                        }
                        is AppResult.Failure -> {
                            preview = "Invalid file: ${v.error.message}"
                            onMessage("Backup check failed")
                        }
                    }
                },
                onFailure = { onMessage("Import failed: ${it.message}") }
            )
        }
    }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item { SectionHeader("Backup & Restore", "Keep all 12 student tables safe locally — no cloud account needed") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { exportFileLauncher.launch("abhyascore-backup.json") },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Export file") }
                OutlinedButton(
                    onClick = { importFileLauncher.launch(arrayOf("application/json", "text/plain")) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Import file") }
            }
        }
        item {
            OutlinedButton(onClick = {
                scope.launch {
                    when (val res = repo.exportBackupJson()) {
                        is AppResult.Success -> {
                            jsonText = res.data
                            preview = "Backup created (${res.data.length} bytes, verified checksum)."
                            onMessage("Backup ready")
                        }
                        is AppResult.Failure -> onMessage(res.error.message)
                    }
                }
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Generate JSON preview") }
        }
        item { OutlinedTextField(value = jsonText, onValueChange = { jsonText = it }, label = { Text("Backup data (JSON)") }, modifier = Modifier.fillMaxWidth(), minLines = 5) }
        preview?.let { item { Text(it, style = MaterialTheme.typography.bodyMedium, color = AbhyasTheme.colors.success) } }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    when (val v = repo.validateBackupJson(jsonText)) {
                        is AppResult.Success -> {
                            val p = v.data.payload
                            preview = "Valid v${v.data.backupSchemaVersion}: ${p.attemptCount} attempts, ${p.noteCount} notes, ${p.bookmarkCount} bookmarks, ${p.mistakeCount} mistakes, ${p.revisionScheduleCount} schedules, ${p.testSessionCount} mock sessions, ${p.disputeCount} reports."
                        }
                        is AppResult.Failure -> preview = "Invalid file: ${v.error.message}"
                    }
                }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Check") }
                Button(onClick = {
                    scope.launch {
                        when (val r = repo.restoreBackupJson(jsonText)) {
                            is AppResult.Success -> onMessage("Restored safely")
                            is AppResult.Failure -> onMessage(r.error.message)
                        }
                    }
                }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Restore") }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onLanguage: (LanguageCode) -> Unit,
    onDarkMode: (Boolean) -> Unit,
    onWifiOnly: (Boolean) -> Unit,
    onTextScale: (Int) -> Unit,
    onQuizSize: (Int) -> Unit,
    onDailyMinutes: (Int) -> Unit,
    onClearData: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        item { SectionHeader("Language") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(LanguageCode.EN, LanguageCode.HI, LanguageCode.HINGLISH).forEach { code ->
                    FilterChip(selected = prefs.language == code, onClick = { onLanguage(code) }, label = { Text(code.nativeLabel) })
                }
            }
        }
        item { SectionHeader("Daily Study Time") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 45, 60).forEach { m ->
                    FilterChip(selected = prefs.dailyStudyMinutes == m, onClick = { onDailyMinutes(m) }, label = { Text("${m}m") })
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Dark theme", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = prefs.darkMode, onCheckedChange = onDarkMode)
                    }
                    HorizontalDivider(thickness = 0.5.dp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Download on Wi-Fi only", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = prefs.wifiOnlyDownloads, onCheckedChange = onWifiOnly)
                    }
                    HorizontalDivider(thickness = 0.5.dp)
                    Text("Reading text size: ${prefs.readingTextScalePct}%", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = prefs.readingTextScalePct.toFloat(), onValueChange = { onTextScale(it.toInt()) }, valueRange = 85f..140f)
                    Text("Quick-check quiz size: ${prefs.microQuizSize} questions", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = prefs.microQuizSize.toFloat(), onValueChange = { onQuizSize(it.toInt()) }, valueRange = 3f..5f, steps = 1)
                }
            }
        }
        item {
            OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Clear all local progress", color = AbhyasTheme.colors.error)
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear all local progress?") },
            text = { Text("This deletes attempts, notes, bookmarks, and revision history. Consider making a backup first.") },
            confirmButton = { TextButton(onClick = { onClearData(); confirmClear = false }) { Text("Clear", color = AbhyasTheme.colors.error) } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
}
