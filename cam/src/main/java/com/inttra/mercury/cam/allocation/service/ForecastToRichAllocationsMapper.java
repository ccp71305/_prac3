package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Using dao assuming that allocations cannot be made for invalid pair of forecast + supply
 */
@Singleton
public class ForecastToRichAllocationsMapper implements Function<Forecast, Stream<? extends RichAllocation>> {
    private final SupplyDao supplyDao;

    @Inject
    public ForecastToRichAllocationsMapper(SupplyDao supplyDao) {
        this.supplyDao = supplyDao;
    }

    @Override
    public Stream<? extends RichAllocation> apply(Forecast forecast) {
        return forecast.getAllocations().stream()
                .flatMap(allocation -> {
                    Optional<Supply> supplyOptional = supplyDao.findOne(allocation.getSupplyId());
                    if (supplyOptional.isPresent()) {
                        Supply supply = supplyOptional.get();
                        RichAllocation richAllocation = new RichAllocation(allocation, forecast, supply);
                        return Stream.of(richAllocation);
                    }
                    return Stream.empty();
                });
    }
}
