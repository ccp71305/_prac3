package com.inttra.mercury.auth.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PTUIConfig {
    private String createUserURL;
    private String updateUserURL;
    private String getRolesURL;
    private String updateRolesURL;
    private String adminUserId;
    private String adminPassword;
    private String networkAuthURL;
}
