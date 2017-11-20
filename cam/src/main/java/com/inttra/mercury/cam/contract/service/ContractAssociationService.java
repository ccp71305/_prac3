package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.ContractAssociation;
import com.inttra.mercury.cam.contract.persistence.ContractAssociationDao;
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
public class ContractAssociationService {

    private final ContractAssociationDao contractAssociationDao;

    @Inject
    public ContractAssociationService(final ContractAssociationDao contractAssociationDao) {
        this.contractAssociationDao = contractAssociationDao;
    }

    public boolean isContractUsed(String contractId) {
        final List<ContractAssociation> associations = this.contractAssociationDao.findByContractId(contractId);
        return !associations.isEmpty();
    }

    public void updateForcastAssociations(final Forecast forecast) {
        final List<AllocationPreference> preferences = forecast.getDetails().getAllocationPreferences();
        final List<ContractAssociation> updateContractAssociations = preferences.stream()
                .map(preference -> ContractAssociation.builder()
                        .uniqueId(UUID.randomUUID().toString())
                        .forecastId(forecast.getUniqueId())
                        .contractId(preference.getContractId())
                        .build())
                .collect(Collectors.toList());
        final List<ContractAssociation> existingContractAssociations = contractAssociationDao.findByForecastId(forecast.getUniqueId());
        this.updateAssociations(updateContractAssociations, existingContractAssociations);
    }

    public void deleteAllForcastAssociations(String forecastId) {
        final List<ContractAssociation> existingContractAssociations = contractAssociationDao.findByForecastId(forecastId);
        this.updateAssociations(Collections.emptyList(), existingContractAssociations);
    }

    public void updateSupplyAssociations(Supply supply) {
        final ContractAssociation contractAssociation = ContractAssociation.builder()
                .uniqueId(UUID.randomUUID().toString())
                .supplyId(supply.getUniqueId())
                .contractId(supply.getDetails().getContractId())
                .build();
        final List<ContractAssociation> existingContractAssociations = contractAssociationDao.findBySupplyId(supply.getUniqueId());
        this.updateAssociations(Collections.singletonList(contractAssociation), existingContractAssociations);
    }

    public void deleteAllSupplyAssociations(String supplyId) {
        final List<ContractAssociation> existingContractAssociations = contractAssociationDao.findBySupplyId(supplyId);
        this.updateAssociations(Collections.emptyList(), existingContractAssociations);
    }

    private void updateAssociations(final List<ContractAssociation> updateContractAssociations,
                                    final List<ContractAssociation> existingContractAssociations) {
        // Add new associations if association does not exist
        final List<ContractAssociation> newAssociations = new ArrayList<>(updateContractAssociations);
        newAssociations.removeAll(existingContractAssociations);
        newAssociations.stream()
                .forEach(contractAssociation -> contractAssociationDao.save(contractAssociation));

        // Delete associations that already exist if new associations do not contain those
        final List<ContractAssociation> associationsToBeDeleted = new ArrayList<>(existingContractAssociations);
        associationsToBeDeleted.removeAll(existingContractAssociations);
        associationsToBeDeleted.stream()
                .forEach(contractAssociation -> contractAssociationDao.delete(contractAssociation.getUniqueId()));
    }
}
