package com.inttra.mercury.cam.contract.csv;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.csv.model.ContractCsvRecord;
import com.inttra.mercury.cam.contract.csv.model.ContractImportInvalidRow;
import com.inttra.mercury.cam.contract.csv.model.ContractImportItem;
import com.inttra.mercury.cam.contract.csv.model.ContractImportValidationError;
import com.inttra.mercury.cam.contract.exceptions.CsvImportValidationException;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Singleton
public class ContractsCsvReadService {
    private static final String DIFFERENT_SCAC_CODE_CONTRACT = "Ambiguous data: different SCAC codes for the same contract";

    private static final String CUSTOMER_TYPE = "customer";
    private static final String CARRIER_TYPE = "carrier";
    private final NetworkParticipantServiceClient participantServiceClient;
    private final ContractCsvReader contractCsvReader;
    private final CommitmentsGrouper commitmentsGrouper;

    @Inject
    public ContractsCsvReadService(NetworkParticipantServiceClient participantServiceClient, ContractCsvReader contractCsvReader, CommitmentsGrouper commitmentsGrouper) {
        this.participantServiceClient = participantServiceClient;
        this.contractCsvReader = contractCsvReader;
        this.commitmentsGrouper = commitmentsGrouper;
    }

    public List<ContractImportItem> readContracts(Integer globalParticipantId, InputStream fileInputStream) throws NetworkParticipantNotFoundException {
        List<ContractCsvRecord> records = contractCsvReader.read(fileInputStream);
        List<ContractImportItem> contractsImportItems = convertToContractItems(records, globalParticipantId);
        validateDataAmbiguity(contractsImportItems);
        checkAllItemsValid(contractsImportItems);
        return commitmentsGrouper.groupCommitments(contractsImportItems);
    }

    private List<ContractImportItem> convertToContractItems(List<ContractCsvRecord> records, Integer globalParticipantId) {
        Map<String, NetworkParticipant> scacToParticipant = getScacToNetworkParticipantMap(globalParticipantId, records);
        Map<String, NetworkParticipant> aliasToParticipantId = getAliasToParticipantMap(globalParticipantId, records);
        return records.stream()
                .map(new ContractImportItemConverter(globalParticipantId, scacToParticipant, aliasToParticipantId))
                .collect(toList());
    }

    private Map<String, NetworkParticipant> getAliasToParticipantMap(Integer globalParticipantId, List<ContractCsvRecord> records) {
        Map<String, Integer> aliasToRefId = records.stream().map(ContractCsvRecord::getAccountAlias)
                .filter(StringUtils::isNotBlank).distinct()
                .map(alias -> participantServiceClient.findAlias(alias, globalParticipantId))
                .flatMap(o -> o.map(Stream::of).orElseGet(Stream::empty))
                .collect(Collectors.toMap(Alias::getAlias, Alias::getRefId));
        if (aliasToRefId.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Integer> connectedAccounts = getConnectedAccounts(globalParticipantId, aliasToRefId);
        return getAliasToNetworkParticipant(connectedAccounts);
    }

    private Map<String, NetworkParticipant> getAliasToNetworkParticipant(Map<String, Integer> connectedAccounts) {
        Map<String, NetworkParticipant> aliasToAccountParticipant = new HashMap<>();
        connectedAccounts.forEach((alias, refParticipantId) -> {
            Optional<NetworkParticipant> accountById = participantServiceClient.getNetworkParticipantById(refParticipantId);
            accountById.ifPresent((participant) -> aliasToAccountParticipant.put(alias, participant));
        });
        return aliasToAccountParticipant;
    }

    private Map<String, Integer> getConnectedAccounts(Integer globalParticipantId, Map<String, Integer> aliasToRefId) {
        final Map<Integer, Boolean> customersConnected = participantServiceClient.verifyConnectionBetweenParticipants(globalParticipantId,
                CUSTOMER_TYPE,
                new ArrayList<>(aliasToRefId.values()));
        return aliasToRefId.entrySet().stream()
                .filter(entry -> {
                    final Integer refId = entry.getValue();
                    return customersConnected.getOrDefault(refId, false);
                }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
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


    private static void checkAllItemsValid(List<ContractImportItem> contractsImportItems) {
        final List<ContractImportInvalidRow> contractImportInvalidRows = contractsImportItems.stream()
                .filter(ContractImportItem::isNotValid)
                .map(ContractImportInvalidRow::new)
                .collect(toList());
        if (!contractImportInvalidRows.isEmpty()) {
            throw new CsvImportValidationException(contractImportInvalidRows);
        }
    }

    private void validateDataAmbiguity(List<ContractImportItem> contractsImportItems) {
        Map<Contract, List<ContractImportItem>> contractToItems = contractsImportItems.stream().collect(groupingBy(ContractImportItem::getContract));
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
