package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.AllocationFunctions
import bb.functions.BookingNoticeFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.supply.model.MultiSupply
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class BookingNoticeExceptionsBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    private lateinit var savedContract: Contract
    private lateinit var savedCustomer: Customer

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON

        savedContract = ContractFunctions.save(contract())
        savedCustomer = CustomerFunctions.save(customer())
    }

    @Test
    fun `should find amended booking notice matched with supply`() {
        //given
        val suppliesToSave = """
        {
            "details": {
            "supplyBy": "PORT",
            "contractId": "${savedContract.uniqueId}",
            "serviceId": 1827,
            "tradeLane": "AS-AS",
            "carrierParticipantId": 171,
            "comments": ""
            },
            "supplies": [
                {
                "yearAndWeek": 201819,
                "rateType": "FAK",
                "teuQuantity": 2,
                "portLocationId": 222100
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
        val savedSupplies = SupplyFunctions.save(suppliesToSave)

        val bookingNoticesToSave = """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF1"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Amend",
                "createdDateTimeUTC":"2018-03-29T08:00:00.000",
                "containers": [
                  {
                    "containerISOCode": "22G0",
                    "count": 8
                  }
                ],
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                  }
                ]
            },
            {
                "state": "Confirm",
                "createdDateTimeUTC":"2018-03-29T12:00:00.000",
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                  }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val bookingNoticeResponse = BookingNoticeFunctions.save(bookingNoticesToSave)
        assertThat(bookingNoticeResponse.errors).isNull()

        //when
        val exceptionsResponse = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01")

        //then
        exceptionsResponse.toJson() shouldBe """
        {
            "result": [
                {
                    "uniqueId": "2",
                    "received": "2018-04-09 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF1",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2018-05-07 02:00:00",
                    "lastProcessed": "2018-04-09 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        },
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "AMEND",
                            "containers": [
                                {
                                    "quantity": 8,
                                    "teuQuantity": 8,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        },
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "CONFIRM",
                            "containers": [
                                {
                                    "quantity": 8,
                                    "teuQuantity": 8,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                }
            ],
            "hasNextPage": false
        }
        """.trimIndent()
    }

    @Test
    fun `should not find terminated booking notices`() {
        //given
        val bookingNoticesToSave = """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF1"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2015-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF2"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Cancel",
                "createdDateTimeUTC":"2018-04-18T03:00:00.000",
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                  }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val bookingNoticeResponse = BookingNoticeFunctions.save(bookingNoticesToSave)
        assertThat(bookingNoticeResponse.errors).isNull()

        //when
        val exceptionsResponse = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01")

        //then
        exceptionsResponse.toJson() shouldBe """
        {
            "result": [
                {
                    "uniqueId": "2",
                    "received": "2018-04-09 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF2",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2015-05-07 02:00:00",
                    "lastProcessed": "2018-04-09 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                }
            ],
            "hasNextPage": false
        }
        """.trimIndent()
    }

    @Test
    fun `should not find booking notices with allocation confirmed`() {
        //given
        val suppliesToSave = """
        {
            "details": {
            "supplyBy": "PORT",
            "contractId": "${savedContract.uniqueId}",
            "serviceId": 1827,
            "tradeLane": "AS-AS",
            "carrierParticipantId": 171,
            "comments": ""
            },
            "supplies": [
                {
                "yearAndWeek": 201819,
                "rateType": "FAK",
                "teuQuantity": 2,
                "portLocationId": 222100
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
        val savedSupplies = SupplyFunctions.save(suppliesToSave)

        val forecastsToSave = """
        {
            "forecasts": [
                {
                "yearAndWeek": 201819,
                "quantity": 1024
                }
            ],
            "details": {
                "customerKey": "${savedCustomer.customerKey}",
                "portOfLoad": {
                    "locationId": 222102
                },
                "portOfDischarge": {
                    "locationId": 221999
                },
                "containerType": "22G0",
                "allocationPreferences": [
                    {
                    "rateType": "FAK"
                    }
                ]
            }
        }
        """.fromJson(MultiForecast::class.java)
        val savedForecasts = ForecastFunctions.save(forecastsToSave)

        val savedAllocation = AllocationFunctions.allocate(savedForecasts.first(), savedSupplies.first(), 10)

        val bookingNoticesToSave = """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF1"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2015-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF2"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Confirm",
                "createdDateTimeUTC":"2018-04-18T03:00:00.000",
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                  }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val bookingNoticeResponse = BookingNoticeFunctions.save(bookingNoticesToSave)
        assertThat(bookingNoticeResponse.errors).isNull()

        //when
        val exceptionsResponse = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01")

        //then
        exceptionsResponse.toJson() shouldBe """
        {
            "result": [
                {
                    "uniqueId": "5",
                    "received": "2018-04-09 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF2",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2015-05-07 02:00:00",
                    "lastProcessed": "2018-04-09 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                }
            ],
            "hasNextPage": false
        }
        """.trimIndent()
    }

    @Test
    fun `should find booking notice exceptions between date range`() {
        //given
        val bookingNoticeResponse1 = BookingNoticeFunctions.save(bookingNoticeRequest("FFREF1"))
        assertThat(bookingNoticeResponse1.errors).isNull()
        bbRule.clockRule.tickDay()
        val bookingNoticeResponse2 = BookingNoticeFunctions.save(bookingNoticeRequest("FFREF2"))
        assertThat(bookingNoticeResponse2.errors).isNull()
        bbRule.clockRule.tickDay()
        val bookingNoticeResponse3 = BookingNoticeFunctions.save(bookingNoticeRequest("FFREF3"))
        assertThat(bookingNoticeResponse3.errors).isNull()
        bbRule.clockRule.tickDay()
        val bookingNoticeResponse4 = BookingNoticeFunctions.save(bookingNoticeRequest("FFREF4"))
        assertThat(bookingNoticeResponse4.errors).isNull()

        //when
        val exceptionsResponse = BookingNoticeFunctions.findExceptions("2018-04-10", "2018-04-11")

        //then
        exceptionsResponse.toJson() shouldBe """
        {
            "result": [
                {
                    "uniqueId": "3",
                    "received": "2018-04-10 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF2",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2018-05-07 02:00:00",
                    "lastProcessed": "2018-04-10 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-10 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                },
                {
                    "uniqueId": "5",
                    "received": "2018-04-11 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF3",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2018-05-07 02:00:00",
                    "lastProcessed": "2018-04-11 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-11 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                }
            ],
            "hasNextPage": false
        }
        """.trimIndent()
    }

    @Test
    fun `should find booking notice exceptions by page`() {
        //given
        val bookingNoticesToSave = """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-01-07T00:00:01.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF1"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Request",
                "createdDateTimeUTC": "2019-01-13T23:59:59.900",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2015-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF2"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Request",
                "createdDateTimeUTC": "2019-01-14T00:00:59.900",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2015-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF3"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-01-06T23:59:59.900",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF4"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val bookingNoticeResponse = BookingNoticeFunctions.save(bookingNoticesToSave)
        assertThat(bookingNoticeResponse.errors).isNull()

        //when/then
        val exceptionsResponse1 = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01", 2)
        exceptionsResponse1.toJson() shouldBe """
        {
            "result": [
                {
                    "uniqueId": "2",
                    "received": "2018-04-09 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF2",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2015-05-07 02:00:00",
                    "lastProcessed": "2018-04-09 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                },
                {
                    "uniqueId": "3",
                    "received": "2018-04-09 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF3",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2015-05-07 02:00:00",
                    "lastProcessed": "2018-04-09 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                }
            ],
            "cursorNextPage": "eyJzdWJtaXR0ZWREYXRlVXRjIjp7InMiOiIyMDE4LTA0LTA5VDEwOjE1OjMwIn0sImV4Y2VwdGlvbnNJbmRleEhhc2hLZXkiOnsicyI6IjExOXxFWENFUFRJT058Tk9URElTQ0FSREVEIn0sInVuaXF1ZUlkIjp7InMiOiIzIn19",
            "hasNextPage": true
        }
        """.trimIndent()
        val exceptionsResponse2 = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01", 2, exceptionsResponse1.cursorNextPage)
        exceptionsResponse2.toJson() shouldBe """
        {
            "result": [
                {
                    "uniqueId": "4",
                    "received": "2018-04-09 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF4",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2018-05-07 02:00:00",
                    "lastProcessed": "2018-04-09 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                },
                {
                    "uniqueId": "1",
                    "received": "2018-04-09 10:15:30",
                    "errors": [],
                    "freightForwarderReferenceNumber": "FFREF1",
                    "carrier": {
                        "id": 171,
                        "name": "COSCO",
                        "scac": "COSU"
                    },
                    "contractNumber": "CONTRACT100",
                    "portOfLoad": {
                        "locationId": 222102,
                        "unlocCode": "CNSHG",
                        "countryId": 1890,
                        "locationName": "Shanghai Pt",
                        "subdivisionName": "Shanghai",
                        "countryName": "CHINA"
                    },
                    "portOfDischarge": {
                        "locationId": 221999,
                        "unlocCode": "CNTAO",
                        "countryId": 1890,
                        "locationName": "Qingdao Liuting International Apt",
                        "subdivisionName": "Shandong",
                        "countryName": "CHINA"
                    },
                    "sailDate": "2018-05-07 02:00:00",
                    "lastProcessed": "2018-04-09 10:15:30",
                    "customer": {
                        "customerKey": "${savedCustomer.customerKey}",
                        "name": "John The Consignor",
                        "alias": "CONSIGN1"
                    },
                    "history": [
                        {
                            "received": "2018-04-09 10:15:30",
                            "status": "REQUEST",
                            "containers": [
                                {
                                    "quantity": 5,
                                    "teuQuantity": 5,
                                    "containerCode": "22G0",
                                    "containerDescription": "20 Standard Dry (22G0)"
                                }
                            ]
                        }
                    ]
                }
            ],
            "cursorNextPage": "eyJzdWJtaXR0ZWREYXRlVXRjIjp7InMiOiIyMDE4LTA0LTA5VDEwOjE1OjMwIn0sImV4Y2VwdGlvbnNJbmRleEhhc2hLZXkiOnsicyI6IjExOXxFWENFUFRJT058Tk9URElTQ0FSREVEIn0sInVuaXF1ZUlkIjp7InMiOiIxIn19",
            "hasNextPage": true
        }
        """.trimIndent()
        val exceptionsResponse3 = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01", 2, exceptionsResponse2.cursorNextPage)
        exceptionsResponse3.toJson() shouldBe """
        {
            "result": [],
            "hasNextPage": false
        }
        """.trimIndent()
    }

    private fun customer(): Customer {
        return """
            {
                "address": {
                    "city": "Jersey City",
                    "country": "UNITED STATES",
                    "postalCode": "90-210",
                    "street1": "Parsipanny",
                    "subdivision": "New Jersey"
                },
                "alias": "CONSIGN1",
                "globalParent": true,
                "name": "John The Consignor"
            }
            """.fromJson(Customer::class.java)
    }

    private fun contract(): Contract {
        return """
            {
                "carrierParticipantId": 171,
                "contractNumber": "CONTRACT100",
                "effectiveFrom": "2018-03-10",
                "effectiveUntil": "2019-03-20",
                "mqcType": "CONTRACT",
                "contractLevelMqcs": "21",
                "commitments": [
                    {
                        "rateType": "FAK",
                        "accounts": []
                    }
                ]
            }
            """.fromJson(Contract::class.java)
    }

    private fun bookingNoticeRequest(ffRef: String): Array<BookingNotice> {
        return """
            [
                {
                    "state": "Request",
                    "createdDateTimeUTC": "2018-01-07T00:00:01.000",
                    "carrier": {
                        "scac": "COSU"
                    },
                    "parties": [
                        {
                            "partyType": "Consignor",
                            "partnerAlias": "CONSIGN1"
                        }
                    ],
                    "firstMainCarriage": {
                        "portOfLoadUNLoc": "CNSHG",
                        "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                        "vesselName": "ABC",
                        "lloydsCode": 0,
                        "voyageNumber": "XYZ"
                    },
                    "lastMainCarriage": {
                        "portOfDischargeUNLoc": "CNTAO"
                    },
                    "containers": [
                        {
                            "containerISOCode": "22G0",
                            "count": 5
                        }
                    ],
                    "references": [
                        {
                            "type": "FFReferenceNumber",
                            "value": "$ffRef"
                        },
                        {
                            "type": "CarrierContractNumber",
                            "value": "CONTRACT100"
                        }
                    ]
                }
            ]
            """.fromJson(Array<BookingNotice>::class.java)
    }
}
