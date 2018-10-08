package com.inttra.mercury.rates.integrationtests.utils

import com.fasterxml.jackson.databind.JsonNode
import org.assertj.core.api.ObjectAssert
import org.awaitility.Awaitility
import org.awaitility.kotlin.withPollDelay
import java.util.concurrent.TimeUnit

val userAccessToken = "Bearer {{user_access_token}}"

fun Any.toJson(): String {
    return TestUtil.toJson(this)
}

fun Any.toXml(): String {
    return TestUtil.toXml(this)
}

fun String.toJsonTree(): JsonNode {
    return TestUtil.toTree(this)
}

fun <T> String.fromJson(classOfT: Class<T>): T {
    return TestUtil.fromJson(this, classOfT)
}

fun <T> String.fromXml(classOfT: Class<T>): T {
    return TestUtil.fromXml(this, classOfT)
}

infix fun String.shouldBe(json: String) {
    ObjectAssert(this.toJsonTree()).isEqualTo(json.toJsonTree())
}

fun awaitUntilAsserted(pollDelayInSeconds: Long = 5, assertion: () -> Unit) {
    Awaitility.await()
            .pollDelay(pollDelayInSeconds, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .atMost(pollDelayInSeconds + 30, TimeUnit.SECONDS)
            .untilAsserted(assertion)
}

class NotFound404Exception : RuntimeException()

class BadRequest400Exception(message: String) : RuntimeException(message)

class UnexpectedWebException : RuntimeException()