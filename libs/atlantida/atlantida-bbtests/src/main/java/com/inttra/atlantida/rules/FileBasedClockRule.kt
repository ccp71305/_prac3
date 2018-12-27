package com.inttra.atlantida.rules

import org.junit.rules.ExternalResource
import java.io.File
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID

class FileBasedClockRule(val initTime: String) : ExternalResource() {
    var fileName: String = System.getProperty("java.io.tmpdir") + "/" + UUID.randomUUID().toString()

    override fun before() {
        val file = File(fileName)
        file.createNewFile()
        file.writeText(initTime)
    }

    override fun after() {
        File(fileName).delete()
    }

    fun tickHour() {
        tick(60 * 60)
    }

    fun tickDay() {
        tick(60 * 60 * 24)
    }

    fun tick(seconds: Long) {
        val file = File(fileName)
        val time = file.readText()
        val instant = Instant.parse(time)
        val plusSeconds = instant.plusSeconds(seconds)
        file.writeText(DateTimeFormatter.ISO_INSTANT.format(plusSeconds))
    }
}
