package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.IdFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class BookingNoticeStore {
    private final BookingNoticeService bookingNoticeService;
    private final IdFactory idFactory;

    @Inject
    public BookingNoticeStore(BookingNoticeService bookingNoticeService, IdFactory idFactory) {
        this.bookingNoticeService = bookingNoticeService;
        this.idFactory = idFactory;
    }

    public String batchSave(TenantContext context, List<BookingNotice> bookingNotices) {
        final String trackingId = idFactory.get();
        for (BookingNotice bookingNotice : bookingNotices) {
            bookingNotice.setTrackingId(trackingId);
            bookingNotice.setBookerParticipantId(context.getNetworkParticipantId());
            if (bookingNotice.getSource() == null) {
                bookingNotice.setSource(BookingNoticeSourceType.External.toString());
            }
        }
        bookingNoticeService.saveAll(context, bookingNotices);
        return trackingId;
    }
}
