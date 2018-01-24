package com.inttra.mercury.cam.contract.csv.model;

import com.inttra.mercury.cam.contract.model.Contract;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ContractImportCsvItem {
    private final ContractCsvRecord csvRecord;
    private final List<ContractImportValidationError> validationErrors;
    private final Contract contract;

    public boolean isNotValid() {
        return validationErrors != null && !validationErrors.isEmpty();
    }
}
