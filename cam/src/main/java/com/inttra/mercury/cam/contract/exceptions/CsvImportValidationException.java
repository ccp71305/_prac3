package com.inttra.mercury.cam.contract.exceptions;

import com.inttra.mercury.cam.contract.csv.model.ContractImportInvalidRow;

import java.util.List;

public class CsvImportValidationException extends RuntimeException {
    private final List<ContractImportInvalidRow> contractImportInvalidRows;

    public CsvImportValidationException(List<ContractImportInvalidRow> invalidItems) {
        super("There are invalid items: " + invalidItems);
        this.contractImportInvalidRows = invalidItems;
    }

    public List<ContractImportInvalidRow> getInvalidItems() {
        return contractImportInvalidRows;
    }

}
