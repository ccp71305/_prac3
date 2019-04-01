package com.inttra.mercury.aw.uploads.functions

import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.junit.WireMockRule
import com.github.tomakehurst.wiremock.matching.StringValuePattern

class TxWorkflowMockFunctions(val wireMock: WireMockRule) {
    fun mock(response: String, queryParams: Map<String, StringValuePattern>) {
        wireMock.givenThat(WireMock.get(WireMock.urlPathEqualTo("/network/utility/tx-tracking/workflow"))
                .withQueryParams(queryParams)
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(response)))
    }
}