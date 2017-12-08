package com.inttra.mercury.cam.contract.csv.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ContractImportValidationError {
    private String columnName;
    private String errorMessage;
}
