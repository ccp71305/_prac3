package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.NetworkParticipant;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.contract.service.external.NetworkParticipantServiceClient;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Singleton
@Slf4j
public class ContractService {

    private final ContractDao contractDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public ContractService(final ContractDao contractDao,
                           final NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.contractDao = contractDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public Contract saveContract(final Contract contract,
                                 final Integer inttraCompanyId) throws NetworkParticipantNotFoundException, ContractAlreadyExistsException {

        final Integer globalParticipantId = getGlobalParticipantId(inttraCompanyId);
        contract.setGlobalParticipantId(globalParticipantId);
        final String uniqueId = contract.constructPrimaryKey();
        contract.setUniqueId(uniqueId);
        contract.setVersion(0);

        if (contractDao.findOne(uniqueId) != null) {
            throw new ContractAlreadyExistsException(uniqueId);
        }
        return contractDao.save(contract);
    }

    public Contract updateContract(final Contract contract,
                                   final Integer inttraCompanyId) throws NetworkParticipantNotFoundException, CannotEditContractException {
        final Integer globalParticipantId = getGlobalParticipantId(inttraCompanyId);
        contract.setGlobalParticipantId(globalParticipantId);
        contract.setUniqueId(contract.constructPrimaryKey());
        return validateContractVersionAndSaveIt(contract);
    }

    private synchronized Contract validateContractVersionAndSaveIt(final Contract contract) throws CannotEditContractException {
        final String uniqueId = contract.getUniqueId();
        final Contract contractFromDatabase = contractDao.findOne(uniqueId);
        if (contractFromDatabase == null) {
            throw new CannotEditContractException("Cannot find contract with id:" + uniqueId);
        }
        final int dbVersion = contractFromDatabase.getVersion();
        final int previousVersion = contract.getVersion();
        if (previousVersion != dbVersion) {
            throw new CannotEditContractException("Required contract with version: " + dbVersion + ". Found version: " + previousVersion);
        }
        contract.setVersion(previousVersion + 1);
        contractDao.save(contract);
        return contract;
    }

    public void deleteContract(final String contractNumber,
                               final LocalDate effectiveFrom,
                               final LocalDate effectiveUntil,
                               final Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = getGlobalParticipantId(inttraCompanyId);
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        contractDao.delete(contractId);
    }

    public List<Contract> getAllContracts(final Integer inttraCompanyId) {
        final Integer globalParticipantId;
        try {
            globalParticipantId = getGlobalParticipantId(inttraCompanyId);
        } catch (NetworkParticipantNotFoundException networkParticipantNotFound) {
            return Collections.emptyList();
        }
        return contractDao.findByGlobalParticipantId(globalParticipantId);
    }

    public Contract getContractById(final String contractNumber,
                                    final LocalDate effectiveFrom,
                                    final LocalDate effectiveUntil,
                                    final Integer inttraCompanyId) {
        final Integer globalParticipantId;
        try {
            globalParticipantId = getGlobalParticipantId(inttraCompanyId);
        } catch (NetworkParticipantNotFoundException networkParticipantNotFound) {
            return null;
        }
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        return contractDao.findOne(contractId);
    }

    private String createContractId(final String contractNumber,
                                    final LocalDate effectiveFrom,
                                    final LocalDate effectiveUntil,
                                    final int globalParticipantId) {
        final Contract contract = Contract.builder()
                .contractNumber(contractNumber)
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .globalParticipantId(globalParticipantId)
                .build();

        return contract.constructPrimaryKey();
    }

    private Integer getGlobalParticipantId(final Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
        final NetworkParticipant networkParticipant = networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(
                inttraCompanyId)
                .orElseThrow(() -> new NetworkParticipantNotFoundException(inttraCompanyId));
        final Integer globalParentId = networkParticipant.getGlobalParentId();
        return globalParentId != null ? globalParentId : networkParticipant.getId();
    }
}
