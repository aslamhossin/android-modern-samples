package dev.aslamhossin.samples.agentstorage

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

/** Dedicated, private directory. One process. Invoke on an IO dispatcher. */
class SessionFiles(private val dir: File) {
    companion object {
        private val lock = Any()
        private val valid = Regex("[a-zA-Z0-9_.-]{1,128}")
    }

    private fun target(id: String): File {
        require(valid.matches(id) && id != "." && id != "..")
        return File(dir, "$id.session")
    }

    private fun remove(file: File) {
        if (!file.isFile) throw IOException("Unexpected session directory entry")
        Files.delete(file.toPath())
    }

    fun read(id: String): ByteArray? = synchronized(lock) {
        try {
            Files.readAllBytes(target(id).toPath())
        } catch (_: NoSuchFileException) {
            null
        }
    }

    fun write(id: String, encrypted: ByteArray) = synchronized(lock) {
        val dest = target(id)
        Files.createDirectories(dir.toPath())
        val tmp = File.createTempFile("write-", ".pending", dir)
        try {
            tmp.outputStream().use {
                it.write(encrypted)
                it.fd.sync()
            }
            Files.move(tmp.toPath(), dest.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
            Unit
        } finally {
            Files.deleteIfExists(tmp.toPath())
        }
    }

    fun delete(id: String) {
        synchronized(lock) {
            Files.deleteIfExists(target(id).toPath())
        }
    }

    private fun clean(all: Boolean) = synchronized(lock) {
        if (Files.notExists(dir.toPath())) return@synchronized
        val files = dir.listFiles() ?: throw IOException("Cannot enumerate sessions")
        files.forEach {
            if ((it.name.startsWith("write-") && it.name.endsWith(".pending")) ||
                (all && it.name.endsWith(".session"))
            ) {
                remove(it)
            }
        }
    }

    fun sweep() = clean(false)

    fun clear() = clean(true)
}
