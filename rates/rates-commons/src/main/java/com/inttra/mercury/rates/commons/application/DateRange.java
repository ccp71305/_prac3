package com.inttra.mercury.rates.commons.application;

import com.inttra.mercury.rates.commons.domain.model.EffectiveDateRange;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class DateRange implements EffectiveDateRange {
    private final LocalDate effectiveFrom;
    private final LocalDate effectiveUntil;
}
