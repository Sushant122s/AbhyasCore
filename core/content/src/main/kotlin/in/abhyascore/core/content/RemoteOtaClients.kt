package `in`.abhyascore.core.content

import `in`.abhyascore.core.common.AppError
import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.common.PackManifest
import `in`.abhyascore.domain.engines.ManifestSignatureVerifier
import `in`.abhyascore.domain.engines.ManifestValidationResult
import `in`.abhyascore.domain.engines.PackManifestValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URI
import kotlin.coroutines.coroutineContext

/**
 * Remote Content OTA catalog (strictly DATA ONLY — zero executable code).
 * Signature covers [canonicalCatalogJsonBytes] before any pack URL or checksum is trusted.
 */
@Serializable
data class RemoteContentCatalog(
    val catalogVersion: Int,
    val generatedAt: String,
    val expiresAt: String = "",
    val signatureKeyId: String = "",
    val signatureBase64: String = "",
    val packs: List<RemotePackEntry> = emptyList()
)

@Serializable
data class RemotePackEntry(
    val manifest: PackManifest,
    val downloadUrl: String
)

/**
 * Strictly separated App Binary Update manifest (Track A sideload metadata).
 * Never shares endpoints, formats, or permissions with Content OTA packs.
 */
@Serializable
data class AppReleaseManifest(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val minSupportedVersionCode: Int,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkSha256: String,
    val expectedSignerSha256: String = "",
    val publishedAt: String,
    val isPrerelease: Boolean = false
)

object SecureUrlPolicy {
    fun isTrustedHttpsUrl(raw: String): Boolean {
        if (raw.isBlank()) return false
        return runCatching {
            val uri = URI(raw.trim())
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }
}

class RemoteContentManifestClient(
    private val signatureVerifier: ManifestSignatureVerifier,
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    /**
     * Fetches and validates a signed content catalog over HTTPS only.
     * Fails closed if URL is blank/non-HTTPS, signature is missing/invalid, or pack compatibility fails.
     */
    suspend fun fetchAndVerifyCatalog(
        manifestUrl: String,
        appVersionCode: Int,
        supportedSchemaVersion: Int,
        installedVersions: Map<String, Int>,
        nowEpochMillis: Long
    ): AppResult<RemoteContentCatalog> = withContext(Dispatchers.IO) {
        if (!SecureUrlPolicy.isTrustedHttpsUrl(manifestUrl)) {
            return@withContext AppResult.Failure(
                AppError.Security("Content OTA URL must use HTTPS (currently unset or invalid).")
            )
        }
        val raw = when (val res = fetchTextHttps(manifestUrl)) {
            is AppResult.Success -> res.data
            is AppResult.Failure -> return@withContext res
        }
        verifyCatalogJson(
            rawJson = raw,
            appVersionCode = appVersionCode,
            supportedSchemaVersion = supportedSchemaVersion,
            installedVersions = installedVersions,
            nowEpochMillis = nowEpochMillis
        )
    }

    fun verifyCatalogJson(
        rawJson: String,
        appVersionCode: Int,
        supportedSchemaVersion: Int,
        installedVersions: Map<String, Int>,
        nowEpochMillis: Long
    ): AppResult<RemoteContentCatalog> {
        val catalog = runCatching { json.decodeFromString<RemoteContentCatalog>(rawJson) }.getOrElse {
            return AppResult.Failure(AppError.Validation("Malformed content catalog JSON: ${it.message}"))
        }
        if (catalog.signatureKeyId.isBlank() || catalog.signatureBase64.isBlank()) {
            return AppResult.Failure(AppError.Security("Catalog rejected: missing cryptographic signature."))
        }
        val sigOk = signatureVerifier.verify(
            manifestCanonicalBytes = rawJson.toByteArray(Charsets.UTF_8),
            keyId = catalog.signatureKeyId,
            signatureBase64 = catalog.signatureBase64
        )
        if (!sigOk) {
            return AppResult.Failure(
                AppError.Security("Catalog signature invalid or key '${catalog.signatureKeyId}' not trusted (fail-closed).")
            )
        }
        for (entry in catalog.packs) {
            if (!SecureUrlPolicy.isTrustedHttpsUrl(entry.downloadUrl)) {
                return AppResult.Failure(AppError.Security("Pack '${entry.manifest.packId}' download URL is not HTTPS."))
            }
            val check = PackManifestValidator.validate(
                manifest = entry.manifest,
                appVersionCode = appVersionCode,
                supportedSchemaVersion = supportedSchemaVersion,
                installedVersionCode = installedVersions[entry.manifest.packId],
                installedPackIds = installedVersions.keys,
                nowEpochMillis = nowEpochMillis,
                requireSignature = false
            )
            if (check is ManifestValidationResult.Invalid) {
                return AppResult.Failure(
                    AppError.Compatibility("Pack '${entry.manifest.packId}' rejected: ${check.reasons.joinToString("; ")}")
                )
            }
        }
        return AppResult.Success(catalog)
    }
}

class RemoteAppReleaseClient(
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    suspend fun fetchReleaseInfo(releaseManifestUrl: String): AppResult<AppReleaseManifest> =
        withContext(Dispatchers.IO) {
            if (!SecureUrlPolicy.isTrustedHttpsUrl(releaseManifestUrl)) {
                return@withContext AppResult.Failure(
                    AppError.Security("App release manifest URL must use HTTPS.")
                )
            }
            val raw = when (val res = fetchTextHttps(releaseManifestUrl)) {
                is AppResult.Success -> res.data
                is AppResult.Failure -> return@withContext res
            }
            parseReleaseJson(raw)
        }

    fun parseReleaseJson(rawJson: String): AppResult<AppReleaseManifest> {
        val manifest = runCatching { json.decodeFromString<AppReleaseManifest>(rawJson) }.getOrElse {
            return AppResult.Failure(AppError.Validation("Malformed app release manifest: ${it.message}"))
        }
        if (!SecureUrlPolicy.isTrustedHttpsUrl(manifest.apkDownloadUrl)) {
            return AppResult.Failure(AppError.Security("APK download URL must use HTTPS."))
        }
        if (manifest.apkSha256.length != 64) {
            return AppResult.Failure(AppError.Validation("APK SHA-256 must be 64 hex characters."))
        }
        return AppResult.Success(manifest)
    }

    fun isUpdateAvailable(currentVersionCode: Int, remote: AppReleaseManifest): Boolean =
        remote.latestVersionCode > currentVersionCode

    fun isBelowMinimumSupported(currentVersionCode: Int, remote: AppReleaseManifest): Boolean =
        currentVersionCode < remote.minSupportedVersionCode
}

/**
 * Resumable HTTPS file downloader using HTTP Range requests, .part staging,
 * storage space guard, coroutine cancellation support, and final SHA-256 verification.
 */
object ResumableFileDownloader {

