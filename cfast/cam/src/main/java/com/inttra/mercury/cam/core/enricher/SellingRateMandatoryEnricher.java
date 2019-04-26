package com.inttra.mercury.cam.core.enricher;

import com.inttra.mercury.cam.forecast.model.ForecastDetails;

import static com.inttra.atlantida.helper.Predicates.isBlank;

public class SellingRateMandatoryEnricher implements Enricher<ForecastDetails> {
    private static final String NOT_AVAILABLE = "N/A";

    @Override
    public void enrich(ForecastDetails bean) {
        if (isBlank(bean.getSellingRate())) {
            bean.setSellingRate(NOT_AVAILABLE);
        }
    }
}
