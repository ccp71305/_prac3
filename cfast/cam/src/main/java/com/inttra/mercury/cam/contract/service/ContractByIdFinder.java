package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.contract.service.ContractService.createContractId;

@Singleton
public class ContractByIdFinder {
    private final ContractDao contractDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public ContractByIdFinder(ContractDao contractDao, NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.contractDao = contractDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public Optional<Contract> getContractById(final String contractNumber,
                                              final LocalDate effectiveFrom,
                                              final LocalDate effectiveUntil,
                                              final Integer inttraCompanyId) {
        final Integer globalParticipantId;
        try {
            globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        } catch (NetworkParticipantNotFoundException networkParticipantNotFound) {
            return Optional.empty();
        }
        final String contractId = createContractId(contractNumber, effectiveFrom, effectiveUntil, globalParticipantId);
        return contractDao.findOne(contractId);
    }


    public List<Contract> getContractsByIds(final List<String> contractIds) {
        return contractDao.findByIds(contractIds);
    }
}
