package com.inttra.mercury.reportbridge.booking.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.reportbridge.booking.persistence.mapper.BookingFeedInttraMapper;
import com.inttra.mercury.reportbridge.booking.persistence.mapper.BookingFeedNonInttraMapper;
import com.inttra.mercury.reportbridge.booking.services.BookingFeedDetail;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.Date;

@Slf4j
public class BookingFeedDao {

    private BookingFeedInttraMapper inttraMapper;
    private BookingFeedNonInttraMapper nonInttraMapper;

    @Inject
    public BookingFeedDao(BookingFeedInttraMapper inttraMapper, BookingFeedNonInttraMapper nonInttraMapper) {
        this.inttraMapper = inttraMapper;
        this.nonInttraMapper = nonInttraMapper;
    }

    @Transactional
    public void persistBookingFeedDetail(BookingFeedDetail bookingFeedDetail) {
        long versionId = bookingFeedDetail.getVersionId();
        log.debug(String.format("Booking Feed insert started for versionId: %s" , versionId));
        if (bookingFeedDetail.isNonInttra()) {
           persistNonInttraBookingFeedDetail(bookingFeedDetail);
        } else {
           persistInttraBookingFeedDetail(bookingFeedDetail);
        }
        log.debug(String.format("Booking Feed insert completed for versionId: %s" , versionId));
    }

    private void persistNonInttraBookingFeedDetail(BookingFeedDetail bookingFeedDetail) {
        long versionId = bookingFeedDetail.getVersionId();
        // Booking version table
        nonInttraMapper.insertBooking(bookingFeedDetail.getBookingVersion());
        log.debug(String.format("Booking version (non-inttra) insert completed for versionId: %s" , versionId));

        // Booking current version.
        nonInttraMapper.upsertBookingCurrent(bookingFeedDetail.getBookingVersion());
        log.debug(String.format("Booking current version (non-inttra)  merged completed for versionId: %s" , versionId));

        // Parties
        if (bookingFeedDetail.getBookingPartyList() != null && !bookingFeedDetail.getBookingPartyList().isEmpty()) {
            nonInttraMapper.insertBookingParties(bookingFeedDetail.getBookingPartyList());
            log.debug(String.format("Booking Parties (non-inttra)  insert completed for versionId: %s" , versionId));
        }

        // locations
        if (bookingFeedDetail.getBookingLocationList() != null && !bookingFeedDetail.getBookingLocationList().isEmpty()) {
            nonInttraMapper.insertBookingLocations(bookingFeedDetail.getBookingLocationList());
            log.debug(String.format("Booking Locations (non-inttra)  insert completed for versionId: %s" , versionId));
        }

        // additional details
        nonInttraMapper.insertBookingAdditionalDetails(bookingFeedDetail.getBookingAdditionalDetails());
        log.debug(String.format("Booking Additional details (non-sinttra)  insert completed for versionId: %s" , versionId));
    }


    private void persistInttraBookingFeedDetail(BookingFeedDetail bookingFeedDetail) {
        long versionId = bookingFeedDetail.getVersionId();

        // Booking version table
        inttraMapper.insertBooking(bookingFeedDetail.getBookingVersion());
        log.debug(String.format("Booking version (inttra) insert completed for versionId: %s" , versionId));

        if(bookingFeedDetail.versionNeedsBookerInfoSupplementation()) {
            inttraMapper.updateBookerInfo(bookingFeedDetail.getBookingVersion());
            log.debug(String.format("Booking version (inttra) BookerInfoSupplementation completed for versionId: %s" , versionId));
        }

        // Booking current version.
        inttraMapper.upsertBookingCurrent(bookingFeedDetail.getBookingVersion());
        log.debug(String.format("Booking current version (inttra)  merged completed for versionId: %s" , versionId));

        // Parties
        if (bookingFeedDetail.getBookingPartyList() != null && !bookingFeedDetail.getBookingPartyList().isEmpty()) {
            inttraMapper.insertBookingParties(bookingFeedDetail.getBookingPartyList());
            log.debug(String.format("Booking Parties (nttra) insert completed for versionId: %s" , versionId));
        }

        // locations
        if (bookingFeedDetail.getBookingLocationList() != null && !bookingFeedDetail.getBookingLocationList().isEmpty()) {
            inttraMapper.insertBookingLocations(bookingFeedDetail.getBookingLocationList());
            log.debug(String.format("Booking Locations (inttra) insert completed for versionId: %s" , versionId));
        }

        // additional details
        inttraMapper.insertBookingAdditionalDetails(bookingFeedDetail.getBookingAdditionalDetails());
        log.debug(String.format("Booking Additional details (inttra) insert completed for versionId: %s" , versionId));
    }


    public boolean versionIdExist(Long versionId, boolean isNonInttraTransaction) {
        return isNonInttraTransaction ? (nonInttraMapper.getVersionCount(versionId) > 0) : (inttraMapper.getVersionCount(versionId) > 0);
    }


    public Date getPartitionDateForBooking(BookingDetail bookingDetail) {
        if (bookingDetail.isNonInttraBooking()) {
            return nonInttraMapper.getPartitionDate(bookingDetail.getBookingId());
        }
        else {
            return inttraMapper.getPartitionDate(bookingDetail.getBookingId());
        }
    }
}
