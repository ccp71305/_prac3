package com.inttra.mercury.rates.bb.rates

import com.inttra.mercury.rates.bb.BlackBoxRule
import com.inttra.mercury.rates.bb.functions.RatesFunctions
import com.inttra.mercury.rates.bb.functions.fromXml
import com.inttra.mercury.rates.domain.model.Rate
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RatesBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should save rate and return same`() {
        val rate = createRate()
        val savedRate = RatesFunctions.importRate(rate)
        assertThat(arrayOf(rate)).isEqualTo(savedRate)
    }

    @Test
    fun `should not save rate cause of bad location`() {
        val importedRates = RatesFunctions.importRate(createRate("BAD"))
        assertThat(importedRates).isEmpty()
    }

    private fun createRate(locationTo: String = "USNYC"): Rate {
        return """
                <rate:Rate xmlns:rate="http://api.inttra.com/rates/v1/Rate.xsd">
                  <!--Optional:-->
                  <rate:Id>d50b3961-ab3a-4833-905f-e470b0411c3b</rate:Id>
                  <!--Optional:-->
                  <rate:CarrierRateId>56757557575757</rate:CarrierRateId>
                  <rate:ContractNumber>12345</rate:ContractNumber>
                  <!--Optional:-->
                  <rate:AmendmentVersion>2</rate:AmendmentVersion>
                  <rate:EffectiveFrom>2018-01-01</rate:EffectiveFrom>
                  <rate:EffectiveUntil>2018-12-31</rate:EffectiveUntil>
                  <rate:Carrier>
                    <!--Optional:-->
                    <rate:Name>Evergreen</rate:Name>
                    <!--Optional:-->
                    <rate:InttraCompanyId>454545</rate:InttraCompanyId>
                    <rate:Alias>EGLV</rate:Alias>
                    <!--Optional:-->
                    <rate:Scac>EGLV</rate:Scac>
                  </rate:Carrier>
                  <rate:RateOwner>
                    <!--Optional:-->
                    <rate:Name>Worldwide NVO</rate:Name>
                    <!--Optional:-->
                    <rate:InttraCompanyId>4567</rate:InttraCompanyId>
                    <rate:Alias>ABCD1</rate:Alias>
                  </rate:RateOwner>
                  <!--Optional:-->
                  <rate:NetworkParticipantsWithViewRights>
                    <rate:Party>
                      <!--Optional:-->
                      <rate:Name>Descartes</rate:Name>
                      <!--Optional:-->
                      <rate:InttraCompanyId>34555</rate:InttraCompanyId>
                      <rate:Alias>DSCRS</rate:Alias>
                     </rate:Party>
                  </rate:NetworkParticipantsWithViewRights>
                  <!--Optional:-->
                  <rate:NACCustomer>
                    <!--Optional:-->
                    <rate:Name>Siemex Solutions HQ</rate:Name>
                    <!--Optional:-->
                    <rate:InttraCompanyId>4567</rate:InttraCompanyId>
                    <rate:Alias>SMNX1</rate:Alias>
                  </rate:NACCustomer>
                  <!--Optional:-->
                  <rate:ServiceName>TAE</rate:ServiceName>
                  <!--Optional:-->
                  <rate:TradeLaneName>EU-NA</rate:TradeLaneName>
                  <rate:ServiceMode>PortToPort</rate:ServiceMode>
                  <rate:LocationFrom>
                    <rate:UNLOCODE>BEANR</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>BEANR</rate:CarrierLocationAlias>
                    <!--Optional:-->
                    <rate:LocationName>ANTWERPEN, BE</rate:LocationName>
                  </rate:LocationFrom>
                  <rate:PortOfLoad>
                    <rate:UNLOCODE>BEANR</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>BEANR</rate:CarrierLocationAlias>
                    <!--Optional:-->
                    <rate:LocationName>ANTWERPEN, BE</rate:LocationName>
                  </rate:PortOfLoad>
                  <rate:LocationTo>
                    <rate:UNLOCODE>$locationTo</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>$locationTo</rate:CarrierLocationAlias>
                    <!--Optional:-->
                    <rate:LocationName>NEW YORK, US</rate:LocationName>
                  </rate:LocationTo>
                    <rate:PortOfDischarge>
                    <rate:UNLOCODE>$locationTo</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>$locationTo</rate:CarrierLocationAlias>
                    <!--Optional:-->
                    <rate:LocationName>NEW YORK, US</rate:LocationName>
                  </rate:PortOfDischarge>
                  <!--Optional:-->
                  <rate:TransitTimeInDays>21</rate:TransitTimeInDays>
                  <rate:BaseRate>2000</rate:BaseRate>
                  <rate:BaseRateCurrency>USD</rate:BaseRateCurrency>
                  <!--Optional:-->
                  <rate:Charges>
                    <rate:Item>
                      <rate:Name>Bunker Charge</rate:Name>
                      <rate:Code>BUC</rate:Code>
                      <rate:Cost>320</rate:Cost>
                      <rate:IsIncluded>false</rate:IsIncluded>
                      <rate:IsApplicable>true</rate:IsApplicable>
                      <rate:CurrencyCode>USD</rate:CurrencyCode>
                    </rate:Item>
                  </rate:Charges>
                  <rate:ContainerType>22G0</rate:ContainerType>
                  <rate:DangerousGoodsIndicator>false</rate:DangerousGoodsIndicator>
                  <!--Optional:-->
                  <rate:reeferDryUseIndicator>false</rate:reeferDryUseIndicator>
                  <!--Optional:-->
                  <rate:IncludedCommodities>
                    <rate:Commodity>Boats</rate:Commodity>
                    <rate:Commodity>Clay</rate:Commodity>
                    <rate:Commodity>Cotton</rate:Commodity>
                  </rate:IncludedCommodities>
                  <!--Optional:-->
                  <rate:ExcludedCommodities>
                    <rate:Commodity>Hazardous Fertilizers</rate:Commodity>
                  </rate:ExcludedCommodities>
                  <!--Optional:-->
                  <rate:IsTransshipmentAllowed>false</rate:IsTransshipmentAllowed>
                  <rate:RateBasis>PerContainer</rate:RateBasis>
                  <rate:CalculationType>Fixed</rate:CalculationType>
                  <!--Optional:-->
                  <rate:Comments>string</rate:Comments>
                  <!--Optional:-->
                  <rate:FreeTimeExceptions>
                    <rate:Item>
                      <rate:ValueInDays>10</rate:ValueInDays>
                      <rate:Type>Detention</rate:Type>
                      <rate:DayKind>Working</rate:DayKind>
                      <rate:Location>
                        <rate:UNLOCODE>BEANR</rate:UNLOCODE>
                      </rate:Location>
                      <rate:ContainerType>22G0</rate:ContainerType>
                    </rate:Item>
                  </rate:FreeTimeExceptions>
                  <rate:Version>1</rate:Version>
                </rate:Rate>
        """.fromXml(Rate::class.java)
    }
}