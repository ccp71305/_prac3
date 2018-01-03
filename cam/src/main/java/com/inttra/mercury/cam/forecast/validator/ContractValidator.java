package com.inttra.mercury.cam.forecast.validator;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;

import java.time.LocalDate;
import java.util.Optional;

public class ContractValidator {

    private final ContractService contractService;

    @Inject
    public ContractValidator(ContractService contractService) {
        this.contractService = contractService;
    }

    public boolean exists(String contractNumber, LocalDate effectiveFrom, LocalDate effectiveUntil, User user) {
        return contractService
                .getContractById(contractNumber, effectiveFrom, effectiveUntil, user.getCompanyId()).isPresent();
    }

    public boolean isActive(String contractNumber, LocalDate effectiveFrom, LocalDate effectiveUntil, User user) {
        Optional<Contract> contract = contractService
                .getContractById(contractNumber, effectiveFrom, effectiveUntil, user.getCompanyId());
        return contract.map(Contract::isActive).orElse(false);
    }
}
