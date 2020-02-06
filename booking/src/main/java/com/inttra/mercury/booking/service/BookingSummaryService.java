package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.resources.BooknigSummaryResponse;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Singleton;
import java.time.LocalDateTime;

@Singleton
@Slf4j
public class BookingSummaryService {

    public BooknigSummaryResponse getBookingSummary(Integer companyId, int daysInRange) {
        LocalDateTime fromDateTime = calculateFromDateTime(daysInRange);
        return null;
    }



    private LocalDateTime calculateFromDateTime(int daysInRange) {
        return LocalDateTime.now().minusDays(daysInRange);
    }
}
