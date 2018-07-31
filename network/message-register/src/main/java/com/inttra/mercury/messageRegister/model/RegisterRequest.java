package com.inttra.mercury.messageRegister.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class RegisterRequest {
    private String key;
    private int ttl;
}
