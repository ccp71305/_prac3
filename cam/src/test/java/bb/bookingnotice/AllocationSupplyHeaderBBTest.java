package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.core.HttpHeaders;
import java.io.File;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AllocationSupplyHeaderBBTest {
    private static final String FF_REF = "FFREF1";
    private static final double TEU_SIZE_22G0 = 1;
    private static final int AMOUNT_OF_CONTAINERS = 190;
    private static final int CONTRACT_EFFECTIVE_FROM = 201810;
    private static final int CONTRACT_EFFECTIVE_UNTIL = 201912;

    private static final String PAYLOAD_DIR = "src/test/java/bb/bookingnotice/allocationsupplyheader/";
    private static final String ACCESS_TOKEN = "Bearer {{user_access_token}}";

    @Rule
    public BlackBoxRule bbRule = new BlackBoxRule("/bookingnotice/wiremock");

    @Before
    public void setUp() {
        RestAssured.baseURI = bbRule.getAppUrl();
        RestAssured.defaultParser = Parser.JSON;
    }

    @Test
    public void shouldMatchAllocation() { // allocation header match & supply header match
        //given
        final Contract contract = saveContract();
        final Customer customer = saveCustomer();
        final List<Forecast> forecasts = saveForecasts(customer);
        final List<Supply> supplies = saveSupplies(contract);
        saveAllocation(forecasts.get(0).getUniqueId(), supplies.get(0).getUniqueId());

        //when
        saveBNRequest("booking-notice-request-1.json");
        saveBNConfirm();

        //then
        final List<AllocationDetails> actualAllocations = getAllocations();
        assertHasBookedAllocation(actualAllocations);

        final List<Supply> actualSupplies = getSupplies();
        assertNoBookedSupplies(actualSupplies);

        final List<Contract> actualContracts = getContracts();
        assertHasContractWithAllocationBooking(actualContracts);
    }

    @Test
    public void shouldMatchSupply() { // no allocation header match & supply header match
        //given
        final Contract contract = saveContract();
        final Customer customer = saveCustomer();
        final List<Forecast> forecasts = saveForecasts(customer);
        final List<Supply> supplies = saveSupplies(contract);
        saveAllocation(forecasts.get(0).getUniqueId(), supplies.get(0).getUniqueId());

        //when
        saveBNRequest("booking-notice-request-2.json");
        saveBNConfirm();

        //then
        final List<AllocationDetails> actualAllocations = getAllocations();
        assertNoBookedAllocations(actualAllocations);

        final List<Supply> actualSupplies = getSupplies();
        assertHasBookedSupply(actualSupplies);

        final List<Contract> actualContracts = getContracts();
        assertHasContractWithSupplyBooking(actualContracts);
    }

    @Test
    public void shouldMatchNothing() { // no allocation header match & no supply header match
        //given
        final Contract contract = saveContract();
        final Customer customer = saveCustomer();
        final List<Forecast> forecasts = saveForecasts(customer);
        final List<Supply> supplies = saveSupplies(contract);
        saveAllocation(forecasts.get(0).getUniqueId(), supplies.get(0).getUniqueId());

        //when
        saveBNRequest("booking-notice-request-3.json");
        saveBNConfirm();

        //then
        final List<AllocationDetails> actualAllocations = getAllocations();
        assertNoBookedAllocations(actualAllocations);

        final List<Supply> actualSupplies = getSupplies();
        assertNoBookedSupplies(actualSupplies);

        final List<Contract> actualContracts = getContracts();
        assertNoContractWithBookings(actualContracts);
    }

    private void assertHasBookedAllocation(List<AllocationDetails> allocations) {
        assertThat(allocations).anySatisfy(allocation -> {
            assertThat(allocation.getBookedTeu()).isEqualTo(AMOUNT_OF_CONTAINERS * TEU_SIZE_22G0);
            assertThat(allocation.getFFReferenceNumber()).isEqualTo(FF_REF);
        });
    }

    private void assertNoBookedAllocations(List<AllocationDetails> allocations) {
        allocations.forEach(allocation -> {
            assertThat(allocation.getBookedTeu()).isEqualTo(0);
            assertThat(allocation.getFFReferenceNumber()).isNullOrEmpty();
        });
    }

    private void assertHasBookedSupply(List<Supply> supplies) {
        assertThat(supplies).anySatisfy(supply ->
            assertThat(supply.getBookings()).containsExactly(
                    SupplyBooking.builder()
                            .supplyId(supply.getUniqueId())
                            .fFReferenceNumber(FF_REF)
                            .bookedTeu(AMOUNT_OF_CONTAINERS * (int) TEU_SIZE_22G0)
                            .build())
        );
    }

    private void assertNoBookedSupplies(List<Supply> supplies) {
        supplies.forEach(supply ->
                assertThat(supply.getBookings()).isNullOrEmpty());
    }

    private void assertHasContractWithAllocationBooking(List<Contract> contracts) {
        assertThat(contracts).anySatisfy(contract ->
            assertThat(contract.getBookings()).hasOnlyOneElementSatisfying(booking -> {
                assertThat(booking.getFFReferenceNumber()).isEqualTo(FF_REF);
                assertThat(booking.getBookedTeu()).isEqualTo(AMOUNT_OF_CONTAINERS * (int) TEU_SIZE_22G0);
            })
        );
    }

    private void assertHasContractWithSupplyBooking(List<Contract> contracts) {
        assertThat(contracts).anySatisfy(contract ->
            assertThat(contract.getSupplyBookings()).hasOnlyOneElementSatisfying(supplyBooking -> {
                assertThat(supplyBooking.getFFReferenceNumber()).isEqualTo(FF_REF);
                assertThat(supplyBooking.getBookedTeu()).isEqualTo(AMOUNT_OF_CONTAINERS * (int) TEU_SIZE_22G0);
            })
        );
    }

    private void assertNoContractWithBookings(List<Contract> contracts) {
        contracts.forEach(contract -> {
            assertThat(contract.getSupplyBookings()).isNullOrEmpty();
            assertThat(contract.getBookings()).isNullOrEmpty();
        });
    }

    private Contract saveContract() {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "carrier-contract.json"))
                .when().post("/cam/contracts")
                .then().statusCode(200).extract().body().as(Contract.class);
    }

    private Customer saveCustomer() {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "consignor-customer.json"))
                .when().post("/cam/customers")
                .then().statusCode(200).extract().body().as(Customer.class);
    }

    private List<Supply> saveSupplies(Contract contract) {
        MultiSupply multiSupply = TestUtil.fromJson(new File(PAYLOAD_DIR + "multisupply.json"), MultiSupply.class);
        multiSupply.getDetails().setContractId(contract.getUniqueId());
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                        .body(multiSupply)
                        .when().post("/cam/supplies")
                        .then().statusCode(200)
                        .extract().body().as(Supply[].class)
        );
    }

    private List<Forecast> saveForecasts(Customer customer) {
        MultiForecast multiForecast = TestUtil.fromJson(new File(PAYLOAD_DIR + "multiforecast.json"), MultiForecast.class);
        multiForecast.getDetails().setCustomerKey(customer.getCustomerKey());
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                        .body(multiForecast)
                        .when().post("/cam/forecasts")
                        .then().statusCode(200)
                        .extract().body().as(Forecast[].class)
        );
    }

    private List<Allocation> saveAllocation(String forecastMatchId, String supplyMatchId) {
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                        .param("forecastId", forecastMatchId)
                        .param("supplyId", supplyMatchId)
                        .param("quantity", 7)
                        .when().put("/cam/allocations/allocate-teu")
                        .then().statusCode(200).extract().body().as(Allocation[].class)
        );
    }

    private void saveBNRequest(String bnRequestFile) {
        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + bnRequestFile))
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(200);
    }

    private void saveBNConfirm() {
        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                .body(new File(PAYLOAD_DIR + "booking-notice-confirm.json"))
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(200);
    }

    private List<Contract> getContracts() {
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                        .when().get("/cam/contracts").as(Contract[].class)
        );
    }

    private List<AllocationDetails> getAllocations() {
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                        .param("from", CONTRACT_EFFECTIVE_FROM)
                        .param("to", CONTRACT_EFFECTIVE_UNTIL)
                        .when().get("/cam/allocations")
                        .then().statusCode(200).extract().body().as(AllocationDetails[].class)
        );
    }

    private List<Supply> getSupplies() {
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, ACCESS_TOKEN)
                        .param("from", CONTRACT_EFFECTIVE_FROM)
                        .param("to", CONTRACT_EFFECTIVE_UNTIL)
                        .when().get("/cam/supplies")
                        .then().statusCode(200).extract().body().as(Supply[].class)
        );
    }
}
