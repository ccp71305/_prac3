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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SaveInvalidAmendBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should return error message on invalid amend`() {
        //given
        val customer = CustomerFunctions.save(createCustomer())
        val amend = """
        {
            "state": "Amend",
            "createdDateTimeUTC": "",
            "references": [
              {
                "type": "FFReferenceNumber",
                "value": "${customer.alias}"
              }
            ]
        }
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(amend))

        //then
        response.toJson() shouldBe """
        {
            "trackingId": "0",
            "message": "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
            "errors": [{
                "message": "Invalid blank created date"
            }]
        }
        """
    }

    @Test
    fun `should pick valid amend over invalid amend on confirm`() {
        //given
        val customer = CustomerFunctions.save(createCustomer())
        val contract = ContractFunctions.save(createContract())
        val forecasts = ForecastFunctions.save(createForecasts(customer))
        val supplies = SupplyFunctions.save(createSupplies(contract))
        AllocationFunctions.allocate(forecasts.first(), supplies.first(), 10)
        val request = """
        {
            "state": "Request",
            "createdDateTimeUTC": "2018-03-29T02:00:00.000",
            "carrier": {
                "scac": "COSU"
            },
            "parties": [
                {
                    "partyType": "Consignor",
                    "partnerAlias": "${customer.alias}"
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
                    "count": 2
                }
            ],
            "references": [
                {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                },
                {
                    "type": "CarrierContractNumber",
                    "value": "${contract.contractNumber}"
                }
            ]
        }
        """.fromJson(BookingNotice::class.java)
        val invalidAmend1 = """
        {
            "state": "Amend",
            "createdDateTimeUTC":"",
            "containers": [
              {
                "containerISOCode": "22G0",
                "count": 3
              }
            ],
            "references": [
              {
                "type": "FFReferenceNumber",
                "value": "FFREF1"
              }
            ]
        }
        """.fromJson(BookingNotice::class.java)
        val amend = """
        {
            "state": "Amend",
            "createdDateTimeUTC":"2018-04-01T04:00:00.000",
            "containers": [
              {
                "containerISOCode": "22G0",
                "count": 4
              }
            ],
            "references": [
              {
                "type": "FFReferenceNumber",
                "value": "FFREF1"
              }
            ]
        }
        """.fromJson(BookingNotice::class.java)
        val invalidAmend2 = """
        {
            "state": "Amend",
            "createdDateTimeUTC":"",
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
              }
            ]
        }
        """.fromJson(BookingNotice::class.java)
        val confirm = """
        {
            "state": "Confirm",
            "createdDateTimeUTC":"2018-04-05T03:00:00.000",
            "references": [
              {
                "type": "FFReferenceNumber",
                "value": "FFREF1"
              }
            ]
        }
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(request, invalidAmend1, amend, invalidAmend2, confirm))

        //then
        response.toJson() shouldBe """
        {
            "trackingId": "4",
            "message": "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
            "errors": [{
                "message": "Invalid blank created date"
            },
            {
                "message": "Invalid blank created date"
            }]
        }
        """

        val allocations = AllocationFunctions.findByWeekRange(forecasts.first().yearAndWeek, forecasts.first().yearAndWeek)
        allocations.toJson() shouldBe """
        [{
            "allocationId": "${allocations.first().allocationId}",
            "supplyId": "${supplies.first().uniqueId}",
            "forecastId": "${forecasts.first().uniqueId}",
            "yearAndWeek": 201819,
            "containerQuantity": 10,
            "allocatedTeu": 10,
            "bookedTeu": 4,
            "rateType": "FAK",
            "containerType": "22G0",
            "containerTypeDescription": "20 Standard Dry (22G0)",
            "customerKey": "${customer.customerKey}",
            "customerName": "${customer.name}",
            "customerAlias": "${customer.alias}",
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
            "contractNumber": "${contract.contractNumber}",
            "tradeLane": "AS-AS",
            "carrierServiceId": 1827,
            "carrierServiceName": "AWE1",
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "ffreferenceNumbers": ["FFREF1"]
        }]
        """
    }

    private fun createCustomer(): Customer {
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

    private fun createContract() : Contract {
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

    private fun createSupplies(contract: Contract): MultiSupply {
        return """
        {
            "details": {
            "supplyBy": "PORT",
            "contractId": "${contract.uniqueId}",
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
                },
                {
                    "yearAndWeek": 201819,
                    "rateType": "NAC",
                    "teuQuantity": 2,
                    "portLocationId": 222100
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
    }

    private fun createForecasts(customer: Customer): MultiForecast {
        return """
        {
            "forecasts": [
                {
                "yearAndWeek": 201819,
                "quantity": 1024
                }
            ],
            "details": {
                "customerKey": "${customer.customerKey}",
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
    }
}