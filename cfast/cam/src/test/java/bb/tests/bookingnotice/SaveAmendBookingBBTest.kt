package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.AllocationFunctions
import bb.functions.BookingNoticeFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.SupplyFunctions
import com.inttra.atlantida.utils.fromJson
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

class SaveAmendBookingBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should only release the correct matches on amend`() {
        //given
        val customer = CustomerFunctions.save(createCustomer())
        val contract = ContractFunctions.save(createContract())
        val supplies = SupplyFunctions.save(createSupplies(contract))
        val forecast = ForecastFunctions.save(createForecast(customer)).first()
        val allocation1 = AllocationFunctions.allocate(forecast, supplies[0], 50)
        val allocation2 = AllocationFunctions.allocate(forecast, supplies[1], 100)
        assertThat(allocation1).isNotEqualTo(allocation2)

        val bookingNoticeRequests = createBookingNoticeRequest("FFREF1") + createBookingNoticeRequest("FFREF2")
        val requestsResponse = BookingNoticeFunctions.save(bookingNoticeRequests)
        assertThat(requestsResponse.errors).isNullOrEmpty()

        //when
        val createBookingNoticeAmendAndConfirm = createBookingNoticeAmendAndConfirm("FFREF1") + createBookingNoticeAmendAndConfirm("FFREF2")
        val amendResponse = BookingNoticeFunctions.save(createBookingNoticeAmendAndConfirm)
        assertThat(amendResponse.errors).isNullOrEmpty()

        val findByTrackingId = BookingNoticeFunctions.findByTrackingId(requestsResponse.trackingId)
        findByTrackingId.toJsonIgnoring(
                "confirmBookingNoticeId",
                "parentBookingRequestId",
                "sourceBookingNoticeId",
                "uniqueMatchId",
                "trackingId") shouldBe """
            [{
                "uniqueId": "7",
                "globalParticipantId": 119,
                "bookerParticipantId": 119,
                "state": "Request",
                "source": "External",
                "trackingId": "<IGNORED>",
                "createdDateTimeUTC": "2018-03-29T02:00:00",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [{
                    "partyType": "Consignor",
                    "partnerAlias": "CONSIGN1"
                }],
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
                "containers": [{
                    "containerISOCode": "22G0",
                    "count": 5
                },
                {
                    "containerISOCode": "22G0",
                    "count": 4
                }],
                "references": [{
                    "type": "FFReferenceNumber",
                    "value": "FFREF2"
                },
                {
                    "type": "CarrierContractNumber",
                    "value": "CONTRACT100"
                }],
                "version": 5,
                "audit": {
                    "createdBy": "dev test",
                    "createdDateUtc": "2018-04-09T10:15:30",
                    "lastModifiedBy": "dev test",
                    "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "freightForwarderReference": "FFREF2",
                "bookingEvents": [{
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
                        "customerKey": "${customer.customerKey}",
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
                    "containerTeus": [
                        5,
                        4
                    ],
                    "containers": [
                        {
                            "containerISOCode": "22G0",
                            "count": 5
                        },
                        {
                            "containerISOCode": "22G0",
                            "count": 4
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
                        "portOfLoadLocationCodes": ["CNSHG",
                        "CNSGH",
                        "CNSHA"],
                        "portOfDischargeLocationCodes": ["CNTAO",
                        "CNQDG",
                        "CNQIN"],
                        "globalParticipantId": 119,
                        "consignor": "${customer.customerKey}"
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
                    "allocationId": "${allocation2?.allocationId}",
                    "supplyId": "${supplies[1].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
                    "freightForwarderReference": "FFREF2",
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
                    "allocationTeuQuantity": 100,
                    "bookedTeuQuantity": 5,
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
                    "allocationId": "${allocation1?.allocationId}",
                    "supplyId": "${supplies[0].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
                    "freightForwarderReference": "FFREF2",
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
                        "count": 4
                    },
                    "allocationTeuQuantity": 50,
                    "bookedTeuQuantity": 4,
                    "created": "2018-04-09T10:15:30.000"
                },
                {
                    "@type": "AmendConfirmed",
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
                    "confirmBookingNoticeId": "<IGNORED>",
                    "bookedTeuQuantity": 7,
                    "containerTeus": [7],
                    "containers": [{
                        "containerISOCode": "22G0",
                        "count": 7
                    }],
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
                    "allocationId": "${allocation2?.allocationId}",
                    "supplyId": "${supplies[1].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
                    "freightForwarderReference": "FFREF2",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "bookedTeuQuantity": 7,
                    "created": "2018-04-09T10:15:30.000"
                },
                {
                    "@type": "AllocationMatchReleased",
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
                    "allocationId": "${allocation1?.allocationId}",
                    "supplyId": "${supplies[0].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "freightForwarderReference": "FFREF2",
                    "created": "2018-04-09T10:15:30.000"
                }],
                "exception": false,
                "dismissed": false
            },
            {
                "uniqueId": "6",
                "globalParticipantId": 119,
                "bookerParticipantId": 119,
                "state": "Request",
                "source": "External",
                "trackingId": "<IGNORED>",
                "createdDateTimeUTC": "2018-03-29T02:00:00",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [{
                    "partyType": "Consignor",
                    "partnerAlias": "CONSIGN1"
                }],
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
                "containers": [{
                    "containerISOCode": "22G0",
                    "count": 5
                },
                {
                    "containerISOCode": "22G0",
                    "count": 4
                }],
                "references": [{
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                },
                {
                    "type": "CarrierContractNumber",
                    "value": "CONTRACT100"
                }],
                "version": 5,
                "audit": {
                    "createdBy": "dev test",
                    "createdDateUtc": "2018-04-09T10:15:30",
                    "lastModifiedBy": "dev test",
                    "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "freightForwarderReference": "FFREF1",
                "bookingEvents": [{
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
                        "customerKey": "${customer.customerKey}",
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
                    "containerTeus": [
                        5,
                        4
                    ],
                    "containers": [
                        {
                            "containerISOCode": "22G0",
                            "count": 5
                        },
                        {
                            "containerISOCode": "22G0",
                            "count": 4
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
                        "portOfLoadLocationCodes": ["CNSHG",
                        "CNSGH",
                        "CNSHA"],
                        "portOfDischargeLocationCodes": ["CNTAO",
                        "CNQDG",
                        "CNQIN"],
                        "globalParticipantId": 119,
                        "consignor": "${customer.customerKey}"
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
                    "allocationId": "${allocation2?.allocationId}",
                    "supplyId": "${supplies[1].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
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
                    "allocationTeuQuantity": 100,
                    "bookedTeuQuantity": 5,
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
                    "allocationId": "${allocation1?.allocationId}",
                    "supplyId": "${supplies[0].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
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
                        "count": 4
                    },
                    "allocationTeuQuantity": 50,
                    "bookedTeuQuantity": 4,
                    "created": "2018-04-09T10:15:30.000"
                },
                {
                    "@type": "AmendConfirmed",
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
                    "confirmBookingNoticeId": "<IGNORED>",
                    "bookedTeuQuantity": 7,
                    "containerTeus": [7],
                    "containers": [{
                        "containerISOCode": "22G0",
                        "count": 7
                    }],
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
                    "allocationId": "${allocation2?.allocationId}",
                    "supplyId": "${supplies[1].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
                    "freightForwarderReference": "FFREF1",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "bookedTeuQuantity": 7,
                    "created": "2018-04-09T10:15:30.000"
                },
                {
                    "@type": "AllocationMatchReleased",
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
                    "allocationId": "${allocation1?.allocationId}",
                    "supplyId": "${supplies[0].uniqueId}",
                    "forecastId": "${forecast.uniqueId}",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "freightForwarderReference": "FFREF1",
                    "created": "2018-04-09T10:15:30.000"
                }],
                "exception": false,
                "dismissed": false
            }]
            """


        //then
        val allocations = AllocationFunctions.findByWeekRange(201819, 201819)
        allocations.sortBy { it.allocationId }
        allocations.toJsonIgnoring() shouldBe """
        [ {
              "allocationId" : "3",
              "supplyId" : "${supplies[0].uniqueId}",
              "forecastId" : "${forecast.uniqueId}",
              "yearAndWeek" : 201819,
              "containerQuantity" : 50,
              "allocatedTeu" : 50,
              "bookedTeu" : 0,
              "rateType" : "FAK",
              "containerType" : "22G0",
              "containerTypeDescription" : "20 Standard Dry (22G0)",
              "customerKey" : "${customer.customerKey}",
              "customerName" : "John The Consignor",
              "customerAlias" : "CONSIGN1",
              "portOfLoad" : {
                "locationId" : 222100,
                "unlocCode" : "CNSGH",
                "countryId" : 1890,
                "locationName" : "Shanghai",
                "subdivisionName" : "Shanghai",
                "countryName" : "CHINA"
              },
              "portOfDischarge" : {
                "locationId" : 221999,
                "unlocCode" : "CNTAO",
                "countryId" : 1890,
                "continent" : "AS",
                "locationName" : "Qingdao Liuting International Apt",
                "subdivisionName" : "Shandong",
                "countryName" : "CHINA"
              },
              "carrierId" : 171,
              "carrierName" : "COSCO",
              "contractNumber" : "CONTRACT100",
              "tradeLane" : "AS-AS",
              "carrierServiceId": 1827,
              "carrierServiceName" : "AWE1",
              "ffreferenceNumbers":[ ],
              "audit" : {
                "createdBy" : "dev test",
                "createdDateUtc" : "2018-04-09T10:15:30",
                "lastModifiedBy" : "dev test",
                "lastModifiedDateUtc" : "2018-04-09T10:15:30"
              }
            }, {
              "allocationId" : "4",
              "supplyId" : "${supplies[1].uniqueId}",
              "forecastId" : "${forecast.uniqueId}",
              "yearAndWeek" : 201819,
              "containerQuantity" : 100,
              "allocatedTeu" : 100,
              "bookedTeu" : 14,
              "rateType" : "NAC",
              "containerType" : "22G0",
              "containerTypeDescription" : "20 Standard Dry (22G0)",
              "customerKey" : "${customer.customerKey}",
              "customerName" : "John The Consignor",
              "customerAlias" : "CONSIGN1",
              "portOfLoad" : {
                "locationId" : 222100,
                "unlocCode" : "CNSGH",
                "countryId" : 1890,
                "locationName" : "Shanghai",
                "subdivisionName" : "Shanghai",
                "countryName" : "CHINA"
              },
              "portOfDischarge" : {
                "locationId" : 221999,
                "unlocCode" : "CNTAO",
                "countryId" : 1890,
                "continent" : "AS",
                "locationName" : "Qingdao Liuting International Apt",
                "subdivisionName" : "Shandong",
                "countryName" : "CHINA"
              },
              "carrierId" : 171,
              "carrierName" : "COSCO",
              "contractNumber" : "CONTRACT100",
              "tradeLane" : "AS-AS",
              "carrierServiceId": 1827,
              "carrierServiceName" : "AWE1",
              "ffreferenceNumbers":["FFREF1","FFREF2"],
              "audit" : {
                "createdBy" : "dev test",
                "createdDateUtc" : "2018-04-09T10:15:30",
                "lastModifiedBy" : "dev test",
                "lastModifiedDateUtc" : "2018-04-09T10:15:30"
              }
        } ]
        """
    }

    private fun createBookingNoticeRequest(ffRef: String): Array<BookingNotice> {
        return """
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
                    },
                    {
                        "containerISOCode": "22G0",
                        "count": 4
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

    private fun createBookingNoticeAmendAndConfirm(ffRef: String): Array<BookingNotice> {
        return """
            [{
                "state": "Amend",
                "createdDateTimeUTC":"2018-04-18T04:00:00.000",
                "containers": [
                  {
                    "containerISOCode": "22G0",
                    "count": 7
                  }
                ],
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "$ffRef"
                  }
                ]
            },
            {
                "state": "Confirm",
                "createdDateTimeUTC":"2018-04-19T03:00:00.000",
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "$ffRef"
                  }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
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

    private fun createForecast(customer: Customer): MultiForecast {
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

    private fun createContract(): Contract {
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
}