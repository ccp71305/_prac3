package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.core.HttpHeaders;
import java.io.File;

import static java.lang.Math.ceil;
import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public class BookingValidationBBTest {
    private static final String PAYLOAD_DIR = "src/test/java/bb/bookingnotice/bookingvalidation/";
    private static final String ACCESS_TOKEN = "Bearer {{user_access_token}}";

    @Rule
    public BlackBoxRule bbRule = new BlackBoxRule("/bookingnotice/bookingvalidation/wiremock");

    @Before
    public void setUp() {
        RestAssured.baseURI = bbRule.getAppUrl();
        RestAssured.defaultParser = Parser.JSON;
    }

    @Test
    public void shouldReturnErrorMessagesOnInvalidRequest() {
        //given
        File bookingNoticeRequestFile = new File(PAYLOAD_DIR + "booking-notice-invalid-request-1.json");

        String responseBody = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(bookingNoticeRequestFile)
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(400)
                .extract().response().prettyPrint();

        //then
        assertThat(TestUtil.prettify(responseBody))
                .isEqualTo(TestUtil.readFile(new File(PAYLOAD_DIR + "booking-notice-invalid-response-1.json")));
    }
}
