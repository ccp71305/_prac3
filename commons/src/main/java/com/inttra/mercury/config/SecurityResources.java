package com.inttra.mercury.config;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SecurityResources {

    private String ptuiAuthenticationUri;

    private String oauthTokenValidationUri;

    private String userInfoUri;

    private String userPrincipalUri;

}
