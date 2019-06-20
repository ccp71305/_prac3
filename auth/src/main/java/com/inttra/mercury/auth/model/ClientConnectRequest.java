package com.inttra.mercury.auth.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
public class ClientConnectRequest {
    private String client_id;
    private String origin;
    private String response_type;
    private String callbackUrl;
    private String scope;
    private String state;
}
