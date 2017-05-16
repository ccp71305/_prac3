package com.inttra.mercury.config;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SecurityResources {
    private Boolean securityContextMocked;
    private String ptuiAuthenticationUri;
}
