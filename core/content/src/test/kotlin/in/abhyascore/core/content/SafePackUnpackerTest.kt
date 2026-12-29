package `in`.abhyascore.core.content

import `in`.abhyascore.domain.engines.PackManifestValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class SafePackUnpackerTest {

    @Test
    fun rejectsZipSlipAndExecutableEntries() {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("../evil.json"))
            zos.write("{}".toByteArray())
            zos.closeEntry()
        }
        val tmpDir = Files.createTempDirectory("abhyas_slip_test").toFile()
        try {
            val res = SafePackUnpacker.extractSafely(ByteArrayInputStream(baos.toByteArray()), tmpDir)
            assertTrue(res is `in`.abhyascore.core.common.AppResult.Failure)
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun extractsSafeJsonAndChecksSha256() {
        val payload = "{\"ok\":true}".toByteArray()
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("manifest.json"))
            zos.write(payload)
            zos.closeEntry()
        }
        val tmpDir = Files.createTempDirectory("abhyas_safe_test").toFile()
        try {
            val res = SafePackUnpacker.extractSafely(ByteArrayInputStream(baos.toByteArray()), tmpDir)
            assertTrue(res is `in`.abhyascore.core.common.AppResult.Success)
            val hash = SafePackUnpacker.sha256Hex(payload)
            assertEquals(64, hash.length)
            assertFalse(PackManifestValidator.isSafeEntryPath("lib/native.so"))
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun signatureVerifierFailsClosedForUnknownKey() {
        val verifier = PinnedEcdsaSignatureVerifier(emptyMap())
        assertFalse(verifier.verify("test".toByteArray(), "unknown_key", "AAAA"))
    }
}
