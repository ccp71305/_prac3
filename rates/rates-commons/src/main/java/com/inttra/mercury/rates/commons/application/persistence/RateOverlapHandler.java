package com.inttra.mercury.rates.commons.application.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.DateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Singleton
public class RateOverlapHandler {
    public List<CanonicalRate> handleOverlapping(CanonicalRate incomingRate, List<CanonicalRate> overlappingRates) {
        return overlappingRates.stream()
                .flatMap(overlapping -> handleEach(incomingRate, overlapping))
                .distinct()
                .collect(Collectors.toList());
    }

    private Stream<CanonicalRate> handleEach(CanonicalRate incomingRate, CanonicalRate overlapping) {
        if (new TerminatingOverlap(incomingRate).test(overlapping)) {
            CanonicalRate terminated = overlapping.toBuilder()
                    .effectiveUntil(overlapping.getEffectiveFrom().minusDays(1))
                    .build();
            return Stream.of(terminated);
        }
        if (new ExactOverlap(incomingRate).test(overlapping)) {
            CanonicalRate merged = overlapping.toBuilder()
                    .comments(incomingRate.getComments())
                    .charges(incomingRate.getCharges())
                    .build();
            return Stream.of(merged);
        }
        if (new ShorteningOverlap(incomingRate).test(overlapping)) {
            CanonicalRate shortened = overlapping.toBuilder()
                    .effectiveUntil(incomingRate.getEffectiveFrom().minusDays(1))
                    .build();
            return Stream.of(shortened, incomingRate);
        }
        return Stream.empty();
    }

    static class ExactOverlap implements Predicate<CanonicalRate> {
        private final CanonicalRate incoming;

        ExactOverlap(CanonicalRate incoming) {
            this.incoming = incoming;
        }

        @Override
        public boolean test(CanonicalRate overlapping) {
            return incoming.getEffectiveFrom().isEqual(overlapping.getEffectiveFrom())
                    && incoming.getEffectiveUntil().isEqual(overlapping.getEffectiveUntil());
        }
    }

    static class ShorteningOverlap implements Predicate<CanonicalRate> {
        private final CanonicalRate incoming;
        private final DateRangeOverlapPredicate dateRangeOverlapPredicate;

        ShorteningOverlap(CanonicalRate incoming) {
            this.incoming = incoming;
            dateRangeOverlapPredicate = new DateRangeOverlapPredicate(incoming.getEffectiveFrom(), incoming.getEffectiveUntil());
        }

        @Override
        public boolean test(CanonicalRate overlapping) {
            boolean isOverlapping = dateRangeOverlapPredicate.test(overlapping);
            return overlapping.isValid() && isOverlapping
                    &&
                    (incoming.getEffectiveFrom().isBefore(overlapping.getEffectiveUntil())
                            || incoming.getEffectiveFrom().isEqual(overlapping.getEffectiveUntil()));
        }
    }

    static class TerminatingOverlap implements Predicate<CanonicalRate> {
        private final CanonicalRate incoming;

        TerminatingOverlap(CanonicalRate incoming) {
            this.incoming = incoming;
        }

        @Override
        public boolean test(CanonicalRate overlapping) {
            LocalDate incomingStart = incoming.getEffectiveFrom();
            return incomingStart.isAfter(incoming.getEffectiveUntil())
                    && !incomingStart.isBefore(overlapping.getEffectiveFrom())
                    && !incomingStart.isAfter(overlapping.getEffectiveUntil());
        }
    }
}
