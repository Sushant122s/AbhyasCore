package `in`.abhyascore.domain.engines

import `in`.abhyascore.core.common.Api24Compat
import `in`.abhyascore.core.common.PackManifest

/**
 * Cryptographic manifest verification interface.
 * Production deployments MUST verify with a pinned public key; fails closed if unconfigured.
 */
fun interface ManifestSignatureVerifier {
    fun verify(manifestCanonicalBytes: ByteArray, keyId: String, signatureBase64: String): Boolean

    companion object {
        val FailClosed: ManifestSignatureVerifier = ManifestSignatureVerifier { _, _, _ -> false }
    }
}

sealed interface ManifestValidationResult {
    data object Valid : ManifestValidationResult
    data class Invalid(val reasons: List<String>) : ManifestValidationResult
}

object PackManifestValidator {

    val FORBIDDEN_EXTENSIONS: Set<String> = setOf(
        ".dex", ".jar", ".so", ".apk", ".sh", ".bat", ".exe", ".py", ".js", ".php", ".class"
    )

    val ALLOWED_EXTENSIONS: Set<String> = setOf(
        ".json", ".sqlite", ".db", ".svg", ".png", ".webp", ".jpg", ".jpeg", ".txt"
    )

    fun isSafeEntryPath(entryName: String): Boolean {
        if (entryName.isBlank()) return false
        val normalized = entryName.replace('\\', '/')
        if (normalized.startsWith("/") || normalized.contains("../") || normalized.contains("/..")) return false
        if (normalized.contains('\u0000')) return false
        val lower = normalized.lowercase()
        if (FORBIDDEN_EXTENSIONS.any { lower.endsWith(it) }) return false
        if (!lower.endsWith("/") && ALLOWED_EXTENSIONS.none { lower.endsWith(it) }) return false
        return true
    }

    fun validate(
        manifest: PackManifest,
        appVersionCode: Int,
        supportedSchemaVersion: Int,
        installedVersionCode: Int?,
        installedPackIds: Set<String>,
        nowEpochMillis: Long,
        requireSignature: Boolean,
        canonicalBytes: ByteArray = ByteArray(0),
        signatureVerifier: ManifestSignatureVerifier = ManifestSignatureVerifier.FailClosed,
        requireSha256: Boolean = false
    ): ManifestValidationResult {
        val reasons = mutableListOf<String>()

        if (manifest.packId.isBlank()) reasons += "packId is blank"
        if (manifest.examId.isBlank()) reasons += "examId is blank"
        if (manifest.version.isBlank()) reasons += "version is blank"
        if (manifest.versionCode <= 0) reasons += "versionCode must be > 0"
        if (manifest.sizeBytes < 0) reasons += "sizeBytes must be >= 0"
        if (manifest.schemaVersion > supportedSchemaVersion) {
            reasons += "Pack schemaVersion ${manifest.schemaVersion} exceeds app supported $supportedSchemaVersion"
        }
        if (manifest.minAppVersionCode > appVersionCode) {
            reasons += "Pack requires appVersionCode >= ${manifest.minAppVersionCode} (current $appVersionCode)"
        }
        if (installedVersionCode != null && manifest.versionCode < installedVersionCode && !manifest.allowsRollback) {
            reasons += "Downgrade rejected: incoming ${manifest.versionCode} < installed $installedVersionCode"
        }
        val missingDeps = manifest.dependencies.filter { it !in installedPackIds }
        if (missingDeps.isNotEmpty()) {
            reasons += "Missing pack dependencies: ${missingDeps.joinToString(", ")}"
        }
        if (requireSha256 && !Api24Compat.isValidSha256Hex(manifest.sha256)) {
            reasons += "Missing or malformed pack sha256 (must be 64 hex chars)"
        }
        if (manifest.expiresAt.isNotBlank()) {
            val expires = Api24Compat.parseIsoInstantMillis(manifest.expiresAt)
            if (expires == null) {
                reasons += "Invalid expiresAt timestamp"
            } else if (expires < nowEpochMillis) {
                reasons += "Manifest expired at ${manifest.expiresAt}"
            }
        }
        if (requireSignature) {
            if (manifest.signatureKeyId.isBlank() || manifest.signatureBase64.isBlank()) {
                reasons += "Missing manifest signature"
            } else if (!signatureVerifier.verify(canonicalBytes, manifest.signatureKeyId, manifest.signatureBase64)) {
                reasons += "Invalid or untrusted manifest signature (keyId=${manifest.signatureKeyId})"
            }
        }
        return if (reasons.isEmpty()) ManifestValidationResult.Valid else ManifestValidationResult.Invalid(reasons)
    }
}
