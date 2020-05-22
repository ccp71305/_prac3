package com.inttra.mercury.vas.model.cma.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthRequest {
    private String grant_type;
    private String scope;
    private String client_id;
    private String client_secret;
}