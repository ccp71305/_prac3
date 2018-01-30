package com.inttra.mercury.cam.core.enricher;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import org.apache.commons.lang3.StringUtils;

@Singleton
public class ContainerTypeSizeEnricher implements Enricher<ForecastDetails> {
    private final CachingContainerTypeService containerTypeService;

    @Inject
    public ContainerTypeSizeEnricher(CachingContainerTypeService containerTypeService) {
        this.containerTypeService = containerTypeService;
    }

    @Override
    public void enrich(ForecastDetails forecastDetails) {
        final String containerType = forecastDetails.getContainerType();
        if (StringUtils.isNotBlank(containerType)) {
            containerTypeService.getContainerType(containerType)
                    .map(ContainerType::getTeu)
                    .ifPresent(forecastDetails::setContainerTypeTeuSize);
        }
    }
}
