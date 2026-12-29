package `in`.abhyascore.app

import android.content.Context
import `in`.abhyascore.app.data.PreferencesStore
import `in`.abhyascore.app.data.StudyRepository
import `in`.abhyascore.core.content.BundledContentLoader
import `in`.abhyascore.core.content.ContentDraftProvider
import `in`.abhyascore.core.content.DisabledOfflineDraftProvider
import `in`.abhyascore.core.content.PinnedEcdsaSignatureVerifier
import `in`.abhyascore.core.database.AbhyasDatabase
import `in`.abhyascore.core.database.LocalBackupManager
import `in`.abhyascore.domain.engines.ManifestSignatureVerifier

/**
 * Clean manual constructor DI container (ADR-002).
 * Zero Hilt/annotation-processing overhead; easily swapped with fakes in tests.
 */
class AppContainer(context: Context) {
    val database: AbhyasDatabase = AbhyasDatabase.create(context)
    val preferencesStore: PreferencesStore = PreferencesStore(context)
    val backupManager: LocalBackupManager = LocalBackupManager(database)
    val bundledContentLoader: BundledContentLoader = BundledContentLoader(context, database)
    val studyRepository: StudyRepository = StudyRepository(database, backupManager)

    // Production OTA manifest signature verifier fails closed until founder configures public keys.
    val manifestSignatureVerifier: ManifestSignatureVerifier = PinnedEcdsaSignatureVerifier(emptyMap())

    // AI drafting is strictly disabled in the offline student runtime.
    val contentDraftProvider: ContentDraftProvider = DisabledOfflineDraftProvider
}
