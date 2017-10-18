package com.inttra.mercury.cam.contract.upload;

import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Singleton
public class ContractImportService {
    private final ContractCsvReader contractCsvReader;
    private final NetworkParticipantServiceClient participantServiceClient;
    private final AuditService auditService;
    private final ContractImportValidationService validationService;
    private final ContractDao contractDao;

    @Inject
    public ContractImportService(ContractCsvReader contractCsvReader, NetworkParticipantServiceClient participantServiceClient, AuditService auditService, ContractImportValidationService validationService, ContractDao contractDao) {
        this.contractCsvReader = contractCsvReader;
        this.participantServiceClient = participantServiceClient;
        this.auditService = auditService;
        this.validationService = validationService;
        this.contractDao = contractDao;
    }

    public List<Contract> importContracts(User user, InputStream fileInputStream) throws NetworkParticipantNotFoundException {
        Integer globalParticipantId = participantServiceClient.getGlobalParticipantId(user.getCompanyId());
        List<ContractCsvRecord> records = contractCsvReader.read(fileInputStream);

        List<Contract> validContracts = validationService.validate(globalParticipantId, records);
        validContracts.forEach(contract -> contract.setAudit(auditService.generateAudit(contract, user)));
        return contractDao.saveAll(validContracts);
    }
}
