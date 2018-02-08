package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRow;
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
public class ContractImportMapperService {
    private final CachingCompanyToParticipantResolver companyToParticipantResolver;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final CustomerService customerService;
    private final PartnershipValidator partnershipValidator;

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Inject
    public ContractImportMapperService(
            CachingCompanyToParticipantResolver companyToParticipantResolver,
            NetworkParticipantServiceClient networkParticipantServiceClient,
            CustomerService customerService,
            PartnershipValidator partnershipValidator) {
        this.companyToParticipantResolver = companyToParticipantResolver;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.customerService = customerService;
        this.partnershipValidator = partnershipValidator;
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

        return contracts;
    }

    private boolean hasErrors(List<ProcessedRecord<Contract>> contracts) {
        return contracts.stream().anyMatch(contract -> !contract.getErrors().isEmpty());
    }

    private void validateWithBeanAnnotations(List<ProcessedRecord<Contract>> records) {
        for (ProcessedRecord<Contract> record : records) {
            Set<ConstraintViolation<Contract>> violations = validator.validate(record.getBean());
            if (violations.isEmpty()) continue;

            List<String> errors = violations.stream()
                    .map(ConstraintViolation::getMessage)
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
                .mqcType(MqcType.TERM)
                .globalParticipantId(globalParticipantId)
                .effectiveFrom(contractExcelRow.getEffectiveFrom())
                .effectiveUntil(contractExcelRow.getEffectiveUntil())
                .commitments(contractExcelRow.getCommitments().stream()
                        .map(raw -> createCommitment(raw, globalParticipantId, errors))
                        .collect(Collectors.toList()))
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());

        enrichContractWithCarrierInfo(globalParticipantId, contractExcelRow.getCarrierScac(), contract, errors);

        return new ProcessedRecord<>(record.getRowIndex(), contract, errors);
    }

    private void enrichContractWithCarrierInfo(Integer globalParticipantId, String scac, Contract contract, List<String> errors) {
        Optional<NetworkParticipant> networkParticipantOptional = networkParticipantServiceClient.findNetworkParticipantByScac(scac);
        if (networkParticipantOptional.isPresent()) {
            NetworkParticipant networkParticipant = networkParticipantOptional.get();
            if (partnershipValidator.hasCarrierPartnership(globalParticipantId, networkParticipant.getId())) {
                contract.setCarrierName(networkParticipant.getName());
                contract.setCarrierParticipantId(networkParticipant.getId());
            } else {
                errors.add(String.format(ErrorMessages.CARRIER_UNCONFIGURED, scac));
            }
        } else {
            errors.add(String.format(ErrorMessages.CARRIER_SCAC_IS_INVALID, scac));
        }
    }

    private Commitment createCommitment(ContractExcelRow.Commitment commitmentRaw, Integer globalParticipantId, List<String> errors) {
        Commitment commitment = Commitment.builder()
                .rateType(commitmentRaw.getRateType())
                .mqcsInTEUs(commitmentRaw.getMqc())
                .build();

        String accountAlias = commitmentRaw.getAccountAlias();
        if (StringUtils.isNotBlank(accountAlias)) {
            Optional<Customer> customer = getCustomerByAlias(accountAlias, globalParticipantId, errors);
            Account account = new Account();
            customer.map(Customer::getName).ifPresent(account::setName);
            customer.map(Customer::getCustomerKey).ifPresent(account::setKey);
            commitment.setAccounts(new ArrayList<>(Arrays.asList(account)));
        }

        return commitment;
    }

    private Optional<Customer> getCustomerByAlias(String accountAlias, Integer globalParticipantId, List<String> errors) {
        Optional<Customer> customer = customerService.getByAlias(globalParticipantId, accountAlias);
        if (!customer.isPresent()) {
            errors.add(String.format(ErrorMessages.CUSTOMER_ALIAS_IS_INVALID, accountAlias));
        }
        return customer;
    }
}
