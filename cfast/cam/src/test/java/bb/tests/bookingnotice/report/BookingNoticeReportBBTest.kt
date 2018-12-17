package bb.tests.bookingnotice.report

import bb.BlackBoxRule
import bb.functions.AllocationFunctions
import bb.functions.BadRequest400Exception
import bb.functions.BookingNoticeFunctions
import bb.functions.BookingNoticeReportFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import bb.tests.bookingnotice.report.ExcelWorkbookAssert.assertThatWorkbook
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.supply.model.MultiSupply
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.FileOutputStream

class BookingNoticeReportBBTest {
    private val ASSETS_DIR = "src/test/java/bb/tests/bookingnotice/report/assets/"

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should return excel template with no data message for no booking notices`() {
        //when
        val excelInputStream = BookingNoticeReportFunctions.excel("2020-01-01")

        //then
        val workbook = XSSFWorkbook(excelInputStream)

        workbook.use {
            val fileOutputStream = FileOutputStream("target/test-no-data-daily-report.xlsx")
            workbook.write(fileOutputStream)
        }

        val expected = XSSFWorkbook(File(ASSETS_DIR + "no-data-daily-report.xlsx"))
        assertThatWorkbook(workbook).isSameAs(expected)
    }

    @Test
    fun `should return reconciliations`() {
        //given
        val customer = CustomerFunctions.save(createCustomer())
        val contract = ContractFunctions.save(createContract())
        val supply = SupplyFunctions.save(createSupply(contract)).first()
        val forecast = ForecastFunctions.save(createForecast(customer)).first()
        AllocationFunctions.allocate(forecast, supply, 50)
        val response = BookingNoticeFunctions.save(createBookingNotices())
        assertThat(response.errors).isNullOrEmpty()

        //when
        val excelInputStream = BookingNoticeReportFunctions.excel("2018-04-09")

        //then
        val workbook = XSSFWorkbook(excelInputStream)

        workbook.use {
            val fileOutputStream = FileOutputStream("target/test-reconciled-daily-report.xlsx")
            workbook.write(fileOutputStream)
        }

        val expected = XSSFWorkbook(File(ASSETS_DIR + "reconciled-daily-report.xlsx"))
        assertThatWorkbook(workbook).isSameAs(expected)
    }

    @Test
    fun `should return exceptions`() {
        //given
        CustomerFunctions.save(createCustomer())
        ContractFunctions.save(createContract())

        //given
        val response = BookingNoticeFunctions.save(createBookingNotices())
        assertThat(response.errors).isNullOrEmpty()

        //when
        val excelInputStream = BookingNoticeReportFunctions.excel("2018-04-09")

        //then
        val workbook = XSSFWorkbook(excelInputStream)

        workbook.use {
            val fileOutputStream = FileOutputStream("target/test-exceptions-daily-report.xlsx")
            workbook.write(fileOutputStream)
        }

        val expected = XSSFWorkbook(File(ASSETS_DIR + "exceptions-daily-report.xlsx"))
        assertThatWorkbook(workbook).isSameAs(expected)
    }

    @Test
    fun `should return error on invalid date`() {
        //when
        val callable: () -> Unit = { BookingNoticeReportFunctions.excel("2018-02-31") }

        //then
        assertThatThrownBy(callable)
                .isInstanceOf(BadRequest400Exception::class.java)
                .hasMessageContaining("Invalid date format")
    }

    @Test
    fun `should return error on empty date`() {
        //when
        val callable: () -> Unit = { BookingNoticeReportFunctions.excel("") }

        //then
        assertThatThrownBy({ BookingNoticeReportFunctions.excel("") })
                .isInstanceOf(BadRequest400Exception::class.java)
                .hasMessageContaining("Invalid date format")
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
                    },
                     {
                        "containerISOCode": "42G0",
                        "count": 3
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
                "createdDateTimeUTC": "2018-04-09T02:00:00.000",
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
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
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