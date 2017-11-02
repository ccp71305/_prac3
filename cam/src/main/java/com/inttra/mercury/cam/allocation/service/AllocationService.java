package com.inttra.mercury.cam.allocation.service;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
@Slf4j
public class AllocationService {

    private final SupplyDao supplyDao;
    private final ForecastDao forecastDao;
    private final ContractDao contractDao;

    @Inject
    public AllocationService(SupplyDao supplyDao,
                             ForecastDao forecastDao,
                             ContractDao contractDao) {
        this.supplyDao = supplyDao;
        this.forecastDao = forecastDao;
        this.contractDao = contractDao;
    }

    public List<Allocation> updateAllocations(final String forecastId,
                                              final String supplyId,
                                              final int quantity) {
        // TODO : add transaction
        final Optional<Supply> optionalSupply = supplyDao.findOne(supplyId);
        final Optional<Forecast> optionalForecast = forecastDao.findOne(forecastId);

        if (!optionalForecast.isPresent() || !optionalSupply.isPresent()) {
            throw new NotFoundException();
        }

        final Allocation allocation = Allocation.builder()
                .forecastId(forecastId)
                .supplyId(supplyId)
                .quantity(quantity)
                .build();

        optionalForecast.ifPresent(forecast -> {
            final List<Allocation> allocations = forecast.getAllocations();
            forecast.setAllocations(this.updateAllocation(allocations, allocation));
            forecastDao.save(forecast);
        });
        optionalSupply.ifPresent(supply -> {
            final List<Allocation> allocations = supply.getAllocations();
            supply.setAllocations(this.updateAllocation(allocations, allocation));
            supplyDao.save(supply);
        });

        return optionalSupply.get().getAllocations();
    }

    private List<Allocation> updateAllocation(final List<Allocation> allocations,
                                              final Allocation allocationToBeUpdate) {
        final List<Allocation> results = allocations == null ? new ArrayList<>() : allocations;
        final int index = results.indexOf(allocationToBeUpdate);
        final boolean found = index != -1;
        final boolean toRemove = allocationToBeUpdate.getQuantity() == 0;

        if (found && toRemove) {
            results.remove(index);
        } else if (found && !toRemove) {
            Allocation allocationAlreadyExist = results.get(index);
            allocationAlreadyExist.setQuantity(allocationToBeUpdate.getQuantity());
        } else if (!found && !toRemove) {
            results.add(allocationToBeUpdate);
        }
        return results;
    }

}
