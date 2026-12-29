package `in`.abhyascore.core.content

import `in`.abhyascore.core.common.AppResult
import `in`.abhyascore.domain.engines.ManifestSignatureVerifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteOtaClientsTest {

    @Test
    fun rejectsNonHttpsAndBlankUrls() {
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl(""))
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl("http://example.com/manifest.json"))
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl("file:///sdcard/pack.zip"))
        assertFalse(SecureUrlPolicy.isTrustedHttpsUrl("javascript:alert(1)"))
        assertTrue(SecureUrlPolicy.isTrustedHttpsUrl("https://github.com/Sushant122s/AbhyasCore/releases/latest/download/manifest.json"))
    }

    @Test
    fun contentCatalogFailsClosedWhenUnsignedOrKeyUntrusted() {
        val client = RemoteContentManifestClient(ManifestSignatureVerifier.FailClosed)
        val unsignedJson = """
            {"catalogVersion":1,"generatedAt":"2026-12-29","packs":[]}
        """.trimIndent()
        val res1 = client.verifyCatalogJson(unsignedJson, 1, 1, emptyMap(), 1000L)
        assertTrue(res1 is AppResult.Failure)

        val signedButUntrusted = """
            {"catalogVersion":1,"generatedAt":"2026-12-29","signatureKeyId":"key_v1","signatureBase64":"AAAA","packs":[]}
        """.trimIndent()
        val res2 = client.verifyCatalogJson(signedButUntrusted, 1, 1, emptyMap(), 1000L)
        assertTrue(res2 is AppResult.Failure)
    }

    @Test
    fun contentCatalogAcceptsVerifiedSignatureAndHttpsPackUrl() {
        val acceptTestKey = ManifestSignatureVerifier { _, keyId, sig -> keyId == "test_k1" && sig == "VALID_TEST_SIG" }
        val client = RemoteContentManifestClient(acceptTestKey)
        val validJson = """
            {
              "catalogVersion": 1,
              "generatedAt": "2026-12-29",
              "signatureKeyId": "test_k1",
              "signatureBase64": "VALID_TEST_SIG",
              "packs": [
                {
                  "downloadUrl": "https://example.org/packs/ssc_v2.zip",
                  "manifest": {
                    "packId": "ssc_quant",
                    "title": "SSC Quant",
                    "examId": "ssc_cgl_t1",
                    "subjectId": "sub_quant",
                    "packType": "subject",
                    "version": "1.0.0",
                    "versionCode": 2,
                    "schemaVersion": 1,
                    "minAppVersionCode": 1,
                    "language": "en",
                    "sizeBytes": 1024,
                    "createdAt": "2026-12-29",
                    "publishedAt": "2026-12-29",
                    "approvalStatus": "APPROVED"
                  }
                }
              ]
            }
        """.trimIndent()
        val ok = client.verifyCatalogJson(validJson, 1, 1, mapOf("ssc_quant" to 1), 1000L)
        assertTrue(ok is AppResult.Success)
        val downgraded = client.verifyCatalogJson(validJson, 1, 1, mapOf("ssc_quant" to 5), 1000L)
        assertTrue(downgraded is AppResult.Failure)
    }

    @Test
    fun appReleaseClientSeparatesBinaryVersionChecksAndRejectsBadSha() {
        val client = RemoteAppReleaseClient()
        val badSha = """
            {"latestVersionCode":2,"latestVersionName":"0.2.0","minSupportedVersionCode":1,"releaseNotes":"Notes","apkDownloadUrl":"https://example.org/app.apk","apkSha256":"short","publishedAt":"2026-12-29"}
        """.trimIndent()
        assertTrue(client.parseReleaseJson(badSha) is AppResult.Failure)

        val validSha = "a".repeat(64)
        val okJson = """
            {"latestVersionCode":3,"latestVersionName":"0.3.0","minSupportedVersionCode":2,"releaseNotes":"Fixes","apkDownloadUrl":"https://example.org/app.apk","apkSha256":"$validSha","publishedAt":"2026-12-29"}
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
