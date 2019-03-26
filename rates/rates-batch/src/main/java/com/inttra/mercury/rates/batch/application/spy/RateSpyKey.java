package com.inttra.mercury.rates.batch.application.spy;

import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class RateSpyKey {
    private RateOwner rateOwner;
    private Carrier carrier;
    private CanonicalLocation origin;
    private CanonicalLocation destination;
    private LocalDate effectiveFrom;
    private LocalDate effectiveUntil;
    private List<CanonicalCharge> charges;
    private String containerType;
}