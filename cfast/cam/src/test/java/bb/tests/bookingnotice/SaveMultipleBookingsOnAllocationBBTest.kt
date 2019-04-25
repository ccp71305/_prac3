package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.*
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJsonIgnoring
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

class SaveMultipleBookingsOnAllocationBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should save multiple bookings on an allocation`() {
        //given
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

        //when
        val bookingNoticesToSave = """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:01.000",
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
                "createdDateTimeUTC": "2018-03-29T02:00:02.000",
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
        val response = BookingNoticeFunctions.save(bookingNoticesToSave)

        //then
        assertThat(response.errors).isNullOrEmpty()

        val actualBookingNotices = BookingNoticeFunctions.findByTrackingId(response.trackingId)
        actualBookingNotices.toJsonIgnoring("parentBookingRequestId",
                "sourceBookingNoticeId",
                "trackingId",
                "uniqueMatchId") shouldBe """
            [
              {
                "uniqueId": "4",
                "globalParticipantId": 119,
                "bookerParticipantId": 119,
                "state": "Request",
                "source": "External",
                "trackingId": "<IGNORED>",
                "createdDateTimeUTC": "2018-03-29T02:00:01",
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
                  "lloydsCode": "0",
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
                ],
                "version": 5,
                "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "freightForwarderReference": "FFREF1",
                "bookingEvents": [
                  {
                    "@type": "RequestAccepted",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "carrierId": 171,
                    "carrierName": "COSCO",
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
                    "yearAndWeek": {
                      "year": 2018,
                      "week": 19
                    },
                    "consignor": {
                      "customerKey": "${savedCustomer.customerKey}",
                      "name": "John The Consignor",
                      "alias": "CONSIGN1"
                    },
                    "contract": {
                        "uniqueId": "119|CONTRACT100|17600|17975",
                        "carrierParticipantId": 171,
                        "contractNumber": "CONTRACT100",
                        "effectiveFrom": "2018-03-10",
                        "effectiveUntil": "2019-03-20"
                    },
                    "containerTeus": [ 5 ],
                    "containers": [
                        {
                            "containerISOCode": "22G0",
                            "count": 5
                        }
                    ],
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "AllocationMatchPredicateResolved",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "allocationSearchCriteria": {
                      "carrierParticipantId": 171,
                      "contractNumber": "CONTRACT100",
                      "sailDate": {
                        "year": 2018,
                        "week": 19
                      },
                      "portOfLoadLocationCodes": [
                        "CNSHG",
                        "CNSGH",
                        "CNSHA"
                      ],
                      "portOfDischargeLocationCodes": [
                        "CNTAO",
                        "CNQDG",
                        "CNQIN"
                      ],
                      "globalParticipantId": 119,
                      "consignor": "${savedCustomer.customerKey}"
                    },
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "AllocationMatched",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "uniqueMatchId": "<IGNORED>",
                    "allocationId": "${savedAllocation?.allocationId}",
                    "supplyId": "${savedSupplies.first().uniqueId}",
                    "forecastId": "${savedForecasts.first().uniqueId}",
                    "freightForwarderReference": "FFREF1",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "containerType": {
                      "id": 103,
                      "typeCode": "22G0",
                      "groupCode": "22GP",
                      "shortDescription": "20 Standard Dry (22G0)",
                      "displayCategory": "General Purpose",
                      "teu": 1.0
                    },
                    "container": {
                      "containerISOCode": "22G0",
                      "count": 5
                    },
                    "allocationTeuQuantity": 10,
                    "bookedTeuQuantity": 5,
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "ExternallyConfirmed",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "AllocationMatchConfirmed",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "uniqueMatchId": "<IGNORED>",
                    "allocationId": "${savedAllocation?.allocationId}",
                    "supplyId": "${savedSupplies.first().uniqueId}",
                    "forecastId": "${savedForecasts.first().uniqueId}",
                    "freightForwarderReference": "FFREF1",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "bookedTeuQuantity": 5,
                    "created": "2018-04-09T10:15:30.000"
                  }
                ],
                "exception": false,
                "dismissed": false
              },
              {
                "uniqueId": "5",
                "globalParticipantId": 119,
                "bookerParticipantId": 119,
                "state": "Request",
                "source": "External",
                "trackingId": "<IGNORED>",
                "createdDateTimeUTC": "2018-03-29T02:00:02",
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
                  "lloydsCode": "0",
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
                ],
                "version": 5,
                "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "freightForwarderReference": "FFREF2",
                "bookingEvents": [
                  {
                    "@type": "RequestAccepted",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "carrierId": 171,
                    "carrierName": "COSCO",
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
                    "yearAndWeek": {
                      "year": 2018,
                      "week": 19
                    },
                    "consignor": {
                      "customerKey": "${savedCustomer.customerKey}",
                      "name": "John The Consignor",
                      "alias": "CONSIGN1"
                    },
                    "contract": {
                        "uniqueId": "119|CONTRACT100|17600|17975",
                        "carrierParticipantId": 171,
                        "contractNumber": "CONTRACT100",
                        "effectiveFrom": "2018-03-10",
                        "effectiveUntil": "2019-03-20"
                    },
                    "containerTeus": [ 16 ],
                    "containers": [
                        {
                            "containerISOCode":"42G0",
                            "count":8
                        }
                    ],
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "AllocationMatchPredicateResolved",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "allocationSearchCriteria": {
                      "carrierParticipantId": 171,
                      "contractNumber": "CONTRACT100",
                      "sailDate": {
                        "year": 2018,
                        "week": 19
                      },
                      "portOfLoadLocationCodes": [
                        "CNSHG",
                        "CNSGH",
                        "CNSHA"
                      ],
                      "portOfDischargeLocationCodes": [
                        "CNTAO",
                        "CNQDG",
                        "CNQIN"
                      ],
                      "globalParticipantId": 119,
                      "consignor": "${savedCustomer.customerKey}"
                    },
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "AllocationMatched",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "uniqueMatchId": "<IGNORED>",
                    "allocationId": "${savedAllocation?.allocationId}",
                    "supplyId": "${savedSupplies.first().uniqueId}",
                    "forecastId": "${savedForecasts.first().uniqueId}",
                    "freightForwarderReference": "FFREF2",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "containerType": {
                      "id": 831,
                      "typeCode": "42G0",
                      "groupCode": "42GP",
                      "shortDescription": "40 Standard Dry (42G0)",
                      "displayCategory": "General Purpose",
                      "teu": 2.0
                    },
                    "container": {
                      "containerISOCode": "42G0",
                      "count": 8
                    },
                    "allocationTeuQuantity": 10,
                    "bookedTeuQuantity": 16,
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "ExternallyConfirmed",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "created": "2018-04-09T10:15:30.000"
                  },
                  {
                    "@type": "AllocationMatchConfirmed",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "parentBookingRequestId": "<IGNORED>",
                    "sourceBookingNoticeId": "<IGNORED>",
                    "uniqueMatchId": "<IGNORED>",
                    "allocationId": "${savedAllocation?.allocationId}",
                    "supplyId": "${savedSupplies.first().uniqueId}",
                    "forecastId": "${savedForecasts.first().uniqueId}",
                    "freightForwarderReference": "FFREF2",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "bookedTeuQuantity": 16,
                    "created": "2018-04-09T10:15:30.000"
                  }
                ],
                "exception": false,
                "dismissed": false
              },
              {
                "uniqueId": "7",
                "globalParticipantId": 119,
                "bookerParticipantId": 119,
                "state": "Confirm",
                "source": "External",
                "trackingId": "<IGNORED>",
                "createdDateTimeUTC": "2018-04-18T03:00:00",
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "FFREF2"
                  }
                ],
                "version": 2,
                "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "freightForwarderReference": "FFREF2",
                "bookingEvents": [
                  {
                    "@type": "ConfirmAccepted",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "sourceBookingNoticeId": "<IGNORED>",
                    "created": "2018-04-09T10:15:30.000"
                  }
                ],
                "exception": true,
                "dismissed": false
              },
              {
                "uniqueId": "6",
                "globalParticipantId": 119,
                "bookerParticipantId": 119,
                "state": "Confirm",
                "source": "External",
                "trackingId": "<IGNORED>",
                "createdDateTimeUTC": "2018-04-18T03:00:00",
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                  }
                ],
                "version": 2,
                "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "freightForwarderReference": "FFREF1",
                "bookingEvents": [
                  {
                    "@type": "ConfirmAccepted",
                    "tenantContext": {
                      "globalParticipantId": 119,
                      "networkParticipantId": 119,
                      "companyId": 1000,
                      "userId": 100000,
                      "loginName": "devtest@inttra.com",
                      "firstName": "dev",
                      "surName": "test",
                      "shipper": false
                    },
                    "sourceBookingNoticeId": "<IGNORED>",
                    "created": "2018-04-09T10:15:30.000"
                  }
                ],
                "exception": true,
                "dismissed": false
              }
            ]
            """

        val actualAllocations = AllocationFunctions.findByWeekRange(201819, 201819)
        actualAllocations.toJson() shouldBe """
            [
              {
                "allocationId": "${savedAllocation?.allocationId}",
                "supplyId": "${savedSupplies.first().uniqueId}",
                "forecastId": "${savedForecasts.first().uniqueId}",
                "yearAndWeek": 201819,
                "containerQuantity": 10,
                "allocatedTeu": 10,
                "bookedTeu": 21,
                "rateType": "FAK",
                "containerType": "22G0",
                "containerTypeDescription": "20 Standard Dry (22G0)",
                "customerKey": "${savedCustomer.customerKey}",
                "customerName": "John The Consignor",
                "customerAlias": "CONSIGN1",
                "portOfLoad": {
                  "locationId": 222100,
                  "unlocCode": "CNSGH",
                  "countryId": 1890,
                  "locationName": "Shanghai",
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
                "carrierId": 171,
                "carrierName": "COSCO",
                "contractNumber": "CONTRACT100",
                "tradeLane": "AS-AS",
                "carrierServiceId": 1827,
                "carrierServiceName": "AWE1",
                "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "ffreferenceNumbers": [
                  "FFREF1",
                  "FFREF2"
                ]
              }
            ]
            """

        val contract = ContractFunctions.findAll().filter { contract ->
            contract.contractNumber == "CONTRACT100"
        }.first()

        contract.toJsonIgnoring("bookingRequestId", "matchId") shouldBe """
            {
              "uniqueId": "119|CONTRACT100|17600|17975",
              "globalParticipantId": 119,
              "carrierParticipantId": 171,
              "contractNumber": "CONTRACT100",
              "effectiveFrom": "2018-03-10",
              "effectiveUntil": "2019-03-20",
              "carrierName": "COSCO",
              "mqcType": "CONTRACT",
              "contractLevelMqcs": 21,
              "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
              },
              "commitments": [
                {
                  "rateType": "FAK",
                  "accounts": []
                }
              ],
              "bookings": [
                {
                  "matchId": "<IGNORED>",
                  "bookingRequestId": "<IGNORED>",
                  "allocationId": "${savedAllocation?.allocationId}",
                  "bookedTeu": 5,
                  "ffreferenceNumber": "FFREF1"
                },
                {
                  "matchId": "<IGNORED>",
                  "bookingRequestId": "<IGNORED>",
                  "allocationId": "${savedAllocation?.allocationId}",
                  "bookedTeu": 16,
                  "ffreferenceNumber": "FFREF2"
                }
              ],
              "version": 3,
              "associationExists": false,
              "totalBookedTeu": 21
            }
        """
    }
}