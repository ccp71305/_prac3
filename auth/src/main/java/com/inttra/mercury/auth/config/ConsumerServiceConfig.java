package com.inttra.mercury.auth.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsumerServiceConfig {

    @NonNull
    @NotEmpty
    private String serviceName;

    @NonNull
    @NotEmpty
    private String serviceUrl;

    @NonNull
    @NotEmpty
    private String assertionConsumerUrl;

    @NonNull
    @NotEmpty
    private String entityId;

}
