package com.inttra.mercury.rates.integrationtests.fxrates

import com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer.CurrencyLayerLiveResponse
import com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer.CurrencyLayerLiveResponseMapper
import com.inttra.mercury.rates.integrationtests.utils.fromJson
import com.inttra.mercury.rates.integrationtests.utils.shouldBe
import com.inttra.mercury.rates.integrationtests.utils.toJson
import org.junit.Test

class CurrencyLayerLiveResponseMapperTest {
    private val liveResponseMapper = CurrencyLayerLiveResponseMapper()

    @Test
    fun `should map to fx config properly`() {
        //given
        val liveResponse = """
        {
            "success": true,
            "timestamp": 1538384046,
            "source": "USD",
            "quotes": {
                "USDAED": 3.67298,
                "USDAFN": 75.772497
            }
        }
        """.fromJson(CurrencyLayerLiveResponse::class.java)

        //when
        val fxRatesConfig = liveResponseMapper.mapToFxRatesConfig(liveResponse)

        //then
        fxRatesConfig.toJson() shouldBe """
        {
          "fxRates" : [
              {
                "currencyCode" : "AED",
                "currencyName" : "United Arab Emirates Dirham",
                "usdPerUnit" : 0.2722584931036924,
                "unitsPerUsd" : 3.67298
              },
              {
                "currencyCode" : "AFN",
                "currencyName" : "Afghanistan Afghani",
                "usdPerUnit" : 0.013197400634692031,
                "unitsPerUsd" : 75.772497
              }
          ],
          "timestamp" : "2018-10-01T08:54:06",
          "baseCurrency" : "USD"
        }
        """
    }
}