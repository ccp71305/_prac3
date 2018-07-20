package com.inttra.mercury.dupcheck.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LockRequest {
    private String data;
    private int ttl;
}
