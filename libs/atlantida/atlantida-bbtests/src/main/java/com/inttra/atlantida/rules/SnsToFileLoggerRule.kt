package com.inttra.atlantida.rules

import org.junit.rules.ExternalResource
import java.io.File
import java.util.UUID

class SnsToFileLoggerRule(val replacements: Array<Pair<String, String>> = arrayOf()) : ExternalResource() {
    var fileName: String = System.getProperty("java.io.tmpdir") + "/" + UUID.randomUUID().toString()

    override fun before() {
        File(fileName).createNewFile()
    }

    override fun after() {
        File(fileName).delete()
    }

    fun getSnsLog(): String {
        var text = File(fileName).readText()
        replacements.forEach {
            text = text.replace(it.first, it.second)
        }
        text = text.replace("\r\n", "\n")
        return "[$text]"
    }
}
