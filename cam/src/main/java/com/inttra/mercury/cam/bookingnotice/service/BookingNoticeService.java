package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.service.AuditService;

import javax.inject.Inject;
import java.util.List;
import java.util.UUID;

@Singleton
public class BookingNoticeService {

    private final BookingNoticeValidator bookingNoticeValidator;
    private final BookingNoticeDao bookingNoticeDao;
    private final AuditService auditService;

    @Inject
    public BookingNoticeService(BookingNoticeValidator bookingNoticeValidator, final AuditService auditService,
                                BookingNoticeDao bookingNoticeDao) {
        this.bookingNoticeValidator = bookingNoticeValidator;
        this.auditService = auditService;
        this.bookingNoticeDao = bookingNoticeDao;
    }

    protected List<BookingNoticeError> validate(List<BookingNotice> bookingNotices) {
        return bookingNoticeValidator.validate(bookingNotices);
    }

    protected String persist(List<BookingNotice> bookingNotices, final InttraPrincipal principal) {
        String trackingId = UUID.randomUUID().toString();
        bookingNotices.forEach(bookingNotice -> {
            bookingNotice.setTrackingId(trackingId);
            bookingNotice.setBookerParticipantId(principal != null ? principal.getCompanyId().toString() : "");
            //bookingNotice.setAudit(auditService.generateAudit(bookingNotice, principal));
        });
        bookingNoticeDao.saveAll(bookingNotices);
        return trackingId;
    }

    public List<BookingNotice> getBookingNotices(String freightForwardReference) {
        return bookingNoticeDao.getBookingNotices(freightForwardReference);
    }

    public String submitBookingNotices(List<BookingNotice> bookingNotices, final InttraPrincipal user) {
        List<BookingNoticeError> responseErrors = validate(bookingNotices);
        if (!responseErrors.isEmpty()) {
            throw new ValidationException(responseErrors);
        }
        return persist(bookingNotices, user);
    }
}
