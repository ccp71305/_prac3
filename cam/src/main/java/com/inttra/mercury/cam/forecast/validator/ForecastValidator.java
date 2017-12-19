package com.inttra.mercury.cam.forecast.validator;

import com.google.inject.Inject;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;

import java.time.Clock;
import java.time.LocalDateTime;

public class ForecastValidator {

    private Clock clock;

    @Inject
    public ForecastValidator(Clock clock) {
        this.clock = clock;
    }

    public boolean isQuantityValid(Integer weeklyQuantity) {
        return weeklyQuantity != null &&
                weeklyQuantity >= WeeklyQuantity.MIN_VALUE && weeklyQuantity <= WeeklyQuantity.MAX_VALUE;
    }

    public boolean isValidPeriod(Integer yearAndWeek) {
        return yearAndWeek != null &&
                yearAndWeek >= new YearAndWeek(LocalDateTime.now(clock)).toInt();
    }
}
