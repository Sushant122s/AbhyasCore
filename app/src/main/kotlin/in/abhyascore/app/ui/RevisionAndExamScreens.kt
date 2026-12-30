package `in`.abhyascore.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.abhyascore.app.data.MockResultAnalysisDto
import `in`.abhyascore.app.data.QuestionWithOptions
import `in`.abhyascore.app.data.StudyRepository
import `in`.abhyascore.core.common.ExamCategory
import `in`.abhyascore.core.common.ExamFormatType
import `in`.abhyascore.core.common.ExamRegistryEntry
import `in`.abhyascore.core.common.ExamSectionRule
import `in`.abhyascore.core.common.LocalizedStrings
import `in`.abhyascore.core.common.RecallRating
import `in`.abhyascore.core.common.VerificationStatus
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.core.designsystem.*
import `in`.abhyascore.domain.engines.ExamEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun RevisionCentreScreen(
    strings: LocalizedStrings,
    schedules: List<RevisionScheduleEntity>,
    concepts: List<ConceptEntity>,
    nowMillis: Long,
    repo: StudyRepository,
    onOpenConcept: (String) -> Unit,
    onOpenVault: () -> Unit,
    onOpenMistakes: () -> Unit,
    onMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val conceptMap = remember(concepts) { concepts.associateBy { it.conceptId } }
    val due = remember(schedules, nowMillis) { schedules.filter { it.dueAt <= nowMillis }.sortedBy { it.dueAt } }
    val upcoming = remember(schedules, nowMillis) { schedules.filter { it.dueAt > nowMillis }.sortedBy { it.dueAt } }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        item { SectionHeader(strings.navRevise, "Short recall sessions beat rereading") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                FilledTonalButton(onClick = onOpenVault, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Flashcards") }
                OutlinedButton(onClick = onOpenMistakes, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Mistakes") }
            }
        }
        if (schedules.isEmpty()) {
            item {
                GuidedEmptyState(
                    title = "Nothing scheduled yet",
                    body = "Finish a concept in Learn and it will automatically appear here when it's time to refresh your memory.",
                    icon = Icons.Outlined.Replay
                )
            }
        } else {
            item { SectionHeader("Due today (${due.size})") }
            if (due.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = AbhyasTheme.colors.successBg) {
                        Row(Modifier.padding(AbhyasSpacing.md).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.CheckCircle, null, tint = AbhyasTheme.colors.success)
                            Text("You're all caught up for today!", style = MaterialTheme.typography.titleMedium, color = AbhyasTheme.colors.success)
                        }
                    }
                }
            } else {
                items(due, key = { it.scheduleId }) { sch ->
                    RevisionItemCard(
                        title = conceptMap[sch.conceptId]?.titleEn ?: "Concept",
                        badgeText = "Due now",
                        isDue = true,
                        onOpen = { onOpenConcept(sch.conceptId) },
                        onRate = { rating ->
                            scope.launch {
                                repo.recordRevisionReview(sch, rating)
                                onMessage(
                                    when (rating) {
                                        RecallRating.REMEMBERED -> "Great — scheduled further out"
                                        RecallRating.PARTIALLY_REMEMBERED -> "Kept on current cycle"
                                        RecallRating.FORGOTTEN -> "Reset for tomorrow"
                                    }
                                )
                            }
                        }
                    )
                }
            }
            if (upcoming.isNotEmpty()) {
                item { SectionHeader("Upcoming (${upcoming.size})") }
                items(upcoming.take(8), key = { it.scheduleId }) { sch ->
                    RevisionItemCard(
                        title = conceptMap[sch.conceptId]?.titleEn ?: "Concept",
                        badgeText = "In ${sch.intervalDays}d",
                        isDue = false,
                        onOpen = { onOpenConcept(sch.conceptId) },
                        onRate = { rating ->
                            scope.launch {
                                repo.recordRevisionReview(sch, rating)
                                onMessage("Revision schedule updated")
                            }
                        }
                    )
                }
            }
        }
        item { GentleDraftNotice(strings.draftBanner) }
    }
}

