package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.BookingNoticeFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJsonIgnoring
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.supply.model.MultiSupply
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SaveMultipleBookingsOnSupplyBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should save multiple booking notices on same supply`() {
        //given
        val customer = CustomerFunctions.save(createCustomer())
        val contractToSave = ContractFunctions.save(createContract())
        val supplyToSave = SupplyFunctions.save(createSupply(contractToSave)).first()

        //when
        val response = BookingNoticeFunctions.save(createBookingNotices())

        //then
        assertThat(response.errors).isNullOrEmpty()

        val bookingNotices = BookingNoticeFunctions.findByTrackingId(response.trackingId)
        bookingNotices.toJsonIgnoring("parentBookingRequestId",
                "sourceBookingNoticeId",
                "trackingId") shouldBe """
        [ {
          "uniqueId" : "2",
          "globalParticipantId" : 119,
          "bookerParticipantId" : 119,
          "state" : "Request",
          "source" : "External",
          "trackingId" : "<IGNORED>",
          "createdDateTimeUTC" : "2018-03-29T02:00:00",
          "carrier" : {
            "scac" : "COSU"
          },
          "parties" : [ {
            "partyType" : "Consignor",
            "partnerAlias" : "CONSIGN1"
          } ],
          "firstMainCarriage" : {
            "portOfLoadUNLoc" : "CNSHG",
            "estimatedDepartureDateTimeUTC" : "2018-05-07T02:00:00",
            "vesselName" : "ABC",
            "lloydsCode" : "0",
            "voyageNumber" : "XYZ"
          },
          "lastMainCarriage" : {
            "portOfDischargeUNLoc" : "CNTAO"
          },
          "containers" : [ {
            "containerISOCode" : "22G0",
            "count" : 5
          } ],
          "references" : [ {
            "type" : "FFReferenceNumber",
            "value" : "FFREF1"
          }, {
            "type" : "CarrierContractNumber",
            "value" : "CONTRACT100"
          } ],
          "version" : 6,
          "audit" : {
            "createdBy" : "dev test",
            "createdDateUtc" : "2018-04-09T10:15:30",
            "lastModifiedBy" : "dev test",
            "lastModifiedDateUtc" : "2018-04-09T10:15:30"
          },
          "freightForwarderReference" : "FFREF1",
          "bookingEvents" : [ {
            "@type" : "RequestAccepted",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "carrierId" : 171,
            "carrierName" : "COSCO",
            "portOfLoad" : {
              "locationId" : 222102,
              "unlocCode" : "CNSHG",
              "countryId" : 1890,
              "locationName" : "Shanghai Pt",
              "subdivisionName" : "Shanghai",
              "countryName" : "CHINA"
            },
            "portOfDischarge" : {
              "locationId" : 221999,
              "unlocCode" : "CNTAO",
              "countryId" : 1890,
              "locationName" : "Qingdao Liuting International Apt",
              "subdivisionName" : "Shandong",
              "countryName" : "CHINA"
            },
            "yearAndWeek" : {
              "year" : 2018,
              "week" : 19
            },
            "consignor" : {
              "customerKey" : "${customer.customerKey}",
              "name" : "John The Consignor",
              "alias" : "CONSIGN1"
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
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "AllocationMatchPredicateResolved",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "allocationSearchCriteria" : {
              "carrierParticipantId" : 171,
              "contractNumber" : "CONTRACT100",
              "sailDate" : {
                "year" : 2018,
                "week" : 19
              },
              "portOfLoadLocationCodes" : [ "CNSHG", "CNSGH", "CNSHA" ],
              "portOfDischargeLocationCodes" : [ "CNTAO", "CNQDG", "CNQIN" ],
              "globalParticipantId" : 119,
              "consignor" : "${customer.customerKey}"
            },
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "NoAllocationsMatched",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "reason" : "No matches to predicate",
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "SupplyMatchPredicateResolved",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "supplyMatchPredicate" : {
              "carrierParticipantId" : 171,
              "portOfLoadId" : 222102,
              "portOfLoadEquivalence" : [ 222100, 222101 ],
              "portOfDischargeId" : 221999,
              "contractNumber" : "CONTRACT100",
              "carrierServices" : [ {
                "id" : 1803,
                "name" : "AAC2",
                "carrierParticipantId" : 171
              }, {
                "id" : 1804,
                "name" : "AAC3",
                "carrierParticipantId" : 171
              }, {
                "id" : 1812,
                "name" : "ACSA3",
                "carrierParticipantId" : 171
              }, {
                "id" : 1813,
                "name" : "AEM1/AMX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1814,
                "name" : "AEM2/MEX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1816,
                "name" : "AEM5/FEM",
                "carrierParticipantId" : 171
              }, {
                "id" : 1827,
                "name" : "AWE1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1832,
                "name" : "CAX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1838,
                "name" : "CPNW",
                "carrierParticipantId" : 171
              }, {
                "id" : 1839,
                "name" : "EAX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1843,
                "name" : "EPNW",
                "carrierParticipantId" : 171
              }, {
                "id" : 1854,
                "name" : "MEX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1856,
                "name" : "MEX3",
                "carrierParticipantId" : 171
              } ],
              "yearAndWeek" : {
                "year" : 2018,
                "week" : 19
              }
            },
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "SupplyMatched",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "supplyId" : "${supplyToSave.uniqueId}",
            "contractId" : "119|CONTRACT100|17600|17975",
            "freightForwarderReference" : "FFREF1",
            "bookedTeuQuantity" : 5,
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "ExternallyConfirmed",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "SupplyMatchConfirmed",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "supplyId" : "${supplyToSave.uniqueId}",
            "contractId" : "119|CONTRACT100|17600|17975",
            "freightForwarderReference" : "FFREF1",
            "bookedTeuQuantity" : 5,
            "created" : "2018-04-09T10:15:30.000"
          } ],
          "dismissed":false,
          "exception":true
        }, {
          "uniqueId" : "3",
          "globalParticipantId" : 119,
          "bookerParticipantId" : 119,
          "state" : "Request",
          "source" : "External",
          "trackingId" : "<IGNORED>",
          "createdDateTimeUTC" : "2018-03-29T02:00:00",
          "carrier" : {
            "scac" : "COSU"
          },
          "parties" : [ {
            "partyType" : "Consignor",
            "partnerAlias" : "CONSIGN1"
          } ],
          "firstMainCarriage" : {
            "portOfLoadUNLoc" : "CNSHG",
            "estimatedDepartureDateTimeUTC" : "2018-05-07T02:00:00",
            "vesselName" : "ABC",
            "lloydsCode" : "0",
            "voyageNumber" : "XYZ"
          },
          "lastMainCarriage" : {
            "portOfDischargeUNLoc" : "CNTAO"
          },
          "containers" : [ {
            "containerISOCode" : "42G0",
            "count" : 8
          } ],
          "references" : [ {
            "type" : "FFReferenceNumber",
            "value" : "FFREF2"
          }, {
            "type" : "CarrierContractNumber",
            "value" : "CONTRACT100"
          } ],
          "version" : 6,
          "audit" : {
            "createdBy" : "dev test",
            "createdDateUtc" : "2018-04-09T10:15:30",
            "lastModifiedBy" : "dev test",
            "lastModifiedDateUtc" : "2018-04-09T10:15:30"
          },
          "freightForwarderReference" : "FFREF2",
          "bookingEvents" : [ {
            "@type" : "RequestAccepted",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "carrierId" : 171,
            "carrierName" : "COSCO",
            "portOfLoad" : {
              "locationId" : 222102,
              "unlocCode" : "CNSHG",
              "countryId" : 1890,
              "locationName" : "Shanghai Pt",
              "subdivisionName" : "Shanghai",
              "countryName" : "CHINA"
            },
            "portOfDischarge" : {
              "locationId" : 221999,
              "unlocCode" : "CNTAO",
              "countryId" : 1890,
              "locationName" : "Qingdao Liuting International Apt",
              "subdivisionName" : "Shandong",
              "countryName" : "CHINA"
            },
            "yearAndWeek" : {
              "year" : 2018,
              "week" : 19
            },
            "consignor" : {
              "customerKey" : "${customer.customerKey}",
              "name" : "John The Consignor",
              "alias" : "CONSIGN1"
            },
            "contract": {
                "uniqueId": "119|CONTRACT100|17600|17975",
                "carrierParticipantId": 171,
                "contractNumber": "CONTRACT100",
                "effectiveFrom": "2018-03-10",
                "effectiveUntil": "2019-03-20"
            },
            "containerTeus": [ 16 ],
            "containers":[
                {
                    "containerISOCode": "42G0",
                    "count": 8
                }
            ],
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "AllocationMatchPredicateResolved",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "allocationSearchCriteria" : {
              "carrierParticipantId" : 171,
              "contractNumber" : "CONTRACT100",
              "sailDate" : {
                "year" : 2018,
                "week" : 19
              },
              "portOfLoadLocationCodes" : [ "CNSHG", "CNSGH", "CNSHA" ],
              "portOfDischargeLocationCodes" : [ "CNTAO", "CNQDG", "CNQIN" ],
              "globalParticipantId" : 119,
              "consignor" : "${customer.customerKey}"
            },
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "NoAllocationsMatched",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "reason" : "No matches to predicate",
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "SupplyMatchPredicateResolved",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "supplyMatchPredicate" : {
              "carrierParticipantId" : 171,
              "portOfLoadId" : 222102,
              "portOfLoadEquivalence" : [ 222100, 222101 ],
              "portOfDischargeId" : 221999,
              "contractNumber" : "CONTRACT100",
              "carrierServices" : [ {
                "id" : 1803,
                "name" : "AAC2",
                "carrierParticipantId" : 171
              }, {
                "id" : 1804,
                "name" : "AAC3",
                "carrierParticipantId" : 171
              }, {
                "id" : 1812,
                "name" : "ACSA3",
                "carrierParticipantId" : 171
              }, {
                "id" : 1813,
                "name" : "AEM1/AMX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1814,
                "name" : "AEM2/MEX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1816,
                "name" : "AEM5/FEM",
                "carrierParticipantId" : 171
              }, {
                "id" : 1827,
                "name" : "AWE1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1832,
                "name" : "CAX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1838,
                "name" : "CPNW",
                "carrierParticipantId" : 171
              }, {
                "id" : 1839,
                "name" : "EAX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1843,
                "name" : "EPNW",
                "carrierParticipantId" : 171
              }, {
                "id" : 1854,
                "name" : "MEX1",
                "carrierParticipantId" : 171
              }, {
                "id" : 1856,
                "name" : "MEX3",
                "carrierParticipantId" : 171
              } ],
              "yearAndWeek" : {
                "year" : 2018,
                "week" : 19
              }
            },
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "SupplyMatched",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "supplyId" : "${supplyToSave.uniqueId}",
            "contractId" : "119|CONTRACT100|17600|17975",
            "freightForwarderReference" : "FFREF2",
            "bookedTeuQuantity" : 16,
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "ExternallyConfirmed",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "created" : "2018-04-09T10:15:30.000"
          }, {
            "@type" : "SupplyMatchConfirmed",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "parentBookingRequestId" : "<IGNORED>",
            "sourceBookingNoticeId" : "<IGNORED>",
            "supplyId" : "${supplyToSave.uniqueId}",
            "contractId" : "119|CONTRACT100|17600|17975",
            "freightForwarderReference" : "FFREF2",
            "bookedTeuQuantity" : 16,
            "created" : "2018-04-09T10:15:30.000"
          } ],
          "dismissed":false,
          "exception":true
        }, {
          "uniqueId" : "5",
          "globalParticipantId" : 119,
          "bookerParticipantId" : 119,
          "state" : "Confirm",
          "source" : "External",
          "trackingId" : "<IGNORED>",
          "createdDateTimeUTC" : "2018-04-18T03:00:00",
          "references" : [ {
            "type" : "FFReferenceNumber",
            "value" : "FFREF2"
          } ],
          "version" : 2,
          "audit" : {
            "createdBy" : "dev test",
            "createdDateUtc" : "2018-04-09T10:15:30",
            "lastModifiedBy" : "dev test",
            "lastModifiedDateUtc" : "2018-04-09T10:15:30"
          },
          "freightForwarderReference" : "FFREF2",
          "bookingEvents" : [ {
            "@type" : "ConfirmAccepted",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "sourceBookingNoticeId" : "<IGNORED>",
            "created" : "2018-04-09T10:15:30.000"
          } ],
          "dismissed":false,
          "exception":true
        }, {
          "uniqueId" : "4",
          "globalParticipantId" : 119,
          "bookerParticipantId" : 119,
          "state" : "Confirm",
          "source" : "External",
          "trackingId" : "<IGNORED>",
          "createdDateTimeUTC" : "2018-04-18T03:00:00",
          "references" : [ {
            "type" : "FFReferenceNumber",
            "value" : "FFREF1"
          } ],
          "version" : 2,
          "audit" : {
            "createdBy" : "dev test",
            "createdDateUtc" : "2018-04-09T10:15:30",
            "lastModifiedBy" : "dev test",
            "lastModifiedDateUtc" : "2018-04-09T10:15:30"
          },
          "freightForwarderReference" : "FFREF1",
          "bookingEvents" : [ {
            "@type" : "ConfirmAccepted",
            "tenantContext" : {
              "globalParticipantId" : 119,
              "networkParticipantId" : 119,
              "companyId" : 1000,
              "userId" : 100000,
              "loginName" : "devtest@inttra.com",
              "firstName" : "dev",
              "surName" : "test",
              "shipper" : false
            },
            "sourceBookingNoticeId" : "<IGNORED>",
            "created" : "2018-04-09T10:15:30.000"
          } ],
          "dismissed":false,
          "exception":true
        } ]
        """

        val contracts = ContractFunctions.findAll()
        contracts.toJsonIgnoring("bookingRequestId") shouldBe """
        [ {
          "uniqueId" : "119|CONTRACT100|17600|17975",
          "globalParticipantId" : 119,
          "carrierParticipantId" : 171,
          "contractNumber" : "CONTRACT100",
          "effectiveFrom" : "2018-03-10",
          "effectiveUntil" : "2019-03-20",
          "carrierName" : "COSCO",
          "mqcType" : "CONTRACT",
          "contractLevelMqcs" : 21,
          "audit" : {
            "createdBy" : "dev test",
            "createdDateUtc" : "2018-04-09T10:15:30",
            "lastModifiedBy" : "dev test",
            "lastModifiedDateUtc" : "2018-04-09T10:15:30"
          },
          "commitments" : [ {
            "rateType" : "FAK",
            "accounts" : [ ]
          } ],
          "supplyBookings" : [ {
            "bookingRequestId" : "<IGNORED>",
            "supplyId" : "${supplyToSave.uniqueId}",
            "bookedTeu" : 5,
            "ffreferenceNumber" : "FFREF1"
          }, {
            "bookingRequestId" : "<IGNORED>",
            "supplyId" : "${supplyToSave.uniqueId}",
            "bookedTeu" : 16,
            "ffreferenceNumber" : "FFREF2"
          } ],
          "version" : 3,
          "associationExists" : false,
          "totalBookedTeu" : 21
        } ]
        """

        val supplies = SupplyFunctions.findByWeekRange(supplyToSave.yearAndWeek, supplyToSave.yearAndWeek)
        supplies.toJsonIgnoring("bookingRequestId") shouldBe """
            [ {
              "uniqueId" : "${supplyToSave.uniqueId}",
              "globalParticipantId" : 119,
              "yearAndWeek" : 201819,
              "details" : {
                "carrierParticipantId" : 171,
                "carrierName" : "COSCO",
                "contractId" : "119|CONTRACT100|17600|17975",
                "contractNumber" : "CONTRACT100",
                "contractFrom" : "2018-03-10",
                "contractUntil" : "2019-03-20",
                "tradeLane" : "AS-AS",
                "serviceId" : 1827,
                "serviceName" : "AWE1",
                "supplyBy" : "PORT"
              },
              "rateType" : "FAK",
              "teuQuantity" : 2,
              "port" : {
                "locationId" : 222100,
                "unlocCode" : "CNSGH",
                "countryId" : 1890,
                "locationName" : "Shanghai",
                "subdivisionName" : "Shanghai",
                "countryName" : "CHINA"
              },
              "audit" : {
                "createdBy" : "dev test",
                "createdDateUtc" : "2018-04-09T10:15:30",
                "lastModifiedBy" : "dev test",
                "lastModifiedDateUtc" : "2018-04-09T10:15:30"
              },
              "version" : 5,
              "bookings" : [ {
                "bookingRequestId" : "<IGNORED>",
                "supplyId" : "${supplyToSave.uniqueId}",
                "bookedTeu" : 5,
                "ffreferenceNumber" : "FFREF1"
              }, {
                "bookingRequestId" : "<IGNORED>",
                "supplyId" : "${supplyToSave.uniqueId}",
                "bookedTeu" : 16,
                "ffreferenceNumber" : "FFREF2"
              } ],
              "teuAllocated" : 0,
              "teuBooked" : 21
            } ]
        """
    }

    private fun createBookingNotices(): Array<BookingNotice> {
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

    private fun createSupply(contract: Contract): MultiSupply {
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
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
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
}