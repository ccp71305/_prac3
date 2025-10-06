package com.inttra.mercury.ums.model.validation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelectionError {
    private String errorType;
    private String errorId;
    private String errorMessage;
}

