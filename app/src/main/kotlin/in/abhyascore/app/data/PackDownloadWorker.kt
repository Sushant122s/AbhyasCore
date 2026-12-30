package `in`.abhyascore.app.data

import android.content.Context
import androidx.work.*
import `in`.abhyascore.app.AbhyasCoreApp
import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.content.ResumableFileDownloader
import `in`.abhyascore.core.content.SafePackUnpacker
import `in`.abhyascore.core.database.AbhyasDatabase
import `in`.abhyascore.core.database.entities.DownloadTaskEntity
import `in`.abhyascore.core.database.entities.UpdateHistoryEntity
import java.io.File
import java.util.UUID

/**
 * Resumable WorkManager worker for optional large content packs (data-only).
 * Never executes downloaded code and never modifies student-owned Zone 2 tables.
 */
class PackDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getString(KEY_TASK_ID) ?: return Result.failure()
        val packId = inputData.getString(KEY_PACK_ID) ?: return Result.failure()
        val version = inputData.getString(KEY_VERSION) ?: return Result.failure()
        val url = inputData.getString(KEY_URL) ?: return Result.failure()
        val sha256 = inputData.getString(KEY_SHA256) ?: ""
        val totalBytes = inputData.getLong(KEY_TOTAL_BYTES, 0L)

        // Reuse singleton AppContainer database instead of opening a duplicate Room instance.
        val db = (applicationContext as? AbhyasCoreApp)?.container?.database
            ?: AbhyasDatabase.create(applicationContext)
        val studentDao = db.studentDao()
        val downloadsDir = File(applicationContext.filesDir, "pack_downloads/$packId")
        val stagingDir = File(applicationContext.filesDir, "packs_staging/${packId}_$version")
        val partFile = File(downloadsDir, "$packId-$version.zip.part")
        val finalZip = File(downloadsDir, "$packId-$version.zip")

        studentDao.upsertDownloadTask(
            DownloadTaskEntity(
                taskId = taskId, packId = packId, version = version, url = url,
                targetPath = finalZip.absolutePath, totalBytes = totalBytes,
                downloadedBytes = if (partFile.exists()) partFile.length() else 0L,
                sha256Expected = sha256, status = "DOWNLOADING",
                retryCount = runAttemptCount, errorMessage = null,
                updatedAt = System.currentTimeMillis()
            )
        )

        val downloadRes = ResumableFileDownloader.downloadWithVerify(
            url = url,
            partFile = partFile,
            finalFile = finalZip,
            expectedSizeBytes = totalBytes,
            expectedSha256 = sha256
        )

        if (downloadRes is AppResult.Failure) {
            studentDao.upsertDownloadTask(
                DownloadTaskEntity(
                    taskId = taskId, packId = packId, version = version, url = url,
                    targetPath = finalZip.absolutePath, totalBytes = totalBytes,
                    downloadedBytes = if (partFile.exists()) partFile.length() else 0L,
                    sha256Expected = sha256, status = "FAILED",
                    retryCount = runAttemptCount, errorMessage = downloadRes.error.message,
                    updatedAt = System.currentTimeMillis()
                )
            )
            return if (runAttemptCount < 3) Result.retry() else Result.failure()
        }

        val unpackRes = finalZip.inputStream().use { SafePackUnpacker.extractSafely(it, stagingDir) }
        val outcome = when (unpackRes) {
            is AppResult.Success -> {
                studentDao.upsertDownloadTask(
                    DownloadTaskEntity(
                        taskId = taskId, packId = packId, version = version, url = url,
                        targetPath = stagingDir.absolutePath, totalBytes = totalBytes,
                        downloadedBytes = totalBytes, sha256Expected = sha256,
                        status = "STAGED_VERIFIED", retryCount = runAttemptCount,
                        errorMessage = null, updatedAt = System.currentTimeMillis()
                    )
                )
                studentDao.insertUpdateHistory(
                    UpdateHistoryEntity(
                        historyId = UUID.randomUUID().toString(),
                        updateType = "CONTENT_PACK", targetId = packId,
                        fromVersion = null, toVersion = version,
                        outcome = "STAGED_VERIFIED",
                        details = "Downloaded, SHA-256 checked, and safely unpacked (${unpackRes.data.size} files).",
                        occurredAt = System.currentTimeMillis()
                    )
                )
                Result.success()
            }
            is AppResult.Failure -> {
                studentDao.insertUpdateHistory(
                    UpdateHistoryEntity(
                        historyId = UUID.randomUUID().toString(),
                        updateType = "CONTENT_PACK", targetId = packId,
                        fromVersion = null, toVersion = version,
                        outcome = "REJECTED",
                        details = unpackRes.error.message,
                        occurredAt = System.currentTimeMillis()
                    )
                )
                Result.failure()
            }
        }
        finalZip.delete()
        return outcome
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_PACK_ID = "pack_id"
        const val KEY_VERSION = "version"
        const val KEY_URL = "url"
        const val KEY_SHA256 = "sha256"
        const val KEY_TOTAL_BYTES = "total_bytes"

        fun enqueue(
            context: Context,
            packId: String,
            version: String,
            url: String,
            sha256: String,
            totalBytes: Long,
            wifiOnly: Boolean
        ) {
            val taskId = "${packId}_$version"
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                .setRequiresStorageNotLow(true)
                .build()
            val req = OneTimeWorkRequestBuilder<PackDownloadWorker>()
                .setConstraints(constraints)
                .setInputData(
                    workDataOf(
                        KEY_TASK_ID to taskId,
                        KEY_PACK_ID to packId,
                        KEY_VERSION to version,
                        KEY_URL to url,
                        KEY_SHA256 to sha256,
                        KEY_TOTAL_BYTES to totalBytes
                    )
                )
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("pack_dl_$taskId", ExistingWorkPolicy.KEEP, req)
        }
    }
}
