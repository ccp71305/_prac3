package com.inttra.mercury.cfast.dashboards.config;


import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class CfastDashboardsConfig extends ApplicationConfiguration {

    @NotBlank
    private String dynamoDBPrefix;

    @Min(1)
    @NotNull
    private Integer reactorQueueSize;

    private boolean swaggerEnabled;
}
