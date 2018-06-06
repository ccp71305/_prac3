package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.UUID;

@Singleton
public class BookingNoticeStore {
    private final AuditFactory auditFactory;
    private final BookingNoticeDao bookingNoticeDao;

    @Inject
    public BookingNoticeStore(AuditFactory auditFactory, BookingNoticeDao bookingNoticeDao) {
        this.auditFactory = auditFactory;
        this.bookingNoticeDao = bookingNoticeDao;
    }

    public String batchSave(TenantContext context, List<BookingNotice> bookingNotices) {
        final String trackingId = UUID.randomUUID().toString();
        for (BookingNotice bookingNotice : bookingNotices) {
            bookingNotice.setTrackingId(trackingId);
            bookingNotice.setGlobalParticipantId(context.getGlobalParticipantId());
            bookingNotice.setBookerParticipantId(context.getPrincipal().getNetworkParticipantId());
            if (bookingNotice.getSource() == null) {
                bookingNotice.setSource(BookingNoticeSourceType.External.toString());
            }
            bookingNotice.setAudit(auditFactory.create(context, bookingNotice));
        }
        bookingNoticeDao.saveAll(bookingNotices);
        return trackingId;
    }
}
