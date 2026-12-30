package `in`.abhyascore.core.content

import `in`.abhyascore.core.common.Api24Compat
import `in`.abhyascore.core.common.AppError
import `in`.abhyascore.core.common.AppResult
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec

class RemoteOtaClientsTest {

    private val json = Json { encodeDefaults = true }

    private fun generateEphemeralP256KeyPair(): KeyPair =
        KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()

    private fun signP256(bytes: ByteArray, keyPair: KeyPair): String {
        val sig = Signature.getInstance("SHA256withECDSA").apply {
            initSign(keyPair.private)
            update(bytes)
        }.sign()
        return Api24Compat.encodeBase64(sig)
    }

    private fun validPayloadJson(
        packVersionCode: Int = 2,
        packUrl: String = "https://example.org/packs/ssc_v2.zip",
        packSha256: String = "a".repeat(64),
        expiresAt: String = "2028-01-01T00:00:00Z"
    ): String = """
        {
          "catalogVersion": 1,
          "generatedAt": "2026-12-30T10:00:00Z",
          "expiresAt": "$expiresAt",
          "packs": [
            {
              "downloadUrl": "$packUrl",
              "manifest": {
                "packId": "ssc_quant",
                "title": "SSC Quant",
                "examId": "ssc_cgl_t1",
                "subjectId": "sub_quant",
                "packType": "subject",
                "version": "1.0.0",
                "versionCode": $packVersionCode,
                "schemaVersion": 1,
                "minAppVersionCode": 1,
                "language": "en",
                "sizeBytes": 1024,
                "sha256": "$packSha256",
                "createdAt": "2026-12-30",
                "publishedAt": "2026-12-30",
                "approvalStatus": "APPROVED"
              }
            }
          ]
        }
    """.trimIndent()

