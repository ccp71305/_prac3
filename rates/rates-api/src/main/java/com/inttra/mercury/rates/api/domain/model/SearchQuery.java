package com.inttra.mercury.rates.api.domain.model;

import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.google.common.base.Preconditions.checkNotNull;

public class SearchQuery {
    @Getter
    private CanonicalLocation origin;

    @Getter
    private CanonicalLocation destination;

    @Getter
    private LocalDate effectiveFrom;

    @Getter
    private LocalDate effectiveUntil;

    @Getter
    private LocalDateTime timeOfSearch;

    @Getter
    private Integer amountOfWeeksOut;

    public SearchQuery(CanonicalLocation origin, CanonicalLocation destination, LocalDate effectiveFrom,
                       LocalDate effectiveUntil, LocalDateTime timeOfSearch, Integer amountOfWeeksOut) {
        this.origin = checkNotNull(origin, "origin");
        this.destination = checkNotNull(destination, "destination");
        this.effectiveFrom = checkNotNull(effectiveFrom, "effectiveFrom");
        this.effectiveUntil = checkNotNull(effectiveUntil, "effectiveUntil");
        this.timeOfSearch = checkNotNull(timeOfSearch, "timeOfSearch");
        this.amountOfWeeksOut = checkNotNull(amountOfWeeksOut, "amountOfWeeksOut");
    }
}
