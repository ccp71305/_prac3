package com.inttra.mercury.oceanschedules.process.loader.config;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

@Setter
@Getter
public class ElasticSearchConfig {
    @NotEmpty
    private String esNode;
    @NotEmpty
    private String esPort;
    @NotEmpty
    private String esResource;
    @NotEmpty
    private String esIndexAlias;
    @NotEmpty
    private String esIndexBaseName;
    @NotEmpty
    private Boolean esRequiresAuthorization;
}
