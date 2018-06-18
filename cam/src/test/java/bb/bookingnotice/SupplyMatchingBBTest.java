package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.core.HttpHeaders;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static java.lang.Math.ceil;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public class SupplyMatchingBBTest {
    private static final String PAYLOAD_DIR = "src/test/java/bb/bookingnotice/supplymatching/";
    private static final String ACCESS_TOKEN = "Bearer {{user_access_token}}";
    private static final double TEU_SIZE_P5G0 = 2.65;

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
        BookingNotice bookingNoticeRequest = submitBookingNoticeRequest();
        int amendCount = submitBookingNoticeAmend();
        submitBookingNoticeConfirm();

        //then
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

    @Test
    public void shouldSaveMultipleBookingNotices() {
        //given
        Contract contract = saveContract();
        Supply[] supplies = saveSupplies(contract);
        assertThat(supplies).hasSize(1);

        //when
        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-request-1.json"));

        File bookingNoticeAmendsFile = new File(PAYLOAD_DIR + "booking-notice-amend-1.json");
        BookingNotice[] bookingNoticeAmend = TestUtil.fromJson(bookingNoticeAmendsFile, BookingNotice[].class);
        submitBookingNotice(bookingNoticeAmendsFile);

        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-confirm-1.json"));
        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-request-2.json"));

        File bookingNoticeAmendsFile2 = new File(PAYLOAD_DIR + "booking-notice-amend-2.json");
        BookingNotice[] bookingNoticeAmend2 = TestUtil.fromJson(bookingNoticeAmendsFile2, BookingNotice[].class);
        submitBookingNotice(bookingNoticeAmendsFile2);

        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-confirm-2.json"));

        int week = supplies[0].getYearAndWeek();
        Supply[] matchedSupplies = getSupplies(week, week);
        assertThat(matchedSupplies).hasSize(1);
        List<SupplyBooking> bookings = matchedSupplies[0].getBookings();
        // assert two bookings made
        assertThat(bookings).hasSize(2);

        // assert supply bookings were amended in supply item
        assertBookingAmend(bookingNoticeAmend[0], bookings.get(0));
        assertBookingAmend(bookingNoticeAmend2[0], bookings.get(1));

        Contract[] contracts = getContracts();
        List<SupplyBooking> supplyBookings = contracts[0].getSupplyBookings();
        assertThat(supplyBookings).hasSize(2);

        // assert supply bookings were amended in contract item
        assertBookingAmend(bookingNoticeAmend[0], supplyBookings.get(0));
        assertBookingAmend(bookingNoticeAmend2[0], supplyBookings.get(1));
    }

    @Test
    public void shouldRemoveBookingNoticesFromContract() {
        //given
        Contract contract = saveContract();
        Supply[] supplies = saveSupplies(contract);
        assertThat(supplies).hasSize(1);

        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-request-1.json"));
        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-confirm-1.json"));

        Contract[] contractsBefore = getContracts();
        assertThat(contractsBefore[0].getSupplyBookings()).hasSize(1);

        //when
        deleteSupply(supplies[0].getUniqueId());

        //then
        Contract[] contractsAfter = getContracts();
        assertThat(contractsAfter[0].getSupplyBookings()).isEmpty();
    }

    @Test
    public void shouldHandleMultipleBookingsForSameSupply() {
        //given
        Contract contract = saveContract();
        Supply[] supplies = saveSupplies(contract);
        BookingNotice[] bookingNoticeRequests = TestUtil.fromJson(new File(PAYLOAD_DIR + "booking-notice-request-1.json"), BookingNotice[].class);
        BookingNotice[] bookingNoticeRequests2 = TestUtil.fromJson(new File(PAYLOAD_DIR + "booking-notice-request-2.json"), BookingNotice[].class);
        BookingNotice[] bookingNoticeConfirm = TestUtil.fromJson(new File(PAYLOAD_DIR + "booking-notice-confirm-1.json"), BookingNotice[].class);
        BookingNotice[] bookingNoticeConfirm2 = TestUtil.fromJson(new File(PAYLOAD_DIR + "booking-notice-confirm-2.json"), BookingNotice[].class);
        List<BookingNotice> bookingNotices = Stream.of(bookingNoticeRequests, bookingNoticeRequests2, bookingNoticeConfirm, bookingNoticeConfirm2)
                .flatMap(Arrays::stream).collect(toList());

        //when
        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(bookingNotices)
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(200);
        Supply[] matchedSupplies = getSupplies(supplies[0].getYearAndWeek(), supplies[0].getYearAndWeek());

        //then
        assertThat(matchedSupplies).hasSize(1);
        assertThat(matchedSupplies[0].getBookings()).hasSize(2);
        assertThat(matchedSupplies[0].getTeuBooked()).isGreaterThan(0);

    }

    @Test
    public void shouldRejectDuplicateBookingNoticeFFRef() {
        //given
        Contract contract = saveContract();
        Supply[] supplies = saveSupplies(contract);
        submitBookingNoticeRequest();
        int amendCount = submitBookingNoticeAmend();
        submitBookingNoticeConfirm();

        //when
        String errorResponse = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "booking-notice-request-1.json"))
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(400).extract().response().prettyPrint();
        submitBookingNoticeConfirm();
        Supply[] matchedSupplies = getSupplies(supplies[0].getYearAndWeek(), supplies[0].getYearAndWeek());

        //then
        String expectedErrResponse = TestUtil.readFile(new File(PAYLOAD_DIR + "booking-notice-err-response-1.json"));
        assertThat(TestUtil.prettify(errorResponse)).isEqualTo(expectedErrResponse);
        assertThat(matchedSupplies).isNotEmpty();
        assertThat(matchedSupplies[0].getTeuBooked()).isEqualTo((int) ceil(amendCount * TEU_SIZE_P5G0));
    }

    @Test
    public void shouldAcceptValidDuplicateBookingNoticeFFRefAfterInvalid() {
        //given
        Contract contract = saveContract();
        Supply[] supplies = saveSupplies(contract);

        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "booking-notice-request-invalid.json"))
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(400);

        //when
        BookingNotice bookingNoticeRequest = submitBookingNoticeRequest();
        submitBookingNoticeConfirm();
        Supply[] matchedSupplies = getSupplies(supplies[0].getYearAndWeek(), supplies[0].getYearAndWeek());

        //then
        assertThat(matchedSupplies).isNotEmpty();
        assertThat(matchedSupplies[0].getTeuBooked()).isEqualTo(bookingNoticeRequest.getContainers().get(0).getCount());
    }

    private void submitBookingNoticeConfirm() {
        File bookingNoticeConfirmFile = new File(PAYLOAD_DIR + "booking-notice-confirm-1.json");
        submitBookingNotice(bookingNoticeConfirmFile);
    }

    private int submitBookingNoticeAmend() {
        File bookingNoticeAmendFile = new File(PAYLOAD_DIR + "booking-notice-amend-1.json");
        BookingNotice[] bookingNoticeAmends = TestUtil.fromJson(bookingNoticeAmendFile, BookingNotice[].class);
        BookingNotice bookingNoticeAmend = bookingNoticeAmends[0];
        int amendCount = bookingNoticeAmend.getContainers().get(0).getCount();
        submitBookingNotice(bookingNoticeAmendFile);
        return amendCount;
    }

    private BookingNotice submitBookingNoticeRequest() {
        File bookingNoticeRequestFile = new File(PAYLOAD_DIR + "booking-notice-request-1.json");
        BookingNotice[] bookingNoticeRequests = TestUtil.fromJson(bookingNoticeRequestFile, BookingNotice[].class);
        BookingNotice bookingNoticeRequest = bookingNoticeRequests[0];
        submitBookingNotice(bookingNoticeRequestFile);
        return bookingNoticeRequest;
    }

    private void assertBookingAmend(BookingNotice bookingNoticeAmend, SupplyBooking supplyBooking) {
        assertThat(supplyBooking.getFFReferenceNumber()).isEqualTo(bookingNoticeAmend.getFreightForwarderReference());
        int amendCount = bookingNoticeAmend.getContainers().get(0).getCount();
        assertThat(supplyBooking.getBookedTeu()).isEqualTo((int) ceil(amendCount * TEU_SIZE_P5G0));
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

    private void deleteSupply(String supplyId) {
        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .when().delete("/cam/supplies/" + supplyId)
                .then().statusCode(204);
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
