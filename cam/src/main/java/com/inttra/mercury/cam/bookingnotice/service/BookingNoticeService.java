package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.service.AuditService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.UUID;

@Singleton
@Slf4j
public class BookingNoticeService {

    private final BookingNoticeValidator bookingNoticeValidator;
    private final BookingNoticeMatcher bookingNoticeMatcher;
    private final BookingNoticeDao bookingNoticeDao;
    private final AuditService auditService;

    @Inject
    public BookingNoticeService(BookingNoticeValidator bookingNoticeValidator, final AuditService auditService,
                                BookingNoticeMatcher bookingNoticeMatcher, BookingNoticeDao bookingNoticeDao
    ) {
        this.bookingNoticeValidator = bookingNoticeValidator;
        this.auditService = auditService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingNoticeMatcher = bookingNoticeMatcher;
    }

    protected List<BookingNoticeError> validate(List<BookingNotice> bookingNotices) {
        return bookingNoticeValidator.validate(bookingNotices);
    }

    protected String persist(List<BookingNotice> bookingNotices, final InttraPrincipal principal) {
        String trackingId = UUID.randomUUID().toString();
        bookingNotices.forEach(bookingNotice -> {
            bookingNotice.setTrackingId(trackingId);
            if (bookingNotice.getSource() == null)
                bookingNotice.setSource(BookingNoticeSourceType.External.toString());
            if (bookingNotice.getBookerParticipantId() == null)
                bookingNotice.setBookerParticipantId(principal != null ? principal.getCompanyId().toString() : "");
            //bookingNotice.setAudit(auditService.generateAudit(bookingNotice, principal));
        });
        bookingNoticeDao.saveAll(bookingNotices);
        return trackingId;
    }

    public List<BookingNotice> getBookingNoticesByFreightForwarderRef(String freightForwardReference) {
        return bookingNoticeDao.getBookingNoticesByFreightForwarderRef(freightForwardReference);
    }

    public String submitBookingNotices(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        List<BookingNoticeError> responseErrors = validate(bookingNotices);
        if (!responseErrors.isEmpty()) {
            throw new ValidationException(responseErrors);
        }
        String trackingId = persist(bookingNotices, inttraPrincipal);
        bookingNoticeMatcher.matchAllocations(inttraPrincipal, bookingNotices);
        return trackingId;
    }
}
