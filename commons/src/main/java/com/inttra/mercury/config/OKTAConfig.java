package com.inttra.mercury.config;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OKTAConfig {

    private boolean isOktaEnabled;
    private String oktaUrl;
    private String oktaAccessToken;
}
