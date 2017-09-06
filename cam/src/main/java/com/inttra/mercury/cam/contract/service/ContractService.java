package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;

@Singleton
@Slf4j
public class ContractService {

    private final ContractDao contractDao;

    @Inject
    public ContractService(final ContractDao contractDao) {
        this.contractDao = contractDao;
    }

    public Contract saveContract(final Contract contract, final int globalParticipantId) {
        contract.setGlobalParticipantId(globalParticipantId);
        contract.setUniqueId(contract.constructPrimaryKey());
        return contractDao.save(contract);
    }

    public void deleteContract(final String contractNumber,
                               final LocalDate effectiveFrom,
                               final LocalDate effectiveUntil,
                               final int globalParticipantId) {
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        contractDao.delete(contractId);
    }

    public List<Contract> getAllContracts(Integer globalParticipantId) {
        return contractDao.findByGlobalParticipantId(globalParticipantId);
    }

    public Contract getContractById(final String contractNumber,
                                    final LocalDate effectiveFrom,
                                    final LocalDate effectiveUntil,
                                    final int globalParticipantId) {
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
}
