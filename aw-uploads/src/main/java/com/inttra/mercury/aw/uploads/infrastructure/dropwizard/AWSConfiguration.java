package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class AWSConfiguration {
    @NotBlank
    private String endpoint;
    @NotBlank
    private String region;
}
