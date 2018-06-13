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

public class BookingNoticesOrderBBTest {
    private static final BookingNoticeUtils bookingNoticeUtils =
            new BookingNoticeUtils("src/test/java/bb/bookingnotice/bookingnoticesorder/",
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
    public void shouldMatchAllocation() {
        //given
        final Forecast forecast = bookingNoticeUtils.saveForecasts(customer, "multiforecast.json").get(0);
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast, supplies.get(0), 20);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast, supplies.get(1), 10);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-request.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //then
        bookingNoticeAssertUtils.assertBookedAllocations(
                createAllocationBooking(allocation1, 15),
                createAllocationBooking(allocation2, 12)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
    }

    @Test
    public void shouldMatchAllocationWithRequestAndConfirmSwitched() {
        //given
        final Forecast forecast = bookingNoticeUtils.saveForecasts(customer, "multiforecast.json").get(0);
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast, supplies.get(0), 20);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast, supplies.get(1), 10);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-request.json");

        //then
        bookingNoticeAssertUtils.assertBookedAllocations(
                createAllocationBooking(allocation1, 15),
                createAllocationBooking(allocation2, 12)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
    }

    @Test
    public void shouldMatchAllocationWithAmendFirst() {
        //given
        final Forecast forecast = bookingNoticeUtils.saveForecasts(customer, "multiforecast.json").get(0);
        final List<Supply> supplies = bookingNoticeUtils.saveSupplies(contract, "multisupply.json");
        final Allocation allocation1 = bookingNoticeUtils.allocate(forecast, supplies.get(0), 20);
        final Allocation allocation2 = bookingNoticeUtils.allocate(forecast, supplies.get(1), 10);

        //when
        bookingNoticeUtils.saveBookingNotice("booking-notice-amend.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");
        bookingNoticeUtils.saveBookingNotice("booking-notice-request.json");

        //then
        bookingNoticeAssertUtils.assertBookedAllocations(
                createAllocationBooking(allocation1, 7)
        );
        bookingNoticeAssertUtils.assertNoMatchedOrBookedSupplies();
    }

    private AllocationBooking createAllocationBooking(Allocation allocation, int bookedTeu) {
        return AllocationBooking.builder()
                .allocationId(allocation.getAllocationId())
                .fFReferenceNumber("FFREF1")
                .bookedTeu(bookedTeu)
                .build();
    }
}
