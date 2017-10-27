package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeWriter;
import com.inttra.mercury.cam.core.model.Audit;

import javax.inject.Inject;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Singleton
public class BookingNoticeService {

    private final BookingNoticeValidator bookingNoticeValidator;
    private final BookingNoticeWriter bookingNoticeWriter;

    @Inject
    public BookingNoticeService(BookingNoticeValidator bookingNoticeValidator, BookingNoticeWriter bookingNoticeWriter) {
        this.bookingNoticeValidator = bookingNoticeValidator;
        this.bookingNoticeWriter = bookingNoticeWriter;
    }

    public List<BookingNoticeError> validate(List<BookingNotice> bookingNotices) {
        return bookingNoticeValidator.validate(bookingNotices);
    }

    public String persist(List<BookingNotice> bookingNotices, final User user) {
        String trackingId = UUID.randomUUID().toString();
        for (BookingNotice bookingNotice : bookingNotices) {
            bookingNotice.setTrackingId(trackingId);
            bookingNotice.setBookerParticipantId(user != null ? user.getCompanyId().toString() : ""); //TODO
            Audit audit = new Audit();
            audit.setCreatedDateUtc(LocalDate.now());
        }
        bookingNoticeWriter.saveAll(bookingNotices);
        return trackingId;
    }

    public String submitBookings(List<BookingNotice> bookingNotices, final User user) {
        List<BookingNoticeError> responseErrors = validate(bookingNotices);
        if (!responseErrors.isEmpty()) {
            throw new ValidationException(responseErrors);
        }
        return persist(bookingNotices, user);
    }
}
