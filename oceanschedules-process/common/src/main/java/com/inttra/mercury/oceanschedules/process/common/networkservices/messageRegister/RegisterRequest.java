package com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class RegisterRequest {
    private String key;
    private int ttl;
}
