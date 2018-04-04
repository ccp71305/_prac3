package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.contract.model.Contract;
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
public class SupplyMatchingBBTest {
    public static final String PAYLOAD_DIR = "src/test/java/bb/bookingnotice/payload/";
    public static final String ACCESS_TOKEN = "Bearer {{user_access_token}}";
    @Rule
    public BlackBoxRule bbRule = new BlackBoxRule("/bookingnotice/wiremock");

    @Before
    public void setUp() {
        RestAssured.baseURI = bbRule.getAppUrl();
        RestAssured.defaultParser = Parser.JSON;
    }

    @Test
    public void shouldSaveBookingNotices() {
        //given
        Contract contract = saveContract();
        Supply[] supplies = saveSupplies(contract);
        assertThat(supplies).hasSize(1);


        //when
        File bookingNoticeRequestFile = new File(PAYLOAD_DIR + "booking-notice-request.json");
        BookingNotice[] bookingNoticeRequests = TestUtil.fromJson(bookingNoticeRequestFile, BookingNotice[].class);
        BookingNotice bookingNoticeRequest = bookingNoticeRequests[0];
        submitBookingNotice(bookingNoticeRequestFile);

        File bookingNoticeAmendFile = new File(PAYLOAD_DIR + "booking-notice-amend.json");
        BookingNotice[] bookingNoticeAmends = TestUtil.fromJson(bookingNoticeAmendFile, BookingNotice[].class);
        BookingNotice bookingNoticeAmend = bookingNoticeAmends[0];
        int amendCount = bookingNoticeAmend.getContainers().get(0).getCount();
        submitBookingNotice(bookingNoticeAmendFile);

        File bookingNoticeConfirmFile = new File(PAYLOAD_DIR + "booking-notice-confirm.json");
        submitBookingNotice(bookingNoticeConfirmFile);

        int week = supplies[0].getYearAndWeek();
        Supply[] matchedSupplies = getSupplies(week, week);
        assertThat(matchedSupplies[0].getBookings()).hasSize(1);
        assertThat(matchedSupplies[0].getBookings().get(0).getFFReferenceNumber()).isEqualTo(bookingNoticeRequest.getFreightForwarderReference());
        assertThat(matchedSupplies[0].getBookings().get(0).getBookedTeu()).isEqualTo((int) ceil(amendCount * 2.65));

        Contract[] theContract = getContracts();
        assertThat(theContract).hasSize(1);
        assertThat(theContract[0].getSupplyBookings()).hasSize(1);
        assertThat(theContract[0].getSupplyBookings().get(0).getBookedTeu()).isEqualTo((int) ceil(amendCount * 2.65));
        assertThat(theContract[0].getSupplyBookings().get(0).getFFReferenceNumber()).isEqualTo(bookingNoticeRequest.getFreightForwarderReference());
    }

    private Supply[] getSupplies(int weekFrom, int weekTo) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .param("from", weekFrom)
                .param("to", weekTo)
                .get("/cam/supplies").as(Supply[].class);
    }

    private void submitBookingNotice(File bookingNotice) {
        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(bookingNotice)
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(200);
    }

    private Contract[] getContracts() {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .when().get("/cam/contracts").as(Contract[].class);
    }

    private Supply[] saveSupplies(Contract contract) {
        MultiSupply multiSupply = TestUtil.fromJson(new File(PAYLOAD_DIR + "multisupply.json"), MultiSupply.class);
        multiSupply.getDetails().setContractId(contract.getUniqueId());
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(multiSupply)
                .when().post("/cam/supplies")
                .then().statusCode(200)
                .extract().body().as(Supply[].class);
    }

    private Contract saveContract() {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "carrier-contract.json"))
                .when().post("/cam/contracts")
                .then().statusCode(200).extract().body().as(Contract.class);
    }
}
