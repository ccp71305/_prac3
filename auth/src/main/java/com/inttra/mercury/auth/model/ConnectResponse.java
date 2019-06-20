package com.inttra.mercury.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectResponse {
    private String client_name;
    private String client_id;
    private String code;
    private String callbackUrl;
    private String state;
}
