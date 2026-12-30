package dev.mnascimentos.aureole.core.save

import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.telemetryKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Plain JVM: a fake store that refuses writes, then takes them; no ViewModel, no database. */
@OptIn(ExperimentalCoroutinesApi::class)
class SaveOrOfferRetryTest {

    private val telemetry = RecordingTelemetry()
    private val store = FakeFavoritesStore()

    /** What the screen shows; it follows the store only through `onSaved` and `onFailed`. */
    private var onScreen = listOf<String>()
    private var retry: (() -> Unit)? = null

    private fun attempt(favorites: List<String>) = SaveAttempt(
        place = "favorites",
        write = { store.save(favorites) },
        onSaved = { onScreen = store.saved },
        onFailed = { onScreen = store.saved },
    )

    @Test
    fun `when the write works, should update the screen and offer nothing`() = runTest(UnconfinedTestDispatcher()) {
        saveOrOfferRetry(attempt(listOf(MAIL)), telemetry) { retry = it }.join()

        assertEquals(listOf(MAIL), store.saved)
        assertEquals(listOf(MAIL), onScreen)
        assertNull(retry)
        assertTrue(telemetry.failures.isEmpty())
    }

    @Test
    fun `when the store refuses, should keep the screen on what is saved and offer try again`() =
        runTest(UnconfinedTestDispatcher()) {
            store.refusals = 1

            saveOrOfferRetry(attempt(listOf(MAIL)), telemetry) { retry = it }.join()

            assertTrue(store.saved.isEmpty())
            assertTrue(onScreen.isEmpty())
            assertTrue(retry != null)
        }

    @Test
    fun `when try again is tapped after a refusal, should repeat the same write and save it`() =
        runTest(UnconfinedTestDispatcher()) {
            store.refusals = 1
            saveOrOfferRetry(attempt(listOf(MAIL, MAPS)), telemetry) { retry = it }.join()
            val firstRetry = retry
            retry = null

            firstRetry?.invoke()
            testScheduler.advanceUntilIdle()

            assertEquals(listOf(MAIL, MAPS), store.saved)
            assertEquals(listOf(MAIL, MAPS), onScreen)
            assertNull(retry)
            assertEquals(2, store.writes)
        }

    @Test
    fun `when the store refuses twice, should offer try again each time`() = runTest(UnconfinedTestDispatcher()) {
        store.refusals = 2
        saveOrOfferRetry(attempt(listOf(MAIL)), telemetry) { retry = it }.join()

        retry?.invoke()
        testScheduler.advanceUntilIdle()
        assertTrue(store.saved.isEmpty())

        retry?.invoke()
        testScheduler.advanceUntilIdle()
        assertEquals(listOf(MAIL), store.saved)
        assertEquals(2, telemetry.failures.size)
    }

    @Test
    fun `when the store refuses, should report only the place and the kind of error`() =
        runTest(UnconfinedTestDispatcher()) {
            store.refusals = 1

            saveOrOfferRetry(attempt(listOf(MAIL)), telemetry) { retry = it }.join()

            assertEquals(listOf("save_favorites" to "IllegalStateException"), telemetry.failures)
            assertFalse(telemetry.failures.any { (place, error) -> MAIL in place || MAIL in error })
        }

    @Test
    fun `when reloading after a refusal also fails, should still offer try again`() =
        runTest(UnconfinedTestDispatcher()) {
            store.refusals = 1
            val failing = attempt(listOf(MAIL)).let {
                SaveAttempt(it.place, it.write, it.onSaved, onFailed = { error("database closed") })
            }

            saveOrOfferRetry(failing, telemetry) { retry = it }.join()

            assertTrue(retry != null)
        }

    @Test
    fun `when following a saved write on screen fails, should report it and offer nothing`() =
        runTest(UnconfinedTestDispatcher()) {
            val reloadFails = SaveAttempt(
                place = "groups",
                write = { store.save(listOf(MAIL)) },
                onSaved = { error("database closed") },
            )

            saveOrOfferRetry(reloadFails, telemetry) { retry = it }.join()

            assertEquals(listOf(MAIL), store.saved)
            assertNull(retry)
            assertEquals(listOf("reload_groups" to "IllegalStateException"), telemetry.failures)
        }

    @Test
    fun `when the write is cancelled, should not report it nor offer try again`() =
        runTest(UnconfinedTestDispatcher()) {
            val cancelled = SaveAttempt(place = "favorites", write = { throw CancellationException("left") })

            val job = saveOrOfferRetry(cancelled, telemetry) { retry = it }
            job.join()

            assertTrue(job.isCancelled)
            assertNull(retry)
            assertTrue(telemetry.failures.isEmpty())
        }

    @Test
    fun `folder intents name what they did, never the folder`() {
        val keys = listOf(
            FolderViewIntent.OpenCreateFolderDialog("panel"),
            FolderViewIntent.SubmitFolderName(FolderDetails(name = "Work")),
            FolderViewIntent.SaveFolder("work", FolderDetails(name = "Work"), listOf(MAIL)),
            FolderViewIntent.OpenFolder("work"),
            FolderViewIntent.CloseFolder,
            FolderViewIntent.LaunchApp(MAIL),
            FolderViewIntent.AddAppToFolder("work"),
            FolderViewIntent.DeleteFolder("work"),
            FolderViewIntent.AddWidgetToFolder("work"),
            FolderViewIntent.RemoveFolderWidget("work", 7),
        ).map { it.telemetryKey }

        assertEquals(
            listOf(
                "open_create", "create", "save", "open", "close",
                "launch", "add_app", "delete", "add_widget", "remove_widget"
            ),
            keys
        )
    }

    private class FakeFavoritesStore {
        var refusals = 0
        var writes = 0
        var saved = listOf<String>()

        fun save(favorites: List<String>) {
            writes += 1
            if (refusals > 0) {
                refusals -= 1
                error("database is locked")
            }
            saved = favorites
        }
    }

    private class RecordingTelemetry : TelemetryLogger {
        val failures = mutableListOf<Pair<String, String>>()

        override fun logTlsPinningFailure(
            domain: String,
            reason: String,
            expectedPins: List<String>,
            details: Map<String, String>
        ) = Unit

        override fun logSecurityEvent(eventName: String, params: Map<String, String>) = Unit

        override fun logHandledFailure(place: String, errorType: String) {
            failures += place to errorType
        }

        override fun logDatabaseRecovery(
            event: DatabaseRecoveryEvent,
            fromVersion: Int,
            toVersion: Int,
            error: Throwable?
        ) = Unit
    }

    private companion object {
        const val MAIL = "com.example.mail"
        const val MAPS = "com.example.maps"
    }
}
