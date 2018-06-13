package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.allocation.model.Allocation;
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

import java.util.List;

// Based on slides found at https://inttra.atlassian.net/wiki/spaces/CAM/pages/234979329/Booking+Reconciliation+Scenarios
public class AllocationEquipmentBBTest {
    private static final BookingNoticeUtils bookingNoticeUtils =
            new BookingNoticeUtils("src/test/java/bb/bookingnotice/allocationequipment/",
                    "Bearer {{user_access_token}}");

    private static final BookingNoticeAssertUtils bookingNoticeAssertUtils =
            new BookingNoticeAssertUtils(bookingNoticeUtils);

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
        bookingNoticeAssertUtils.assertBookedAllocations(
                createBooking(allocation1, 6),
                createBooking(allocation2, 5)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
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
        bookingNoticeAssertUtils.assertBookedAllocations(
                createBooking(allocation1, 5),
                createBooking(allocation2, 6)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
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
        bookingNoticeAssertUtils.assertBookedAllocations(
                createBooking(allocation1, 5),
                createBooking(allocation1, 6)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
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
        bookingNoticeAssertUtils.assertBookedAllocations(
                createBooking(allocation1, 5),
                createBooking(allocation1, 4)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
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
        bookingNoticeAssertUtils.assertBookedAllocations(
                createBooking(allocation1, 5),
                createBooking(allocation3, 6)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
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
        bookingNoticeAssertUtils.assertBookedAllocations(
                createBooking(allocation1, 6)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
    }

    private AllocationBooking createBooking(Allocation allocation, int bookedTeu) {
        return AllocationBooking.builder()
                .allocationId(allocation.getAllocationId())
                .fFReferenceNumber("FFREF1")
                .bookedTeu(bookedTeu)
                .build();
    }
}
