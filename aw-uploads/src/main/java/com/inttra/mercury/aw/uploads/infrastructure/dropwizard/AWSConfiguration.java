package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public final class AWSConfiguration {
    @NotBlank
    private String endpoint;
    @NotBlank
    private String region;
}
