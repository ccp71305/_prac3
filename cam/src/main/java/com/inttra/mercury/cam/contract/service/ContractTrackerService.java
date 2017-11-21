package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.ContractTracker;
import com.inttra.mercury.cam.contract.persistence.ContractTrackerDao;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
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
        final List<ContractTracker> trackers = this.contractTrackerDao.findByContractId(contractId);
        return !trackers.isEmpty();
    }

    public void updateForecastTrackers(final Forecast forecast) {
        final List<AllocationPreference> preferences = forecast.getDetails().getAllocationPreferences();
        final List<ContractTracker> latestTrackers = preferences.stream()
                .map(preference -> ContractTracker.builder()
                        .uniqueId(UUID.randomUUID().toString())
                        .forecastId(forecast.getUniqueId())
                        .contractId(preference.getContractId())
                        .build())
                .collect(Collectors.toList());
        final List<ContractTracker> existingContractTrackers = contractTrackerDao.findByForecastId(forecast.getUniqueId());
        this.updateTrackers(latestTrackers, existingContractTrackers);
    }

    public void deleteAllForecastTrackers(String forecastId) {
        final List<ContractTracker> existingContractTrackers = contractTrackerDao.findByForecastId(forecastId);
        final List<ContractTracker> latestTrackers = Collections.emptyList();
        this.updateTrackers(latestTrackers, existingContractTrackers);
    }

    public void updateSupplyTrackers(Supply supply) {
        final ContractTracker contractTracker = ContractTracker.builder()
                .uniqueId(UUID.randomUUID().toString())
                .supplyId(supply.getUniqueId())
                .contractId(supply.getDetails().getContractId())
                .build();
        final List<ContractTracker> latestTrackers = Collections.singletonList(contractTracker);
        final List<ContractTracker> existingContractTrackers = contractTrackerDao.findBySupplyId(supply.getUniqueId());
        this.updateTrackers(latestTrackers, existingContractTrackers);
    }

    public void deleteAllSupplyTrackers(String supplyId) {
        final List<ContractTracker> existingContractTrackers = contractTrackerDao.findBySupplyId(supplyId);
        final List<ContractTracker> latestTrackers = Collections.emptyList();
        this.updateTrackers(latestTrackers, existingContractTrackers);
    }

    private void updateTrackers(final List<ContractTracker> latestTrackers,
                                    final List<ContractTracker> existingContractTrackers) {
        // Add new Trackers if association does not exist
        final List<ContractTracker> newTrackers = new ArrayList<>(latestTrackers);
        newTrackers.removeAll(existingContractTrackers);
        newTrackers.forEach(contractTrackerDao::save);

        // Delete Trackers that already exist if new Trackers do not contain those
        final List<ContractTracker> TrackersToBeDeleted = new ArrayList<>(existingContractTrackers);
        TrackersToBeDeleted.removeAll(existingContractTrackers);
        TrackersToBeDeleted.forEach(contractTracker -> contractTrackerDao.delete(contractTracker.getUniqueId()));
    }
}
