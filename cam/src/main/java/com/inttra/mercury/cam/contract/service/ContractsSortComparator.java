package com.inttra.mercury.cam.contract.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;

import javax.annotation.Nonnull;
import java.util.Comparator;

public class ContractsSortComparator implements Comparator<Contract> {
    private final Comparator<Contract> contractNumberComparator;
    private final Comparator<Contract> activenessComparator;
    private final Comparator<Contract> compositeComparator;

    @Inject
    public ContractsSortComparator(@Nonnull final ContractValidator contractValidator) {
        contractNumberComparator = Comparator.comparing(Contract::getContractNumber, String.CASE_INSENSITIVE_ORDER);
        activenessComparator = Comparator.comparing(contractValidator::isActive, Boolean::compare).reversed();
        compositeComparator = activenessComparator.thenComparing(contractNumberComparator);
    }

    @Override
    public int compare(Contract o1, Contract o2) {
        return compositeComparator.compare(o1, o2);
    }
}
