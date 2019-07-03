package com.inttra.mercury.users.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidateEmailAddressResponse {
    private String xLogId;
    private boolean isValid;
    private String errorText;
}
