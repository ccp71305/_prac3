package com.inttra.mercury.cam.contract.csv;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.csv.model.ContractImportCsvItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contract has one-to-many relation with Commitment, in csv file each row has single Commitment.
 * If the contract has more commitments then contract data is duplicated with another Commitment data.
 * The class is transforming single-commitment-contract to contract with multiple commitments.
 */
@Singleton
public class CommitmentsGrouper {

    public List<ContractImportCsvItem> groupCommitments(List<ContractImportCsvItem> contractImportItems) {
        Map<Contract, List<Commitment>> contractToCommitments = getContractToCommitmentsMap(contractImportItems);
        return collectReducedContracts(contractImportItems, contractToCommitments);
    }

    private List<ContractImportCsvItem> collectReducedContracts(List<ContractImportCsvItem> contracts, Map<Contract, List<Commitment>> contractToCommitments) {
        contracts.forEach(item -> {
            List<Commitment> commitments = contractToCommitments.get(item.getContract());
            item.getContract().setCommitments(commitments);
        });
        return contracts;
    }

    private Map<Contract, List<Commitment>> getContractToCommitmentsMap(List<ContractImportCsvItem> contracts) {
        final Map<Contract, List<Commitment>> contractToCommitments = new HashMap<>();
        contracts.stream()
                .map(ContractImportCsvItem::getContract)
                .forEach(contract -> {
                    List<Commitment> commitments = contractToCommitments.computeIfAbsent(contract,
                            (c) -> new ArrayList<>());
                    commitments.addAll(contract.getCommitments());
                });
        return contractToCommitments;
    }
}
