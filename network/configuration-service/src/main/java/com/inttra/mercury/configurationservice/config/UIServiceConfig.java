package com.inttra.mercury.configurationservice.config;

import com.google.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Singleton
public class UIServiceConfig {

    @Valid
    @NotNull
    private String rumSecretKey;


}
