package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.fromXml
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.RatesXmlTemplates
import com.inttra.mercury.rates.integrationtests.rules.RatesAPIBBRule
import io.restassured.http.ContentType
import org.junit.Rule
import org.junit.Test

class XmlRatesApiBBTest {
    @get:Rule
    val bbRule = RatesAPIBBRule()

    @Test
    fun `should accept rate as xml`() {
        val xmlRates = RatesXmlTemplates.createRates()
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
                    <countryCode>BE</countryCode>
                </origin>
                <destination>
                    <locationId>304030</locationId>
                    <unloCode>USNYC</unloCode>
                    <countryId>2075</countryId>
                    <locationName>New York</locationName>
                    <subdivisionName>New York</subdivisionName>
                    <countryName>UNITED STATES</countryName>
                    <countryCode>US</countryCode>
                </destination>
                <portOfLoad>
                    <locationId>211076</locationId>
                    <unloCode>BEANR</unloCode>
                    <countryId>1863</countryId>
                    <locationName>Antwerpen</locationName>
                    <subdivisionName>Antwerpen</subdivisionName>
                    <countryName>BELGIUM</countryName>
                    <countryCode>BE</countryCode>
                </portOfLoad>
                <portOfDischarge>
                    <locationId>304030</locationId>
                    <unloCode>USNYC</unloCode>
                    <countryId>2075</countryId>
                    <locationName>New York</locationName>
                    <subdivisionName>New York</subdivisionName>
                    <countryName>UNITED STATES</countryName>
                    <countryCode>US</countryCode>
                </portOfDischarge>
                <contractNumber>12345</contractNumber>
                <effectiveFrom>2018-01-01</effectiveFrom>
                <effectiveUntil>2018-12-31</effectiveUntil>
                <containerType>22G0</containerType>
                <containerTypeDescription>20 Standard Dry (22G0)</containerTypeDescription>
                <containerDisplayCategory>General Purpose</containerDisplayCategory>
                <serviceName>TA1</serviceName>
                <tradeLane>EU-NA</tradeLane>
                <tradeLaneDescription>EU-NA</tradeLaneDescription>
                <moveType>PORT_TO_PORT</moveType>
                <moveTypeDescription>Port To Port</moveTypeDescription>
                <transitTimeInDays>21</transitTimeInDays>
                <totalRate>
                    <amount>2374.381377009391</amount>
                    <currency>USD</currency>
                </totalRate>
                <charges>
                    <name>Base Ocean Freight</name>
                    <code>BAS</code>
                    <cost>
                        <amount>2000.0</amount>
                        <currency>USD</currency>
                    </cost>
                    <rateBasis>PER_CONTAINER</rateBasis>
                    <baseCurrencyCost>
                        <amount>2000.0</amount>
                        <currency>USD</currency>
                    </baseCurrencyCost>
                    <fxRate>1.0</fxRate>
                    <included>false</included>
                    <applicable>true</applicable>
                </charges>
                <charges>
                    <name>Bunker Charge</name>
                    <code>BUC</code>
                    <cost>
                        <amount>320.0</amount>
                        <currency>EUR</currency>
                    </cost>
                    <rateBasis>PER_CONTAINER</rateBasis>
                    <baseCurrencyCost>
                        <amount>374.3813770093911</amount>
                        <currency>USD</currency>
                    </baseCurrencyCost>
                    <fxRate>1.1699418031543471</fxRate>
                    <included>false</included>
                    <applicable>true</applicable>
                </charges>
                <dangerousGoodsIndicator>false</dangerousGoodsIndicator>
                <reeferDryUseIndicator>false</reeferDryUseIndicator>
                <calculationType>FIXED</calculationType>
                <commodityCategory>FAK</commodityCategory>
                <nacCustomer>
                    <name>Siemex Solutions HQ</name>
                </nacCustomer>
                <includedCommodities>Boats</includedCommodities>
                <includedCommodities>Clay</includedCommodities>
                <includedCommodities>Cotton</includedCommodities>
                <excludedCommodities>Hazardous Fertilizers</excludedCommodities>
                <comments>string</comments>
                <audit>
                 <changeLog>
                    <dateTimeUtc>2018-08-06T10:15:30</dateTimeUtc>
                    <updateTrigger>API_REQUEST</updateTrigger>
                    <byRateOwner>119</byRateOwner>
                  </changeLog>
                  <createdUtc>2018-08-06T10:15:30</createdUtc>
                  <lastUpdatedUtc>2018-08-06T10:15:30</lastUpdatedUtc>
                </audit>
                <hashKey>0</hashKey>
                <searchHashKey>119|BEANR|USNYC</searchHashKey>
                <searchRangeKey>2018-12-31</searchRangeKey>
                <version>1</version>
            </item>
        </CanonicalRates>
        """.fromXml(Array<CanonicalRate>::class.java).toJson()
    }
}