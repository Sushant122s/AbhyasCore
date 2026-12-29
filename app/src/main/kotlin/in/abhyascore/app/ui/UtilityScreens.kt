package `in`.abhyascore.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.abhyascore.app.data.StudyRepository
import `in`.abhyascore.app.data.UserPreferences
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.core.designsystem.*
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    exams: List<ExamEntity>,
    initialLanguage: LanguageCode,
    initialExamId: String,
    onFinish: (LanguageCode, String) -> Unit
) {
    var lang by remember { mutableStateOf(initialLanguage) }
    var examId by remember { mutableStateOf(initialExamId) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Text("AbhyasCore", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text("Offline-first self-study & question mastery. Zero account, zero ads, zero live-class dependency.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            DraftContentBanner("Initial bundle contains SSC CGL Tier-I DRAFT demo content (not expert reviewed).")
        }
        item { SectionHeader("1. Choose Language") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(LanguageCode.EN, LanguageCode.HI, LanguageCode.HINGLISH).forEach { code ->
                    FilterChip(selected = lang == code, onClick = { lang = code }, label = { Text(code.nativeLabel) })
                }
            }
        }
        item { SectionHeader("2. Choose Target Exam") }
        items(exams.take(8), key = { it.examId }) { e ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().clickable { examId = e.examId }
            ) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.officialName, fontWeight = if (examId == e.examId) FontWeight.Bold else FontWeight.Normal)
                        Text(if (e.contentAvailable) "Draft demo pack bundled" else "Registry ready • content coming later", style = MaterialTheme.typography.labelMedium)
                    }
                    RadioButton(selected = examId == e.examId, onClick = { examId = e.examId })
                }
            }
        }
        item {
            Button(onClick = { onFinish(lang, examId) }, modifier = Modifier.fillMaxWidth()) {
                Text("Start Offline Learning")
            }
        }
    }
}

@Composable
fun MoreHubScreen(strings: LocalizedStrings, onNavigate: (Screen) -> Unit) {
    val items = listOf(
        Triple("Exam Registry", "21 Indian exams & staleness dates", Screen.ExamSelector),
        Triple("Offline Search", "Unicode + Hinglish aliases", Screen.Search),
        Triple("Study Analytics", "Honest mastery & recall metrics", Screen.Analytics),
        Triple("Weakness Dashboard", "Concepts needing foundation", Screen.Weakness),
        Triple("Mistake Analysis", "12-category diagnosis", Screen.Mistakes),
        Triple("Flashcards & Formulas", "Active recall vault", Screen.Vault),
        Triple("Bookmarks", "Saved concepts & questions", Screen.Bookmarks),
        Triple("Personal Notes", "Local offline study notes", Screen.Notes),
        Triple("Study History", "Append-only attempts & tests", Screen.History),
        Triple("Content Pack Manager", "Installed packs & storage", Screen.Packs),
        Triple("Update Centre", "Content OTA vs Binary Update", Screen.Updates),
        Triple("Report Content Error", "Offline dispute queue", Screen.Dispute),
        Triple("Backup & Restore", "Account-free local JSON backup", Screen.Backup),
        Triple("Settings", "Language, theme, text size, reset", Screen.Settings)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { SectionHeader("Tools & Management", strings.offlineReady) }
        items(items) { (title, sub, target) ->
            OutlinedCard(Modifier.fillMaxWidth().clickable { onNavigate(target) }) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Outlined.ChevronRight, null)
                }
            }
        }
    }
}

