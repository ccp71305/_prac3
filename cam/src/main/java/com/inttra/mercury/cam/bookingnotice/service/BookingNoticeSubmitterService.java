package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.commands.BookingCommand;
import com.inttra.mercury.cam.bookingnotice.commands.BookingNoticeValidator;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.ValidationView;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.function.Consumer;

@Singleton
@Slf4j
public class BookingNoticeSubmitterService {
    private final BookingNoticeValidator bookingNoticeValidator;
    private final BookingNoticeTracker bookingNoticeTracker;
    private final AcceptedBookingsSubmitter acceptedBookingsSubmitter;
    private final BookingNoticeService bookingNoticeService;

    @Inject
    public BookingNoticeSubmitterService(BookingNoticeValidator bookingNoticeValidator,
                                         BookingNoticeTracker bookingNoticeTracker,
                                         AcceptedBookingsSubmitter acceptedBookingsSubmitter, BookingNoticeService bookingNoticeService) {
        this.bookingNoticeValidator = bookingNoticeValidator;
        this.bookingNoticeTracker = bookingNoticeTracker;
        this.acceptedBookingsSubmitter = acceptedBookingsSubmitter;
        this.bookingNoticeService = bookingNoticeService;
    }

    public String submitBookingNoticesSync(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        return submitBookings(tenantContext, bookingNotices, acceptedBookingsSubmitter::submitSync);
    }

    public String submitBookingNoticesAsync(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        return submitBookings(tenantContext, bookingNotices, acceptedBookingsSubmitter::submitAsync);
    }

    private String submitBookings(TenantContext tenantContext, List<BookingNotice> bookingNotices,
                                  Consumer<ValidationView> bookingSubmitter) {
        String trackingId = bookingNoticeTracker.enrich(tenantContext, bookingNotices);
        bookingNoticeService.saveAll(tenantContext, bookingNotices);

        ValidationView validationView = new ValidationView();
        for (BookingNotice bookingNotice : bookingNotices) {
            BookingCommand.Validate validate = BookingCommand.Validate.builder()
                    .tenantContext(tenantContext)
                    .bookingNoticeId(bookingNotice.getUniqueId())
                    .build();
            List<BookingEvent> events = bookingNoticeValidator.handle(validate);
            events.forEach(event -> event.visit(validationView));
        }
        bookingSubmitter.accept(validationView);
        if (!validationView.getResponseErrors().isEmpty()) {
            throw new ValidationException(trackingId, validationView.getResponseErrors());
        }
        return trackingId;
    }
}
