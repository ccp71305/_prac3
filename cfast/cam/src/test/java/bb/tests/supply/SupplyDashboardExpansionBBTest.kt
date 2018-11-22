package bb.tests.supply

import bb.BlackBoxRule
import bb.functions.*
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.cam.supply.model.Supply
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SupplyDashboardExpansionBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should return allocation derived expansion`() {
        //given
        val savedContract = createContract()
        val savedCustomer = createCustomer()
        val savedSupplies = createSupply(savedContract)
        val savedForecasts = createForecast(savedCustomer)
        val allocation = AllocationFunctions.allocate(savedForecasts.first(), savedSupplies.first(), 10)
        createBooking()

        //when
        val dashboardExpansion = SupplyDashboardFunctions.getDashboardExpansion(201819, "AS-AS", RateType.FAK, 1827)

        //then
        dashboardExpansion.toJson() shouldBe """
            {
                "expansionRows": [
                    {
                        "derivedFrom": "FORECAST",
                        "forecastId": "${savedForecasts.first().uniqueId}",
                        "supplyId": "${savedSupplies.first().uniqueId}",
                        "allocationId": "${allocation?.allocationId}",
                        "customer": {
                            "customerKey": "${savedCustomer.customerKey}",
                            "name": "John The Consignor",
                            "alias": "CONSIGN1"
                        },
                        "portOfLoad": {
                            "locationId": 222102,
                            "unlocCode": "CNSHG",
                            "countryId": 1890,
                            "continent": "AS",
                            "locationName": "Shanghai Pt",
                            "subdivisionName": "Shanghai",
                            "countryName": "CHINA"
                        },
                        "portOfDischarge": {
                            "locationId": 221999,
                            "unlocCode": "CNTAO",
                            "countryId": 1890,
                            "continent": "AS",
                            "locationName": "Qingdao Liuting International Apt",
                            "subdivisionName": "Shandong",
                            "countryName": "CHINA"
                        },
                        "fulfilledTeu": 10.0,
                        "bookedTeu": 21,
                        "bookings": [
                            {
                                "ffRef": "FFREF1",
                                "teu": 5
                            },
                            {
                                "ffRef": "FFREF2",
                                "teu": 16
                            }
                        ],
                        "supplyBy": "PORT",
                        "supplyPortOfLoad": {
                            "locationId": 222100,
                            "unlocCode": "CNSGH",
                            "countryId": 1890,
                            "locationName": "Shanghai",
                            "subdivisionName": "Shanghai",
                            "countryName": "CHINA"
                        },
                        "portOfLoadEquivalence": [
                            {
                                "locationId": 222100,
                                "unlocCode": "CNSGH",
                                "countryId": 1890,
                                "locationName": "Shanghai",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            },
                            {
                                "locationId": 222101,
                                "unlocCode": "CNSHA",
                                "countryId": 1890,
                                "locationName": "Shanghai Hongqiao International Apt",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            }
                        ]
                    }
                ]
            }
        """
    }

    @Test
    fun `should return booking notice derived expansion`() {
        //given
        val savedContract = createContract()
        val savedCustomer = createCustomer()
        val savedSupplies = createSupply(savedContract)
        createBooking()

        //when
        val dashboardExpansion = SupplyDashboardFunctions.getDashboardExpansion(201819, "AS-AS", RateType.FAK, 1827)

        //then
        dashboardExpansion.toJson() shouldBe """
            {
                "expansionRows": [
                    {
                        "derivedFrom": "BOOKING",
                        "supplyId": "${savedSupplies.first().uniqueId}",
                        "bookingRequestId": "2",
                        "customer": {
                            "customerKey": "${savedCustomer.customerKey}",
                            "name": "John The Consignor",
                            "alias": "CONSIGN1"
                        },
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
                        "fulfilledTeu": 0.0,
                        "bookedTeu": 16,
                        "bookings": [
                            {
                                "ffRef": "FFREF2",
                                "teu": 16
                            }
                        ],
                        "supplyBy": "PORT",
                        "supplyPortOfLoad": {
                            "locationId": 222100,
                            "unlocCode": "CNSGH",
                            "countryId": 1890,
                            "locationName": "Shanghai",
                            "subdivisionName": "Shanghai",
                            "countryName": "CHINA"
                        },
                        "portOfLoadEquivalence": [
                            {
                                "locationId": 222100,
                                "unlocCode": "CNSGH",
                                "countryId": 1890,
                                "locationName": "Shanghai",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            },
                            {
                                "locationId": 222101,
                                "unlocCode": "CNSHA",
                                "countryId": 1890,
                                "locationName": "Shanghai Hongqiao International Apt",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            }
                        ]
                    },
                    {
                        "derivedFrom": "BOOKING",
                        "supplyId": "${savedSupplies.first().uniqueId}",
                        "bookingRequestId": "1",
                        "customer": {
                            "customerKey": "${savedCustomer.customerKey}",
                            "name": "John The Consignor",
                            "alias": "CONSIGN1"
                        },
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
                        "fulfilledTeu": 0.0,
                        "bookedTeu": 5,
                        "bookings": [
                            {
                                "ffRef": "FFREF1",
                                "teu": 5
                            }
                        ],
                        "supplyBy": "PORT",
                        "supplyPortOfLoad": {
                            "locationId": 222100,
                            "unlocCode": "CNSGH",
                            "countryId": 1890,
                            "locationName": "Shanghai",
                            "subdivisionName": "Shanghai",
                            "countryName": "CHINA"
                        },
                        "portOfLoadEquivalence": [
                            {
                                "locationId": 222100,
                                "unlocCode": "CNSGH",
                                "countryId": 1890,
                                "locationName": "Shanghai",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            },
                            {
                                "locationId": 222101,
                                "unlocCode": "CNSHA",
                                "countryId": 1890,
                                "locationName": "Shanghai Hongqiao International Apt",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            }
                        ]
                    }
                ]
            }
        """
    }

    private fun createBooking() {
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
                                "containerISOCode": "42G0",
                                "count": 8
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
                    },
                    {
                        "state": "Confirm",
                        "createdDateTimeUTC":"2018-04-18T03:00:00.000",
                        "references": [
                          {
                            "type": "FFReferenceNumber",
                            "value": "FFREF2"
                          }
                        ]
                    }
                ]
                """.fromJson(Array<BookingNotice>::class.java)
        BookingNoticeFunctions.save(bookingNoticesToSave)
    }

    private fun createForecast(savedCustomer: Customer): Array<Forecast> {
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
        return savedForecasts
    }

    private fun createSupply(savedContract: Contract): Array<Supply> {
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
        return savedSupplies
    }

    private fun createCustomer(): Customer {
        val customerToSave = """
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
        val savedCustomer = CustomerFunctions.save(customerToSave)
        return savedCustomer
    }

    private fun createContract(): Contract {
        val contractToSave = """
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
        val savedContract = ContractFunctions.save(contractToSave)
        return savedContract
    }

}