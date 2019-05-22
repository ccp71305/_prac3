package bb.tests.bookingnotice.report

import bb.BlackBoxRule
import bb.functions.BookingNoticeFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class BookingNoticeExceptionsDismissBBTest {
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
    fun `should mark booking notice exception as dismissed`() {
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
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val bookingNoticeResponse = BookingNoticeFunctions.save(bookingNoticesToSave)
        Assertions.assertThat(bookingNoticeResponse.errors).isNull()

        //when
        val exceptionsResponse1 = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01")
        assertThat(exceptionsResponse1.result).isNotEmpty
        BookingNoticeFunctions.dismiss(exceptionsResponse1.result.first().uniqueId)

        //then
        val exceptionsResponse2 = BookingNoticeFunctions.findExceptions("2015-01-01", "2020-01-01")
        exceptionsResponse2.toJson() shouldBe """
        {
          "result" : [ ],
          "hasNextPage" : false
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
}