package bb.tests.bookingnotice

import bb.BlackBoxRule
import io.restassured.RestAssured
import io.restassured.parsing.Parser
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
    fun `should save multiple booking notices`() {

    }

    @Test
    fun `should save multiple booking notices on same supply`() {

    }
}