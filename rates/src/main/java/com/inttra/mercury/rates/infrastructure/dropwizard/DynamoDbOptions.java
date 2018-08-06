package com.inttra.mercury.rates.infrastructure.dropwizard;

import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Builder
@Data
public class DynamoDbOptions {
    @NotBlank
    private String tablesPrefix;

    /**
     * AWS services endpoint configuration in case using local stack
     */
    private String serviceEndpoint;
    private String signingRegion;
}
