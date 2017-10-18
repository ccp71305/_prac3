package com.inttra.mercury.cam.contract.upload;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cam.contract.model.Contract;
import lombok.Data;

import java.util.List;

@Data
public class ContractImportItem {
    private ContractCsvRecord csvRecord;
    private List<ContractValidationError> validationErrors;
    @JsonIgnore
    private Contract contract;
}
