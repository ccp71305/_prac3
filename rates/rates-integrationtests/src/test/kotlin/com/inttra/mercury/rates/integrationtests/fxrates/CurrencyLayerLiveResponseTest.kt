package com.inttra.mercury.rates.integrationtests.fxrates

import com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer.CurrencyLayerLiveResponse
import com.inttra.mercury.rates.integrationtests.utils.fromJson
import com.inttra.mercury.rates.integrationtests.utils.shouldBe
import com.inttra.mercury.rates.integrationtests.utils.toJson
import org.junit.Test

class CurrencyLayerLiveResponseTest {
    @Test
    fun `should parse success json properly`() {
        //given
        val json = """
        {
            "success": true,
            "terms": "https://currencylayer.com/terms",
            "privacy": "https://currencylayer.com/privacy",
            "timestamp": 1538384046,
            "source": "USD",
            "quotes": {
                "USDAED": 3.67298,
                "USDAFN": 75.772497
            }
        }
        """.trimIndent()

        //when
        val response = json.fromJson(CurrencyLayerLiveResponse::class.java)

        //then
        response.toJson() shouldBe """
        {
            "success": true,
            "timestamp": 1538384046,
            "source": "USD",
            "quotes": {
                "USDAED": 3.67298,
                "USDAFN": 75.772497
            }
        }
        """.trimIndent()
    }

    @Test
    fun `should parse error json properly`() {
        //given
        val json = """
        {
            "success": false,
            "error": {
                "code": 104,
                "info": "Your monthly usage limit has been reached. Please upgrade your subscription plan."
          }
        }
        """.trimIndent()

        //when
        val response = json.fromJson(CurrencyLayerLiveResponse::class.java)

        //then
        response.toJson() shouldBe """
        {
            "success": false,
            "error": {
                "code": 104,
                "info": "Your monthly usage limit has been reached. Please upgrade your subscription plan."
          }
        }
        """.trimIndent()
    }
}