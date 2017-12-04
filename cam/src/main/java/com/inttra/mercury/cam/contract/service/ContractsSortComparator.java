package com.inttra.mercury.cam.contract.service;

import com.inttra.mercury.cam.contract.model.Contract;

import java.util.Comparator;

public class ContractsSortComparator implements Comparator<Contract> {
    private final Comparator<Contract> contractNumberComparator = Comparator.comparing(Contract::getContractNumber, String.CASE_INSENSITIVE_ORDER);
    private final Comparator<Contract> activenessComparator = Comparator.comparing(Contract::isActive, Boolean::compare).reversed();

    private final Comparator<Contract> compositeComparator = activenessComparator
            .thenComparing(contractNumberComparator);

    @Override
    public int compare(Contract o1, Contract o2) {
        return compositeComparator.compare(o1, o2);
    }
}
