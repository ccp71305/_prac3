package com.inttra.mercury.visibility.wm.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VisibilityWMEventApplicationConfig extends ApplicationConfiguration {

    private WMEventProcessorConfig wmEventProcessorConfig;
    private EventLoggingConfig eventLoggingConfig;
    private DynamoDbConfig dynamoDbConfig;
    private List<PremiumEventProvider> premiumEventProviders;
}
