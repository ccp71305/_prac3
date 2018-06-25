package com.inttra.mercury.menus.model;

import com.inttra.mercury.auth.config.EnvironmentConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuEnvironmentConfig {
    private String userName;
    private String companyName;
    private String companyLocation;
    private String inttraCompanyId;
    private EnvironmentConfig environmentConfig;
}
