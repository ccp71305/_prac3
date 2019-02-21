package com.inttra.atlantida.utils

import com.fasterxml.jackson.databind.JsonNode
import org.assertj.core.api.ObjectAssert
import org.awaitility.Awaitility
import java.util.concurrent.TimeUnit

fun Any.toJson(): String {
    return TestUtil.toJson(this)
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
            .atMost(pollDelayInSeconds + 15, TimeUnit.SECONDS)
            .untilAsserted(assertion)
}

class NotFound404Exception : RuntimeException()

class BadRequest400Exception(message: String) : RuntimeException(message)

class UnexpectedWebException : RuntimeException()