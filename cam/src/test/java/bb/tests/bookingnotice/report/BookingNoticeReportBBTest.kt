package bb.tests.bookingnotice.report

import bb.BlackBoxRule
import bb.functions.BookingNoticeReportFunctions
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class BookingNoticeReportBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should return excel template filled with booking notices`() {
        //when
        val excelInputStream = BookingNoticeReportFunctions.excel("2018-04-18")

        //then
        assertThat(excelInputStream).isNotNull()

        val workbook = XSSFWorkbook(excelInputStream)
        assertThat(workbook.numberOfSheets).isEqualTo(2)
        assertThat(workbook.getSheetAt(0).sheetName).isEqualTo("Reconciled")
        assertThat(workbook.getSheetAt(1).sheetName).isEqualTo("Exceptions")
    }
}