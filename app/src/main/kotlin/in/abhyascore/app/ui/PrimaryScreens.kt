package `in`.abhyascore.app.ui

import android.speech.tts.TextToSpeech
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.abhyascore.app.data.ConceptDetailBundle
import `in`.abhyascore.app.data.QuestionWithOptions
import `in`.abhyascore.app.data.StudyRepository
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.core.designsystem.*
import `in`.abhyascore.domain.engines.AdaptiveFeedbackState
import `in`.abhyascore.domain.engines.AdaptivePlanResult
import `in`.abhyascore.domain.engines.AdaptiveRecommendationEngine
import `in`.abhyascore.domain.engines.DifficultyGuidance
import `in`.abhyascore.domain.engines.StudyPlanTask
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.Locale

// ============================================================================
// HOME — Calm Personalised Daily Study Dashboard (Strict 7-item Priority)
// ============================================================================

@Composable
fun HomeScreen(
    strings: LocalizedStrings,
    activeExam: ExamEntity?,
    plan: AdaptivePlanResult,
    conceptsCount: Int,
    completedConceptsCount: Int,
    dueRevisionsCount: Int,
    attempts: List<AttemptEntity>,
    onOpenExamSelector: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenConcept: (String) -> Unit,
    onOpenLearn: () -> Unit,
    onOpenRevision: () -> Unit,
    onPlanTaskClick: (StudyPlanTask) -> Unit
) {
    val todayStart = remember { (System.currentTimeMillis() / ClockProvider.MILLIS_PER_DAY) * ClockProvider.MILLIS_PER_DAY }
    val todayMinutesDone = remember(attempts, todayStart) {
        val totalMs = attempts.filter { it.attemptedAt >= todayStart }.sumOf { it.responseTimeMs.coerceAtLeast(0L) }
        if (totalMs <= 0L) 0 else ((totalMs + 59_999L) / 60_000L).toInt()
    }
    val progressFraction = if (conceptsCount > 0) completedConceptsCount.toFloat() / conceptsCount else 0f

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        // 1. Friendly greeting + selected exam pill + search icon
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(strings.homeGreeting, style = MaterialTheme.typography.headlineMedium)
                    Surface(
                        shape = RoundedCornerShape(AbhyasRadius.chip),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(top = 4.dp).clickable(onClick = onOpenExamSelector)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                activeExam?.officialName ?: "Select Exam",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(Icons.Outlined.ExpandMore, contentDescription = "Switch exam", modifier = Modifier.size(16.dp))
                        }
                    }
                }
                IconButton(onClick = onOpenSearch, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Search, contentDescription = "Search")
                }
            }
        }

        // 2. Today's study target
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AbhyasRadius.card),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.todayTargetLabel, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$todayMinutesDone / ${plan.dailyTargetMinutes} min",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    CompactProgressBar(todayMinutesDone.toFloat() / plan.dailyTargetMinutes.coerceAtLeast(1))
                }
            }
        }

        // 3. One prominent Continue Learning action (or guided empty state)
        item {
            val cont = plan.continueConcept
            if (cont != null) {
                HeroActionCard(
                    eyebrow = strings.continueLearning,
                    title = cont.title,
                    subtitle = "${plan.continueReason} · ~${cont.estimatedMinutes} min",
                    ctaLabel = if (cont.isRead) "Review concept" else "Continue",
                    onAction = { onOpenConcept(cont.conceptId) }
                )
            } else {
                GuidedEmptyState(
                    title = strings.noContentTitle,
                    body = strings.noContentBody,
                    actionLabel = "Choose Exam",
                    onAction = onOpenExamSelector
                )
            }
        }

        // 4. Today's personalised study plan (max 3 tasks with clear reasons)
        if (plan.todayTasks.isNotEmpty()) {
            item { SectionHeader(strings.todayPlanTitle, "${plan.estimatedPlanMinutes} min total · tailored to your progress") }
            items(plan.todayTasks.withIndex().toList(), key = { it.value.id }) { (idx, task) ->
                StudyPlanRow(
                    stepNumber = idx + 1,
                    title = task.title,
                    reason = task.reason,
                    minutesLabel = "${task.estimatedMinutes}m",
                    onClick = { onPlanTaskClick(task) }
                )
            }
        }

        // 5. Due revision reminder
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {
                    if (dueRevisionsCount > 0) onOpenRevision() else onOpenLearn()
                },
                shape = RoundedCornerShape(AbhyasRadius.card),
                color = if (dueRevisionsCount > 0) AbhyasTheme.colors.warningBg else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    0.5.dp,
                    if (dueRevisionsCount > 0) AbhyasTheme.colors.warningBorder.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
            ) {
                Row(
                    Modifier.padding(AbhyasSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)
                ) {
                    Icon(
                        if (dueRevisionsCount > 0) Icons.Outlined.Schedule else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (dueRevisionsCount > 0) AbhyasTheme.colors.warningText else AbhyasTheme.colors.success
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (dueRevisionsCount > 0) "$dueRevisionsCount ${strings.dueRevisionLabel.lowercase()}" else "All caught up on revisions",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (dueRevisionsCount > 0) AbhyasTheme.colors.warningText else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            if (dueRevisionsCount > 0) "A quick recall session keeps ideas fresh." else "New concepts you finish appear here automatically.",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dueRevisionsCount > 0) AbhyasTheme.colors.warningText.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                }
            }
        }

        // 6. One concise preparation progress indicator
        if (conceptsCount > 0) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenLearn),
                    shape = RoundedCornerShape(AbhyasRadius.card),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.progressLabel, style = MaterialTheme.typography.titleMedium)
                            Text("${(progressFraction * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        CompactProgressBar(progressFraction)
                        Text(
                            "$completedConceptsCount of $conceptsCount concepts studied · ${attempts.size} questions attempted",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 7. Optional recommended next activity
        plan.recommendedNext?.let { rec ->
            item {
                IntentActionCard(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "${strings.recommendedNextLabel}: ${rec.title}",
                    subtitle = rec.reason,
                    onClick = { onPlanTaskClick(rec) }
                )
            }
        }

        // Unobtrusive honest draft disclosure
        if (activeExam?.contentAvailable == true) {
            item { GentleDraftNotice(strings.draftBanner) }
        }
    }
}

