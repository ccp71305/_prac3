package com.inttra.mercury.auth.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConnectResponse {
    private String client_name;
    private String client_id;
    private String code;
    private String callbackUrl;
    private String state;
}