@Composable
private fun RevisionItemCard(
    title: String,
    badgeText: String,
    isDue: Boolean,
    onOpen: () -> Unit,
    onRate: (RecallRating) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AbhyasRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, if (isDue) AbhyasTheme.colors.warningBorder.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
            Row(Modifier.fillMaxWidth().clickable(onClick = onOpen), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusPill(
                    badgeText,
                    containerColor = if (isDue) AbhyasTheme.colors.warningBg else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isDue) AbhyasTheme.colors.warningText else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onRate(RecallRating.REMEMBERED) }, modifier = Modifier.weight(1f).heightIn(min = 44.dp)) { Text("Got it") }
                FilledTonalButton(onClick = { onRate(RecallRating.PARTIALLY_REMEMBERED) }, modifier = Modifier.weight(1f).heightIn(min = 44.dp)) { Text("Partial") }
                OutlinedButton(onClick = { onRate(RecallRating.FORGOTTEN) }, modifier = Modifier.weight(1f).heightIn(min = 44.dp)) { Text("Forgot") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaultScreen(cards: List<RevisionCardEntity>, concepts: List<ConceptEntity>) {
    var revealed by remember { mutableStateOf<Set<String>>(emptySet()) }
    var filter by remember { mutableStateOf("ALL") }
    val shown = remember(cards, filter) {
        if (filter == "ALL") cards else cards.filter { it.cardType.equals(filter, ignoreCase = true) }
    }
    val conceptMap = remember(concepts) { concepts.associateBy { it.conceptId } }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL" to "All", "FLASHCARD" to "Flashcards", "FORMULA" to "Formulas", "EXCEPTION" to "Exceptions", "TRAP" to "Traps").forEach { (key, lbl) ->
                    FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(lbl) })
                }
            }
        }
        items(shown, key = { it.cardId }) { card ->
            val open = card.cardId in revealed
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {
                    revealed = if (open) revealed - card.cardId else revealed + card.cardId
                },
                shape = RoundedCornerShape(AbhyasRadius.card),
                color = if (open) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusPill(card.cardType.lowercase().replaceFirstChar { it.uppercase() })
                        Text(conceptMap[card.conceptId]?.titleEn ?: "", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(card.prompt, style = MaterialTheme.typography.titleMedium)
                    if (open) {
                        HorizontalDivider(thickness = 0.5.dp)
                        Text(card.answer, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    } else {
                        Text("Tap to reveal answer", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun MistakesScreen(mistakes: List<MistakeEntity>, onReplay: () -> Unit) {
    val grouped = remember(mistakes) { mistakes.groupBy { it.category } }
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item { SectionHeader("Mistake Review", "Spot patterns in why answers slipped") }
        if (mistakes.isEmpty()) {
            item {
                GuidedEmptyState(
                    title = "No mistakes logged yet",
                    body = "When you practise questions, any wrong answers are grouped here with clear next steps."
                )
            }
        } else {
            item { Button(onClick = onReplay, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Re-try missed questions") } }
            items(grouped.entries.toList()) { (cat, list) ->
                Surface(
                    shape = RoundedCornerShape(AbhyasRadius.card),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Row(Modifier.padding(AbhyasSpacing.md).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(cat.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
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

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item { SectionHeader("Weak Concepts", "Estimated from your local attempts — not an exam prediction") }
        if (weak.isEmpty()) {
            item {
                GuidedEmptyState(
                    title = "No weak areas spotted yet",
                    body = "Practise a few questions across chapters and concepts needing attention will appear here."
                )
            }
        } else {
            item { Button(onClick = onPracticeWeak, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Practise weak areas") } }
            items(weak, key = { it.conceptId }) { p ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenConcept(p.conceptId) },
                    shape = RoundedCornerShape(AbhyasRadius.card),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(cMap[p.conceptId]?.titleEn ?: "Concept", style = MaterialTheme.typography.titleMedium)
                        CompactProgressBar((p.masteryScore / 100.0).toFloat(), fillColor = AbhyasWarningBorder)
                        Text("Estimate: ${p.masteryScore.toInt()}/100 · Unseen accuracy: ${p.unseenAccuracyPct.toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    onReviewMistakes: () -> Unit,
    onMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val json = remember { Json { ignoreUnknownKeys = true } }
    var session by remember { mutableStateOf<TestSessionEntity?>(null) }
    var rules by remember { mutableStateOf<List<ExamSectionRule>>(emptyList()) }
    var questions by remember { mutableStateOf<List<QuestionWithOptions>>(emptyList()) }
    var answers by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var flags by remember { mutableStateOf<Set<String>>(emptySet()) }
    var index by remember { mutableIntStateOf(0) }
    var questionEnteredAtMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var remainingSec by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<TestResultEntity?>(null) }
    var emptyReason by remember { mutableStateOf<String?>(null) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var useOmrSheet by remember(exam?.formatType) { mutableStateOf(exam?.formatType.equals("OMR", ignoreCase = true)) }
    var activeSectionIndex by remember { mutableIntStateOf(0) }
    val lockedSections = remember(activeSectionIndex, rules) {
        rules.mapIndexedNotNull { idx, r ->
            if (idx < activeSectionIndex && r.sectionalTimingLocked) idx else null
        }.toSet()
    }
    val ruleIsStale = remember(exam) {
        if (exam == null) false
        else {
            val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.format(Date())
            val entry = ExamRegistryEntry(
                examId = exam.examId,
                officialName = exam.officialName,
                category = runCatching { ExamCategory.valueOf(exam.category) }.getOrDefault(ExamCategory.SSC),
                formatType = runCatching { ExamFormatType.valueOf(exam.formatType) }.getOrDefault(ExamFormatType.CBT),
                description = exam.description,
                applicableYear = exam.applicableYear,
                syllabusVersion = exam.syllabusVersion,
                configVersion = exam.configVersion,
                sourceTitle = exam.sourceTitle,
                sourceUrl = exam.sourceUrl,
                sourceDate = exam.sourceDate,
                validFrom = exam.validFrom,
                validUntil = exam.validUntil,
                lastVerifiedAt = exam.lastVerifiedAt,
                verificationStatus = runCatching { VerificationStatus.valueOf(exam.verificationStatus) }
                    .getOrDefault(VerificationStatus.NEEDS_VERIFICATION),
                staleStatus = exam.staleStatus,
                availableLanguages = runCatching { json.decodeFromString<List<String>>(exam.availableLanguagesJson) }
                    .getOrDefault(emptyList()),
                contentAvailable = exam.contentAvailable
            )
            ExamEngine.isRuleStale(entry, todayIso)
        }
    }

    LaunchedEffect(exam?.examId) {
        val eid = exam?.examId ?: "ssc_cgl_t1"
        rules = repo.getExamRules(eid).map { r ->
            ExamSectionRule(
                r.sectionId, r.sectionName, r.questionCount, r.maxMarks,
                r.durationMinutes, r.marksCorrect, r.marksIncorrect, r.marksUnattempted,
                r.sectionalTimingLocked, r.allowBackNavigation, r.displayOrder
            )
        }
        val pair = repo.createOrResumeMockSession(eid, "SECTIONAL_PRACTICE", 15)
        if (pair == null) {
            emptyReason = "No questions are available yet for ${exam?.officialName ?: eid}. Switch to SSC CGL Tier-I draft demo pack."
        } else {
            session = pair.first
            questions = pair.second
            activeSectionIndex = pair.first.currentSectionIndex.coerceIn(0, (rules.size - 1).coerceAtLeast(0))
            index = pair.first.currentQuestionIndex.coerceIn(0, (pair.second.size - 1).coerceAtLeast(0))
            remainingSec = pair.first.remainingSeconds
            questionEnteredAtMs = System.currentTimeMillis()
            answers = repo.getSavedMockAnswers(pair.first.sessionId)
            flags = repo.getSavedMockFlags(pair.first.sessionId)
        }
    }

    LaunchedEffect(session?.sessionId, result == null) {
        var tickSincePersist = 0
        if (session != null && result == null) {
            while (remainingSec > 0 && result == null) {
                delay(1000L)
                remainingSec--
                tickSincePersist++
                if (tickSincePersist >= 15 && session != null) {
                    tickSincePersist = 0
                    val now = System.currentTimeMillis()
                    val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                    questionEnteredAtMs = now
                    val curQid = questions.getOrNull(index)?.question?.questionId
                    repo.persistMockTimerTick(session!!, remainingSec, curQid, delta)
                }
            }
            if (remainingSec == 0L && result == null && session != null) {
                val now = System.currentTimeMillis()
                val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                val curQid = questions.getOrNull(index)?.question?.questionId
                repo.persistMockTimerTick(session!!, 0L, curQid, delta)
                result = repo.submitMockSession(session!!.copy(remainingSeconds = 0L))
            }
        }
    }

    if (emptyReason != null) {
        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            GuidedEmptyState("Timed Exam Unavailable", emptyReason!!, actionLabel = "Go Back", onAction = onExit)
        }
        return
    }

    val res = result
    if (res != null) {
        val parsedAnalysis = remember(res.analysisJson) {
            runCatching { json.decodeFromString<MockResultAnalysisDto>(res.analysisJson) }.getOrNull()
        }
        AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
            item {
                SectionHeader(
                    "Exam Summary",
                    parsedAnalysis?.limitationNotice ?: res.analysisJson
                )
            }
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
            if (parsedAnalysis != null && parsedAnalysis.sectionBreakdown.isNotEmpty()) {
                item { SectionHeader("Section Breakdown") }
                items(parsedAnalysis.sectionBreakdown, key = { it.sectionId }) { sb ->
                    Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                        Row(Modifier.padding(AbhyasSpacing.md).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(sb.sectionName, style = MaterialTheme.typography.titleMedium)
                                Text("${sb.correct} right · ${sb.incorrect} wrong · ${sb.unattempted} skipped", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill("${sb.score}/${sb.maxMarks}")
                        }
                    }
                }
            }
            if (parsedAnalysis != null && parsedAnalysis.totalTimeMs > 0L) {
                item {
                    val totalMin = (parsedAnalysis.totalTimeMs + 59_999L) / 60_000L
                    Text("Tracked time spent: ~${totalMin} min", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                Button(onClick = onReviewMistakes, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Review wrong answers") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Done") }
            }
        }
        return
    }

    val s = session ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (questions.isEmpty()) return

    val qwo = questions[index]
    val selected = answers[qwo.question.questionId]
    val flagged = qwo.question.questionId in flags
    val mins = remainingSec / 60
    val secs = remainingSec % 60

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${exam?.formatType ?: "CBT"} · Q ${index + 1} of ${questions.size}", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = useOmrSheet, onClick = { useOmrSheet = !useOmrSheet }, label = { Text("OMR") })
                    StatusPill(String.format(Locale.US, "%02d:%02d", mins, secs), containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary)
                }
            }
            if (ruleIsStale) {
                Spacer(Modifier.height(4.dp))
                GentleDraftNotice("Exam rules need official re-verification — confirm latest notice before final exams.")
            }
            if (rules.size > 1) {
                Spacer(Modifier.height(6.dp))
                CbtSectionLockBar(
                    sectionNames = rules.map { it.sectionName },
                    activeSectionIndex = activeSectionIndex,
                    lockedSectionIndices = lockedSections,
                    onSelectSection = { nextIdx ->
                        val activeRule = rules.getOrNull(activeSectionIndex)
                        val allowed = activeRule == null || ExamEngine.canNavigateToSection(activeRule, activeSectionIndex, nextIdx)
                        if (nextIdx !in lockedSections && (allowed || nextIdx > activeSectionIndex)) {
                            activeSectionIndex = nextIdx
                            onMessage("Switched to ${rules[nextIdx].sectionName}")
                        } else {
                            onMessage("Previous section is locked under timed CBT rules.")
                        }
                    }
                )
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(questions) { i, itemQ ->
                    val ans = answers[itemQ.question.questionId] != null
                    val fl = itemQ.question.questionId in flags
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    i == index -> MaterialTheme.colorScheme.primary
                                    fl -> AbhyasTheme.colors.warningBg
                                    ans -> AbhyasTheme.colors.successBg
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                            .clickable {
                                val now = System.currentTimeMillis()
                                val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                                questionEnteredAtMs = now
                                scope.launch {
                                    repo.persistMockSelection(s, qwo.question.questionId, selected, flagged, remainingSec, delta, activeSectionIndex, i)
                                }
                                index = i
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${i + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                i == index -> MaterialTheme.colorScheme.onPrimary
                                fl -> AbhyasTheme.colors.warningText
                                ans -> AbhyasTheme.colors.success
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
        item { Text(qwo.question.bodyEn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium) }
        items(qwo.options, key = { it.optionId }) { opt ->
            val isSel = selected == opt.optionId
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {
                    answers = answers + (qwo.question.questionId to opt.optionId)
                    val now = System.currentTimeMillis()
                    val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                    questionEnteredAtMs = now
                    scope.launch { repo.persistMockSelection(s, qwo.question.questionId, opt.optionId, flagged, remainingSec, delta, activeSectionIndex, index) }
                },
                shape = RoundedCornerShape(AbhyasRadius.small),
                color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = if (isSel) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text("${opt.optionId}. ${opt.textEn}", Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (useOmrSheet) {
            item {
                OmrBubbleSheetCard(
                    questionNumber = index + 1,
                    optionIds = qwo.options.map { it.optionId },
                    selectedOptionId = selected,
                    onSelectOption = { optId ->
                        answers = answers + (qwo.question.questionId to optId)
                        val now = System.currentTimeMillis()
                        val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                        questionEnteredAtMs = now
                        scope.launch { repo.persistMockSelection(s, qwo.question.questionId, optId, flagged, remainingSec, delta, activeSectionIndex, index) }
                    }
                )
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val newFlag = !flagged
                    flags = if (newFlag) flags + qwo.question.questionId else flags - qwo.question.questionId
                    val now = System.currentTimeMillis()
                    val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                    questionEnteredAtMs = now
                    scope.launch { repo.persistMockSelection(s, qwo.question.questionId, selected, newFlag, remainingSec, delta, activeSectionIndex, index) }
                }, modifier = Modifier.heightIn(min = 48.dp)) { Text(if (flagged) "Unflag" else "Flag") }
                OutlinedButton(onClick = {
                    if (index > 0) {
                        val now = System.currentTimeMillis()
                        val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                        questionEnteredAtMs = now
                        scope.launch { repo.persistMockSelection(s, qwo.question.questionId, selected, flagged, remainingSec, delta, activeSectionIndex, index - 1) }
                        index--
                    }
                }, enabled = index > 0, modifier = Modifier.heightIn(min = 48.dp)) { Text("Prev") }
                Button(onClick = {
                    if (index < questions.lastIndex) {
                        val now = System.currentTimeMillis()
                        val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                        questionEnteredAtMs = now
                        scope.launch { repo.persistMockSelection(s, qwo.question.questionId, selected, flagged, remainingSec, delta, activeSectionIndex, index + 1) }
                        index++
                    }
                }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), enabled = index < questions.lastIndex) { Text("Next") }
            }
        }
        item {
            FilledTonalButton(onClick = { showSubmitConfirm = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Submit Exam (${answers.size}/${questions.size} answered)")
            }
            Text("Answers save automatically on every tap and timer checkpoints every 15s.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    if (showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit exam now?") },
            text = { Text("You answered ${answers.size} of ${questions.size} questions. Unanswered items carry zero penalty.") },
            confirmButton = {
                TextButton(onClick = {
                    showSubmitConfirm = false
                    val now = System.currentTimeMillis()
                    val delta = (now - questionEnteredAtMs).coerceAtLeast(0L)
                    scope.launch {
                        repo.persistMockTimerTick(s, remainingSec, qwo.question.questionId, delta)
                        result = repo.submitMockSession(s.copy(remainingSeconds = remainingSec))
                        onMessage("Exam submitted safely")
                    }
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showSubmitConfirm = false }) { Text("Keep going") } }
        )
    }
}
