package `in`.abhyascore.core.content

import `in`.abhyascore.core.common.AppError
import `in`.abhyascore.core.common.AppResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ResumableFileDownloaderTest {

    @Test
    fun finalizeAcceptsValidSha256AndMovesFile() {
        val dir = Files.createTempDirectory("abhyas_dl_ok").toFile()
        try {
            val part = File(dir, "pack.zip.part")
            val finalFile = File(dir, "pack.zip")
            val bytes = "verified-content-pack-payload".toByteArray(Charsets.UTF_8)
            part.writeBytes(bytes)
            val hash = SafePackUnpacker.sha256Hex(bytes)

            val res = ResumableFileDownloader.finalizeVerifiedDownload(part, finalFile, hash.uppercase())
            assertTrue(res is AppResult.Success)
            assertFalse(part.exists())
            assertTrue(finalFile.exists())
            assertArrayEquals(bytes, finalFile.readBytes())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun finalizeDeletesCorruptFileOnShaMismatch() {
        val dir = Files.createTempDirectory("abhyas_dl_mismatch").toFile()
        try {
            val part = File(dir, "pack.zip.part")
            val finalFile = File(dir, "pack.zip")
            part.writeBytes("corrupted-bytes".toByteArray(Charsets.UTF_8))

            val res = ResumableFileDownloader.finalizeVerifiedDownload(part, finalFile, "0".repeat(64))
            assertTrue(res is AppResult.Failure)
            assertTrue((res as AppResult.Failure).error is AppError.Security)
            assertFalse("Corrupt .part file must be deleted", part.exists())
            assertFalse("Final file must not be created", finalFile.exists())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun rejectsBlankShortLongAndNonHexSha256AndDeletesStagingFile() = runTest {
        val dir = Files.createTempDirectory("abhyas_dl_badsha").toFile()
        try {
            val invalidHashes = listOf("", "   ", "abc123", "a".repeat(63), "a".repeat(65), "g".repeat(64), "a".repeat(63) + "\n")
            for (bad in invalidHashes) {
                assertTrue("validateExpectedSha256 should reject '$bad'", ResumableFileDownloader.validateExpectedSha256(bad) is AppResult.Failure)

                val part = File(dir, "bad.zip.part")
                val finalFile = File(dir, "bad.zip")
                part.writeBytes("data".toByteArray())
                val finRes = ResumableFileDownloader.finalizeVerifiedDownload(part, finalFile, bad)
                assertTrue("finalize should reject '$bad'", finRes is AppResult.Failure)
                assertFalse("staging .part must be deleted on invalid expected hash", part.exists())
                assertFalse(finalFile.exists())

                val dlRes = ResumableFileDownloader.downloadWithVerify(
                    url = "https://example.org/pack.zip",
                    partFile = part,
                    finalFile = finalFile,
                    expectedSizeBytes = 100L,
                    expectedSha256 = bad
                )
                assertTrue("downloadWithVerify must fail closed on invalid hash '$bad'", dlRes is AppResult.Failure)
                assertTrue((dlRes as AppResult.Failure).error is AppError.Validation)
            }
        } finally {
            dir.deleteRecursively()
        }
    }
}
