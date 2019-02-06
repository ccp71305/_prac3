package com.inttra.mercury.rates.commons.application;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.EffectiveDateRange;
import org.apache.commons.lang3.ArrayUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

@Singleton
public class EffectiveDateRangeOverlap {

    public Optional<EffectiveDateRange> getOverlapRange(EffectiveDateRange... dateRanges) {
        if (ArrayUtils.isEmpty(dateRanges)) {
            return Optional.empty();
        }

        if (Arrays.stream(dateRanges).anyMatch(range ->
                range == null
                        || range.getEffectiveFrom() == null
                        || range.getEffectiveUntil() == null)) {
            return Optional.empty();
        }

        Optional<LocalDate> effectiveMaxFrom = Arrays.stream(dateRanges)
                .map(EffectiveDateRange::getEffectiveFrom)
                .max(LocalDate::compareTo);
        Optional<LocalDate> effectiveMinUntil = Arrays.stream(dateRanges)
                .map(EffectiveDateRange::getEffectiveUntil)
                .min(LocalDate::compareTo);

        if (effectiveMaxFrom.isPresent() && effectiveMinUntil.isPresent()) {
            LocalDate from = effectiveMaxFrom.get();
            LocalDate until = effectiveMinUntil.get();
            if (!from.isAfter(until)) {
                return Optional.of(new DateRange(from, until));
            }
        }

        return Optional.empty();
    }
}
