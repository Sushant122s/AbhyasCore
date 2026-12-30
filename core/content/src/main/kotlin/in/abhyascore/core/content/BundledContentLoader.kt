package `in`.abhyascore.core.content

import android.content.Context
import androidx.room.withTransaction
import `in`.abhyascore.core.common.*
import `in`.abhyascore.core.database.AbhyasDatabase
import `in`.abhyascore.core.database.entities.*
import `in`.abhyascore.domain.engines.QuestionEngine
import `in`.abhyascore.domain.engines.SearchNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Loads the bundled exam registry and vertical-slice DRAFT content pack from app assets
 * into Zone 1 (Content) tables inside Room transactions.
 * NEVER touches Zone 2 (Student-owned) tables.
 */
class BundledContentLoader(
    private val context: Context,
    private val database: AbhyasDatabase
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun ensureSeeded(): AppResult<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val contentDao = database.contentDao()
            seedExamRegistry()
            val installed = contentDao.getInstalledPack(DEMO_PACK_ID)
            val bundledVersionCode = runCatching {
                val manifestRaw = context.assets.open("$DEMO_PACK_ASSET_PATH/manifest.json")
                    .bufferedReader().use { it.readText() }
                json.decodeFromString<PackManifest>(manifestRaw).versionCode
            }.getOrDefault(0)
            if (installed == null || contentDao.countConcepts() == 0 || bundledVersionCode > installed.versionCode) {
                importAssetPack(DEMO_PACK_ASSET_PATH)
            }
            Unit
        }.fold(
            onSuccess = { AppResult.Success(Unit) },
            onFailure = { AppResult.Failure(AppError.Database("Failed to seed bundled offline content: ${it.message}", it)) }
        )
    }

    private suspend fun seedExamRegistry() {
        val raw = context.assets.open("exam-registry/exams.json").bufferedReader().use { it.readText() }
        val registry = json.decodeFromString<ExamRegistryFile>(raw)
        val examEntities = registry.exams.map { e ->
            ExamEntity(
                examId = e.examId,
                officialName = e.officialName,
                category = e.category.name,
                formatType = e.formatType.name,
                description = e.description,
                applicableYear = e.applicableYear,
                syllabusVersion = e.syllabusVersion,
                configVersion = e.configVersion,
                sourceTitle = e.sourceTitle,
                sourceUrl = e.sourceUrl,
                sourceDate = e.sourceDate,
                validFrom = e.validFrom,
                validUntil = e.validUntil,
                lastVerifiedAt = e.lastVerifiedAt,
                verificationStatus = e.verificationStatus.name,
                staleStatus = e.staleStatus,
                availableLanguagesJson = json.encodeToString(e.availableLanguages),
                contentAvailable = e.contentAvailable
            )
        }
        val ruleEntities = registry.exams.flatMap { e ->
            e.sections.mapIndexed { idx, s ->
                ExamRuleEntity(
                    ruleId = "${e.examId}_${s.sectionId}",
                    examId = e.examId,
                    sectionId = s.sectionId,
                    sectionName = s.sectionName,
                    questionCount = s.questionCount,
                    maxMarks = s.maxMarks,
                    durationMinutes = s.durationMinutes,
                    marksCorrect = s.marksCorrect,
                    marksIncorrect = s.marksIncorrect,
                    marksUnattempted = s.marksUnattempted,
                    sectionalTimingLocked = s.sectionalTimingLocked,
                    allowBackNavigation = s.allowBackNavigation,
                    displayOrder = if (s.displayOrder == 0) idx else s.displayOrder
                )
            }
        }
        database.withTransaction {
            database.contentDao().upsertExams(examEntities)
            if (ruleEntities.isNotEmpty()) {
                database.contentDao().upsertExamRules(ruleEntities)
            }
        }
    }

    private suspend fun importAssetPack(assetDir: String) {
        val assets = context.assets
        val manifestRaw = assets.open("$assetDir/manifest.json").bufferedReader().use { it.readText() }
        val conceptsRaw = assets.open("$assetDir/concepts.json").bufferedReader().use { it.readText() }
        val questionsRaw = assets.open("$assetDir/questions.json").bufferedReader().use { it.readText() }
        val cardsRaw = assets.open("$assetDir/cards.json").bufferedReader().use { it.readText() }
        val termsRaw = assets.open("$assetDir/terminology.json").bufferedReader().use { it.readText() }
        val sourcesRaw = assets.open("$assetDir/sources.json").bufferedReader().use { it.readText() }

        val manifest = json.decodeFromString<PackManifest>(manifestRaw)
        val conceptsFile = json.decodeFromString<ContentPackConceptsFile>(conceptsRaw)
        val questions = json.decodeFromString<List<PackQuestion>>(questionsRaw)
        val cards = json.decodeFromString<List<PackRevisionCard>>(cardsRaw)
        val terms = json.decodeFromString<List<PackTerm>>(termsRaw)
        val sources = json.decodeFromString<List<PackSource>>(sourcesRaw)

        val subjectEntities = conceptsFile.subjects.map {
            SubjectEntity(it.subjectId, it.examId, it.nameEn, it.nameHi, it.nameHinglish, it.displayOrder)
        }
        val chapterEntities = conceptsFile.chapters.map {
            ChapterEntity(it.chapterId, it.subjectId, it.nameEn, it.nameHi, it.nameHinglish, it.displayOrder, it.syllabusRef)
        }
        val topicEntities = conceptsFile.topics.map {
            TopicEntity(it.topicId, it.chapterId, it.nameEn, it.nameHi, it.nameHinglish, it.displayOrder)
        }
        val conceptEntities = conceptsFile.concepts.map { c ->
            val searchable = SearchNormalizer.normalize(
                "${c.titleEn} ${c.titleHi} ${c.titleHinglish} ${c.basicExplanation} ${c.formulaSummary} ${c.examinerTraps}"
            )
            ConceptEntity(
                conceptId = c.conceptId, topicId = c.topicId, chapterId = c.chapterId,
                subjectId = c.subjectId, examId = c.examId,
                titleEn = c.titleEn, titleHi = c.titleHi, titleHinglish = c.titleHinglish,
                learningObjective = c.learningObjective, difficultyLevel = c.difficultyLevel,
                basicExplanation = c.basicExplanation, detailedExplanation = c.detailedExplanation,
                analogy = c.analogy, importantFactsJson = json.encodeToString(c.importantFacts),
                commonConfusion = c.commonConfusion, examinerTraps = c.examinerTraps,
                exceptions = c.exceptions, quickRecap = c.quickRecap, formulaSummary = c.formulaSummary,
                diagramSpecJson = c.diagramSpec?.let { json.encodeToString(it) } ?: "",
                tableSpecJson = c.tableSpec?.let { json.encodeToString(it) } ?: "",
                searchText = searchable, contentVersion = c.contentVersion,
                approvalStatus = c.approvalStatus.name, aiAuditStatus = c.aiAuditStatus,
                expertReviewStatus = c.expertReviewStatus, sourceId = c.sourceId,
                licenseStatus = c.licenseStatus.name
            )
        }
        val prereqs = conceptsFile.concepts.flatMap { c ->
            c.prerequisiteIds.map { pid -> ConceptPrerequisiteEntity(c.conceptId, pid) }
        }
        val questionEntities = questions.map { q ->
            val fp = q.duplicateFingerprint.ifBlank {
                QuestionEngine.duplicateFingerprint(q.bodyEn, q.options.map { it.textEn })
            }
            val searchable = SearchNormalizer.normalize("${q.bodyEn} ${q.bodyHi} ${q.bodyHinglish} ${q.commonTrap}")
            QuestionEntity(
                questionId = q.questionId, conceptId = q.conceptId, examId = q.examId,
                subjectId = q.subjectId, chapterId = q.chapterId, topicId = q.topicId,
                archetype = q.archetype.name, difficultyLevel = q.difficultyLevel,
                language = q.language, bodyEn = q.bodyEn, bodyHi = q.bodyHi, bodyHinglish = q.bodyHinglish,
                correctOptionId = q.correctOptionId, correctExplanation = q.correctExplanation,
                commonTrap = q.commonTrap, numericAnswer = q.numericAnswer,
                duplicateFingerprint = fp, contentVersion = q.contentVersion,
                approvalStatus = q.approvalStatus.name, aiAuditStatus = q.aiAuditStatus,
                expertReviewStatus = q.expertReviewStatus, reviewerId = q.reviewerId,
                reviewedAt = q.reviewedAt, sourceId = q.sourceId, licenseStatus = q.licenseStatus.name,
                isHighRisk = q.isHighRisk, searchText = searchable
            )
        }
        val optionEntities = questions.flatMap { q ->
            q.options.mapIndexed { idx, opt ->
                QuestionOptionEntity(
                    questionId = q.questionId, optionId = opt.optionId, displayOrder = idx,
                    textEn = opt.textEn, textHi = opt.textHi, textHinglish = opt.textHinglish,
                    incorrectExplanation = opt.incorrectExplanation
                )
            }
        }
        val cardEntities = cards.map {
            RevisionCardEntity(it.cardId, it.conceptId, it.prompt, it.answer, it.cardType, it.language, it.approvalStatus.name)
        }
        val termEntities = terms.map {
            TerminologyEntity(it.termId, it.termEn, it.termHi, it.termHinglish, it.definition, it.subjectArea, it.languageReviewStatus)
        }
        val sourceEntities = sources.map {
            SourceEntity(
                it.sourceId, it.title, it.url, it.organization, it.publicationDate,
                it.accessDate, it.edition, it.licenseType, it.commercialOk, it.attributionRequired
            )
        }
        val packEntity = InstalledPackEntity(
            packId = manifest.packId, examId = manifest.examId, subjectId = manifest.subjectId,
            title = manifest.title, version = manifest.version, versionCode = manifest.versionCode,
            schemaVersion = manifest.schemaVersion, language = manifest.language,
            sizeBytes = manifest.sizeBytes,
            sha256 = SafePackUnpacker.sha256Hex(manifestRaw.toByteArray(Charsets.UTF_8)),
            signatureStatus = "BUNDLED_DRAFT_UNSIGNED",
            approvalStatus = manifest.approvalStatus.name,
            expertReviewStatus = manifest.expertReviewStatus,
            conceptCount = conceptEntities.size,
            questionCount = questionEntities.size,
            previousVersion = null,
            installedAt = System.currentTimeMillis(),
            status = "INSTALLED_BUNDLED_DEMO"
        )

        database.withTransaction {
            val dao = database.contentDao()
            dao.upsertSources(sourceEntities)
            dao.upsertSubjects(subjectEntities)
            dao.upsertChapters(chapterEntities)
            dao.upsertTopics(topicEntities)
            dao.upsertConcepts(conceptEntities)
            if (prereqs.isNotEmpty()) dao.upsertPrerequisites(prereqs)
            dao.upsertQuestions(questionEntities)
            dao.upsertQuestionOptions(optionEntities)
            dao.upsertRevisionCards(cardEntities)
            dao.upsertTerminology(termEntities)
            dao.upsertInstalledPack(packEntity)
        }
    }

    companion object {
        const val DEMO_PACK_ID = "ssc_cgl_t1_vertical_slice_draft"
        const val DEMO_PACK_ASSET_PATH = "packs/ssc-cgl-vertical-slice"
    }
}
