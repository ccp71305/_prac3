package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.BookingNoticeFunctions
import bb.functions.ContractFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.supply.model.MultiSupply
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RemoveBookedSupplyBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should remove supply booking from contract when supply removed`() {
        //given
        val contract = ContractFunctions.save(createContract())
        val supply = SupplyFunctions.save(createSupply(contract)).first()
        val requestResponse = BookingNoticeFunctions.save(createBookingNoticeRequest())
        assertThat(requestResponse.errors).isNullOrEmpty()
        val confirmResponse = BookingNoticeFunctions.save(createBookingNoticeConfirm())
        assertThat(confirmResponse.errors).isNullOrEmpty()
        val contracts = ContractFunctions.findAll()
        contracts.toJson() shouldBe """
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
                "bookingRequestId" : "1",
                "supplyId" : "${supply.uniqueId}",
                "bookedTeu" : 5,
                "ffreferenceNumber" : "FFREF1"
            } ],
            "version" : 2,
            "associationExists" : false,
            "totalBookedTeu" : 5
        } ]
        """

        //when
        SupplyFunctions.deleteById(supply.uniqueId)

        //then
        val contractsAfterDelete = ContractFunctions.findAll()
        contractsAfterDelete.toJson() shouldBe """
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
            "supplyBookings" : [ ],
            "version" : 3,
            "associationExists" : false,
            "totalBookedTeu" : 0
        } ]
        """
    }

    private fun createBookingNoticeConfirm() : Array<BookingNotice> {
        return """
        [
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
    }

    private fun createBookingNoticeRequest() : Array<BookingNotice> {
        return """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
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
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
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

    private fun createSupply(contract: Contract) : MultiSupply {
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
}