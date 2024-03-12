package com.inttra.mercury.webbl.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationMessage {
    private String messageType;
    private String messageCode;
    private String message;
}
