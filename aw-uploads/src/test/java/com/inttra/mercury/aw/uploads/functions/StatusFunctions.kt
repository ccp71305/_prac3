package com.inttra.mercury.aw.uploads.functions

import com.inttra.mercury.aw.uploads.application.status.SearchResponse
import com.inttra.mercury.aw.uploads.domain.UploadStatus
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object StatusFunctions {
    private val userAccessToken = "Bearer {{user_access_token}}"

    fun initTracking(
            uploadTrackingId: String,
            application: String,
            type: String,
            fileName: String,
            inttraCompanyId: Int,
            userLoginName: String = "Jas",
            userName: String = "John",
            userSurname: String = "Connor",
            assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .body("""
                    {
                        "fileName": "$fileName",
                        "inttraCompanyId": "$inttraCompanyId",
                        "userLoginName": "$userLoginName",
                        "userName": "$userName",
                        "userSurname": "$userSurname"
                    }
                """.trimIndent())
                .put("/uploads/status/$application/$type/init/$uploadTrackingId")
                .then()

        then.apply(assertBlock)
    }

    fun statusById(id: String, assertBlock: ValidatableResponse.() -> Unit = {}): UploadStatus? {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/uploads/status/${id}")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(UploadStatus::class.java)
    }

    fun statusByApplication(
            application: String,
            assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        return executeStatusByApplication(
                "/uploads/status/search/$application",
                assertBlock
        )
    }

    fun statusByApplication(
            application: String,
            pageSize: Int,
            assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        return executeStatusByApplication(
                "/uploads/status/search/$application?size=$pageSize",
                assertBlock
        )
    }

    fun statusByApplication(
            application: String,
            pageSize: Int,
            pageCursor: String,
            assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        return executeStatusByApplication(
                "/uploads/status/search/$application?size=$pageSize&cursor=$pageCursor",
                assertBlock
        )
    }

    private fun executeStatusByApplication(queryPath: String, assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get(queryPath)
                .then()
        then.apply(assertBlock)
        return then.extract().body().`as`(SearchResponse::class.java)
    }

    fun statusByApplicationAndType(
            application: String,
            type: String,
            assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        return executeStatusByApplicationAndType(
                "/uploads/status/search/${application}/${type}",
                assertBlock
        )
    }

    fun statusByApplicationAndType(
            application: String,
            type: String,
            pageSize: Int,
            assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        return executeStatusByApplicationAndType(
                "/uploads/status/search/$application/$type?size=$pageSize",
                assertBlock
        )
    }

    fun statusByApplicationAndType(
            application: String,
            type: String,
            pageSize: Int,
            pageCursor: String,
            assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        return executeStatusByApplicationAndType(
                "/uploads/status/search/$application/$type?size=$pageSize&cursor=$pageCursor",
                assertBlock
        )
    }

    private fun executeStatusByApplicationAndType(queryPath: String, assertBlock: ValidatableResponse.() -> Unit = {}): SearchResponse {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get(queryPath)
                .then()
        then.apply(assertBlock)
        return then.extract().body().`as`(SearchResponse::class.java)
    }
}