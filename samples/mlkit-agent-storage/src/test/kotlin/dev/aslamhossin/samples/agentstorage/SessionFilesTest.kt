package dev.aslamhossin.samples.agentstorage

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.concurrent.Executors

class SessionFilesTest {

    private lateinit var dir: File
    private lateinit var a: SessionFiles
    private lateinit var b: SessionFiles

    @Before
    fun setUp() {
        dir = Files.createTempDirectory("sessions").toFile()
        a = SessionFiles(dir)
        b = SessionFiles(dir)
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    private fun put(id: String, n: Int) = a.write(id, byteArrayOf(n.toByte()))

    @Test
    fun tmpPrefixDoesNotCollideWithStagingFile() {
        put(".tmp_abc", 1)
        put("abc", 2)
        assertEquals(1, b.read(".tmp_abc")!!.single().toInt())
        assertEquals(2, a.read("abc")!!.single().toInt())
    }

    @Test
    fun overwriteReplacesExistingSessionAtomically() {
        put("abc", 2)
        put("abc", 3)
        assertEquals(3, a.read("abc")!!.single().toInt())
    }

    @Test
    fun sweepRemovesOnlyPendingFiles() {
        put(".tmp_abc", 1)
        val stale = dir.resolve("write-42.pending").apply { createNewFile() }
        b.sweep()
        assertFalse(stale.exists())
        assertEquals(1, b.read(".tmp_abc")!!.single().toInt())
    }

    @Test
    fun invalidSessionIdsThrowIllegalArgumentException() {
        listOf("", ".", "..", "../bad", "a/b", "a".repeat(129)).forEach { invalidId ->
            val err = runCatching { put(invalidId, 0) }.exceptionOrNull()
            assertTrue("Expected IllegalArgumentException for '$invalidId'", err is IllegalArgumentException)
        }
    }

    @Test
    fun concurrentWriteAndSweepStayConsistent() {
        val pool = Executors.newFixedThreadPool(4)
        try {
            (1..40).map { n ->
                pool.submit {
                    if (n % 2 == 0) b.sweep() else put("abc", n)
                }
            }.forEach { it.get() }
        } finally {
            pool.shutdown()
        }
        assertEquals(1, b.read("abc")!!.size)
    }

    @Test
    fun deleteRemovesOnlyTargetedSession() {
        put(".tmp_abc", 1)
        put("abc", 2)
        a.delete("abc")
        assertNull(a.read("abc"))
        assertNotNull(b.read(".tmp_abc"))
    }

    @Test
    fun cleanupFailurePropagatesIOException() {
        val bad = dir.resolve("bad.session").apply { mkdir() }
        try {
            val err = runCatching { b.clear() }.exceptionOrNull()
            assertTrue("Expected IOException for unexpected directory entry", err is IOException)
        } finally {
            assertTrue(bad.delete())
        }
    }

    @Test
    fun clearEmptiesCommittedAndPendingFiles() {
        put("abc", 7)
        dir.resolve("write-99.pending").createNewFile()
        a.clear()
        assertTrue(dir.listFiles()!!.isEmpty())
    }
}
