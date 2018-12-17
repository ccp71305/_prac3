package com.inttra.atlantida.network.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthServiceConfig {
    private String uri;
    private String clientId;
    private String clientSecret;
}
