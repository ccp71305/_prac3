package com.inttra.mercury.booking.outbound.model;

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
