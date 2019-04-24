package com.inttra.atlantida.utils

import com.fasterxml.jackson.databind.JsonNode
import org.assertj.core.api.ObjectAssert
import org.awaitility.Awaitility
import java.util.concurrent.TimeUnit

fun Any.toJson(): String {
    return TestUtil.toJson(this)
}

fun Any.toJsonIgnoring(vararg ignore: String): JsonNode {
    val toJson = TestUtil.toJson(this).toJsonTree()
    toJson.search(arrayOf(*ignore)) {
        this.setValue(TestUtil.createNode("<IGNORED>"))
    }
    return toJson
}

private fun JsonNode.search(names: Array<String>, action: MutableMap.MutableEntry<String, JsonNode>.() -> Unit) {
    if (this.isContainerNode) {
        for (child in this) {
            child.search(names, action)
        }
    }
    this.fields().forEach { field ->
        if (field.value.isContainerNode) {
            for (child in field.value) {
                child.search(names, action)
            }
        } else if (names.contains(field.key)) {
            field.apply(action)
        }
    }
}

fun String.toJsonTree(): JsonNode {
    return TestUtil.toTree(this)
}

fun <T> String.fromJson(classOfT: Class<T>): T {
    return TestUtil.fromJson(this, classOfT)
}

infix fun String.shouldBe(json: String) {
    ObjectAssert(this.toJsonTree())
            .isEqualTo(json.toJsonTree())
}


infix fun JsonNode.shouldBe(json: String) {
    ObjectAssert(this)
            .isEqualTo(json.toJsonTree())
}


fun Any.toXml(): String {
    return TestUtil.toXml(this)
}

fun <T> String.fromXml(classOfT: Class<T>): T {
    return TestUtil.fromXml(this, classOfT)
}

fun awaitUntilAsserted(pollDelayInSeconds: Long = 5, assertion: () -> Unit) {
    Awaitility.await()
            .pollDelay(pollDelayInSeconds, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .atMost(pollDelayInSeconds + 20, TimeUnit.SECONDS)
            .untilAsserted(assertion)
}

class NotFound404Exception : RuntimeException()

class BadRequest400Exception(message: String) : RuntimeException(message)

class UnexpectedWebException : RuntimeException()