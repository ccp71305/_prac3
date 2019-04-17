package com.inttra.mercury.cfast.batch.infrastructure.configs;

import com.inttra.atlantida.bbtests.TestingPurposeConfig;
import com.inttra.atlantida.persistence.SimpleDynamoDbConfig;
import com.inttra.atlantida.queue.SimpleQueueConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class CfastBatchApplicationConfig extends ApplicationConfiguration implements CachingConfigsProvider {
    @Valid
    @NotNull
    private SimpleDynamoDbConfig dynamoDbOptions;

    @Valid
    @NotNull
    private SimpleQueueConfig fileQueueConfig;

    @Valid
    @NotNull
    private SimpleQueueConfig dynamoBackpressureQueueConfig;

    @Valid
    @NotNull
    private List<CachingConfig> cachingConfigs;

    @Valid
    @NotNull
    private PodConfiguration podConfiguration;

    @Valid
    @NotNull
    private AppianWayConfig appianWayConfig;

    private TestingPurposeConfig testingPurposeConfig;
}
