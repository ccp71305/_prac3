package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.mercury.rates.integrationtests.BlackBoxRule
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.RatesXmlTemplates
import com.inttra.mercury.rates.integrationtests.functions.shouldBe
import com.inttra.mercury.rates.integrationtests.functions.toJson
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RateTerminatingOverlapUpdateBBTest {
    @get:Rule
    val bbRule = BlackBoxRule()

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.applicationUrl()
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should handle terminating overlapping`() {
        //given
        val xmlRate1 = RatesXmlTemplates.createRates(from = "BEANR", to = "USNYC",
                effectiveFrom = "2018-09-01", effectiveUntil = "2018-09-30",
                comments = "Comment #1",
                baseRate = 1000, chargeCost = 400)
        RatesFunctions.importXmlRate(xmlRate1) {
            contentType(ContentType.XML)
            statusCode(200)
        }

        val xmlRate2 = RatesXmlTemplates.createRates(from = "BEANR", to = "USNYC",
                effectiveFrom = "2018-09-15", effectiveUntil = "2018-09-14")
        RatesFunctions.importXmlRate(xmlRate2) {
            contentType(ContentType.XML)
            statusCode(200)
        }

        //when
        val searchRates = RatesFunctions.searchRates("BEANR", "USNYC", "2018-09-01", "2018-10-30")

        //then
        assertThat(searchRates.rates).hasSize(0)

        searchRates.toJson() shouldBe """
            {
              "rates": [
              ]
            }
        """
    }
}
