package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.elasticsearch.BookingElasticSearchService;
import com.inttra.mercury.booking.resources.BookingSummaryResponse;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDateTime;

@Singleton
@Slf4j
public class BookingSummaryService {

    private BookingElasticSearchService bookingElasticSearchService;

    @Inject
    public BookingSummaryService(BookingElasticSearchService bookingElasticSearchService) {
        this.bookingElasticSearchService = bookingElasticSearchService;
    }

    public BookingSummaryResponse getBookingSummary(Integer companyId, int daysInRange) {
        try {
            LocalDateTime fromDateTime = calculateFromDateTime(daysInRange);
            return bookingElasticSearchService.getBookingSummary(companyId, fromDateTime);
        } catch (Exception ex) {
            String errorMsg = String.format("Error in SI Service. CompanyId : %s, DaysInRange : %s, Error ->", companyId, daysInRange);
            log.error(errorMsg + ex.getMessage(), ex);
            throw new RuntimeException(ex);
        }
    }



    private LocalDateTime calculateFromDateTime(int daysInRange) {
        return LocalDateTime.now().minusDays(daysInRange);
    }
}
