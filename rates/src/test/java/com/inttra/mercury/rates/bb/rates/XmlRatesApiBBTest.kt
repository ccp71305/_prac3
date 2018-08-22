package com.inttra.mercury.rates.bb.rates

import com.inttra.mercury.rates.bb.BlackBoxRule
import com.inttra.mercury.rates.bb.functions.*
import com.inttra.mercury.rates.domain.model.CanonicalRate
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class XmlRatesApiBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should accept rate as xml`() {
        val xmlRates = createRates()
        val response = RatesFunctions.importXmlRate(xmlRates) {
            contentType(ContentType.XML)
            statusCode(200)
        }
        response.toJson() shouldBe """
        <CanonicalRates>
            <item>
                <rateOwner>
                    <id>119</id>
                    <globalParentId>119</globalParentId>
                    <name>INTTRA</name>
                    <inttraCompanyId>1000</inttraCompanyId>
                </rateOwner>
                <carrier>
                    <id>125</id>
                    <name>MSC</name>
                    <inttraCompanyId>800541</inttraCompanyId>
                    <scac>MSCU</scac>
                </carrier>
                <origin>
                    <locationId>211076</locationId>
                    <unloCode>BEANR</unloCode>
                    <countryId>1863</countryId>
                    <locationName>Antwerpen</locationName>
                    <subdivisionName>Antwerpen</subdivisionName>
                    <countryName>BELGIUM</countryName>
                </origin>
                <destination>
                    <locationId>304030</locationId>
                    <unloCode>USNYC</unloCode>
                    <countryId>2075</countryId>
                    <locationName>New York</locationName>
                    <subdivisionName>New York</subdivisionName>
                    <countryName>UNITED STATES</countryName>
                </destination>
                <effectiveFrom>2018-01-01</effectiveFrom>
                <effectiveUntil>2018-12-31</effectiveUntil>
                <containerType>22G0</containerType>
                <serviceId>0</serviceId>
                <serviceName>TA1</serviceName>
                <moveType>PORT_TO_PORT</moveType>
                <transitTimeInDays>21</transitTimeInDays>
                <amountOfTransshipments>0</amountOfTransshipments>
                <totalRate>
                    <amount>2374.381377024</amount>
                    <currency>USD</currency>
                </totalRate>
                <charges>
                    <name>Bunker Charge</name>
                    <code>BUC</code>
                    <cost>
                        <amount>320.0</amount>
                        <currency>EUR</currency>
                    </cost>
                    <baseCurrencyCost>
                        <amount>374.381377024</amount>
                        <currency>USD</currency>
                    </baseCurrencyCost>
                    <fxRate>1.1699418032</fxRate>
                    <included>false</included>
                    <applicable>true</applicable>
                </charges>
                <charges>
                    <name>Base Ocean Freight</name>
                    <code>BAS</code>
                    <cost>
                        <amount>2000.0</amount>
                        <currency>USD</currency>
                    </cost>
                    <baseCurrencyCost>
                        <amount>2000.0</amount>
                        <currency>USD</currency>
                    </baseCurrencyCost>
                    <rateBasis>CONTAINER</rateBasis>
                    <fxRate>1.0</fxRate>
                    <included>false</included>
                    <applicable>true</applicable>
                </charges>
                <dangerousGoodsIndicator>false</dangerousGoodsIndicator>
                <reeferDryUseIndicator>false</reeferDryUseIndicator>
                <calculationType>FIXED</calculationType>
                <commodityCategory>FAK</commodityCategory>
                <nacCustomer>
                    <name>Siemex Solutions HQ</name>
                    <inttraCompanyId>4567</inttraCompanyId>
                </nacCustomer>
                <includedCommodities>Boats</includedCommodities>
                <includedCommodities>Clay</includedCommodities>
                <includedCommodities>Cotton</includedCommodities>
                <excludedCommodities>Hazardous Fertilizers</excludedCommodities>
                <comments>string</comments>
                <hashKey>119|MSCU|BEANR|USNYC|TA1|X|FAK|22G0</hashKey>
                <searchHashKey>119|BEANR|USNYC</searchHashKey>
                <searchRangeKey>2018-12-31</searchRangeKey>
                <version>1</version>
                <transshipmentAllowed>false</transshipmentAllowed>
            </item>
        </CanonicalRates>
        """.fromXml(Array<CanonicalRate>::class.java).toJson()
    }

    private fun createRates(from: String = "BEANR", to: String = "USNYC"): String {
        return """
        <rate:Rates xmlns:rate="http://api.inttra.com/rates/v1/Rate.xsd">
            <rate:RateItem>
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
                    <rate:Scac>MSCU</rate:Scac>
                </rate:Carrier>
                <rate:RateOwner>
                    <rate:InttraCompanyId>1000</rate:InttraCompanyId>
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
                <rate:ServiceName>TA1</rate:ServiceName>
                <!--Optional:-->
                <rate:TradeLaneName>EU-NA</rate:TradeLaneName>
                <rate:ServiceMode>PortToPort</rate:ServiceMode>
                <rate:LocationFrom>
                    <rate:UNLOCODE>${from}</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>${from}</rate:CarrierLocationAlias>
                    <!--Optional:-->
                    <rate:LocationName>ANTWERPEN, BE</rate:LocationName>
                </rate:LocationFrom>
                <rate:PortOfLoad>
                    <rate:UNLOCODE>${from}</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>${from}</rate:CarrierLocationAlias>
                    <!--Optional:-->
                    <rate:LocationName>ANTWERPEN, BE</rate:LocationName>
                </rate:PortOfLoad>
                <rate:LocationTo>
                    <rate:UNLOCODE>${to}</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>${to}</rate:CarrierLocationAlias>
                    <!--Optional:-->
                    <rate:LocationName>NEW YORK, US</rate:LocationName>
                </rate:LocationTo>
                <rate:PortOfDischarge>
                    <rate:UNLOCODE>${to}</rate:UNLOCODE>
                    <!--Optional:-->
                    <rate:CarrierLocationAlias>${to}</rate:CarrierLocationAlias>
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
                        <rate:CurrencyCode>EUR</rate:CurrencyCode>
                    </rate:Item>
                </rate:Charges>
                <rate:ContainerType>22G0</rate:ContainerType>

                <rate:CommodityCategory>
                    <rate:CommodityCategoryKind>FAK</rate:CommodityCategoryKind>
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
                </rate:CommodityCategory>

                <rate:DangerousGoodsIndicator>false</rate:DangerousGoodsIndicator>
                <!--Optional:-->
                <rate:ReeferDryUseIndicator>false</rate:ReeferDryUseIndicator>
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
            </rate:RateItem>
        </rate:Rates>
        """
    }
}