package com.inttra.mercury.oceanschedules.process.staging.config;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Setter
@Getter
public class ElasticSearchConfig {
    @NotNull
    @Size(min = 1)
    private String esNode;

    @NotNull
    @Size(min = 1)
    private String esPort;

    @NotNull
    @Size(min = 1)
    private String esResource;

    @NotNull
    @Size(min = 1)
    private String esIndexAlias;

    @NotNull
    @Size(min = 1)
    private String esIndexBaseName;

    @NotNull
    private Boolean esRequiresAuthorization;
}
