package com.inttra.mercury.rates.commons.application.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.AddonDateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Singleton
public class AddonOverlapHandler {
    public List<CanonicalAddon> handleOverlapping(CanonicalAddon incomingAddon, List<CanonicalAddon> overlappingAddons) {
        return overlappingAddons.stream()
                .flatMap(overlapping -> handleEach(incomingAddon, overlapping))
                .distinct()
                .collect(Collectors.toList());
    }

    private Stream<CanonicalAddon> handleEach(CanonicalAddon canonicalAddon, CanonicalAddon overlapping) {
        if (new TerminatingOverlap(canonicalAddon).test(overlapping)) {
            CanonicalAddon terminated = overlapping.toBuilder()
                    .effectiveUntil(overlapping.getEffectiveFrom().minusDays(1))
                    .build();
            return Stream.of(terminated);
        }
        if (new ExactOverlap(canonicalAddon).test(overlapping)) {
            CanonicalAddon merged = overlapping.toBuilder()
                    .comments(canonicalAddon.getComments())
                    .charges(canonicalAddon.getCharges())
                    .build();
            return Stream.of(merged);
        }
        if (new ShorteningOverlap(canonicalAddon).test(overlapping)) {
            CanonicalAddon shortened = overlapping.toBuilder()
                    .effectiveUntil(canonicalAddon.getEffectiveFrom().minusDays(1))
                    .build();
            return Stream.of(shortened, canonicalAddon);
        }
        return Stream.empty();
    }

    static class ExactOverlap implements Predicate<CanonicalAddon> {
        private final CanonicalAddon incoming;

        ExactOverlap(CanonicalAddon incoming) {
            this.incoming = incoming;
        }

        @Override
        public boolean test(CanonicalAddon overlapping) {
            return incoming.getEffectiveFrom().isEqual(overlapping.getEffectiveFrom())
                    && incoming.getEffectiveUntil().isEqual(overlapping.getEffectiveUntil());
        }
    }

    static class ShorteningOverlap implements Predicate<CanonicalAddon> {
        private final CanonicalAddon incoming;
        private final AddonDateRangeOverlapPredicate dateRangeOverlapPredicate;

        ShorteningOverlap(CanonicalAddon incoming) {
            this.incoming = incoming;
            dateRangeOverlapPredicate = new AddonDateRangeOverlapPredicate(incoming.getEffectiveFrom(), incoming.getEffectiveUntil());
        }

        @Override
        public boolean test(CanonicalAddon overlapping) {
            boolean isOverlapping = dateRangeOverlapPredicate.test(overlapping);
            return overlapping.isValid() && isOverlapping
                    && incoming.getEffectiveFrom().isBefore(overlapping.getEffectiveUntil());
        }
    }

    static class TerminatingOverlap implements Predicate<CanonicalAddon> {
        private final CanonicalAddon incoming;

        TerminatingOverlap(CanonicalAddon incoming) {
            this.incoming = incoming;
        }

        @Override
        public boolean test(CanonicalAddon overlapping) {
            LocalDate incomingStart = incoming.getEffectiveFrom();
            return incomingStart.isAfter(incoming.getEffectiveUntil())
                    && !incomingStart.isBefore(overlapping.getEffectiveFrom())
                    && !incomingStart.isAfter(overlapping.getEffectiveUntil());
        }
    }
}
