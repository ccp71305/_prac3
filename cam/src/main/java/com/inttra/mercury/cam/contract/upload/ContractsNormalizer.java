package com.inttra.mercury.cam.contract.upload;

import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Contract has one-to-many relation with Commitment, in csv file each row has single Commitment.
 * If the contract has more commitments then contract data is duplicated with another Commitment data.
 * The class is transforming single-commitment-contract to contract with multiple commitments.
 */
class ContractsNormalizer implements Function<List<Contract>, List<Contract>> {

    @Override
    public List<Contract> apply(List<Contract> contracts) {
        Map<Contract, List<Commitment>> contractToCommitments = getContractToCommitmentsMap(contracts);
        return getCollectContractsNormalized(contractToCommitments);
    }

    private List<Contract> getCollectContractsNormalized(Map<Contract, List<Commitment>> contractToCommitments) {
        List<Contract> contractList = new ArrayList<>();
        contractToCommitments.forEach((contract, commitments) -> {
            contract.setCommitments(commitments);
            contractList.add(contract);
        });
        return contractList;
    }

    private Map<Contract, List<Commitment>> getContractToCommitmentsMap(List<Contract> contracts) {
        Map<Contract, List<Commitment>> contractToCommitments = new HashMap<>();
        contracts.forEach(contract -> {
            List<Commitment> commitments = contractToCommitments.computeIfAbsent(contract,
                    (c) -> new ArrayList<>());
            commitments.addAll(contract.getCommitments());
        });
        return contractToCommitments;
    }
}
