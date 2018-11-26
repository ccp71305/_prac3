package com.inttra.mercury.aw.uploads.utils

import com.fasterxml.jackson.databind.JsonNode
import org.assertj.core.api.ObjectAssert

val userAccessToken = "Bearer {{user_access_token}}"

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
    ObjectAssert(this.toJsonTree()).isEqualTo(json.toJsonTree())
}
