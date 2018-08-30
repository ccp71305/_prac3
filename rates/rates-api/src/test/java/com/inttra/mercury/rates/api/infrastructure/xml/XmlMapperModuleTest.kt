package com.inttra.mercury.rates.api.infrastructure.xml

import com.fasterxml.jackson.dataformat.xml.XmlMapper
import com.google.common.base.Charsets
import com.google.common.io.Resources
import com.google.inject.Guice
import com.inttra.mercury.rates.api.bb.functions.shouldBe
import com.inttra.mercury.rates.api.bb.functions.toJson
import com.inttra.mercury.rates.commons.api.v1.Rates
import org.assertj.core.api.Assertions.assertThat
import org.junit.Ignore
import org.junit.Test
import java.io.IOException

class XmlMapperModuleTest {
    private val xmlMapper: XmlMapper = Guice.createInjector(XmlMapperModule())
            .getInstance(XmlMapper::class.java)
    private val ratesXml = Resources.toString(javaClass.classLoader.getResource("Rate_full.xml"), Charsets.UTF_8)

    @Ignore //TODO: fix outbound xml mapping to be with namespace
    fun shouldWriteAndReadCompatibly() {
        //given
        val rates = xmlMapper.readValue(ratesXml, Rates::class.java)

        //when
        val ratesXmlFromObject = xmlMapper.writeValueAsString(rates)

        //then
        assertThat(ratesXmlFromObject).isXmlEqualTo(ratesXml)
    }

    @Test
    @Throws(IOException::class)
    fun shouldParseXsdBasedXml() {
        //given/when
        val rates = xmlMapper.readValue(ratesXml, Rates::class.java)

        //then
        rates.toJson() shouldBe """
            {
                "rateItem": [{
                    "id": "d50b3961-ab3a-4833-905f-e470b0411c3b",
                    "carrierRateId": "56757557575757",
                    "contractNumber": "12345",
                    "amendmentVersion": "2",
                    "effectiveFrom": "2018-01-01",
                    "effectiveUntil": "2018-12-31",
                    "carrier": {
                        "name": "Mediterian Shipping Company",
                        "inttraCompanyId": 454545,
                        "alias": "MSC",
                        "scac": "MSCU"
                    },
                    "rateOwner": {
                        "name": "Worldwide NVO",
                        "inttraCompanyId": 4567,
                        "alias": "ABCD1"
                    },
                    "networkParticipantsWithViewRights": {
                        "party": [{
                            "name": "Descartes",
                            "inttraCompanyId": 34555,
                            "alias": "DSCRS"
                        }]
                    },
                    "serviceName": "TA1",
                    "tradeLaneName": "EU-NA",
                    "serviceMode": "PORT_TO_PORT",
                    "locationFrom": {
                        "unlocode": "BEANR",
                        "carrierLocationAlias": "BEANR",
                        "locationName": "ANTWERPEN, BE"
                    },
                    "portOfLoad": {
                        "unlocode": "BEANR",
                        "carrierLocationAlias": "BEANR",
                        "locationName": "ANTWERPEN, BE"
                    },
                    "locationTo": {
                        "unlocode": "USNYC",
                        "carrierLocationAlias": "USNYC",
                        "locationName": "NEW YORK, US"
                    },
                    "portOfDischarge": {
                        "unlocode": "USNYC",
                        "carrierLocationAlias": "USNYC",
                        "locationName": "NEW YORK, US"
                    },
                    "portOfTransshipment": [],
                    "transitTimeInDays": 21,
                    "baseRate": 2000.0,
                    "baseRateCurrency": "USD",
                    "charges": {
                        "item": [{
                            "name": "Bunker Charge",
                            "code": "BUC",
                            "cost": 320.0,
                            "isIncluded": false,
                            "isApplicable": true,
                            "currencyCode": "USD"
                        }]
                    },
                    "containerType": "22G0",
                    "commodityCategory": {
                        "commodityCategoryKind": "FAK",
                        "includedCommodities": {
                            "commodity": ["Boats",
                            "Clay",
                            "Cotton"]
                        },
                        "excludedCommodities": {
                            "commodity": ["Hazardous Fertilizers"]
                        }
                    },
                    "dangerousGoodsIndicator": false,
                    "reeferDryUseIndicator": false,
                    "isTransshipmentAllowed": false,
                    "rateBasis": "PER_CONTAINER",
                    "calculationType": "FIXED",
                    "comments": "string",
                    "freeTimeExceptions": {
                        "item": [{
                            "valueInDays": 10,
                            "type": "DETENTION",
                            "dayKind": "WORKING",
                            "location": {
                                "unlocode": "BEANR"
                            },
                            "containerType": "22G0"
                        }]
                    },
                    "version": 1,
                    "naccustomer": {
                        "name": "Siemex Solutions HQ",
                        "inttraCompanyId": 4567,
                        "alias": "SMNX1"
                    }
                }]
            }"""
    }
}