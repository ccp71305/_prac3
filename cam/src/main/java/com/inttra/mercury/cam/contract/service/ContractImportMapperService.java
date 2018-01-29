package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRow;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
public class ContractImportMapperService {
    private static final String CONNECTION_CARRIER_TYPE = "carrier";
    private final CachingCompanyToParticipantResolver companyToParticipantResolver;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final CustomerService customerService;
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Inject
    public ContractImportMapperService(
            CachingCompanyToParticipantResolver companyToParticipantResolver,
            NetworkParticipantServiceClient networkParticipantServiceClient,
            CustomerService customerService) {
        this.companyToParticipantResolver = companyToParticipantResolver;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.customerService = customerService;
    }

    public List<ProcessedRecord<Contract>> map(User user, List<ProcessedRecord<ContractExcelRow>> contractExcelRows) {
        final Integer globalParticipantId = companyToParticipantResolver.getGlobalParticipantId(user.getCompanyId());

        List<ProcessedRecord<Contract>> contracts = contractExcelRows.stream()
                .map(contractExcelRow -> createContract(contractExcelRow, globalParticipantId))
                .collect(Collectors.toList());
        if (hasErrors(contracts)) {
            return contracts;
        }

        validateWithBeanAnnotations(contracts);
        if (hasErrors(contracts)) {
            return contracts;
        }

        checkForDuplicates(contracts);
        if (hasErrors(contracts)) {
            return contracts;
        }

        if (!contracts.isEmpty()) {
            verifyConnections(globalParticipantId, contracts);
        }

        return contracts;
    }

    private boolean hasErrors(List<ProcessedRecord<Contract>> contracts) {
        return contracts.stream().anyMatch(contract -> !contract.getErrors().isEmpty());
    }

    private void verifyConnections(Integer globalParticpantId, List<ProcessedRecord<Contract>> contracts) {
        List<Integer> carrierIds = contracts.stream()
                .map(ProcessedRecord::getBean)
                .map(Contract::getCarrierParticipantId)
                .distinct()
                .collect(Collectors.toList());

        Map<Integer, Boolean> validityByCarrierId = networkParticipantServiceClient.verifyConnectionBetweenParticipants(
                globalParticpantId,
                CONNECTION_CARRIER_TYPE,
                carrierIds);

        for (ProcessedRecord<Contract> processedRecord : contracts) {
            if (!validityByCarrierId.get(processedRecord.getBean().getCarrierParticipantId())) {
                processedRecord.getErrors().add(ErrorMessages.CARRIER_INVALID);
            }
        }
    }

    private void validateWithBeanAnnotations(List<ProcessedRecord<Contract>> records) {
        for (ProcessedRecord<Contract> record : records) {
            Set<ConstraintViolation<Contract>> violations = validator.validate(record.getBean());
            if (violations.isEmpty()) continue;

            List<String> errors = violations.stream()
                    .map(v -> String.format("%s: %s", v.getPropertyPath().toString(), v.getMessage()))
                    .collect(Collectors.toList());
            record.getErrors().addAll(errors);
        }
    }

    private void checkForDuplicates(List<ProcessedRecord<Contract>> records) {
        Map<String, List<ProcessedRecord<Contract>>> recordsByKey = records.stream()
                .collect(Collectors.groupingBy(record -> record.getBean().constructPrimaryKey()));

        for (List<ProcessedRecord<Contract>> duplicateContracts : recordsByKey.values()) {
            if (duplicateContracts.size() <= 1) continue;

            String duplicateRows = duplicateContracts.stream()
                    .skip(1)
                    .map(ProcessedRecord::getRowIndex)
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            duplicateContracts.get(0).getErrors().add(String.format(ErrorMessages.DUPLICATE_CONTRACTS, duplicateRows));
        }
    }

    private ProcessedRecord<Contract> createContract(ProcessedRecord<ContractExcelRow> record, Integer globalParticipantId) {
        ContractExcelRow contractExcelRow = record.getBean();
        List<String> errors = new ArrayList<>();

        Contract contract = Contract.builder()
                .contractNumber(contractExcelRow.getContractId())
                .comments(contractExcelRow.getComment())
                .globalParticipantId(globalParticipantId)
                .effectiveFrom(contractExcelRow.getEffectiveFrom())
                .effectiveUntil(contractExcelRow.getEffectiveUntil())
                .commitments(contractExcelRow.getCommitments().stream()
                        .map(raw -> createCommitment(raw, globalParticipantId, errors))
                        .collect(Collectors.toList()))
                .build();

        Optional<NetworkParticipant> networkParticipant = networkParticipantServiceClient.findNetworkParticipantByScac(contractExcelRow.getCarrierScac());
        if (!networkParticipant.isPresent()) {
            errors.add(String.format(ErrorMessages.CARRIER_SCAC_IS_INVALID, contractExcelRow.getCarrierScac()));
        }

        networkParticipant.map(NetworkParticipant::getName).ifPresent(contract::setCarrierName);
        networkParticipant.map(NetworkParticipant::getId).ifPresent(contract::setCarrierParticipantId);
        contract.setUniqueId(contract.constructPrimaryKey());

        return new ProcessedRecord<>(record.getRowIndex(), contract, errors);
    }

    private Commitment createCommitment(ContractExcelRow.Commitment commitmentRaw, Integer globalParticipantId, List<String> errors) {
        Commitment commitment = Commitment.builder()
                .rateType(commitmentRaw.getRateType())
                .mqcsInTEUs(commitmentRaw.getMqc())
                .accountName(commitmentRaw.getAccountAlias())
                .build();

        String accountAlias = commitmentRaw.getAccountAlias();
        if (StringUtils.isNotBlank(accountAlias)) {
            Optional<String> accountKey = getAccountKey(commitmentRaw.getAccountAlias(), globalParticipantId, errors);
            accountKey.ifPresent(commitment::setAccountKey);
        }

        return commitment;
    }

    private Optional<String> getAccountKey(String accountAlias, Integer globalParticipantId, List<String> errors) {
        Optional<Customer> customer = customerService.getByAlias(globalParticipantId, accountAlias);
        if (!customer.isPresent()) {
            errors.add(String.format(ErrorMessages.CUSTOMER_ALIAS_IS_INVALID, accountAlias));
        }
        return customer.map(Customer::getCustomerKey);
    }
}
