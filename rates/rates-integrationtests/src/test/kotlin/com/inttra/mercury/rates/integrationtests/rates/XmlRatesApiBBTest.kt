package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate
import com.inttra.mercury.rates.integrationtests.BlackBoxRule
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.fromXml
import com.inttra.mercury.rates.integrationtests.functions.shouldBe
import com.inttra.mercury.rates.integrationtests.functions.toJson
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class XmlRatesApiBBTest {
    @get:Rule
    val bbRule = BlackBoxRule()

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.applicationUrl()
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
                <containerTypeDescription>20 Standard Dry (22G0)</containerTypeDescription>
                <serviceId>0</serviceId>
                <serviceName>TA1</serviceName>
                <moveType>PORT_TO_PORT</moveType>
                <transitTimeInDays>21</transitTimeInDays>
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
                <hashKey>000</hashKey>
                <searchHashKey>119|BEANR|USNYC</searchHashKey>
                <searchRangeKey>2018-12-31</searchRangeKey>
                <version>1</version>
            </item>
        </CanonicalRates>
        """.fromXml(Array<CanonicalRate>::class.java).toJson()
    }

    private fun createRates(from: String = "BEANR", to: String = "USNYC"): String {
        return """
        <Rates>
            <RateItem>
                <!--Optional:-->
                <Id>d50b3961-ab3a-4833-905f-e470b0411c3b</Id>
                <!--Optional:-->
                <CarrierRateId>56757557575757</CarrierRateId>
                <ContractNumber>12345</ContractNumber>
                <!--Optional:-->
                <AmendmentVersion>2</AmendmentVersion>
                <EffectiveFrom>2018-01-01</EffectiveFrom>
                <EffectiveUntil>2018-12-31</EffectiveUntil>
                <Carrier>
                    <!--Optional:-->
                    <Scac>MSCU</Scac>
                </Carrier>
                <RateOwner>
                    <InttraCompanyId>1000</InttraCompanyId>
                </RateOwner>
                <!--Optional:-->
                <NetworkParticipantsWithViewRights>
                    <Party>
                        <!--Optional:-->
                        <Name>Descartes</Name>
                        <!--Optional:-->
                        <InttraCompanyId>34555</InttraCompanyId>
                        <Alias>DSCRS</Alias>
                    </Party>
                </NetworkParticipantsWithViewRights>
                <!--Optional:-->
                <NACCustomer>
                    <!--Optional:-->
                    <Name>Siemex Solutions HQ</Name>
                    <!--Optional:-->
                    <InttraCompanyId>4567</InttraCompanyId>
                    <Alias>SMNX1</Alias>
                </NACCustomer>
                <!--Optional:-->
                <ServiceName>TA1</ServiceName>
                <!--Optional:-->
                <TradeLaneName>EU-NA</TradeLaneName>
                <ServiceMode>PortToPort</ServiceMode>
                <LocationFrom>
                    <UNLOCODE>${from}</UNLOCODE>
                    <!--Optional:-->
                    <CarrierLocationAlias>${from}</CarrierLocationAlias>
                    <!--Optional:-->
                    <LocationName>ANTWERPEN, BE</LocationName>
                </LocationFrom>
                <PortOfLoad>
                    <UNLOCODE>${from}</UNLOCODE>
                    <!--Optional:-->
                    <CarrierLocationAlias>${from}</CarrierLocationAlias>
                    <!--Optional:-->
                    <LocationName>ANTWERPEN, BE</LocationName>
                </PortOfLoad>
                <LocationTo>
                    <UNLOCODE>${to}</UNLOCODE>
                    <!--Optional:-->
                    <CarrierLocationAlias>${to}</CarrierLocationAlias>
                    <!--Optional:-->
                    <LocationName>NEW YORK, US</LocationName>
                </LocationTo>
                <PortOfDischarge>
                    <UNLOCODE>${to}</UNLOCODE>
                    <!--Optional:-->
                    <CarrierLocationAlias>${to}</CarrierLocationAlias>
                    <!--Optional:-->
                    <LocationName>NEW YORK, US</LocationName>
                </PortOfDischarge>
                <!--Optional:-->
                <TransitTimeInDays>21</TransitTimeInDays>
                <BaseRate>2000</BaseRate>
                <BaseRateCurrency>USD</BaseRateCurrency>
                <!--Optional:-->
                <Charges>
                    <Item>
                        <Name>Bunker Charge</Name>
                        <Code>BUC</Code>
                        <Cost>320</Cost>
                        <IsIncluded>false</IsIncluded>
                        <IsApplicable>true</IsApplicable>
                        <CurrencyCode>EUR</CurrencyCode>
                    </Item>
                </Charges>
                <ContainerType>22G0</ContainerType>

                <CommodityCategory>
                    <CommodityCategoryKind>FAK</CommodityCategoryKind>
                    <IncludedCommodities>
                        <Commodity>Boats</Commodity>
                        <Commodity>Clay</Commodity>
                        <Commodity>Cotton</Commodity>
                    </IncludedCommodities>
                    <!--Optional:-->
                    <ExcludedCommodities>
                        <Commodity>Hazardous Fertilizers</Commodity>
                    </ExcludedCommodities>
                    <!--Optional:-->
                </CommodityCategory>

                <DangerousGoodsIndicator>false</DangerousGoodsIndicator>
                <!--Optional:-->
                <ReeferDryUseIndicator>false</ReeferDryUseIndicator>
                <!--Optional:-->

                <IsTransshipmentAllowed>false</IsTransshipmentAllowed>
                <RateBasis>PerContainer</RateBasis>
                <CalculationType>Fixed</CalculationType>
                <!--Optional:-->
                <Comments>string</Comments>
                <!--Optional:-->
                <FreeTimeExceptions>
                    <Item>
                        <ValueInDays>10</ValueInDays>
                        <Type>Detention</Type>
                        <DayKind>Working</DayKind>
                        <Location>
                            <UNLOCODE>BEANR</UNLOCODE>
                        </Location>
                        <ContainerType>22G0</ContainerType>
                    </Item>
                </FreeTimeExceptions>
                <Version>1</Version>
            </RateItem>
        </Rates>
        """
    }
}