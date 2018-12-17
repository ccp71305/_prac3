package bb.functions

import com.fasterxml.jackson.databind.JsonNode
import com.inttra.mercury.cam.TestUtil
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

class NotFound404Exception : RuntimeException()

class BadRequest400Exception(message: String) : RuntimeException(message)

class UnexpectedWebException: RuntimeException {
    constructor() : super()
    constructor(message: String) : super(message)
}
