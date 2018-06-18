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
public class AllocationMatchingBBTest {
    private static final String PAYLOAD_DIR = "src/test/java/bb/bookingnotice/allocationmatching/";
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
        Customer customer = saveConsignorCustomer();
        Contract contract = saveContract();

        Forecast[] forecasts = saveForecasts(customer);
        Supply[] supplies = saveSupplies(contract);

        assertThat(forecasts).hasSize(1);
        assertThat(supplies).hasSize(1);

        final String forecastMatchId = forecasts[0].getUniqueId();
        MatchedSupply bestMatch = findBestMatch(forecastMatchId);

        assertThat(bestMatch.getAllocationPreferenceMatches()).hasSize(1);
        assertThat(bestMatch.getAllocationPreferenceMatches().get(0)).hasSize(1);
        final String supplyMatchId = bestMatch.getAllocationPreferenceMatches().get(0).get(0).getUniqueId();

        assertThat(supplyMatchId).isNotNull();

        Allocation[] allocations = allocate(forecastMatchId, supplyMatchId, 7);
        assertThat(allocations).hasSize(1);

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

        int week = 201819;
        Forecast[] forecastWithAllocations = getForecasts(week, week);
        assertThat(forecastWithAllocations[0].getAllocations()).hasSize(1);
        assertThat(forecastWithAllocations[0].getAllocations().get(0).getFFReferenceNumbers().get(0)).isEqualTo(bookingNoticeRequest.getFreightForwarderReference());

