package com.inttra.mercury.auth.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SSOConfig {

    @NonNull
    private IdpConfig idp;

    @NonNull
    @NotEmpty
    private String keyStorePassPhrase;


    private List<ConsumerServiceConfig> consumerServiceConfigs;
}
