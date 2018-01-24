package com.inttra.mercury.cam.contract.csv;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.csv.model.ContractCsvRecord;
import com.inttra.mercury.cam.contract.csv.model.ContractImportInvalidRow;
import com.inttra.mercury.cam.contract.csv.model.ContractImportCsvItem;
import com.inttra.mercury.cam.contract.csv.model.ContractImportValidationError;
import com.inttra.mercury.cam.contract.exceptions.CsvImportValidationException;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.service.CustomerService;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Singleton
public class ContractsCsvReadService {
    private static final String DIFFERENT_SCAC_CODE_CONTRACT = "Ambiguous data: different SCAC codes for the same contract";

    private static final String CARRIER_TYPE = "carrier";
    private final CustomerService customerService;
    private final NetworkParticipantServiceClient participantServiceClient;
    private final ContractCsvReader contractCsvReader;
    private final CommitmentsGrouper commitmentsGrouper;

    @Inject
    public ContractsCsvReadService(CustomerService customerService, NetworkParticipantServiceClient participantServiceClient, ContractCsvReader contractCsvReader, CommitmentsGrouper commitmentsGrouper) {
        this.customerService = customerService;
        this.participantServiceClient = participantServiceClient;
        this.contractCsvReader = contractCsvReader;
        this.commitmentsGrouper = commitmentsGrouper;
    }

    public List<ContractImportCsvItem> readContracts(Integer globalParticipantId, InputStream fileInputStream) throws NetworkParticipantNotFoundException {
        List<ContractCsvRecord> records = contractCsvReader.read(fileInputStream);
        List<ContractImportCsvItem> contractsImportItems = convertToContractItems(records, globalParticipantId);
        validateDataAmbiguity(contractsImportItems);
        checkAllItemsValid(contractsImportItems);
        return commitmentsGrouper.groupCommitments(contractsImportItems);
    }

    private List<ContractImportCsvItem> convertToContractItems(List<ContractCsvRecord> records, Integer globalParticipantId) {
        Map<String, NetworkParticipant> scacToParticipant = getScacToNetworkParticipantMap(globalParticipantId, records);
        return records.stream()
                .map(new ContractImportItemConverter(customerService, globalParticipantId, scacToParticipant))
                .collect(toList());
    }

    private Map<String, NetworkParticipant> getScacToNetworkParticipantMap(Integer globalParticipantId, List<ContractCsvRecord> records) {
        Map<String, NetworkParticipant> scacToCarrierParticipant = new HashMap<>();
        records.stream()
                .map(ContractCsvRecord::getCarrierScac)
                .filter(StringUtils::isNotBlank).distinct()
                .forEach(scac -> {
                    Optional<NetworkParticipant> carrierOptional = participantServiceClient.findNetworkParticipantByScac(scac);
                    carrierOptional.ifPresent((carrier) -> scacToCarrierParticipant.put(scac, carrier));
                });
        return getConnectedCarriers(globalParticipantId, scacToCarrierParticipant);
    }

    private Map<String, NetworkParticipant> getConnectedCarriers(Integer globalParticipantId, Map<String, NetworkParticipant> scacToCarrierParticipant) {
        final Map<Integer, Boolean> carriersConnected = participantServiceClient.verifyConnectionBetweenParticipants(globalParticipantId,
                CARRIER_TYPE,
                scacToCarrierParticipant.values().stream()
                        .mapToInt(NetworkParticipant::getId)
                        .boxed().collect(Collectors.toList()));
        return scacToCarrierParticipant.entrySet().stream()
                .filter(entry -> {
                    final Integer refId = entry.getValue().getId();
                    return carriersConnected.getOrDefault(refId, false);
                }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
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

    private void validateDataAmbiguity(List<ContractImportCsvItem> contractsImportItems) {
        Map<Contract, List<ContractImportCsvItem>> contractToItems = contractsImportItems.stream().collect(groupingBy(ContractImportCsvItem::getContract));
        contractToItems.forEach((contract, contractItems) -> {
            long distinctScacCount = contractItems.stream()
                    .map(item -> item.getCsvRecord().getCarrierScac())
                    .distinct().count();
            if (distinctScacCount > 1) {
                contractItems.forEach(item -> item.getValidationErrors().add(
                        new ContractImportValidationError(
                                ContractCsvRecord.CARRIER_SCAC,
                                DIFFERENT_SCAC_CODE_CONTRACT
                        )
                ));
            }
        });
    }
}