        Contract[] theContract = getContracts();
        assertThat(theContract).hasSize(1);
        assertThat(theContract[0].getBookings()).hasSize(1);
        assertThat(theContract[0].getBookings().get(0).getBookedTeu()).isEqualTo((int) ceil(amendCount * 2.65));
        assertThat(theContract[0].getBookings().get(0).getFFReferenceNumber()).isEqualTo(bookingNoticeRequest.getFreightForwarderReference());
    }

    @Test
    public void shouldDeleteAllocationBookingWithContractUpdate() {
        //given
        Customer customer = saveConsignorCustomer();
        Contract contract = saveContract();

        Forecast[] forecasts = saveForecasts(customer);
        Supply[] supplies = saveSupplies(contract);

        assertThat(forecasts).hasSize(1);
        assertThat(supplies).hasSize(1);

        final String forecastMatchId = forecasts[0].getUniqueId();
        MatchedSupply bestMatch = findBestMatch(forecastMatchId);

        assertThat(bestMatch.getAllocationPreferenceMatches()).hasSize(1);
        assertThat(bestMatch.getAllocationPreferenceMatches().get(0)).hasSize(1);
        final String supplyMatchId = bestMatch.getAllocationPreferenceMatches().get(0).get(0).getUniqueId();

        assertThat(supplyMatchId).isNotNull();

        Allocation[] allocations = allocate(forecastMatchId, supplyMatchId, 7);
        assertThat(allocations).hasSize(1);

        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-request.json"));
        submitBookingNotice(new File(PAYLOAD_DIR + "booking-notice-confirm.json"));

        //when
        Contract[] contracts = getContracts();
        assertThat(contracts).hasSize(1);
        assertThat(contracts[0].getBookings()).hasSize(1);
        // remove allocation
        Allocation[] unAllocate = allocate(forecastMatchId, supplyMatchId, 0);
        assertThat(unAllocate).isEmpty();

        Contract[] contractsCleanedUp = getContracts();
        assertThat(contractsCleanedUp).hasSize(1);
        assertThat(contractsCleanedUp[0].getBookings()).hasSize(0);
    }

    @Test
    public void shouldRejectDuplicateBookingNoticeFFRef() {
        //given
        Customer customer = saveConsignorCustomer();
        Contract contract = saveContract();

        Forecast[] forecasts = saveForecasts(customer);
        saveSupplies(contract);

        String forecastMatchId = forecasts[0].getUniqueId();
        MatchedSupply bestMatch = findBestMatch(forecastMatchId);

        String supplyMatchId = bestMatch.getAllocationPreferenceMatches().get(0).get(0).getUniqueId();
        allocate(forecastMatchId, supplyMatchId, 7);

        submitBookingNoticeRequest();
        int amendCount = submitBookingNoticeAmend();
        submitBookingNoticeConfirm();

        //when
        String errorResponse = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "booking-notice-request.json"))
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(400).extract().response().prettyPrint();
        Allocation[] allocations = allocate(forecastMatchId, supplyMatchId, 7);

        //then
        String expectedErrResponse = TestUtil.readFile(new File(PAYLOAD_DIR + "booking-notice-err-response-1.json"));
        assertThat(TestUtil.prettify(errorResponse)).isEqualTo(expectedErrResponse);
        assertThat(allocations).isNotEmpty();
        assertThat(allocations[0].getBookedTeu()).isEqualTo((int) ceil(amendCount * TEU_SIZE_P5G0));
    }

    @Test
    public void shouldAcceptDuplicateBookingNoticeFFRefAfterInvalid() {
        //given
        Customer customer = saveConsignorCustomer();
        Contract contract = saveContract();

        Forecast[] forecasts = saveForecasts(customer);
        saveSupplies(contract);

        String forecastMatchId = forecasts[0].getUniqueId();
        MatchedSupply bestMatch = findBestMatch(forecastMatchId);

        String supplyMatchId = bestMatch.getAllocationPreferenceMatches().get(0).get(0).getUniqueId();
        allocate(forecastMatchId, supplyMatchId, 7);

        //when
        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "booking-notice-invalid-request.json"))
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(400);
        submitBookingNoticeRequest();
        int amendCount = submitBookingNoticeAmend();
        submitBookingNoticeConfirm();

        Allocation[] allocations = allocate(forecastMatchId, supplyMatchId, 7);

        //then
        assertThat(allocations).isNotEmpty();
        assertThat(allocations[0].getBookedTeu()).isEqualTo((int) ceil(amendCount * TEU_SIZE_P5G0));
    }

    private void submitBookingNoticeConfirm() {
        File bookingNoticeConfirmFile = new File(PAYLOAD_DIR + "booking-notice-confirm.json");
        submitBookingNotice(bookingNoticeConfirmFile);
    }

    private int submitBookingNoticeAmend() {
        File bookingNoticeAmendFile = new File(PAYLOAD_DIR + "booking-notice-amend.json");
        BookingNotice[] bookingNoticeAmends = TestUtil.fromJson(bookingNoticeAmendFile, BookingNotice[].class);
        BookingNotice bookingNoticeAmend = bookingNoticeAmends[0];
        int amendCount = bookingNoticeAmend.getContainers().get(0).getCount();
        submitBookingNotice(bookingNoticeAmendFile);
        return amendCount;
    }

    private BookingNotice submitBookingNoticeRequest() {
        File bookingNoticeRequestFile = new File(PAYLOAD_DIR + "booking-notice-request.json");
        BookingNotice[] bookingNoticeRequests = TestUtil.fromJson(bookingNoticeRequestFile, BookingNotice[].class);
        BookingNotice bookingNoticeRequest = bookingNoticeRequests[0];
        submitBookingNotice(bookingNoticeRequestFile);
        return bookingNoticeRequest;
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

    private Forecast[] getForecasts(int weekFrom, int weekTo) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .param("from", weekFrom)
                .param("to", weekTo)
                .get("/cam/forecasts").as(Forecast[].class);
    }

    private Allocation[] allocate(String forecastMatchId, String supplyMatchId, int allocationTeu) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .param("forecastId", forecastMatchId)
                .param("supplyId", supplyMatchId)
                .param("quantity", allocationTeu)
                .when().put("/cam/allocations/allocate-teu")
                .then().statusCode(200).extract().body().as(Allocation[].class);
    }

    private MatchedSupply findBestMatch(String forecastMatchId) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .param("forecastUniqueId", forecastMatchId)
                .get("/cam/supplies/best-match").as(MatchedSupply.class);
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

    private Forecast[] saveForecasts(Customer customer) {
        MultiForecast multiForecast = TestUtil.fromJson(new File(PAYLOAD_DIR + "multiforecast.json"), MultiForecast.class);
        multiForecast.getDetails().setCustomerKey(customer.getCustomerKey());

        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(multiForecast)
                .when().post("/cam/forecasts")
                .then().statusCode(200)
                .extract().body().as(Forecast[].class);
    }

    private Contract saveContract() {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "carrier-contract.json"))
                .when().post("/cam/contracts")
                .then().statusCode(200).extract().body().as(Contract.class);
    }

    private Customer saveConsignorCustomer() {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "consignor-customer.json"))
                .when().post("/cam/customers")
                .then().statusCode(200).extract().body().as(Customer.class);
    }
}
