package com.inttra.mercury.booking.cargoscreen.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditDetails {
    private String internalMessageId;
    private String sessionId;
    private String receivedDate;
}
