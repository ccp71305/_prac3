package com.inttra.mercury.rates.commons.infrastructure.tenancy;

import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GlobalRateOwnerContext implements RateOwnerContext {
    private int globalRateOwnerId;
    private int userId;
}
