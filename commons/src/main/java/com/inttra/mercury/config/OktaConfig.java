package com.inttra.mercury.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OktaConfig {
    private String oktaUrl;
    private String oktaAccessToken;
    private String oktaResetPwdURL;
    private String oktaUnlockUserURL;
    private String oktaChangePwdURL;
    private String oktaSetPwdURL;
    private String oktaSuspendUserURL;
    private String oktaUnsuspendUserURL;
    private String oktaActivateUserURL;
}
