package com.inttra.mercury.dupcheck.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LockResponse {
    private LockResponseCodeEnum code;
}
