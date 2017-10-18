package com.inttra.mercury.cam.contract.upload;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CONTRACT_ALREADY_EXISTS;
import static java.util.stream.Collectors.joining;

@Singleton
public class ContractImportValidationService {
    private final NetworkParticipantServiceClient participantServiceClient;
    private final ContractDao contractDao;
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final ContractsNormalizer normalizer = new ContractsNormalizer();

    @Inject
    public ContractImportValidationService(NetworkParticipantServiceClient participantServiceClient, ContractDao contractDao) {
        this.participantServiceClient = participantServiceClient;
        this.contractDao = contractDao;
    }

    public List<Contract> validate(Integer globalParticipantId, List<ContractCsvRecord> records) {
        List<ContractImportItem> contractsImportItems = convertToContractItems(records, globalParticipantId);
        checkAllItemsValid(contractsImportItems);

        List<Contract> normalContracts = normalizer.apply(contractsImportItems.stream()
                .map(ContractImportItem::getContract)
                .collect(Collectors.toList()));

        performBeanValidation(contractsImportItems, normalContracts);
        checkContractsAlreadyExist(contractsImportItems);

        checkAllItemsValid(contractsImportItems);
        return contractsImportItems.stream()
                .map(ContractImportItem::getContract)
                .distinct()
                .collect(Collectors.toList());
    }

    private void checkAllItemsValid(List<ContractImportItem> contractsImportItems) {
        final List<ContractImportItem> invalidItems = contractsImportItems.stream()
                .filter(i -> !i.getValidationErrors().isEmpty())
                .collect(Collectors.toList());
        if (!invalidItems.isEmpty()) {
            throw new CsvImportValidationException(invalidItems);
        }
    }

    private void performBeanValidation(List<ContractImportItem> contractsImportItems, List<Contract> normalContracts) {
        normalContracts.forEach(contract -> {
            final List<ContractValidationError> errors = getStandardValidation(contract);
            contractsImportItems.stream()
                    .filter(item -> item.getContract().equals(contract))
                    .forEach(eachItem -> {
                        eachItem.getValidationErrors().addAll(errors);
                        eachItem.setContract(contract);
                    });
        });
    }

    private List<ContractValidationError> getStandardValidation(Contract contract) {
        Set<ConstraintViolation<Contract>> violations = validator.validate(contract);
        final List<ContractValidationError> errors;
        if (!violations.isEmpty()) {
            errors = violations.stream()
                    .map(v -> new ContractValidationError(v.getPropertyPath().toString(), v.getMessage()))
                    .collect(Collectors.toList());
        } else {
            errors = Collections.emptyList();
        }
        return errors;
    }

    private void checkContractsAlreadyExist(List<ContractImportItem> contractsImportItems) {
        List<String> contractIds = contractsImportItems.stream()
                .map(item -> item.getContract().getUniqueId())
                .collect(Collectors.toList());
        Set<Contract> existingContracts = new HashSet<>(contractDao.findByIds(contractIds));
        if (!existingContracts.isEmpty()) {
            contractsImportItems.forEach(contractImportItem -> {
                if (existingContracts.contains(contractImportItem.getContract())) {
                    ContractValidationError e = new ContractValidationError();
                    e.setColumnName(Stream.of(
                            ContractCsvRecord.CONTRACT_NUMBER,
                            ContractCsvRecord.START_DATE,
                            ContractCsvRecord.EXPIRATION_DATE
                    ).collect(joining(",")));
                    e.setErrorMessage(CONTRACT_ALREADY_EXISTS);
                    contractImportItem.getValidationErrors().add(e);
                }
            });
        }
    }

    private List<ContractImportItem> convertToContractItems(List<ContractCsvRecord> records, Integer globalParticipantId) {
        Map<String, NetworkParticipant> scacToParticipant = getScacToNetworkParticipantMap(records);
        Map<String, Integer> aliasToParticipantId = getAliasToRefIdMap(globalParticipantId, records);
        return records.stream()
                .map(new ContractImportItemConverter(globalParticipantId, scacToParticipant, aliasToParticipantId))
                .collect(Collectors.toList());
    }

    private Map<String, Integer> getAliasToRefIdMap(Integer globalParticipantId, List<ContractCsvRecord> records) {
        return records.stream().map(ContractCsvRecord::getAccountAlias)
                .filter(StringUtils::isNotBlank).distinct()
                .map(alias -> participantServiceClient.findAlias(alias, globalParticipantId))
                .flatMap(o -> o.map(Stream::of).orElseGet(Stream::empty))
                .collect(Collectors.toMap(Alias::getAlias, Alias::getRefId));
    }

    private Map<String, NetworkParticipant> getScacToNetworkParticipantMap(List<ContractCsvRecord> records) {
        Map<String, NetworkParticipant> scacToCarrierParticipant = new HashMap<>();
        records.stream()
                .map(ContractCsvRecord::getCarrierScac)
                .filter(StringUtils::isNotBlank).distinct()
                .forEach(scac -> {
                    Optional<NetworkParticipant> carrierOptional = participantServiceClient.findNetworkParticipantByScac(scac);
                    carrierOptional.ifPresent((carrier) -> scacToCarrierParticipant.put(scac, carrier));
                });
        return scacToCarrierParticipant;
    }

    static class CsvImportValidationException extends RuntimeException {
        private final List<ContractImportItem> invalidItems;

        CsvImportValidationException(List<ContractImportItem> invalidItems) {
            super("There are invalid items: " + invalidItems);
            this.invalidItems = invalidItems;
        }

        public List<ContractImportItem> getInvalidItems() {
            return invalidItems;
        }
    }
}
