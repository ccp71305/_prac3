package com.inttra.mercury.rates.api.application.queries.getsearchhistory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SearchQueryDto {
    private CanonicalLocation origin;
    private CanonicalLocation destination;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;

    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    private LocalDateTime timeOfSearch;

    private Integer amountOfWeeksOut;
}
