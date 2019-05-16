package com.inttra.mercury.rates.api.application.events.ratessearched;

import com.inttra.mercury.rates.api.infrastructure.application.Notification;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatesSearchedEvent implements Notification {
    private RateOwnerContext context;
    private String originUnLoCode;
    private String destinationUnLoCode;
    private LocalDate effectiveFrom;
    private LocalDate effectiveUntil;
}
