package bb.bookingnotice;

import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.supply.model.Supply;

import java.util.Arrays;
import java.util.List;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;

public final class BookingNoticeAssertUtils {
    private final static int YEAR_AND_WEEK_FROM = 190001;
    private final static int YEAR_AND_WEEK_TO = 210012;

    private final BookingNoticeUtils bookingNoticeUtils;

    BookingNoticeAssertUtils(BookingNoticeUtils bookingNoticeUtils) {
        this.bookingNoticeUtils = bookingNoticeUtils;
    }

//    public void assertNoMatchedOrBookedAllocations() {
//        assertAllocationsNotMatchedOrBooked();
//        assertContractHasNoBookedAllocations();
//    }
//
//    public void assertMatchedAllocations(AllocationBooking... expectedBookings) {
//        assertAllocationsMatched(expectedBookings);
//        assertContractHasNoBookedAllocations();
//    }

    public void assertBookedAllocations(AllocationBooking... expectedBookings) {
        assertAllocationsBooked(expectedBookings);
        assertContractHasBookedAllocations(expectedBookings);
    }

    public void assertNoMatchedOrBookedSupplies() {
        assertSuppliesNotMatchedOrBooked();
        assertContractHasNoBookedSupplies();
    }

    private void assertSuppliesNotMatchedOrBooked() {
        final List<Supply> actualSupplies = bookingNoticeUtils.getSupplies(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);

        final List<Supply> cleanedActualSupplies = actualSupplies.stream()
                .map(this::createSupplyBuilder).map(Supply.SupplyBuilder::build)
                .collect(toList());

        final Supply[] expectedSupplies = actualSupplies.stream()
                .map(this::createSupplyBuilder).map(builder -> builder.bookings(null))
                .map(Supply.SupplyBuilder::build).toArray(Supply[]::new);

        assertThat(cleanedActualSupplies).containsExactlyInAnyOrder(expectedSupplies);
    }

    private void assertAllocationsBooked(AllocationBooking... expectedBookings) {
        final List<AllocationDetails> actualAllocations = bookingNoticeUtils.getAllocations(YEAR_AND_WEEK_FROM, YEAR_AND_WEEK_TO);

        final List<AllocationBooking> cleanedActualBookings = actualAllocations.stream()
                .filter(allocation -> allocation.getFFReferenceNumbers() != null && allocation.getBookedTeu() > 0)
                .map(this::createAllocationBooking).collect(toList());

        assertThat(cleanedActualBookings)
                .containsExactlyInAnyOrder(mergeAllocationBookings(expectedBookings));
    }

    private void assertContractHasBookedAllocations(AllocationBooking... expectedBookings) {
        final List<Contract> actualContracts = bookingNoticeUtils.getContracts();
        assertThat(actualContracts).hasSize(1);

        final List<AllocationBooking> cleanedActualBookings = actualContracts.get(0).getBookings().stream()
                .map(this::createAllocationBooking).collect(toList());

        assertThat(cleanedActualBookings)
                .containsExactlyInAnyOrder(expectedBookings);
    }

    private void assertContractHasNoBookedSupplies() {
        final List<Contract> actualContracts = bookingNoticeUtils.getContracts();
        assertThat(actualContracts).hasSize(1);

        assertThat(actualContracts.get(0).getSupplyBookings()).isNullOrEmpty();
    }

    private AllocationBooking createAllocationBooking(AllocationDetails allocationDetails) {
        return AllocationBooking.builder()
                .allocationId(allocationDetails.getAllocationId())
                .fFReferenceNumber(allocationDetails.getFFReferenceNumbers().get(0))
                .bookedTeu((int) allocationDetails.getBookedTeu())
                .build();
    }

    private AllocationBooking createAllocationBooking(AllocationBooking allocationBooking) {
        return AllocationBooking.builder()
                .allocationId(allocationBooking.getAllocationId())
                .fFReferenceNumber(allocationBooking.getFFReferenceNumber())
                .bookedTeu(allocationBooking.getBookedTeu())
                .build();
    }

    private AllocationBooking[] mergeAllocationBookings(AllocationBooking[] allocationBookings) {
        return Arrays.stream(allocationBookings)
                .collect(groupingBy(AllocationBooking::getAllocationId))
                .values().stream()
                .map(bookings -> AllocationBooking.builder()
                        .allocationId(bookings.get(0).getAllocationId())
                        .fFReferenceNumber(bookings.get(0).getFFReferenceNumber())
                        .bookedTeu(bookings.stream().mapToInt(AllocationBooking::getBookedTeu).sum())
                        .build())
                .toArray(AllocationBooking[]::new);
    }

    private Supply.SupplyBuilder createSupplyBuilder(Supply supply) {
        return Supply.builder()
                .bookings(supply.getBookings())
                .details(supply.getDetails())
                .globalParticipantId(supply.getGlobalParticipantId())
                .allocations(supply.getAllocations())
                .port(supply.getPort())
                .portsOfLoad(supply.getPortsOfLoad())
                .rateType(supply.getRateType())
                .teuQuantity(supply.getTeuQuantity())
                .yearAndWeek(supply.getYearAndWeek())
                .uniqueId(supply.getUniqueId());
    }
}
