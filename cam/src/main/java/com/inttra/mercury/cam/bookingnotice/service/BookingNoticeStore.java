package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.UUID;

@Singleton
public class BookingNoticeStore {
    private final AuditFactory auditFactory;
    private final BookingNoticeService bookingNoticeService;

    @Inject
    public BookingNoticeStore(AuditFactory auditFactory, BookingNoticeService bookingNoticeService) {
        this.auditFactory = auditFactory;
        this.bookingNoticeService = bookingNoticeService;
    }

    public String batchSave(TenantContext context, List<BookingNotice> bookingNotices) {
        final String trackingId = UUID.randomUUID().toString();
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