    @Test
    fun rejectsNonHttpsAndBlankUrls() {
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl(""))
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl("http://example.com/manifest.json"))
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl("file:///sdcard/pack.zip"))
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl("javascript:alert(1)"))
        assertTrue(SecureUrlPolicy.isTrustedHttpsUrl("https://github.com/Sushant122s/AbhyasCore/releases/latest/download/manifest.json"))
    }

    @Test
    fun realEcdsaP256SignAndVerifyRoundTripSucceedsAndBlocksDowngrade() {
        val keyPair = generateEphemeralP256KeyPair()
        val pubB64 = Api24Compat.encodeBase64(keyPair.public.encoded)
        val verifier = PinnedEcdsaSignatureVerifier(mapOf("test_p256_v1" to pubB64))
        val client = RemoteContentManifestClient(verifier)

        val payloadBytes = validPayloadJson(packVersionCode = 2).toByteArray(Charsets.UTF_8)
        val envelope = SignedContentCatalogEnvelope(
            schema = OTA_ENVELOPE_SCHEMA_V1,
            payloadBase64 = Api24Compat.encodeBase64(payloadBytes),
            signatureKeyId = "test_p256_v1",
            signatureBase64 = signP256(payloadBytes, keyPair)
        )
        val envelopeJson = json.encodeToString(envelope)
        val nowMs = Api24Compat.parseIsoInstantMillis("2026-12-30T12:00:00Z")!!

        val ok = client.verifyCatalogEnvelopeJson(envelopeJson, 1, 1, mapOf("ssc_quant" to 1), nowMs)
        assertTrue(ok is AppResult.Success)
        assertEquals(1, (ok as AppResult.Success).data.packs.size)

        // Validly signed downgrade must still be rejected
        val downgraded = client.verifyCatalogEnvelopeJson(envelopeJson, 1, 1, mapOf("ssc_quant" to 5), nowMs)
        assertTrue(downgraded is AppResult.Failure)
        assertTrue((downgraded as AppResult.Failure).error is AppError.Compatibility)
    }

    @Test
    fun realEcdsaRejectsTamperedPayloadWrongKeyInvalidSigMissingSigAndExpired() {
        val goodKey = generateEphemeralP256KeyPair()
        val wrongKey = generateEphemeralP256KeyPair()
        val pubB64 = Api24Compat.encodeBase64(goodKey.public.encoded)
        val client = RemoteContentManifestClient(PinnedEcdsaSignatureVerifier(mapOf("k1" to pubB64)))
        val nowMs = Api24Compat.parseIsoInstantMillis("2026-12-30T12:00:00Z")!!

        val payloadBytes = validPayloadJson(packVersionCode = 2).toByteArray(Charsets.UTF_8)
        val goodSig = signP256(payloadBytes, goodKey)

        // 1. Modified payload (1 byte changed after signing)
        val tamperedBytes = validPayloadJson(packVersionCode = 3).toByteArray(Charsets.UTF_8)
        val tamperedEnv = json.encodeToString(
            SignedContentCatalogEnvelope(OTA_ENVELOPE_SCHEMA_V1, Api24Compat.encodeBase64(tamperedBytes), "k1", goodSig)
        )
        assertTrue(client.verifyCatalogEnvelopeJson(tamperedEnv, 1, 1, emptyMap(), nowMs) is AppResult.Failure)

        // 2. Signed with wrong P-256 key
        val wrongKeyEnv = json.encodeToString(
            SignedContentCatalogEnvelope(OTA_ENVELOPE_SCHEMA_V1, Api24Compat.encodeBase64(payloadBytes), "k1", signP256(payloadBytes, wrongKey))
        )
        assertTrue(client.verifyCatalogEnvelopeJson(wrongKeyEnv, 1, 1, emptyMap(), nowMs) is AppResult.Failure)

        // 3. Invalid/corrupted signature bytes
        val badSigEnv = json.encodeToString(
            SignedContentCatalogEnvelope(OTA_ENVELOPE_SCHEMA_V1, Api24Compat.encodeBase64(payloadBytes), "k1", Api24Compat.encodeBase64(byteArrayOf(1, 2, 3, 4)))
        )
        assertTrue(client.verifyCatalogEnvelopeJson(badSigEnv, 1, 1, emptyMap(), nowMs) is AppResult.Failure)

        // 4. Missing signature or keyId
        val missingSigEnv = json.encodeToString(
            SignedContentCatalogEnvelope(OTA_ENVELOPE_SCHEMA_V1, Api24Compat.encodeBase64(payloadBytes), "k1", "")
        )
        assertTrue(client.verifyCatalogEnvelopeJson(missingSigEnv, 1, 1, emptyMap(), nowMs) is AppResult.Failure)

        // 5. Unknown keyId (fail-closed)
        val unknownKeyEnv = json.encodeToString(
            SignedContentCatalogEnvelope(OTA_ENVELOPE_SCHEMA_V1, Api24Compat.encodeBase64(payloadBytes), "other_key", goodSig)
        )
        assertTrue(client.verifyCatalogEnvelopeJson(unknownKeyEnv, 1, 1, emptyMap(), nowMs) is AppResult.Failure)

        // 6. Legacy raw unsigned JSON rejected
        assertTrue(client.verifyCatalogEnvelopeJson(validPayloadJson(), 1, 1, emptyMap(), nowMs) is AppResult.Failure)

        // 7. Expired catalog rejected even with valid signature
        val expiredBytes = validPayloadJson(expiresAt = "2026-01-01T00:00:00Z").toByteArray(Charsets.UTF_8)
        val expiredEnv = json.encodeToString(
            SignedContentCatalogEnvelope(OTA_ENVELOPE_SCHEMA_V1, Api24Compat.encodeBase64(expiredBytes), "k1", signP256(expiredBytes, goodKey))
        )
        assertTrue(client.verifyCatalogEnvelopeJson(expiredEnv, 1, 1, emptyMap(), nowMs) is AppResult.Failure)

        // 8. Blank/invalid pack SHA-256 rejected even with valid signature
        val badShaBytes = validPayloadJson(packSha256 = "").toByteArray(Charsets.UTF_8)
        val badShaEnv = json.encodeToString(
            SignedContentCatalogEnvelope(OTA_ENVELOPE_SCHEMA_V1, Api24Compat.encodeBase64(badShaBytes), "k1", signP256(badShaBytes, goodKey))
        )
        assertTrue(client.verifyCatalogEnvelopeJson(badShaEnv, 1, 1, emptyMap(), nowMs) is AppResult.Failure)
    }

    @Test
    fun appReleaseClientRejectsBlankMalformedNonHexShaAndChecksVersions() {
        val client = RemoteAppReleaseClient()
        for (bad in listOf("", "   ", "short", "a".repeat(63), "a".repeat(65), "z".repeat(64))) {
            val badJson = """
                {"latestVersionCode":2,"latestVersionName":"0.2.0","minSupportedVersionCode":1,"releaseNotes":"Notes","apkDownloadUrl":"https://example.org/app.apk","apkSha256":"$bad","publishedAt":"2026-12-30"}
            """.trimIndent()
            assertTrue("Should reject sha='$bad'", client.parseReleaseJson(badJson) is AppResult.Failure)
        }

        val validSha = "a".repeat(64)
        val okJson = """
            {"latestVersionCode":3,"latestVersionName":"0.3.0","minSupportedVersionCode":2,"releaseNotes":"Fixes","apkDownloadUrl":"https://example.org/app.apk","apkSha256":"$validSha","publishedAt":"2026-12-30"}
        """.trimIndent()
        val parsed = client.parseReleaseJson(okJson)
        assertTrue(parsed is AppResult.Success)
        val info = (parsed as AppResult.Success).data
        assertTrue(client.isUpdateAvailable(1, info))
        assertTrue(client.isBelowMinimumSupported(1, info))
        assertFalse(client.isBelowMinimumSupported(2, info))
        assertEquals(3, info.latestVersionCode)
    }
}
