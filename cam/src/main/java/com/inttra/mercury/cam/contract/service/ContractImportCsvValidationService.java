package com.inttra.mercury.cam.contract.service;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.csv.model.ContractImportInvalidRow;
import com.inttra.mercury.cam.contract.csv.model.ContractImportCsvItem;
import com.inttra.mercury.cam.contract.csv.model.ContractImportValidationError;
import com.inttra.mercury.cam.contract.exceptions.CsvImportValidationException;
import com.inttra.mercury.cam.contract.model.Contract;

import javax.inject.Inject;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Singleton
public class ContractImportCsvValidationService {
    private static final String CONTRACT_ALREADY_EXISTS = "Contract with the number and the dates already exists";

    private final ContractService contractService;
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();


    @Inject
    public ContractImportCsvValidationService(ContractService contractService) {
        this.contractService = contractService;
    }

    public List<Contract> validate(List<ContractImportCsvItem> contractImportItems) {
        performBeanValidation(contractImportItems);
        checkContractsAlreadyExist(contractImportItems);

        checkAllItemsValid(contractImportItems);
        return contractImportItems.stream()
                .map(ContractImportCsvItem::getContract)
                .distinct().collect(Collectors.toList());
    }

    private void performBeanValidation(List<ContractImportCsvItem> contractsImportItems) {
        contractsImportItems.forEach(item -> {
            final List<ContractImportValidationError> errors = validateWithBeanAnnotations(item.getContract());
            item.getValidationErrors().addAll(errors);
        });
    }

    private List<ContractImportValidationError> validateWithBeanAnnotations(Contract contract) {
        Set<ConstraintViolation<Contract>> violations = validator.validate(contract);
        final List<ContractImportValidationError> errors;
        if (!violations.isEmpty()) {
            errors = violations.stream()
                    .map(v -> new ContractImportValidationError(v.getPropertyPath().toString(), v.getMessage()))
                    .collect(Collectors.toList());
        } else {
            errors = Collections.emptyList();
        }
        return errors;
    }

    private void checkContractsAlreadyExist(List<ContractImportCsvItem> contractsImportItems) {
        List<String> contractIds = contractsImportItems.stream()
                .map(item -> item.getContract().getUniqueId())
                .collect(Collectors.toList());
        Set<Contract> existingContracts = new HashSet<>(contractService.getContractsByIds(contractIds));
        if (!existingContracts.isEmpty()) {
            contractsImportItems.forEach(contractImportItem -> {
                if (existingContracts.contains(contractImportItem.getContract())) {
                    ContractImportValidationError e = new ContractImportValidationError(null, CONTRACT_ALREADY_EXISTS);
                    contractImportItem.getValidationErrors().add(e);
                }
            });
        }
    }

    private static void checkAllItemsValid(List<ContractImportCsvItem> contractsImportItems) {
        final List<ContractImportInvalidRow> contractImportInvalidRows = contractsImportItems.stream()
                .filter(ContractImportCsvItem::isNotValid)
                .map(ContractImportInvalidRow::new)
                .collect(toList());
        if (!contractImportInvalidRows.isEmpty()) {
            throw new CsvImportValidationException(contractImportInvalidRows);
        }
    }
}
