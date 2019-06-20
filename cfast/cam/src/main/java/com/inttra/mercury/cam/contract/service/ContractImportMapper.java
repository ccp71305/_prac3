package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.contract.model.Account;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.CommitmentExcelRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRecord;
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.atlantida.helper.ErrorString.wrap;

@Singleton
@Slf4j
public class ContractImportMapper {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final CustomerService customerService;
    private final PartnershipValidator partnershipValidator;
    private final InttraSecurityContext inttraSecurityContext;
    private final CachingCompanyToParticipantResolver cachingCompanyToParticipantResolver;

    @Inject
    public ContractImportMapper(
            NetworkParticipantServiceClient networkParticipantServiceClient,
            CustomerService customerService,
            PartnershipValidator partnershipValidator,
            InttraSecurityContext inttraSecurityContext,
            CachingCompanyToParticipantResolver cachingCompanyToParticipantResolver) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.customerService = customerService;
        this.partnershipValidator = partnershipValidator;
        this.inttraSecurityContext = inttraSecurityContext;
        this.cachingCompanyToParticipantResolver = cachingCompanyToParticipantResolver;
    }

    public ProcessedRecord<Contract> map(ProcessedRecord<ContractExcelRecord> contractExcelRow) {
        ProcessedRecord<Contract> contract = createContract(contractExcelRow);

        if (contract.getErrors().isEmpty()) {
            validateWithBeanAnnotations(contract);
            validateExtraConditions(contract);
        }

        return contract;
    }

    private void validateExtraConditions(ProcessedRecord<Contract> contract) {
        if (contract.getBean().getContractLevelMqcs() != null &&
                contract.getBean().getCommitments().stream()
                        .anyMatch(commitment -> commitment.getMqcsInTEUs() != null)) {
            contract.getErrors().add(wrap(ErrorMessages.BOTH_MQCS_PROVIDED));
        }
    }

    private void validateWithBeanAnnotations(ProcessedRecord<Contract> contract) {
        Set<ConstraintViolation<Contract>> violations = validator.validate(contract.getBean());
        if (!violations.isEmpty()) {
            List<ErrorString> errors = violations.stream()
                    .map(violation -> wrap(violation.getMessage()))
                    .collect(Collectors.toList());
            contract.getErrors().addAll(errors);
        }
    }

    private ProcessedRecord<Contract> createContract(ProcessedRecord<ContractExcelRecord> record) {
        ContractExcelRecord contractExcelRecord = record.getBean();
        List<ErrorString> errors = new ArrayList<>();

        Integer companyId = inttraSecurityContext.getCompanyId();
        Integer globalParticipantId = cachingCompanyToParticipantResolver.getGlobalParticipantId(companyId);

        Contract contract = Contract.builder()
                .contractNumber(contractExcelRecord.getContractId())
                .comments(contractExcelRecord.getComment())
                .mqcType(contractExcelRecord.getContractMqc() == null ? MqcType.TERM : MqcType.CONTRACT)
                .contractLevelMqcs(contractExcelRecord.getContractMqc())
                .globalParticipantId(globalParticipantId)
                .effectiveFrom(contractExcelRecord.getEffectiveFrom())
                .effectiveUntil(contractExcelRecord.getEffectiveUntil())
                .contractVersionNumber(contractExcelRecord.getContractVersionNumber())
                .tradeLane(contractExcelRecord.getTradeLane())
                .commitments(contractExcelRecord.getCommitments().stream()
                        .map(raw -> createCommitment(raw, globalParticipantId, errors))
                        .collect(Collectors.toList()))
                .build();
        contract.setUniqueId(contract.constructPrimaryKey());

        enrichContractWithCarrierInfo(globalParticipantId, contractExcelRecord.getCarrierScac(), contract, errors);

        return new ProcessedRecord<>(record.getRowIndex(), contract, errors);
    }

    private void enrichContractWithCarrierInfo(Integer globalParticipantId, String scac, Contract contract, List<ErrorString> errors) {
        Optional<NetworkParticipant> networkParticipantOptional = networkParticipantServiceClient.findNetworkParticipantByScac(scac);
        if (networkParticipantOptional.isPresent()) {
            NetworkParticipant networkParticipant = networkParticipantOptional.get();
            if (partnershipValidator.hasCarrierPartnership(globalParticipantId, networkParticipant.getId())) {
                contract.setCarrierName(networkParticipant.getName());
                contract.setCarrierParticipantId(networkParticipant.getId());
            } else {
                errors.add(wrap(ErrorMessages.CARRIER_UNCONFIGURED, scac));
            }
        } else {
            errors.add(wrap(ErrorMessages.CARRIER_SCAC_IS_INVALID, scac));
        }
    }

    private Commitment createCommitment(CommitmentExcelRecord commitmentRaw, Integer globalParticipantId, List<ErrorString> errors) {
        Commitment commitment = Commitment.builder()
                .rateType(commitmentRaw.getRateType())
                .mqcsInTEUs(commitmentRaw.getMqc())
                .build();

        List<Account> accounts = commitmentRaw.getAccountAliases().stream()
                .map(accountAlias -> {
                    Optional<Customer> customer = getCustomerByAlias(accountAlias, globalParticipantId, errors);
                    Account account = new Account();
                    customer.map(Customer::getName).ifPresent(account::setName);
                    customer.map(Customer::getCustomerKey).ifPresent(account::setKey);
                    return account;
                }).collect(Collectors.toList());
        commitment.setAccounts(accounts);

        return commitment;
    }

    private Optional<Customer> getCustomerByAlias(String accountAlias, Integer globalParticipantId, List<ErrorString> errors) {
        Optional<Customer> customer = customerService.getByAlias(globalParticipantId, accountAlias);
        if (!customer.isPresent()) {
            errors.add(wrap(ErrorMessages.CUSTOMER_ALIAS_IS_INVALID, accountAlias));
        }
        return customer;
    }
}
