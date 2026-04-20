package com.inttra.mercury.commercialentity.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntityPartnerManagementConfig {

    @NotEmpty
    @Valid
    private String bucketName;
}






