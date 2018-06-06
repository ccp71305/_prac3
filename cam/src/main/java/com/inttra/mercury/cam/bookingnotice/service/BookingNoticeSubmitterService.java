package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.concurrent.Executor;

@Singleton
@Slf4j
public class BookingNoticeSubmitterService {
    private final BookingNoticeValidator bookingNoticeValidator;
    private final BookingNoticeMatcher bookingNoticeMatcher;
    private final BookingNoticeStore bookingNoticeStore;
    private final Executor asyncExecutor;

    @Inject
    public BookingNoticeSubmitterService(BookingNoticeValidator bookingNoticeValidator,
                                         BookingNoticeMatcher bookingNoticeMatcher,
                                         BookingNoticeStore bookingNoticeStore,
                                         Executor asyncExecutor) {
        this.bookingNoticeValidator = bookingNoticeValidator;
        this.bookingNoticeMatcher = bookingNoticeMatcher;
        this.asyncExecutor = asyncExecutor;
        this.bookingNoticeStore = bookingNoticeStore;
    }

    public String submitBookingNoticesSync(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        String trackingId = storeNotices(tenantContext, bookingNotices);
        bookingNoticeMatcher.matchAll(tenantContext, bookingNotices);
        return trackingId;
    }

    public String submitBookingNoticesAsync(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        String trackingId = storeNotices(tenantContext, bookingNotices);
        asyncExecutor.execute(() -> bookingNoticeMatcher.matchAll(tenantContext, bookingNotices));
        return trackingId;
    }

    private String storeNotices(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        List<BookingNoticeError> responseErrors = bookingNoticeValidator.validate(bookingNotices);
        String trackingId = bookingNoticeStore.batchSave(tenantContext, bookingNotices);
        if (!responseErrors.isEmpty()) {
            throw new ValidationException(responseErrors);
        }
        return trackingId;
    }
}
