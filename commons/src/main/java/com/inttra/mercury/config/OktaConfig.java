package com.inttra.mercury.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OktaConfig {
    private String oktaUrl;
    private String oktaAccessToken;
}
