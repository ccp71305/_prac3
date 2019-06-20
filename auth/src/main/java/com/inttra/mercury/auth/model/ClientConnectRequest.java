package com.inttra.mercury.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientConnectRequest {
    private String client_id;
    private String origin;
    private String response_type;
    private String callbackUrl;
    private String scope;
    private String state;
}
