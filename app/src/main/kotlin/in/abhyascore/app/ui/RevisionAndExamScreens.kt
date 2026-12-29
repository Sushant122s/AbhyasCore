package `in`.abhyascore.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.abhyascore.app.data.QuestionWithOptions
import `in`.abhyascore.app.data.StudyRepository
import `in`.abhyascore.core.common.LocalizedStrings
import `in`.abhyascore.core.common.RecallRating
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.core.designsystem.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RevisionCentreScreen(
    strings: LocalizedStrings,
    schedules: List<RevisionScheduleEntity>,
    concepts: List<ConceptEntity>,
    repo: StudyRepository,
    onOpenConcept: (String) -> Unit,
    onOpenVault: () -> Unit,
    onOpenMistakes: () -> Unit,
    onMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val conceptMap = remember(concepts) { concepts.associateBy { it.conceptId } }
    val now = System.currentTimeMillis()
    val due = schedules.filter { it.dueAt <= now }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Spaced Revision Centre", "Adaptive Day 1 → 3 → 7 → 14 → 30 heuristic") }
        item { DraftContentBanner(strings.draftBanner) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onOpenVault, modifier = Modifier.weight(1f)) { Text("Flashcards & Formulas") }
                OutlinedButton(onClick = onOpenMistakes, modifier = Modifier.weight(1f)) { Text("Mistakes") }
            }
        }
        item { MetricTile("Due Now", "${due.size} / ${schedules.size} tracked", Modifier.fillMaxWidth()) }
        if (schedules.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Your revision queue is empty",
                    body = "Complete a concept in Learn to automatically add it to your spaced Day 1/3/7/14/30 revision queue."
                )
            }
        } else {
            items(schedules, key = { it.scheduleId }) { sch ->
                val title = conceptMap[sch.conceptId]?.titleEn ?: sch.conceptId
                val isDue = sch.dueAt <= now
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).clickable { onOpenConcept(sch.conceptId) })
                            StatusPill(if (isDue) "DUE" else "In ${sch.intervalDays}d")
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = {
                                scope.launch {
                                    repo.recordRevisionReview(sch, RecallRating.REMEMBERED)
                                    onMessage("Scheduled further ahead")
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Got It") }
                            FilledTonalButton(onClick = {
                                scope.launch {
                                    repo.recordRevisionReview(sch, RecallRating.PARTIALLY_REMEMBERED)
                                    onMessage("Holding current interval")
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Partial") }
                            OutlinedButton(onClick = {
                                scope.launch {
                                    repo.recordRevisionReview(sch, RecallRating.FORGOTTEN)
                                    onMessage("Reset to Day 1")
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Forgot") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VaultScreen(cards: List<RevisionCardEntity>, concepts: List<ConceptEntity>) {
    var revealed by remember { mutableStateOf<Set<String>>(emptySet()) }
    var filter by remember { mutableStateOf("ALL") }
    val shown = remember(cards, filter) {
        if (filter == "ALL") cards else cards.filter { it.cardType.equals(filter, ignoreCase = true) }
    }
    val conceptMap = remember(concepts) { concepts.associateBy { it.conceptId } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL", "FLASHCARD", "FORMULA", "EXCEPTION", "TRAP").forEach { tag ->
                    FilterChip(selected = filter == tag, onClick = { filter = tag }, label = { Text(tag) })
                }
            }
        }
        items(shown, key = { it.cardId }) { card ->
            val open = card.cardId in revealed
            ElevatedCard(
                modifier = Modifier.fillMaxWidth().clickable {
                    revealed = if (open) revealed - card.cardId else revealed + card.cardId
                }
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusPill(card.cardType)
                        Text(conceptMap[card.conceptId]?.titleEn ?: "", style = MaterialTheme.typography.labelMedium)
                    }
                    Text(card.prompt, style = MaterialTheme.typography.titleMedium)
                    if (open) {
                        HorizontalDivider()
                        Text(card.answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    } else {
                        Text("Tap to reveal answer", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun MistakesScreen(mistakes: List<MistakeEntity>, onReplay: () -> Unit) {
    val grouped = remember(mistakes) { mistakes.groupBy { it.category } }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Mistake Diagnosis", "${mistakes.size} recorded mistakes") }
        if (mistakes.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No mistakes recorded yet",
                    body = "Once you attempt practice questions, incorrect answers are diagnosed into 12 explainable categories here."
                )
            }
        } else {
            item { Button(onClick = onReplay, modifier = Modifier.fillMaxWidth()) { Text("Replay Incorrect Questions") } }
            items(grouped.entries.toList()) { (cat, list) ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(cat.replace("_", " "), style = MaterialTheme.typography.titleMedium)
                        StatusPill("${list.size}")
                    }
                }
            }
        }
    }
}

@Composable
fun WeaknessScreen(
    concepts: List<ConceptEntity>,
    progressList: List<ConceptProgressEntity>,
    onOpenConcept: (String) -> Unit,
    onPracticeWeak: () -> Unit
) {
    val weak = remember(progressList) { progressList.filter { it.masteryScore < 65.0 }.sortedBy { it.masteryScore } }
    val cMap = remember(concepts) { concepts.associateBy { it.conceptId } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Weakness Dashboard", "Heuristic estimates — not exam pass probabilities") }
        if (weak.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No weak concepts detected yet",
                    body = "Complete practice questions across different concepts to populate explainable weakness tracking."
                )
            }
        } else {
            item { Button(onClick = onPracticeWeak, modifier = Modifier.fillMaxWidth()) { Text("Practise Weak Concepts") } }
            items(weak, key = { it.conceptId }) { p ->
                ElevatedCard(Modifier.fillMaxWidth().clickable { onOpenConcept(p.conceptId) }) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(cMap[p.conceptId]?.titleEn ?: p.conceptId, style = MaterialTheme.typography.titleMedium)
                        Text("Mastery estimate: ${p.masteryScore}/100 (${p.masteryLevel}) • Unseen: ${p.unseenAccuracyPct}%", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun MockSimulatorScreen(
    exam: ExamEntity?,
    repo: StudyRepository,
    onExit: () -> Unit,
    onMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf<TestSessionEntity?>(null) }
    var questions by remember { mutableStateOf<List<QuestionWithOptions>>(emptyList()) }
    var answers by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var flags by remember { mutableStateOf<Set<String>>(emptySet()) }
    var index by remember { mutableStateOf(0) }
    var remainingSec by remember { mutableStateOf(0L) }
    var result by remember { mutableStateOf<TestResultEntity?>(null) }
    var emptyReason by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(exam?.examId) {
        val eid = exam?.examId ?: "ssc_cgl_t1"
        val pair = repo.createOrResumeMockSession(eid, "SECTIONAL_PRACTICE", 15)
        if (pair == null) {
            emptyReason = "No questions available yet for ${exam?.officialName ?: eid}. Switch to SSC CGL Tier-I draft demo pack."
        } else {
            session = pair.first
            questions = pair.second
            remainingSec = pair.first.remainingSeconds
            answers = repo.getSavedMockAnswers(pair.first.sessionId)
            flags = repo.getSavedMockFlags(pair.first.sessionId)
        }
    }

    LaunchedEffect(session?.sessionId, result == null) {
        if (session != null && result == null) {
            while (remainingSec > 0 && result == null) {
                delay(1000L)
                remainingSec--
            }
            if (remainingSec == 0L && result == null && session != null) {
                result = repo.submitMockSession(session!!.copy(remainingSeconds = 0L))
            }
        }
    }

    if (emptyReason != null) {
        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard("Exam Simulator Unavailable", emptyReason!!, "Back", onExit)
        }
        return
    }

    val res = result
    if (res != null) {
        LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SectionHeader("Test Result Analysis", res.analysisJson) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile("Score", "${res.score} / ${res.maxMarks}", Modifier.weight(1f))
                    MetricTile("Accuracy", "${res.accuracyPct}%", Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile("Correct", "${res.correctCount}", Modifier.weight(1f))
                    MetricTile("Wrong", "${res.incorrectCount}", Modifier.weight(1f))
                    MetricTile("Skipped", "${res.unattemptedCount}", Modifier.weight(1f))
                }
            }
            item {
                Button(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text("Done") }
            }
        }
        return
    }

    val s = session
    if (s == null || questions.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val qwo = questions[index]
    val selected = answers[qwo.question.questionId]
    val flagged = qwo.question.questionId in flags
    val mins = remainingSec / 60
    val secs = remainingSec % 60

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${exam?.formatType ?: "CBT"} • Q ${index + 1}/${questions.size}", style = MaterialTheme.typography.titleMedium)
                StatusPill(String.format(java.util.Locale.US, "%02d:%02d", mins, secs))
            }
            Text("Progress persists transactionally on every tap.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
        }
        item { Text(qwo.question.bodyEn, style = MaterialTheme.typography.bodyLarge) }
        items(qwo.options, key = { it.optionId }) { opt ->
            val isSel = selected == opt.optionId
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().clickable {
                    answers = answers + (qwo.question.questionId to opt.optionId)
                    scope.launch { repo.persistMockSelection(s, qwo.question.questionId, opt.optionId, flagged, remainingSec) }
                },
                border = if (isSel) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text("${opt.optionId}. ${opt.textEn}", Modifier.padding(12.dp), fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val newFlag = !flagged
                    flags = if (newFlag) flags + qwo.question.questionId else flags - qwo.question.questionId
                    scope.launch { repo.persistMockSelection(s, qwo.question.questionId, selected, newFlag, remainingSec) }
                }) { Text(if (flagged) "Unflag" else "Mark Review") }
                OutlinedButton(onClick = { if (index > 0) index-- }, enabled = index > 0) { Text("Prev") }
                Button(onClick = { if (index < questions.lastIndex) index++ }, modifier = Modifier.weight(1f), enabled = index < questions.lastIndex) { Text("Next") }
            }
        }
        item {
            FilledTonalButton(
                onClick = {
                    scope.launch {
                        result = repo.submitMockSession(s.copy(remainingSeconds = remainingSec))
                        onMessage("Mock test submitted safely")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Submit Test (${answers.size}/${questions.size} answered)") }
        }
    }
}
