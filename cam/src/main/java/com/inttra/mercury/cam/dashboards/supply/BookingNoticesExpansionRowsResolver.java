package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.dashboards.supply.model.Booked;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
public class BookingNoticesExpansionRowsResolver {
    private final BookingNoticeService bookingNoticeService;
    private final ViewRecovery viewRecovery;

    @Inject
    public BookingNoticesExpansionRowsResolver(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery) {
        this.bookingNoticeService = bookingNoticeService;
        this.viewRecovery = viewRecovery;
    }

    List<ExpansionRow> getExpansionRows(TenantContext tenantContext, List<Supply> supplies) {
        List<ExpansionRow> expansionRows = new ArrayList<>();
        for (Supply supply : supplies) {
            if (supply.getBookings() != null) {
                for (SupplyBooking booking : supply.getBookings()) {
                    if (booking.isConfirmed()) {
                        Optional<BookingNotice> bookingNotice = bookingNoticeService.findById(tenantContext, booking.getBookingRequestId());
                        if (bookingNotice.isPresent()) {
                            ExpansionRow expansionRow = createBookingExpansionRow(supply, booking, bookingNotice.get());
                            expansionRows.add(expansionRow);
                        }
                    }
                }
            }
        }
        return expansionRows;
    }

    private ExpansionRow createBookingExpansionRow(Supply supply, SupplyBooking booking, BookingNotice bookingNotice) {
        List<Booked> bookings = Collections.singletonList(Booked.builder()
                .teu(booking.getBookedTeu())
                .ffRef(booking.getFFReferenceNumber())
                .build());

        ExpansionRow expansionRow = ExpansionRow.builder()
                .derivedFrom(ExpansionRow.DerivedFrom.BOOKING)
                .supplyId(supply.getUniqueId())
                .bookingRequestId(booking.getBookingRequestId())
                .bookings(bookings)
                .bookedTeu(booking.getBookedTeu())
                .supplyBy(supply.getDetails().getSupplyBy())
                .supplyPortOfLoad(supply.getPort())
                .build();

        return viewRecovery.recover(bookingNotice, () -> expansionRow);
    }

}
