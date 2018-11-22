package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsRetriever;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import com.inttra.mercury.cam.dashboards.supply.model.Booked;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class BookingNoticesExpansionRowsResolverTest {
    public static final int GLOBAL_PARTICIPANT_ID = 100;
    private BookingNoticeService bookingNoticeService;
    private BookingNoticesExpansionRowsResolver bookingNoticesExpansionRowsResolver;

    @Before
    public void setUp() {
        bookingNoticeService = mock(BookingNoticeService.class);
        ViewRecovery viewRecovery = new ViewRecovery(new BookingEventsRetriever());
        bookingNoticesExpansionRowsResolver = new BookingNoticesExpansionRowsResolver(bookingNoticeService, viewRecovery);

    }

    @Test
    public void shouldReturnEmptyExpansionRows() {
        //given
        TenantContext tenantContext = mock(TenantContext.class);

        //when
        List<ExpansionRow> expansionRows = bookingNoticesExpansionRowsResolver.getExpansionRows(tenantContext, Collections.emptyList());

        //then
        assertThat(expansionRows).isEmpty();
    }

    @Test
    public void shouldReturnExpansionRows() {
        //given
        TenantContext tenantContext = mock(TenantContext.class);
        given(tenantContext.getGlobalParticipantId()).willReturn(GLOBAL_PARTICIPANT_ID);
        BookingNotice bookingNotice = createBookingNotice();
        given(bookingNoticeService.findById(eq(tenantContext), eq("abc")))
                .willReturn(Optional.of(bookingNotice));

        //when
        List<ExpansionRow> expansionRows = bookingNoticesExpansionRowsResolver.getExpansionRows(tenantContext, Collections.singletonList(getSupply()));

        //then
        assertThat(expansionRows).containsExactly(ExpansionRow.builder()
                .derivedFrom(ExpansionRow.DerivedFrom.BOOKING)
                .bookingRequestId("abc")
                .customer(CustomerUnit.builder()
                        .customerKey("xyz")
                        .name("Consignee")
                        .alias("XYZ")
                        .build())
                .portOfLoad(Seaport.builder()
                        .locationId(1000)
                        .locationName("NJ")
                        .build())
                .portOfDischarge(Seaport.builder()
                        .locationId(1001)
                        .locationName("NY")
                        .build())
                .bookedTeu(10)
                .bookings(Collections.singletonList(Booked.builder()
                        .teu(10)
                        .ffRef("ffRef")
                        .build()))
                .supplyBy(SupplyBy.SERVICE)
                .build());
    }

    private BookingNotice createBookingNotice() {
        return BookingNotice.builder()
                .uniqueId("abc")
                .bookingEvents(Collections.singletonList(BookingEvent.RequestAccepted.builder()
                        .consignee(CustomerUnit.builder()
                                .customerKey("xyz")
                                .name("Consignee")
                                .alias("XYZ")
                                .build())
                        .portOfLoad(Seaport.builder()
                                .locationId(1000)
                                .locationName("NJ")
                                .build())
                        .portOfDischarge(Seaport.builder()
                                .locationId(1001)
                                .locationName("NY")
                                .build())
                        .build()))
                .build();
    }

    private Supply getSupply() {
        return Supply.builder()
                .bookings(Collections.singletonList(SupplyBooking.builder()
                        .bookingRequestId("abc")
                        .bookedTeu(10)
                        .fFReferenceNumber("ffRef")
                        .build()))
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.SERVICE)
                        .build())
                .build();
    }
}