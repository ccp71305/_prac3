package com.inttra.mercury.cam.forecast.validator;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;

import java.time.Clock;
import java.time.LocalDateTime;

@Singleton
public class ForecastValidator {
    private final Clock clock;

    @Inject
    public ForecastValidator(Clock clock) {
        this.clock = clock;
    }

    public boolean isQuantityValid(Integer weeklyQuantity) {
        return weeklyQuantity != null &&
                weeklyQuantity >= ContainerQuantity.MIN && weeklyQuantity <= ContainerQuantity.MAX;
    }

    public boolean isValidPeriod(Integer yearAndWeek) {
        return yearAndWeek != null && YearAndWeek.isValid(yearAndWeek) &&
                isNotPast(yearAndWeek);
    }

    private boolean isNotPast(Integer yearAndWeek) {
        return yearAndWeek >= new YearAndWeek(LocalDateTime.now(clock)).toInt();
    }
}