// ============================================================================
// LEARN — Subject -> Chapter -> Concept Hierarchy
// ============================================================================

@Composable
fun LearnHubScreen(
    strings: LocalizedStrings,
    language: LanguageCode,
    activeExam: ExamEntity?,
    subjects: List<SubjectEntity>,
    chapters: List<ChapterEntity>,
    concepts: List<ConceptEntity>,
    progressById: Map<String, ConceptProgressEntity>,
    onOpenSubject: (String) -> Unit,
    onOpenExams: () -> Unit,
    onOpenSearch: () -> Unit
) {
    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(strings.navLearn, activeExam?.officialName ?: "Select an exam")
            }
        }
        item {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSearch),
                shape = RoundedCornerShape(AbhyasRadius.small)
            ) {
                Row(
                    Modifier.padding(horizontal = AbhyasSpacing.md, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(strings.searchPlaceholder, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (subjects.isEmpty()) {
            item {
                GuidedEmptyState(
                    title = strings.noContentTitle,
                    body = strings.noContentBody,
                    actionLabel = "Switch Exam",
                    onAction = onOpenExams
                )
            }
        } else {
            items(subjects, key = { it.subjectId }) { sub ->
                val (subTitle, _) = localizedText(language, sub.nameEn, sub.nameHi, sub.nameHinglish)
                val subChapters = chapters.filter { it.subjectId == sub.subjectId }
                val subConcepts = concepts.filter { it.subjectId == sub.subjectId }
                val done = subConcepts.count { progressById[it.conceptId]?.isRead == true }
                val totalMin = subConcepts.sumOf {
                    AdaptiveRecommendationEngine.estimateConceptMinutes(it.detailedExplanation.length, it.difficultyLevel)
                }
                val isPolity = sub.subjectId.contains("polity", ignoreCase = true)
                val isQuant = sub.subjectId.contains("quant", ignoreCase = true)
                SubjectCard(
                    title = subTitle,
                    subtitle = "${subChapters.size} chapters · ${subConcepts.size} concepts",
                    completedCount = done,
                    totalCount = subConcepts.size,
                    estMinutesLabel = "~$totalMin min total",
                    icon = when {
                        isQuant -> Icons.Outlined.Calculate
                        isPolity -> Icons.Outlined.AccountBalance
                        else -> Icons.Outlined.MenuBook
                    },
                    accent = when {
                        isQuant -> SubjectQuantAccent
                        isPolity -> SubjectPolityAccent
                        else -> SubjectGeneralAccent
                    },
                    accentBg = when {
                        isQuant -> SubjectQuantBg
                        isPolity -> SubjectPolityBg
                        else -> SubjectGeneralBg
                    },
                    onClick = { onOpenSubject(sub.subjectId) }
                )
            }
            item { GentleDraftNotice(strings.draftBanner) }
        }
    }
}

@Composable
fun SubjectDetailScreen(
    subject: SubjectEntity?,
    language: LanguageCode,
    chapters: List<ChapterEntity>,
    concepts: List<ConceptEntity>,
    progressById: Map<String, ConceptProgressEntity>,
    onOpenChapter: (String) -> Unit,
    onPracticeChapter: (String) -> Unit
) {
    val subTitle = subject?.let { localizedText(language, it.nameEn, it.nameHi, it.nameHinglish).first } ?: "Subject"
    val done = concepts.count { progressById[it.conceptId]?.isRead == true }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item {
            SectionHeader(subTitle, "$done of ${concepts.size} concepts completed")
            Spacer(Modifier.height(AbhyasSpacing.xs))
            CompactProgressBar(if (concepts.isNotEmpty()) done.toFloat() / concepts.size else 0f)
        }
        items(chapters, key = { it.chapterId }) { ch ->
            val (chTitle, _) = localizedText(language, ch.nameEn, ch.nameHi, ch.nameHinglish)
            val chConcepts = concepts.filter { it.chapterId == ch.chapterId }
            val chDone = chConcepts.count { progressById[it.conceptId]?.isRead == true }
            val chMin = chConcepts.sumOf {
                AdaptiveRecommendationEngine.estimateConceptMinutes(it.detailedExplanation.length, it.difficultyLevel)
            }
            val avgDiff = if (chConcepts.isNotEmpty()) chConcepts.map { it.difficultyLevel }.average().toInt() else 1
            val diffLabel = when {
                avgDiff <= 1 -> "Beginner"
                avgDiff <= 2 -> "Easy–Medium"
                avgDiff <= 3 -> "Moderate"
                else -> "Challenging"
            }
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onOpenChapter(ch.chapterId) },
                shape = RoundedCornerShape(AbhyasRadius.card),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(chTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("$chDone/${chConcepts.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    CompactProgressBar(if (chConcepts.isNotEmpty()) chDone.toFloat() / chConcepts.size else 0f)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("$diffLabel · ~$chMin min", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { onPracticeChapter(ch.chapterId) }) { Text("Practise") }
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterDetailScreen(
    chapter: ChapterEntity?,
    language: LanguageCode,
    concepts: List<ConceptEntity>,
    progressById: Map<String, ConceptProgressEntity>,
    onOpenConcept: (String) -> Unit,
    onPracticeChapter: () -> Unit
) {
    val chTitle = chapter?.let { localizedText(language, it.nameEn, it.nameHi, it.nameHinglish).first } ?: "Chapter"
    val done = concepts.count { progressById[it.conceptId]?.isRead == true }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item {
            SectionHeader(chTitle, "$done of ${concepts.size} concepts studied")
            Spacer(Modifier.height(AbhyasSpacing.xs))
            Button(onClick = onPracticeChapter, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Practise this chapter")
            }
        }
        items(concepts, key = { it.conceptId }) { c ->
            val p = progressById[c.conceptId]
            val (cTitle, _) = localizedText(language, c.titleEn, c.titleHi, c.titleHinglish)
            val estMin = AdaptiveRecommendationEngine.estimateConceptMinutes(c.detailedExplanation.length, c.difficultyLevel)
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onOpenConcept(c.conceptId) },
                shape = RoundedCornerShape(AbhyasRadius.card),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Row(
                    Modifier.padding(AbhyasSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)
                ) {
                    Icon(
                        when {
                            p?.isRead == true -> Icons.Outlined.CheckCircle
                            (p?.masteryScore ?: 0.0) > 0.0 -> Icons.Outlined.Timelapse
                            else -> Icons.Outlined.RadioButtonUnchecked
                        },
                        contentDescription = null,
                        tint = if (p?.isRead == true) AbhyasTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(cTitle, style = MaterialTheme.typography.titleMedium)
                        Text("~$estMin min · ${c.learningObjective}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ============================================================================
// CONCEPT DETAIL — Calm Reading Flow + Adaptive Feedback Actions
// ============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConceptDetailScreen(
    conceptId: String,
    language: LanguageCode,
    textScalePct: Int,
    quizSize: Int,
    feedback: AdaptiveFeedbackState,
    repo: StudyRepository,
    nextConceptId: String?,
    onToggleFeedback: (String) -> Unit,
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

    DisposableEffect(Unit) { onDispose { tts?.shutdown() } }
    LaunchedEffect(conceptId) { bundle = repo.getConceptDetail(conceptId, quizSize) }

    val data = bundle ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val c = data.concept
    val (title, fallback) = localizedText(language, c.titleEn, c.titleHi, c.titleHinglish)
    val scale = textScalePct / 100f
    val facts = remember(c.importantFactsJson) { runCatching { json.decodeFromString<List<String>>(c.importantFactsJson) }.getOrDefault(emptyList()) }
    val diagram = remember(c.diagramSpecJson) { if (c.diagramSpecJson.isBlank()) null else runCatching { json.decodeFromString<PackDiagramSpec>(c.diagramSpecJson) }.getOrNull() }
    val showSimpler = conceptId in feedback.simplerExplanationConceptIds || conceptId in feedback.confusingConceptIds
    val showMoreEx = conceptId in feedback.moreExamplesConceptIds

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.md)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Text(c.learningObjective, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (fallback) {
                    Text("English explanation shown (full translation pending review).", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                repo.toggleBookmark("CONCEPT", c.conceptId, data.isBookmarked)
                                bundle = repo.getConceptDetail(conceptId, quizSize)
                                onMessage(if (data.isBookmarked) "Removed from bookmarks" else "Saved to bookmarks")
                            }
                        },
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(if (data.isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (data.isBookmarked) "Saved" else "Save")
                    }
                    OutlinedButton(
                        onClick = {
                            tts?.stop()
                            tts?.shutdown()
                            tts = null
                            var created: TextToSpeech? = null
                            created = TextToSpeech(context) { status ->
                                if (status == TextToSpeech.SUCCESS) {
                                    val locale = if (language == LanguageCode.HI) Locale.forLanguageTag("hi-IN") else Locale.ENGLISH
                                    val avail = created?.setLanguage(locale)
                                    if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
                                        scope.launch { onMessage("Offline voice isn't installed for this language.") }
                                    } else {
                                        created?.speak("$title. ${c.basicExplanation}", TextToSpeech.QUEUE_FLUSH, null, c.conceptId)
                                    }
                                } else {
                                    scope.launch { onMessage("Speech engine unavailable on device.") }
                                }
                            }
                            tts = created
                        },
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Outlined.VolumeUp, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Listen")
                    }
                }
            }
        }

        if (data.prerequisites.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Helpful first:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    data.prerequisites.forEach { pre ->
                        AssistChip(onClick = { onOpenConcept(pre.conceptId) }, label = { Text(pre.titleEn, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(AbhyasSpacing.lg), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
                    Text(if (showSimpler) "Simple Step-by-Step View" else "Core Explanation", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(c.basicExplanation, fontSize = (15.5 * scale).sp, lineHeight = (25 * scale).sp)
                    if (!showSimpler) {
                        Text(c.detailedExplanation, fontSize = (14.5 * scale).sp, lineHeight = (24 * scale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("Quick summary: ${c.quickRecap}", fontSize = (14.5 * scale).sp, fontWeight = FontWeight.Medium)
                    }
                    if (c.analogy.isNotBlank()) {
                        HorizontalDivider(thickness = 0.5.dp)
                        Text("Example / Analogy", style = MaterialTheme.typography.titleMedium)
                        Text(c.analogy, fontSize = (14.5 * scale).sp, lineHeight = (23 * scale).sp)
                    }
                    if (showMoreEx) {
                        HorizontalDivider(thickness = 0.5.dp)
                        Text("Extra Practice Cue", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Try applying '${c.formulaSummary.ifBlank { c.quickRecap }}' on the recall questions below without looking back first.", fontSize = (14 * scale).sp)
                    }
                }
            }
        }

        if (diagram != null) {
            item {
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(diagram.title, style = MaterialTheme.typography.titleMedium)
                        diagram.lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
        }

        if (facts.isNotEmpty() || c.formulaSummary.isNotBlank()) {
            item {
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Key Facts & Formula", style = MaterialTheme.typography.titleMedium)
                        if (c.formulaSummary.isNotBlank()) {
                            Text(c.formulaSummary, fontSize = (15 * scale).sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                        facts.forEach { Text("• $it", fontSize = (14 * scale).sp, lineHeight = (22 * scale).sp) }
                    }
                }
            }
        }

        if (c.commonConfusion.isNotBlank() || c.examinerTraps.isNotBlank()) {
            item {
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = AbhyasTheme.colors.warningBg) {
                    Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Watch Out For Common Mistakes", style = MaterialTheme.typography.titleMedium, color = AbhyasTheme.colors.warningText)
                        if (c.commonConfusion.isNotBlank()) Text(c.commonConfusion, fontSize = (14 * scale).sp, color = AbhyasTheme.colors.warningText)
                        if (c.examinerTraps.isNotBlank()) Text("Exam trap: ${c.examinerTraps}", fontSize = (14 * scale).sp, color = AbhyasTheme.colors.warningText)
                    }
                }
            }
        }

        if (data.microQuizQuestions.isNotEmpty()) {
            item { SectionHeader("Quick Check", "${data.microQuizQuestions.size} short recall questions") }
            items(data.microQuizQuestions, key = { it.question.questionId }) { qwo ->
                val chosen = selectedAnswers[qwo.question.questionId]
                CleanInlineQuestionCard(qwo = qwo, selectedOptionId = chosen) { optId ->
                    selectedAnswers = selectedAnswers + (qwo.question.questionId to optId)
                    scope.launch { repo.recordAttempt(qwo.question, optId, 12_000L, ConfidenceLevel.NOT_PROVIDED, PracticeMode.TOPIC_WISE) }
                }
            }
        }

        // Student adaptive feedback controls
        item {
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                    Text("How did this explanation feel?", style = MaterialTheme.typography.titleMedium)
                    Text("Your feedback adjusts future study suggestions locally on this device.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(selected = conceptId in feedback.confusingConceptIds, onClick = { onToggleFeedback("CONFUSING") }, label = { Text("Confusing") })
                        FilterChip(selected = conceptId in feedback.simplerExplanationConceptIds, onClick = { onToggleFeedback("SIMPLER") }, label = { Text("Simpler view") })
                        FilterChip(selected = conceptId in feedback.moreExamplesConceptIds, onClick = { onToggleFeedback("MORE_EXAMPLES") }, label = { Text("More examples") })
                        FilterChip(selected = conceptId in feedback.tooHardConceptIds, onClick = { onToggleFeedback("TOO_HARD") }, label = { Text("Too hard") })
                        FilterChip(selected = conceptId in feedback.tooEasyConceptIds, onClick = { onToggleFeedback("TOO_EASY") }, label = { Text("Too easy") })
                    }
                    TextButton(onClick = onReportIssue) { Text("Report a wrong answer or error") }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                Button(
                    onClick = {
                        scope.launch {
                            repo.markConceptRead(c.conceptId)
                            bundle = repo.getConceptDetail(conceptId, quizSize)
                            onMessage("Marked complete & added to revision")
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (data.progress?.isRead == true) "Completed ✓" else "Mark Complete")
                }
                if (nextConceptId != null) {
                    FilledTonalButton(
                        onClick = { onOpenConcept(nextConceptId) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Next →") }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("My Notes", style = MaterialTheme.typography.titleMedium)
                    data.notes.forEach { n -> Text("• ${n.body}", style = MaterialTheme.typography.bodyMedium) }
                    OutlinedTextField(value = noteInput, onValueChange = { noteInput = it }, label = { Text("Add a personal note") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (noteInput.isNotBlank()) {
                                scope.launch {
                                    repo.saveNote(c.conceptId, noteInput)
                                    noteInput = ""
                                    bundle = repo.getConceptDetail(conceptId, quizSize)
                                    onMessage("Note saved offline")
                                }
                            }
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Save Note") }
                }
            }
        }

        item { GentleDraftNotice("Draft study content — awaiting independent expert review.") }
    }
}

@Composable
private fun CleanInlineQuestionCard(
    qwo: QuestionWithOptions,
    selectedOptionId: String?,
    onSelect: (String) -> Unit
) {
    val q = qwo.question
    Surface(
        shape = RoundedCornerShape(AbhyasRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
            Text(q.bodyEn, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            qwo.options.forEach { opt ->
                val isSelected = selectedOptionId == opt.optionId
                val isCorrect = opt.optionId == q.correctOptionId
                val border = when {
                    selectedOptionId == null -> BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                    isCorrect -> BorderStroke(1.5.dp, AbhyasTheme.colors.success)
                    isSelected -> BorderStroke(1.5.dp, AbhyasTheme.colors.error)
                    else -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = selectedOptionId == null) { onSelect(opt.optionId) },
                    shape = RoundedCornerShape(AbhyasRadius.small),
                    color = when {
                        selectedOptionId != null && isCorrect -> AbhyasTheme.colors.successBg
                        selectedOptionId != null && isSelected -> AbhyasTheme.colors.errorBg
                        else -> MaterialTheme.colorScheme.background
                    },
                    border = border
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${opt.optionId}. ${opt.textEn}", style = MaterialTheme.typography.bodyMedium, fontWeight = if (isSelected || (selectedOptionId != null && isCorrect)) FontWeight.SemiBold else FontWeight.Normal)
                        if (selectedOptionId != null && !isCorrect && opt.incorrectExplanation.isNotBlank()) {
                            Text(opt.incorrectExplanation, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (selectedOptionId != null) {
                Text(
                    q.correctExplanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selectedOptionId == q.correctOptionId) AbhyasTheme.colors.success else AbhyasTheme.colors.error
                )
            }
        }
    }
}

// ============================================================================
// PRACTICE HUB — 6 Student-Intent Cards (Replaces Flat 13-Mode List)
// ============================================================================

@Composable
fun PracticeHubScreen(
    strings: LocalizedStrings,
    questionsCount: Int,
    chapters: List<ChapterEntity>,
    language: LanguageCode,
    bookmarksCount: Int,
    mistakesCount: Int,
    difficultyGuidance: DifficultyGuidance,
    onSelectMode: (PracticeMode, String?) -> Unit,
    onOpenMock: () -> Unit,
    onOpenExams: () -> Unit
) {
    var showChapterPicker by remember { mutableStateOf(false) }

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item { SectionHeader(strings.navPractice, "Choose how you want to practise today") }

        if (questionsCount == 0) {
            item {
                GuidedEmptyState(
                    title = strings.noContentTitle,
                    body = strings.noContentBody,
                    actionLabel = "Switch Exam",
                    onAction = onOpenExams
                )
            }
            return@AbhyasResponsiveColumn
        }

        item {
            Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.primaryContainer) {
                Row(Modifier.padding(AbhyasSpacing.md), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AbhyasSpacing.xs)) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(difficultyGuidance.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        item {
            IntentActionCard(
                icon = Icons.Outlined.Lightbulb,
                title = "Learn through questions",
                subtitle = "Fresh unseen questions with step-by-step explanations",
                onClick = { onSelectMode(PracticeMode.UNSEEN_ONLY, null) }
            )
        }
        item {
            IntentActionCard(
                icon = Icons.Outlined.MenuBook,
                title = "Practise a chapter",
                subtitle = "Pick one chapter and focus calmly",
                badgeText = "${chapters.size} chapters",
                onClick = { showChapterPicker = true }
            )
        }
        item {
            IntentActionCard(
                icon = Icons.Outlined.TrendingUp,
                title = "Improve weak areas",
                subtitle = "Adaptive set prioritising concepts you miss most",
                onClick = { onSelectMode(PracticeMode.WEAK_CONCEPT, null) }
            )
        }
        item {
            IntentActionCard(
                icon = Icons.Outlined.Replay,
                title = "Review incorrect answers",
                subtitle = "Re-try questions you got wrong earlier",
                badgeText = if (mistakesCount > 0) "$mistakesCount" else null,
                onClick = { onSelectMode(PracticeMode.INCORRECT_REPLAY, null) }
            )
        }
        item {
            IntentActionCard(
                icon = Icons.Outlined.Shuffle,
                title = "Attempt mixed questions",
                subtitle = "Shuffle all topics to simulate real recall",
                badgeText = "$questionsCount Qs",
                onClick = { onSelectMode(PracticeMode.RANDOMIZED, null) }
            )
        }
        item {
            IntentActionCard(
                icon = Icons.Outlined.Timer,
                title = "Take a timed exam",
                subtitle = "Exam-pattern mock with negative marking & auto-save",
                onClick = onOpenMock
            )
        }
        if (bookmarksCount > 0) {
            item {
                IntentActionCard(
                    icon = Icons.Outlined.Bookmark,
                    title = "Saved questions",
                    subtitle = "Practise questions you bookmarked earlier",
                    badgeText = "$bookmarksCount",
                    onClick = { onSelectMode(PracticeMode.BOOKMARKED, null) }
                )
            }
        }
        item { GentleDraftNotice(strings.draftBanner) }
    }

    if (showChapterPicker) {
        AlertDialog(
            onDismissRequest = { showChapterPicker = false },
            title = { Text("Choose a chapter") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    chapters.forEach { ch ->
                        val (t, _) = localizedText(language, ch.nameEn, ch.nameHi, ch.nameHinglish)
                        TextButton(
                            onClick = {
                                showChapterPicker = false
                                onSelectMode(PracticeMode.CHAPTER_WISE, ch.chapterId)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(t, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showChapterPicker = false }) { Text("Close") } }
        )
    }
}

@Composable
fun PracticeSessionScreen(
    mode: PracticeMode,
    chapterId: String?,
    examId: String,
    language: LanguageCode,
    repo: StudyRepository,
    onExit: () -> Unit,
    onMessage: (String) -> Unit,
    onReport: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var sessionQs by remember { mutableStateOf<List<QuestionWithOptions>?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var confidence by remember { mutableStateOf(ConfidenceLevel.NOT_PROVIDED) }
    var startMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastDiag by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(mode, examId, chapterId) {
        sessionQs = repo.buildPracticeSession(examId, mode, count = 10, chapterIdFilter = chapterId)
        startMs = System.currentTimeMillis()
    }

    val list = sessionQs ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (list.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            GuidedEmptyState(
                title = "No questions in this set yet",
                body = "Try mixed practice first to build your question history, bookmarks, or mistake list.",
                actionLabel = "Go Back",
                onAction = onExit
            )
        }
        return
    }

    val qwo = list[index]
    val (qBody, _) = localizedText(language, qwo.question.bodyEn, qwo.question.bodyHi, qwo.question.bodyHinglish)

    AbhyasResponsiveColumn(verticalArrangement = Arrangement.spacedBy(AbhyasSpacing.sm)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Question ${index + 1} of ${list.size}", style = MaterialTheme.typography.titleMedium)
                StatusPill(qwo.question.archetype.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() })
            }
            Spacer(Modifier.height(6.dp))
            CompactProgressBar((index + 1).toFloat() / list.size)
        }
        item {
            Text(qBody, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
        if (selected == null) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Confidence:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(ConfidenceLevel.LOW to "Guessing", ConfidenceLevel.MEDIUM to "Unsure", ConfidenceLevel.HIGH to "Sure").forEach { (lvl, lbl) ->
                        FilterChip(selected = confidence == lvl, onClick = { confidence = lvl }, label = { Text(lbl) })
                    }
                }
            }
        }
        items(qwo.options, key = { it.optionId }) { opt ->
            val isSel = selected == opt.optionId
            val isRight = opt.optionId == qwo.question.correctOptionId
            val border = when {
                selected == null -> BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                isRight -> BorderStroke(1.5.dp, AbhyasTheme.colors.success)
                isSel -> BorderStroke(1.5.dp, AbhyasTheme.colors.error)
                else -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
            val (optText, _) = localizedText(language, opt.textEn, opt.textHi, opt.textHinglish)
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(enabled = selected == null) {
                    selected = opt.optionId
                    val elapsed = System.currentTimeMillis() - startMs
                    scope.launch {
                        val att = repo.recordAttempt(qwo.question, opt.optionId, elapsed, confidence, mode)
                        lastDiag = att.mistakeCategory
                    }
                },
                shape = RoundedCornerShape(AbhyasRadius.small),
                color = when {
                    selected != null && isRight -> AbhyasTheme.colors.successBg
                    selected != null && isSel -> AbhyasTheme.colors.errorBg
                    else -> MaterialTheme.colorScheme.surface
                },
                border = border
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${opt.optionId}. $optText", style = MaterialTheme.typography.bodyLarge)
                    if (selected != null && !isRight && opt.incorrectExplanation.isNotBlank()) {
                        Text(opt.incorrectExplanation, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        if (selected != null) {
            item {
                Surface(shape = RoundedCornerShape(AbhyasRadius.card), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.padding(AbhyasSpacing.md), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (selected == qwo.question.correctOptionId) "Correct!" else "Correct answer: ${qwo.question.correctOptionId}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected == qwo.question.correctOptionId) AbhyasTheme.colors.success else AbhyasTheme.colors.error
                        )
                        Text(qwo.question.correctExplanation, style = MaterialTheme.typography.bodyMedium)
                        if (qwo.question.commonTrap.isNotBlank()) {
                            Text("Watch out: ${qwo.question.commonTrap}", style = MaterialTheme.typography.labelMedium, color = AbhyasTheme.colors.warningText)
                        }
                        if (lastDiag != null) {
                            Text("Likely reason: ${lastDiag!!.replace("_", " ").lowercase()}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        scope.launch {
                            repo.toggleBookmark("QUESTION", qwo.question.questionId, false)
                            onMessage("Question saved")
                        }
                    }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Save") }
                    OutlinedButton(onClick = { onReport(qwo.question.questionId) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Report") }
                    Button(
                        onClick = {
                            if (index < list.lastIndex) {
                                index++
                                selected = null
                                confidence = ConfidenceLevel.NOT_PROVIDED
                                lastDiag = null
                                startMs = System.currentTimeMillis()
                            } else {
                                onMessage("Session finished — progress saved!")
                                onExit()
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text(if (index < list.lastIndex) "Next →" else "Finish") }
                }
            }
        }
    }
}