    suspend fun downloadWithVerify(
        url: String,
        partFile: File,
        finalFile: File,
        expectedSizeBytes: Long,
        expectedSha256: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): AppResult<File> = withContext(Dispatchers.IO) {
        if (!SecureUrlPolicy.isTrustedHttpsUrl(url)) {
            return@withContext AppResult.Failure(AppError.Security("Refusing non-HTTPS download URL."))
        }
        val parent = finalFile.parentFile ?: partFile.parentFile
        if (parent != null) {
            parent.mkdirs()
            if (!SafePackUnpacker.hasSufficientStorage(parent, expectedSizeBytes)) {
                return@withContext AppResult.Failure(AppError.Storage("Insufficient free storage for safe download & staging."))
            }
        }
        var existingBytes = if (partFile.exists()) partFile.length() else 0L
        var conn: HttpURLConnection? = null
        try {
            conn = (URI(url).toURL().openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                if (existingBytes > 0L) {
                    setRequestProperty("Range", "bytes=$existingBytes-")
                }
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_OK && existingBytes > 0L) {
                // Server ignored Range — restart cleanly
                existingBytes = 0L
                partFile.delete()
            } else if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) {
                return@withContext AppResult.Failure(AppError.Offline("Download failed with HTTP $code"))
            }

            RandomAccessFile(partFile, "rw").use { raf ->
                raf.seek(existingBytes)
                conn.inputStream.buffered().use { input ->
                    val buf = ByteArray(8192)
                    var total = existingBytes
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buf)
                        if (read <= 0) break
                        raf.write(buf, 0, read)
                        total += read
                        onProgress(total, expectedSizeBytes)
                    }
                }
            }
            val actualHash = SafePackUnpacker.sha256Hex(partFile)
            if (expectedSha256.isNotBlank() && !actualHash.equals(expectedSha256, ignoreCase = true)) {
                partFile.delete()
                return@withContext AppResult.Failure(
                    AppError.Security("Downloaded file SHA-256 mismatch; corrupted payload deleted.")
                )
            }
            if (finalFile.exists()) finalFile.delete()
            if (!partFile.renameTo(finalFile)) {
                return@withContext AppResult.Failure(AppError.Storage("Could not move verified file into place."))
            }
            AppResult.Success(finalFile)
        } catch (ce: kotlinx.coroutines.CancellationException) {
            throw ce
        } catch (exc: Exception) {
            AppResult.Failure(AppError.Offline("Download interrupted (resumable .part preserved): ${exc.message}"))
        } finally {
            conn?.disconnect()
        }
    }
}

private fun fetchTextHttps(url: String): AppResult<String> {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URI(url).toURL().openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
        }
        val code = conn.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            return AppResult.Failure(AppError.Offline("Remote manifest returned HTTP $code"))
        }
        val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        AppResult.Success(body)
    } catch (exc: Exception) {
        AppResult.Failure(AppError.Offline("Unable to reach manifest server: ${exc.message}"))
    } finally {
        conn?.disconnect()
    }
}
