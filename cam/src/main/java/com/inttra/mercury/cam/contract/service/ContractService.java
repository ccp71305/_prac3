package com.inttra.mercury.cam.contract.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;

@Singleton
@Slf4j
public class ContractService {

    private final ContractDao contractDao;
    private final AuditService auditService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public ContractService(final ContractDao contractDao,
                           final AuditService auditService,
                           final NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.contractDao = contractDao;
        this.auditService = auditService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public Contract saveContract(final Contract contract,
                                 final User user) throws NetworkParticipantNotFoundException, ContractAlreadyExistsException {

        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        contract.setGlobalParticipantId(globalParticipantId);
        final String uniqueId = contract.constructPrimaryKey();
        contract.setUniqueId(uniqueId);
        contract.setAudit(auditService.generateAudit(contract, user));

        if (contractDao.findOne(uniqueId) != null) {
            throw new ContractAlreadyExistsException(uniqueId);
        }
        return contractDao.save(contract);
    }

    public Contract updateContract(final Contract contract,
                                   final User user) throws NetworkParticipantNotFoundException, CannotEditContractException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        contract.setGlobalParticipantId(globalParticipantId);
        contract.setUniqueId(contract.constructPrimaryKey());
        return validateContractVersionAndSaveIt(contract, user);
    }

    private Contract validateContractVersionAndSaveIt(final Contract contract,
                                                      final User user) throws CannotEditContractException {
        final String uniqueId = contract.getUniqueId();
        final Contract contractFromDB = contractDao.findOne(uniqueId);
        if (contractFromDB == null) {
            throw new CannotEditContractException("Cannot find contract with id:" + uniqueId);
        }
        contract.setAudit(auditService.generateAudit(contractFromDB, user));
        try {
            return contractDao.save(contract);
        } catch (ConditionalCheckFailedException ex) {
            throw new CannotEditContractException("Required contract with version: " + contractFromDB.getVersion() + ". Found version: " + contract.getVersion());
        }
    }

    public void deleteContract(final String contractNumber,
                               final LocalDate effectiveFrom,
                               final LocalDate effectiveUntil,
                               final Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        contractDao.delete(contractId);
    }

    public List<Contract> getAllContracts(final Integer inttraCompanyId) {
        final Integer globalParticipantId;
        try {
            globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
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
            globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        } catch (NetworkParticipantNotFoundException networkParticipantNotFound) {
            return null;
        }
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        return contractDao.findOne(contractId);
    }
    
    public List<Contract> getContractsByIds(final List<String> contractIds){
        return contractDao.findByIds(contractIds);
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
}
