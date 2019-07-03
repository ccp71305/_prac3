package com.inttra.mercury.auth.config;

import lombok.*;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XlogConfig {

    @NonNull
    @NotEmpty
    private String xlogServiceUrl;

    @NonNull
    @NotEmpty
    private String appSecurityKey;

    @NonNull
    @NotEmpty
    private String appGuid;

    @NonNull
    @NotEmpty
    private String webServiceID;

}
