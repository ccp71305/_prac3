package com.inttra.mercury.rates.integrationtests.functions

import com.fasterxml.jackson.databind.JsonNode
import com.inttra.mercury.rates.integrationtests.utils.TestUtil
import org.assertj.core.api.ObjectAssert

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

class NotFound404Exception : RuntimeException()

class BadRequest400Exception(message: String) : RuntimeException(message)

class UnexpectedWebException : RuntimeException()