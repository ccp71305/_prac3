package com.inttra.mercury.cam.contract.service;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.contract.ContractExcelRow;
import lombok.NonNull;

import java.util.List;

@Singleton
public class ContractImportValidationService {
    private final ContractService contractService;

    public ContractImportValidationService(@NonNull ContractService contractService) {
        this.contractService = contractService;
    }

    public List<ProcessedRecord<Contract>> validate(List<ProcessedRecord<ContractExcelRow>> contractExcelRows) {
        // create contracts
        // check for duplicate entries and to errors
        // check which contracts already exist and add to error with row number
        // return contracts + errors
        return null;
    }
}
