package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;

// Based on slides found at https://inttra.atlassian.net/wiki/spaces/CAM/pages/234979329/Booking+Reconciliation+Scenarios
public class AllocationEquipmentBBTest {
    private static final String FF_REF = "FFREF1";
    private static final int YEAR_AND_WEEK_FROM = 201810;
    private static final int YEAR_AND_WEEK_TO = 201912;

    private static final BookingNoticeUtils bookingNoticeUtils =
            new BookingNoticeUtils("src/test/java/bb/bookingnotice/allocationequipment/",
                    "Bearer {{user_access_token}}");

    private Contract contract;
    private Customer customer;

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
        contract = bookingNoticeUtils.saveContract("carrier-contract.json");
        customer = bookingNoticeUtils.saveCustomer("consignor-customer.json");
    }

    @Test
    public void shouldMatchGenericAllocations() { // slide 4
        //given
        final Forecast forecast = bookingNoticeUtils.saveForecasts(customer, "multiforecast-teu.json").get(0);
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply-10-12.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast, supplies.get(0), 10);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast, supplies.get(1), 12);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-22G0-42G0.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        assertIsBooked(
                createBooking(allocation1, 6),
                createBooking(allocation2, 5)
        );
    }

    @Test
    public void shouldMatchExactAllocations() { // slide 5
        //given
        final Forecast forecast1 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-22G0.json").get(0);
        final Forecast forecast2 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-42G0.json").get(0);
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply-5-4.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast1, supplies.get(0), 5);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast2, supplies.get(1), 4);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-22G0-42G0.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        assertIsBooked(
                createBooking(allocation1, 5),
                createBooking(allocation2, 6)
        );
    }

    @Test
    public void shouldMatchRelatedAllocations() { // slide 6
        //given
        final Forecast forecast1 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-22G0.json").get(0);
        final Forecast forecast2 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-42R1.json").get(0);
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply-5-4.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast1, supplies.get(0), 5);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast2, supplies.get(1), 4);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-22G0-42G0.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        assertIsBooked(
                createBooking(allocation1, 5),
                createBooking(allocation1, 6)
        );
    }

    @Test
    public void shouldMatchExactAllocationAndNoEquipmentAllocation() { // slide 7
        //given
        final Forecast forecast1 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-22G0.json").get(0);
        final Forecast forecast2 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-42G0.json").get(0);
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply-5-4.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast1, supplies.get(0), 5);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast2, supplies.get(1), 4);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-22G0-42R1.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        assertIsBooked(
                createBooking(allocation1, 5),
                createBooking(allocation1, 4)
        );
    }

    @Test
    public void shouldMatchExactAllocationAndGenericAllocation() { // slide 8
        //given
        final Forecast forecast1 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-22G0.json").get(0);
        final Forecast forecast2 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-42R1.json").get(0);
        final Forecast forecast3 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-teu.json").get(0);
        final List<Supply> supplies1 = bookingNoticeUtils.saveSupplies(contract, "multisupply-5-4.json");
        final List<Supply> supplies2 = bookingNoticeUtils.saveSupplies(contract, "multisupply-2.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast1, supplies1.get(0), 5);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast2, supplies1.get(1), 4);
        final Allocation allocation3 = bookingNoticeUtils.allocate(forecast3, supplies2.get(0), 2);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-22G0-42V0.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        assertIsBooked(
                createBooking(allocation1, 5),
                createBooking(allocation3, 6)
        );
    }

    @Test
    public void shouldMatchWithRelatedAllocationWithAmend() { // slide 10
        //given
        final Forecast forecast1 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-22G0.json").get(0);
        final Forecast forecast2 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-42R1.json").get(0);
        final Forecast forecast3 = bookingNoticeUtils.saveForecasts(customer, "multiforecast-teu.json").get(0);
        final List<Supply> supplies1 = bookingNoticeUtils.saveSupplies(contract, "multisupply-5-4.json");
        final List<Supply> supplies2 = bookingNoticeUtils.saveSupplies(contract, "multisupply-2.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast1, supplies1.get(0), 5);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast2, supplies1.get(1), 4);
        final Allocation allocation3 = bookingNoticeUtils.allocate(forecast3, supplies2.get(0), 2);
        bookingNoticeUtils.saveBookingNotice("booking-notice-request-22G0-42V0.json");

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-amend.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        assertIsBooked(
                createBooking(allocation1, 6)
        );
    }

    private void assertIsBooked(AllocationBooking... bookings) {
        final List<AllocationDetails> actualAllocations = bookingNoticeUtils.getAllocations(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        //TODO change to implementation with containsExactly
        Arrays.stream(bookings)
                .collect(groupingBy(AllocationBooking::getAllocationId))
                .forEach((allocationId, bookingsForAllocation) -> {
                    final int totalBookedTeu = bookingsForAllocation.stream()
                            .mapToInt(AllocationBooking::getBookedTeu)
                            .sum();
                    assertThat(actualAllocations)
                            .anySatisfy(allocation -> assertBookedAllocation(allocation, allocationId, totalBookedTeu));
                });

        final List<Supply> actualSupplies = bookingNoticeUtils.getSupplies(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);
        assertNoBookedSupplies(actualSupplies);

        final List<Contract> actualContracts = bookingNoticeUtils.getContracts();
        assertThat(actualContracts).hasOnlyOneElementSatisfying(actualContract ->
                assertBookedContract(actualContract, bookings));
    }

    private void assertBookedContract(Contract contract, AllocationBooking... bookings) {
        final List<AllocationBooking> actualBookingsCleaned = contract.getBookings().stream()
                .map(this::cleanAllocationBooking)
                .collect(toList());
        assertThat(actualBookingsCleaned).containsExactlyInAnyOrder(bookings);

        assertThat(contract.getSupplyBookings()).isNullOrEmpty();
    }

    private void assertNoBookedSupplies(List<Supply> supplies) {
        assertThat(supplies).allSatisfy(supply ->
                assertThat(supply.getBookings()).isNullOrEmpty());
    }

    private void assertBookedAllocation(AllocationDetails allocation, String allocationId, int bookedTeu) {
        assertThat(allocation.getAllocationId()).isEqualTo(allocationId);
        assertThat(allocation.getBookedTeu()).isEqualTo(bookedTeu);
        assertThat(allocation.getFFReferenceNumber()).isEqualTo(FF_REF);
    }

    private AllocationBooking cleanAllocationBooking(AllocationBooking allocationBooking) {
        return AllocationBooking.builder()
                .allocationId(allocationBooking.getAllocationId())
                .fFReferenceNumber(allocationBooking.getFFReferenceNumber())
                .inttraReferenceNumber(allocationBooking.getInttraReferenceNumber())
                .bookedTeu(allocationBooking.getBookedTeu())
                .build();
    }

    private AllocationBooking createBooking(Allocation allocation, int teuQuantity) {
        return AllocationBooking.builder()
                .allocationId(allocation.getAllocationId())
                .fFReferenceNumber(FF_REF)
                .bookedTeu(teuQuantity)
                .build();
    }
}
