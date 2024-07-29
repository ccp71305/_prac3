package com.inttra.mercury.booking.bridge.networkservices.messageRegister.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegisterRequest {
    private String key;
    private int ttl;
}
