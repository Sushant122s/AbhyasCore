package `in`.abhyascore.core.content

import `in`.abhyascore.core.common.Api24Compat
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

const val OTA_ENVELOPE_SCHEMA_V1 = "abhyascore-ota-envelope-v1"

/**
 * Signed outer envelope separating cryptographic metadata from the exact signed payload bytes.
 *
 * The ECDSA P-256 (SHA256withECDSA) signature MUST be computed over the exact UTF-8 bytes
 * decoded from [payloadBase64]. Those payload bytes NEVER contain [signatureKeyId] or
 * [signatureBase64], eliminating self-referential signing and cross-language JSON drift.
 */
@Serializable
data class SignedContentCatalogEnvelope(
    val schema: String,
    val payloadBase64: String,
    val signatureKeyId: String,
    val signatureBase64: String
)

/**
 * Decoded inner Content OTA catalog payload (strictly DATA ONLY — zero executable code).
 */
@Serializable
data class RemoteContentCatalog(
    val catalogVersion: Int,
    val generatedAt: String,
    val expiresAt: String = "",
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
     * Fetches and validates a signed content catalog envelope over HTTPS only.
     * Fails closed if URL is blank/non-HTTPS, signature is missing/invalid, or pack checks fail.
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
        verifyCatalogEnvelopeJson(
            rawEnvelopeJson = raw,
            appVersionCode = appVersionCode,
            supportedSchemaVersion = supportedSchemaVersion,
            installedVersions = installedVersions,
            nowEpochMillis = nowEpochMillis
        )
    }

    /**
     * Verifies a [SignedContentCatalogEnvelope] BEFORE parsing its payload JSON.
     * Signature covers the exact decoded bytes of `payloadBase64` (detached from signature fields).
     */
    fun verifyCatalogEnvelopeJson(
        rawEnvelopeJson: String,
        appVersionCode: Int,
        supportedSchemaVersion: Int,
        installedVersions: Map<String, Int>,
        nowEpochMillis: Long
    ): AppResult<RemoteContentCatalog> {
        val envelope = runCatching {
            json.decodeFromString<SignedContentCatalogEnvelope>(rawEnvelopeJson)
        }.getOrElse {
            return AppResult.Failure(AppError.Validation("Malformed signed catalog envelope: ${it.message}"))
        }
        if (envelope.schema != OTA_ENVELOPE_SCHEMA_V1) {
            return AppResult.Failure(AppError.Security("Unsupported OTA envelope schema: '${envelope.schema}'."))
        }
        if (envelope.payloadBase64.isBlank()) {
            return AppResult.Failure(AppError.Security("Catalog envelope rejected: missing payloadBase64."))
        }
        if (envelope.signatureKeyId.isBlank() || envelope.signatureBase64.isBlank()) {
            return AppResult.Failure(AppError.Security("Catalog envelope rejected: missing cryptographic signature."))
        }
        val payloadBytes = runCatching {
            Api24Compat.decodeBase64Strict(envelope.payloadBase64)
        }.getOrElse {
            return AppResult.Failure(AppError.Validation("Catalog payloadBase64 is malformed: ${it.message}"))
        }

        // Verify signature strictly over raw payload bytes BEFORE parsing inner payload JSON.
        val sigOk = signatureVerifier.verify(
            manifestCanonicalBytes = payloadBytes,
            keyId = envelope.signatureKeyId,
            signatureBase64 = envelope.signatureBase64
        )
        if (!sigOk) {
            return AppResult.Failure(
                AppError.Security("Catalog signature invalid or key '${envelope.signatureKeyId}' not trusted (fail-closed).")
            )
        }

        val catalog = runCatching {
            json.decodeFromString<RemoteContentCatalog>(String(payloadBytes, Charsets.UTF_8))
        }.getOrElse {
            return AppResult.Failure(AppError.Validation("Malformed signed catalog payload JSON: ${it.message}"))
        }

        if (catalog.expiresAt.isNotBlank()) {
            val expiresMs = Api24Compat.parseIsoInstantMillis(catalog.expiresAt)
                ?: return AppResult.Failure(AppError.Validation("Catalog expiresAt timestamp is invalid: '${catalog.expiresAt}'."))
            if (expiresMs < nowEpochMillis) {
                return AppResult.Failure(AppError.Compatibility("Catalog expired at ${catalog.expiresAt}."))
            }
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
                requireSignature = false,
                requireSha256 = true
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
        if (!Api24Compat.isValidSha256Hex(manifest.apkSha256)) {
            return AppResult.Failure(AppError.Validation("APK SHA-256 must be exactly 64 hexadecimal characters."))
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
 * storage space guard, coroutine cancellation support, and STRICT mandatory SHA-256 verification.
 */
object ResumableFileDownloader {

    internal fun validateExpectedSha256(expectedSha256: String): AppResult<String> {
        val normalized = Api24Compat.normalizeSha256Hex(expectedSha256)
            ?: return AppResult.Failure(
                AppError.Validation("Expected SHA-256 is missing, blank, or malformed (must be 64 hex chars).")
            )
        return AppResult.Success(normalized)
    }

    internal fun finalizeVerifiedDownload(
        partFile: File,
        finalFile: File,
        expectedSha256: String
    ): AppResult<File> {
        val normalizedExpected = when (val check = validateExpectedSha256(expectedSha256)) {
            is AppResult.Success -> check.data
            is AppResult.Failure -> {
                if (partFile.exists()) partFile.delete()
                return check
            }
        }
        if (!partFile.exists()) {
            return AppResult.Failure(AppError.Validation("Downloaded staging file does not exist."))
        }
        val actualHash = SafePackUnpacker.sha256Hex(partFile)
        if (!actualHash.equals(normalizedExpected, ignoreCase = true)) {
            partFile.delete()
            return AppResult.Failure(
                AppError.Security("Downloaded file SHA-256 mismatch; corrupted payload deleted.")
            )
        }
        finalFile.parentFile?.mkdirs()
        if (finalFile.exists()) finalFile.delete()
        if (!partFile.renameTo(finalFile)) {
            return AppResult.Failure(AppError.Storage("Could not move verified file into place."))
        }
        return AppResult.Success(finalFile)
    }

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
        val normalizedExpected = when (val check = validateExpectedSha256(expectedSha256)) {
            is AppResult.Success -> check.data
            is AppResult.Failure -> return@withContext check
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
            finalizeVerifiedDownload(partFile, finalFile, normalizedExpected)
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
