package com.inttra.mercury.cam.contract.csv.model;

import lombok.Data;

import java.util.List;

@Data
public class ContractImportInvalidRow {
    private final ContractCsvRecord row;
    private final List<ContractImportValidationError> errors;

    public ContractImportInvalidRow(ContractImportCsvItem item) {
        row = item.getCsvRecord();
        errors = item.getValidationErrors();
    }
}
