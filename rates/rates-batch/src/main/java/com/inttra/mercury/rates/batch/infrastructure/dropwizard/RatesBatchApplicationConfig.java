package com.inttra.mercury.rates.batch.infrastructure.dropwizard;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class RatesBatchApplicationConfig extends ApplicationConfiguration {
}
