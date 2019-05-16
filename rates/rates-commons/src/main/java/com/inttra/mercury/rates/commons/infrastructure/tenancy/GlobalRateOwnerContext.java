package com.inttra.mercury.rates.commons.infrastructure.tenancy;

import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GlobalRateOwnerContext implements RateOwnerContext {
    private int globalRateOwnerId;
    private int userId;
}