@Composable
fun ExamSelectorScreen(exams: List<ExamEntity>, activeExamId: String, onSelect: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader("Extensible Exam Registry", "${exams.size} configured examinations") }
        items(exams, key = { it.examId }) { e ->
            ElevatedCard(Modifier.fillMaxWidth().clickable { onSelect(e.examId) }) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(e.officialName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (e.examId == activeExamId) StatusPill("Active")
                    }
                    Text("${e.category} • ${e.formatType} • Year ${e.applicableYear}", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(e.verificationStatus)
                        StatusPill(if (e.contentAvailable) "Draft Pack Ready" else "0 Content Yet")
                    }
                    Text("Verified: ${e.lastVerifiedAt.ifBlank { "Never" }} • Valid until: ${e.validUntil.ifBlank { "Unset" }}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                modifier = Modifier.fillMaxWidth()
            )
            Text("Try: 'pratishat', 'percentage', 'maulik adhikar', 'profit', 'article 19'", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (conceptHits.isNotEmpty()) {
            item { SectionHeader("Concepts (${conceptHits.size})") }
            items(conceptHits, key = { it.conceptId }) { c ->
                OutlinedCard(Modifier.fillMaxWidth().clickable { onOpenConcept(c.conceptId) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(c.titleEn, style = MaterialTheme.typography.titleMedium)
                        Text(c.titleHi, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        if (questionHits.isNotEmpty()) {
            item { SectionHeader("Questions (${questionHits.size})") }
            items(questionHits, key = { it.questionId }) { q ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Text(q.bodyEn, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (query.isBlank() && terminology.isNotEmpty()) {
            item { SectionHeader("Bilingual Glossary (${terminology.size} terms)") }
            items(terminology.take(15), key = { it.termId }) { t ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(10.dp)) {
                        Text("${t.termEn} / ${t.termHi} (${t.termHinglish})", fontWeight = FontWeight.SemiBold)
                        Text(t.definition, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    concepts: List<ConceptEntity>,
    questions: List<QuestionEntity>,
    progressList: List<ConceptProgressEntity>,
    attempts: List<AttemptEntity>,
    testResults: List<TestResultEntity>
) {
    val unseen = attempts.filter { it.isUnseen }
    val unseenAcc = if (unseen.isNotEmpty()) "${unseen.count { it.isCorrect } * 100 / unseen.size}%" else "—"
    val overallAcc = if (attempts.isNotEmpty()) "${attempts.count { it.isCorrect } * 100 / attempts.size}%" else "—"
    val readCount = progressList.count { it.isRead }
    val avgMastery = if (progressList.isNotEmpty()) String.format(java.util.Locale.US, "%.1f", progressList.map { it.masteryScore }.average()) else "0.0"

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Learning Analytics", "Heuristic indicators — NOT rank or selection guarantees")
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Concepts Read", "$readCount / ${concepts.size}", Modifier.weight(1f))
                MetricTile("Question Pool", "${questions.size}", Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Unseen Accuracy", unseenAcc, Modifier.weight(1f))
                MetricTile("Overall Accuracy", overallAcc, Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Avg Mastery Est.", "$avgMastery / 100", Modifier.weight(1f))
                MetricTile("Mock Tests Done", "${testResults.size}", Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun PackManagerScreen(packs: List<InstalledPackEntity>) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Installed Content Packs", "Supports 1 GB+ optional modular packs (data only)") }
        items(packs, key = { it.packId }) { p ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(p.title, style = MaterialTheme.typography.titleMedium)
                    Text("Version: ${p.version} • ${p.conceptCount} concepts • ${p.questionCount} questions", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(p.approvalStatus, containerColor = AbhyasWarningBg, contentColor = AbhyasWarningText)
                        StatusPill(p.signatureStatus)
                    }
                    Text("SHA-256: ${p.sha256.take(16)}...", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun UpdateCentreScreen(
    packs: List<InstalledPackEntity>,
    hasTrustedKey: Boolean,
    onCheckContent: () -> Unit,
    onCheckApp: () -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeader("A. Content OTA Updates (Data Only)", "Strictly separated from app binary updates") }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Installed packs: ${packs.size}")
                    Text(
                        if (hasTrustedKey) "Signature verifier: Pinned ECDSA key active" else "Signature verifier: FAIL-CLOSED (no remote key provisioned yet)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hasTrustedKey) AbhyasSuccess else AbhyasWarningText
                    )
                    Button(onClick = onCheckContent) { Text("Check Content Manifest") }
                }
            }
        }
        item { SectionHeader("B. App Binary Updates", "Play In-App Updates (future) or Sideload Package Installer handoff") }
        item {
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Installed app version: 0.1.0-alpha (code 1)")
                    Text("Never silently replaces app; never executes downloaded DEX/JAR/scripts.", style = MaterialTheme.typography.labelMedium)
                    OutlinedButton(onClick = onCheckApp) { Text("Check App Release") }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(bookmarks: List<BookmarkEntity>, concepts: List<ConceptEntity>, onOpenConcept: (String) -> Unit) {
    val cMap = remember(concepts) { concepts.associateBy { it.conceptId } }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (bookmarks.isEmpty()) {
            item { EmptyStateCard("No bookmarks yet", "Bookmark concepts or questions while studying for quick access.") }
        } else {
            items(bookmarks, key = { it.bookmarkId }) { b ->
                OutlinedCard(Modifier.fillMaxWidth().clickable(enabled = b.targetType == "CONCEPT") { onOpenConcept(b.targetId) }) {
                    Column(Modifier.padding(12.dp)) {
                        StatusPill(b.targetType)
                        Text(cMap[b.targetId]?.titleEn ?: b.targetId, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun NotesScreen(notes: List<NoteEntity>, concepts: List<ConceptEntity>, onDelete: (String) -> Unit) {
    val cMap = remember(concepts) { concepts.associateBy { it.conceptId } }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (notes.isEmpty()) {
            item { EmptyStateCard("No personal notes yet", "Open any concept to write offline notes stored strictly on your device.") }
        } else {
            items(notes, key = { it.noteId }) { n ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(cMap[n.conceptId]?.titleEn ?: n.conceptId, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(n.body, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { onDelete(n.noteId) }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete note") }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(attempts: List<AttemptEntity>, testResults: List<TestResultEntity>) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader("Test History (${testResults.size})") }
        items(testResults, key = { it.sessionId }) { r ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Text("Score ${r.score}/${r.maxMarks} • Accuracy ${r.accuracyPct}%", Modifier.padding(12.dp))
            }
        }
        item { SectionHeader("Recent Attempts (${attempts.size} total, append-only)") }
        items(attempts.take(30), key = { it.attemptId }) { a ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${a.questionId} (${a.mode})", style = MaterialTheme.typography.bodyMedium)
                    StatusPill(if (a.isCorrect) "Correct" else "Wrong")
                }
            }
        }
    }
}

@Composable
fun DisputeScreen(
    disputes: List<ContentDisputeEntity>,
    onSubmit: (DisputeIssueType, String, String) -> Unit
) {
    var targetId by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var issue by remember { mutableStateOf(DisputeIssueType.WRONG_ANSWER) }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Report Content Issue", "Stored offline in your local dispute queue") }
        item {
            OutlinedTextField(value = targetId, onValueChange = { targetId = it }, label = { Text("Question / Concept ID") }, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(DisputeIssueType.WRONG_ANSWER, DisputeIssueType.AMBIGUOUS_QUESTION, DisputeIssueType.TYPO).forEach { t ->
                    FilterChip(selected = issue == t, onClick = { issue = t }, label = { Text(t.label) })
                }
            }
        }
        item {
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Describe the issue") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
        item {
            Button(onClick = {
                if (desc.isNotBlank()) {
                    onSubmit(issue, targetId.ifBlank { "general" }, desc)
                    targetId = ""
                    desc = ""
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Queue Issue Offline") }
        }
        item { SectionHeader("Queued Reports (${disputes.size})") }
        items(disputes, key = { it.disputeId }) { d ->
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("${d.issueType} • ${d.targetId}", fontWeight = FontWeight.SemiBold)
                    Text(d.description, style = MaterialTheme.typography.bodyMedium)
                    StatusPill(d.status)
                }
            }
        }
    }
}

@Composable
fun BackupScreen(repo: StudyRepository, onMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var jsonText by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<String?>(null) }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Local Backup & Restore", "Account-free SHA-256 verified JSON export") }
        item {
            Button(onClick = {
                scope.launch {
                    when (val res = repo.exportBackupJson()) {
                        is AppResult.Success -> {
                            jsonText = res.data
                            preview = "Exported ${res.data.length} bytes with SHA-256 envelope."
                            onMessage("Backup generated safely")
                        }
                        is AppResult.Failure -> onMessage(res.error.message)
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Generate Backup JSON") }
        }
        item {
            OutlinedTextField(value = jsonText, onValueChange = { jsonText = it }, label = { Text("Backup JSON Envelope") }, modifier = Modifier.fillMaxWidth(), minLines = 6)
        }
        if (preview != null) {
            item { Text(preview!!, style = MaterialTheme.typography.bodyMedium, color = AbhyasSuccess) }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    when (val v = repo.validateBackupJson(jsonText)) {
                        is AppResult.Success -> preview = "Valid backup: ${v.data.payload.attemptCount} attempts, ${v.data.payload.noteCount} notes, ${v.data.payload.bookmarkCount} bookmarks."
                        is AppResult.Failure -> preview = "REJECTED: ${v.error.message}"
                    }
                }, modifier = Modifier.weight(1f)) { Text("Validate") }
                Button(onClick = {
                    scope.launch {
                        when (val r = repo.restoreBackupJson(jsonText)) {
                            is AppResult.Success -> onMessage("Restored safely (merged by ID)")
                            is AppResult.Failure -> onMessage(r.error.message)
                        }
                    }
                }, modifier = Modifier.weight(1f)) { Text("Restore") }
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
    onClearData: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeader("Language", "Switch anytime without losing progress") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(LanguageCode.EN, LanguageCode.HI, LanguageCode.HINGLISH).forEach { code ->
                    FilterChip(selected = prefs.language == code, onClick = { onLanguage(code) }, label = { Text(code.nativeLabel) })
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Dark Theme")
                Switch(checked = prefs.darkMode, onCheckedChange = onDarkMode)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Wi-Fi Only Downloads")
                Switch(checked = prefs.wifiOnlyDownloads, onCheckedChange = onWifiOnly)
            }
        }
        item {
            Text("Reading Text Scale: ${prefs.readingTextScalePct}%")
            Slider(value = prefs.readingTextScalePct.toFloat(), onValueChange = { onTextScale(it.toInt()) }, valueRange = 85f..140f)
        }
        item {
            Text("Micro-Quiz Size: ${prefs.microQuizSize} questions")
            Slider(value = prefs.microQuizSize.toFloat(), onValueChange = { onQuizSize(it.toInt()) }, valueRange = 3f..5f, steps = 1)
        }
        item {
            HorizontalDivider()
            OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Delete All Local Student Data", color = AbhyasError)
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all local progress?") },
            text = { Text("This clears attempts, notes, bookmarks, mistakes, and revision history. Export a backup first if needed.") },
            confirmButton = {
                TextButton(onClick = { onClearData(); confirmClear = false }) { Text("Delete", color = AbhyasError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}
