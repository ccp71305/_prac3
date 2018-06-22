package bb.tests.bookingnotice.report

import bb.BlackBoxRule
import bb.functions.BookingNoticeReportFunctions
import bb.tests.bookingnotice.report.ExcelWorkbookAssert.assertThatWorkbook
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.apache.poi.xssf.usermodel.XSSFWorkbook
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

        val expected = XSSFWorkbook(File(ASSETS_DIR + "no-data-daily-report.xlsx"))
        assertThatWorkbook(workbook).isSameAs(expected)

        workbook.use {
            val fileOutputStream = FileOutputStream("target/test-daily-report-no-data.xlsx")
            workbook.write(fileOutputStream)
        }
    }
}