package com.inttra.mercury.cam.contract.upload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ContractValidationError {
    private String columnName;
    private String errorMessage;
}
