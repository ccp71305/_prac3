package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.ContractTracker;
import com.inttra.mercury.cam.contract.persistence.ContractTrackerDao;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class ContractTrackerService {

    private final ContractTrackerDao contractTrackerDao;

    @Inject
    public ContractTrackerService(final ContractTrackerDao contractTrackerDao) {
        this.contractTrackerDao = contractTrackerDao;
    }

    public boolean isContractUsed(String contractId) {
        // TODO : calling this will be really heavy! Need to be optimized using cache
        final List<ContractTracker> trackers = this.contractTrackerDao.findByContractId(contractId);
        return !trackers.isEmpty();
    }

    public void updateForecastTrackers(final Forecast forecast) {
        final List<AllocationPreference> preferences = forecast.getDetails().getAllocationPreferences();
        final List<ContractTracker> latestTrackers = preferences.stream()
                .map(preference -> ContractTracker.builder()
                        .forecastId(forecast.getUniqueId())
                        .contractId(preference.getContractId())
                        .build())
                .filter(contractTracker -> contractTracker.getContractId() != null)
                .collect(Collectors.toList());
        final List<ContractTracker> existingContractTrackers = contractTrackerDao.findByForecastId(forecast.getUniqueId());
        this.updateTrackers(latestTrackers, existingContractTrackers);
    }

    public void updateSupplyTrackers(final Supply supply) {
        final ContractTracker contractTracker = ContractTracker.builder()
                .supplyId(supply.getUniqueId())
                .contractId(supply.getDetails().getContractId())
                .build();
        final List<ContractTracker> latestTrackers = Collections.singletonList(contractTracker);
        final List<ContractTracker> existingContractTrackers = contractTrackerDao.findBySupplyId(supply.getUniqueId());
        this.updateTrackers(latestTrackers, existingContractTrackers);
    }

    public void deleteByForecastId(final String forecastId) {
        final List<ContractTracker> trackerToBeDelete = contractTrackerDao.findByForecastId(forecastId);
        trackerToBeDelete.forEach(contractTracker -> contractTrackerDao.delete(contractTracker.getUniqueId()));
    }

    public void deleteBySupplyId(final String supplyId) {
        final List<ContractTracker> trackerToBeDelete = contractTrackerDao.findBySupplyId(supplyId);
        trackerToBeDelete.forEach(contractTracker -> contractTrackerDao.delete(contractTracker.getUniqueId()));
    }

    private void updateTrackers(final List<ContractTracker> latestTrackers,
                                    final List<ContractTracker> existingContractTrackers) {
        // Add new trackers if association does not exist and make sure the combination is unique
        final Set<ContractTracker> newTrackers = new HashSet<>(latestTrackers);
        newTrackers.removeAll(existingContractTrackers);
        newTrackers.forEach(contractTrackerDao::save);

        // Delete trackers that already exist if new trackers do not contain those
        final List<ContractTracker> trackersToBeDeleted = new ArrayList<>(existingContractTrackers);
        trackersToBeDeleted.removeAll(latestTrackers);
        trackersToBeDeleted.forEach(contractTracker -> contractTrackerDao.delete(contractTracker.getUniqueId()));
    }
}
