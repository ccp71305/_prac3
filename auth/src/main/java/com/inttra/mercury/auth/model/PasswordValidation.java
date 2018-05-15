package com.inttra.mercury.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordValidation {
    private String validationType;
    private boolean validationStatus;
    private String validationMessage;
}
