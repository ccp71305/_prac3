package com.inttra.mercury.cam.core.enricher;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import org.apache.commons.lang3.StringUtils;

@Singleton
public class ContainerTypeEnricher implements Enricher<ForecastDetails> {
    private final CachingContainerTypeService containerTypeService;

    @Inject
    public ContainerTypeEnricher(CachingContainerTypeService containerTypeService) {
        this.containerTypeService = containerTypeService;
    }

    @Override
    public void enrich(ForecastDetails forecastDetails) {
        final String containerType = forecastDetails.getContainerType();
        if (StringUtils.isNotBlank(containerType)) {
            containerTypeService.getContainerType(containerType)
                    .ifPresent(containerTypeData -> {
                        forecastDetails.setContainerTypeTeuSize(containerTypeData.getTeu());
                        forecastDetails.setContainerTypeDescription(containerTypeData.getShortDescription());
                    });
        }
    }
}
