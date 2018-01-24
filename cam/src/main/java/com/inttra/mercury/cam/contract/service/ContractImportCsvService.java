package com.inttra.mercury.cam.contract.service;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.csv.ContractsCsvReadService;
import com.inttra.mercury.cam.contract.csv.model.ContractImportCsvItem;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Singleton
public class ContractImportCsvService {
    private final ContractsCsvReadService csvReadService;
    private final NetworkParticipantServiceClient participantServiceClient;
    private final ContractImportCsvValidationService validationService;
    private final ContractService contractService;

    @Inject
    public ContractImportCsvService(ContractsCsvReadService csvReadService, NetworkParticipantServiceClient participantServiceClient, ContractImportCsvValidationService validationService, ContractService contractService) {
        this.csvReadService = csvReadService;
        this.participantServiceClient = participantServiceClient;
        this.validationService = validationService;
        this.contractService = contractService;
    }

    public List<Contract> importContracts(User user, InputStream fileInputStream) throws NetworkParticipantNotFoundException {
        Integer globalParticipantId = participantServiceClient.getGlobalParticipantId(user.getCompanyId());

        List<ContractImportCsvItem> contractImportItems = csvReadService.readContracts(globalParticipantId, fileInputStream);

        List<Contract> validContracts = validationService.validate(contractImportItems);

        return contractService.saveAll(validContracts);
    }
}
