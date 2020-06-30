package com.inttra.mercury.reportbridge.booking.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.reportbridge.booking.persistence.mapper.BookingFeedMapper;
import com.inttra.mercury.reportbridge.booking.persistence.model.BookingVersion;
import com.inttra.mercury.reportbridge.booking.services.BookingFeedDetail;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

@Slf4j
public class BookingFeedDao {

    private BookingFeedMapper bookingFeedMapper;

    @Inject
    public BookingFeedDao(BookingFeedMapper bookingFeedMapper) {
        this.bookingFeedMapper = bookingFeedMapper;
    }

    @Transactional
    public void persistBookingFeedDetail(BookingFeedDetail bookingFeedDetail) {
        // Booking version table
        insertBookingVersion(bookingFeedDetail.getBookingVersion());

        // Booking current version.
        if (!currentVersionExist(bookingFeedDetail.getBookingVersion().getBookingId())) {
            insertBookingCurrentVersion(bookingFeedDetail.getBookingVersion());
        } else {
            updateBookingCurrentVersion(bookingFeedDetail.getBookingVersion());
        }

        // Parties
        if(bookingFeedDetail.getBookingPartyList() != null && !bookingFeedDetail.getBookingPartyList().isEmpty()) {

        }


    }

    private void insertBookingVersion(BookingVersion bookingVersion) {
        bookingFeedMapper.insertBooking(bookingVersion);
    }

    public boolean versionIdExist(Long versionId) {
        return bookingFeedMapper.getVersionCount(versionId) > 0;
    }

    private boolean currentVersionExist(String bookingId) {
        return bookingFeedMapper.getBookingCurrentCount(bookingId) > 0;
    }

    private void insertBookingCurrentVersion(BookingVersion bookingVersion) {
        bookingFeedMapper.insertBookingCurrent(bookingVersion);
    }

    private void updateBookingCurrentVersion(BookingVersion bookingVersion) {
        bookingFeedMapper.updateBookingCurrent(bookingVersion);
    }
}
