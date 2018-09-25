package com.inttra.mercury.rates.integrationtests.utils

import com.fasterxml.jackson.databind.JsonNode
import org.assertj.core.api.ObjectAssert
import org.awaitility.Awaitility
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

fun awaitUntilAsserted(assertion: () -> Unit) {
    Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(500, TimeUnit.MILLISECONDS)
            .untilAsserted(assertion)
}

class NotFound404Exception : RuntimeException()

class BadRequest400Exception(message: String) : RuntimeException(message)

class UnexpectedWebException : RuntimeException()