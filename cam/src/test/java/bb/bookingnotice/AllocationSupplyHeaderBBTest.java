package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class AllocationSupplyHeaderBBTest {
    private static final String FF_REF = "FFREF1";
    private static final double TEU_SIZE_22G0 = 1;
    private static final int AMOUNT_OF_CONTAINERS = 190;
    private static final int YEAR_AND_WEEK_FROM = 201810;
    private static final int YEAR_AND_WEEK_TO = 201912;

    private static final BookingNoticeUtils bookingNoticeUtils =
            new BookingNoticeUtils("src/test/java/bb/bookingnotice/allocationsupplyheader/",
                    "Bearer {{user_access_token}}");

    @Rule
    public BlackBoxRule bbRule = new BlackBoxRule("/bookingnotice/wiremock");

    @Before
    public void setUp() {
        setUpRestAssured();
        setUpGivenData();
    }

    private void setUpRestAssured() {
        RestAssured.baseURI = bbRule.getAppUrl();
        RestAssured.defaultParser = Parser.JSON;
    }

    private void setUpGivenData() {
        //given
        final Contract contract = bookingNoticeUtils.saveContract("carrier-contract.json");
        final Customer customer = bookingNoticeUtils.saveCustomer("consignor-customer.json");
        final List<Forecast> forecasts = bookingNoticeUtils.saveForecasts(customer, "multiforecast.json");
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply.json");
        bookingNoticeUtils.allocate(forecasts.get(0), supplies.get(0), 7);
    }

    @Test
    public void shouldMatchAllocation() { // allocation header match & supply header match
        //given

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-1.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        final List<AllocationDetails> actualAllocations = bookingNoticeUtils.getAllocations(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        assertHasBookedAllocation(actualAllocations);

        final List<Supply> actualSupplies = bookingNoticeUtils.getSupplies(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        assertNoBookedSupplies(actualSupplies);

        final List<Contract> actualContracts = bookingNoticeUtils.getContracts();
        assertHasContractWithAllocationBooking(actualContracts);
    }

    @Test
    public void shouldMatchSupply() { // no allocation header match & supply header match
        //given

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-2.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        final List<AllocationDetails> actualAllocations = bookingNoticeUtils.getAllocations(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        assertNoBookedAllocations(actualAllocations);

        final List<Supply> actualSupplies = bookingNoticeUtils.getSupplies(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        assertHasBookedSupply(actualSupplies);

        final List<Contract> actualContracts = bookingNoticeUtils.getContracts();
        assertHasContractWithSupplyBooking(actualContracts);
    }

    @Test
    public void shouldMatchNothing() { // no allocation header match & no supply header match
        //given

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-3.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        final List<AllocationDetails> actualAllocations = bookingNoticeUtils.getAllocations(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        assertNoBookedAllocations(actualAllocations);

        final List<Supply> actualSupplies = bookingNoticeUtils.getSupplies(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        assertNoBookedSupplies(actualSupplies);

        final List<Contract> actualContracts = bookingNoticeUtils.getContracts();
        assertNoContractWithBookings(actualContracts);
    }

    private void assertHasBookedAllocation(List<AllocationDetails> allocations) {
        assertThat(allocations).anySatisfy(allocation -> {
            assertThat(allocation.getBookedTeu()).isEqualTo(AMOUNT_OF_CONTAINERS * TEU_SIZE_22G0);
            assertThat(allocation.getFFReferenceNumbers().get(0)).isEqualTo(FF_REF);
        });
    }

    private void assertNoBookedAllocations(List<AllocationDetails> allocations) {
        allocations.forEach(allocation -> {
            assertThat(allocation.getBookedTeu()).isEqualTo(0);
            assertThat(allocation.getFFReferenceNumbers()).isNullOrEmpty();
        });
    }

    private void assertHasBookedSupply(List<Supply> supplies) {
        Optional<Supply> bookedSupply = supplies.stream()
                .filter(supply -> supply.getBookings() != null)
                .findFirst();
        assertThat(bookedSupply).isPresent();
        List<SupplyBooking> bookings = bookedSupply.get().getBookings();
        assertThat(bookings).hasSize(1);
        assertThat(bookings.get(0)).isEqualToIgnoringGivenFields(SupplyBooking.builder()
                .supplyId(bookedSupply.get().getUniqueId())
                .fFReferenceNumber(FF_REF)
                .bookedTeu(AMOUNT_OF_CONTAINERS * (int) TEU_SIZE_22G0)
                .build(), "bookingRequestId");
    }

    private void assertNoBookedSupplies(List<Supply> supplies) {
        assertThat(supplies).allSatisfy(supply ->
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
}
