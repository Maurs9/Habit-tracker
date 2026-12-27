package org.isoron.uhabits.database

import android.content.Context
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.isoron.uhabits.BaseAndroidTest
import org.isoron.uhabits.core.utils.DateUtils
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileNotFoundException
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DatabaseSyncTest : BaseAndroidTest() {
    private lateinit var directory: File
    private lateinit var target: File
    private lateinit var destination: SyncDestination
    private var now = 1_000_000_000_000L

    @Before
    fun prepareDestination() {
        directory = File(targetContext.cacheDir, "sync-test-${UUID.randomUUID()}")
        assertTrue(directory.mkdir())
        target = File(directory, "uhabits-latest.db")
        targetContext.getSharedPreferences("sync_destination", Context.MODE_PRIVATE).edit().clear().commit()
        destination = SyncDestination(targetContext)
        destination.set(Uri.fromFile(target), "uhabits-latest.db")
    }

    @After
    fun removeDirectory() {
        directory.deleteRecursively()
        SyncDestination(targetContext).clear()
    }

    @Test
    fun testDoesNothingWithoutDestination() {
        destination.clear()
        assertEquals(DatabaseSync.Result.NO_DESTINATION, sync().run(force = true))
        assertFalse(target.exists())
    }

    @Test
    fun testWritesAReadableCopyOfTheDatabase() {
        assertEquals(DatabaseSync.Result.WRITTEN, sync().run())
        assertEquals(habitList.size().toLong(), BackupValidator.inspect(target).habitCount)
        assertEquals(now, destination.lastSuccess)
        assertEquals(0L, destination.lastFailure)
    }

    @Test
    fun testOverwritesTheSameFileAfterAChange() {
        target.writeBytes(ByteArray(4_000_000) { 7 })
        sync().run()
        val before = habitList.size().toLong()
        fixtures.createEmptyHabit()
        assertEquals(DatabaseSync.Result.WRITTEN, sync().run())
        assertEquals(before + 1, BackupValidator.inspect(target).habitCount)
        assertTrue("old bytes must be truncated", target.length() < 4_000_000)
        assertEquals(1, directory.listFiles()!!.size)
    }

    @Test
    fun testSkipsUnchangedDataForOneDay() {
        sync().run()
        now += DateUtils.DAY_LENGTH - 1
        assertEquals(DatabaseSync.Result.UP_TO_DATE, sync().run())
        now += 1
        assertEquals(DatabaseSync.Result.WRITTEN, sync().run())
    }

    @Test
    fun testForceRewritesUnchangedData() {
        sync().run()
        assertTrue(target.delete())
        assertEquals(DatabaseSync.Result.WRITTEN, sync().run(force = true))
        assertTrue(target.exists())
    }

    @Test
    fun testFailureIsRecordedAndRetried() {
        sync().run()
        val success = destination.lastSuccess
        now += 1000
        val failing = sync { _, _ -> throw FileNotFoundException("gone") }
        // A failed write may have truncated the file, so unchanged data must be written again.
        assertEquals(DatabaseSync.Result.FAILED, failing.run(force = true))
        assertEquals(now, destination.lastFailure)
        assertEquals(success, destination.lastSuccess)
        assertEquals(DatabaseSync.Result.WRITTEN, sync().run())
        assertEquals(0L, destination.lastFailure)
    }

    @Test
    fun testDoesNotCreditAWriteToADestinationChosenMeanwhile() {
        val other = Uri.fromFile(File(directory, "other.db"))
        val slow = sync { _, _ -> destination.set(other, "other.db") }
        slow.run()
        assertEquals(other, destination.uri)
        assertEquals(0L, destination.lastSuccess)
    }

    @Test
    fun testLeavesNoTemporaryCopies() {
        sync().run()
        sync { _, _ -> throw FileNotFoundException("gone") }.run(force = true)
        assertFalse(targetContext.cacheDir.listFiles()!!.any { it.name.startsWith("loop-sync-") })
    }

    @Test
    fun testChoosingAgainForgetsThePreviousStatus() {
        sync().run()
        destination.set(Uri.fromFile(File(directory, "second.db")), "second.db")
        assertEquals(0L, destination.lastSuccess)
        assertEquals(DatabaseSync.Result.WRITTEN, sync().run())
    }

    private fun sync(write: ((Uri, File) -> Unit)? = null): DatabaseSync {
        return if (write == null) {
            DatabaseSync(targetContext, clock = { now })
        } else {
            DatabaseSync(targetContext, write = write, clock = { now })
        }
    }
}
