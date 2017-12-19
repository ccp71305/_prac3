package com.inttra.mercury.cam.forecast.validator;

import com.google.inject.Inject;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;

import java.time.Clock;
import java.time.LocalDateTime;

public class WeeklyQuantityValidator {

    private Clock clock;

    @Inject
    public WeeklyQuantityValidator(Clock clock) {
        this.clock = clock;
    }

    public boolean isQuantityValid(WeeklyQuantity weeklyQuantity) {
        int quantity = weeklyQuantity.getQuantity();
        return quantity >= WeeklyQuantity.MIN_VALUE && quantity <= WeeklyQuantity.MAX_VALUE;
    }

    public boolean isValidPeriod(WeeklyQuantity weeklyQuantity) {
        return weeklyQuantity.getYearAndWeek() >= new YearAndWeek(LocalDateTime.now(clock)).toInt();
    }
}
