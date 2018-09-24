package com.inttra.mercury.rates.commons.infrastructure.dropwizard;

import java.util.List;

public interface CachingConfigsProvider {

    List<CachingConfig> getCachingConfigs();
}
