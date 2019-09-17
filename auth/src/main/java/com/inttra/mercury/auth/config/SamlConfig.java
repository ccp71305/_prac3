package com.inttra.mercury.auth.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SamlConfig {

    private boolean enabled = false;

    private boolean enableShipmentExecutionMenu = false;

    private String loginServiceUrl;

    private IdpConfig idp;

    private String keyStorePassPhrase;

    private List<ConsumerServiceConfig> consumerServiceConfigs;
}
