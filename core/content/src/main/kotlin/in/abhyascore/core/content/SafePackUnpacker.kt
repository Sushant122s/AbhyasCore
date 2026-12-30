package `in`.abhyascore.core.content

import `in`.abhyascore.core.common.Api24Compat
import `in`.abhyascore.core.common.AppError
import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.core.common.ClockProvider
import `in`.abhyascore.core.common.PackManifest
import `in`.abhyascore.domain.engines.ManifestSignatureVerifier
import `in`.abhyascore.domain.engines.ManifestValidationResult
import `in`.abhyascore.domain.engines.PackManifestValidator
import java.io.File
import java.io.InputStream
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.zip.ZipInputStream

/**
 * ECDSA P-256 (SHA256withECDSA) verifier using a pinned keyring.
 * Uses pure-Kotlin [Api24Compat.decodeBase64Strict] for Android API 24+ compatibility.
 * Fails closed whenever keyring is empty, keyId is unknown, or encoding/signature is invalid.
 */
class PinnedEcdsaSignatureVerifier(
    private val trustedPublicKeysBase64: Map<String, String>
) : ManifestSignatureVerifier {

    override fun verify(
        manifestCanonicalBytes: ByteArray,
        keyId: String,
        signatureBase64: String
    ): Boolean {
        if (keyId.isBlank() || signatureBase64.isBlank()) return false
        val pubKeyB64 = trustedPublicKeysBase64[keyId] ?: return false
        return runCatching {
            val keyBytes = Api24Compat.decodeBase64Strict(pubKeyB64)
            val keySpec = X509EncodedKeySpec(keyBytes)
            val publicKey = KeyFactory.getInstance("EC").generatePublic(keySpec)
            val sigBytes = Api24Compat.decodeBase64Strict(signatureBase64)
            Signature.getInstance("SHA256withECDSA").run {
                initVerify(publicKey)
                update(manifestCanonicalBytes)
                verify(sigBytes)
            }
        }.getOrDefault(false)
    }
}

/**
 * Safe SHA-256 utilities & atomic ZIP content pack extractor with Zip Slip and
 * forbidden executable extension guards.
 */
object SafePackUnpacker {

    const val STORAGE_SAFETY_MULTIPLIER = 2.2

    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    fun hasSufficientStorage(targetDir: File, expectedPackBytes: Long): Boolean {
        val required = (expectedPackBytes.coerceAtLeast(1L) * STORAGE_SAFETY_MULTIPLIER).toLong()
        return targetDir.usableSpace >= required
    }

    /**
     * Extracts a ZIP stream strictly inside [stagingDir]. Rejects Zip Slip traversal,
     * forbidden executable extensions (.dex, .jar, .so, .sh, etc.), and unknown extensions.
     */
    fun extractSafely(zipStream: InputStream, stagingDir: File): AppResult<List<String>> {
        if (stagingDir.exists()) stagingDir.deleteRecursively()
        if (!stagingDir.mkdirs()) {
            return AppResult.Failure(AppError.Storage("Could not create staging dir"))
        }
        val canonicalRoot = stagingDir.canonicalPath + File.separator
        val extracted = mutableListOf<String>()

        return runCatching {
            ZipInputStream(zipStream.buffered()).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!PackManifestValidator.isSafeEntryPath(name)) {
                        throw SecurityException("Rejected unsafe or forbidden pack entry: $name")
                    }
                    val outFile = File(stagingDir, name)
                    val canonicalOut = outFile.canonicalPath
                    if (!canonicalOut.startsWith(canonicalRoot) && canonicalOut != stagingDir.canonicalPath) {
                        throw SecurityException("Zip Slip path traversal blocked: $name")
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().buffered().use { out ->
                            zis.copyTo(out)
                        }
                        extracted += name
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            extracted
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { err ->
                stagingDir.deleteRecursively()
                val appErr = if (err is SecurityException) {
                    AppError.Security(err.message ?: "Unsafe pack archive")
                } else {
                    AppError.Validation("Failed to unpack archive: ${err.message}")
                }
                AppResult.Failure(appErr)
            }
        )
    }

    /**
     * Validates manifest compatibility & signature, atomically promotes staging -> active,
     * keeping the previous active directory as rollback backup.
     */
    fun promoteAtomically(
        manifest: PackManifest,
        stagingDir: File,
        activeRoot: File,
        backupRoot: File,
        appVersionCode: Int,
        supportedSchemaVersion: Int,
        installedVersionCode: Int?,
        installedPackIds: Set<String>,
        requireSignature: Boolean,
        canonicalManifestBytes: ByteArray,
        signatureVerifier: ManifestSignatureVerifier,
        clock: ClockProvider = ClockProvider.System
    ): AppResult<File> {
        val validation = PackManifestValidator.validate(
            manifest = manifest,
            appVersionCode = appVersionCode,
            supportedSchemaVersion = supportedSchemaVersion,
            installedVersionCode = installedVersionCode,
            installedPackIds = installedPackIds,
            nowEpochMillis = clock.nowEpochMillis(),
            requireSignature = requireSignature,
            canonicalBytes = canonicalManifestBytes,
            signatureVerifier = signatureVerifier
        )
        if (validation is ManifestValidationResult.Invalid) {
            stagingDir.deleteRecursively()
            return AppResult.Failure(AppError.Compatibility(validation.reasons.joinToString("; ")))
        }

        val activeDir = File(activeRoot, manifest.packId)
        val backupDir = File(backupRoot, "${manifest.packId}_prev")
        activeRoot.mkdirs()
        backupRoot.mkdirs()

        return runCatching {
            if (activeDir.exists()) {
                if (backupDir.exists()) backupDir.deleteRecursively()
                if (!activeDir.renameTo(backupDir)) {
                    throw IllegalStateException("Failed to move previous active pack to backup")
                }
            }
            if (!stagingDir.renameTo(activeDir)) {
                // Attempt immediate rollback
                if (backupDir.exists()) backupDir.renameTo(activeDir)
                throw IllegalStateException("Failed to promote staging pack; rolled back")
            }
            activeDir
        }.fold(
            onSuccess = { AppResult.Success(it) },
            onFailure = { AppResult.Failure(AppError.Storage("Atomic install failed: ${it.message}")) }
        )
    }
}
