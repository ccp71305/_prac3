package com.inttra.mercury.shippinginstruction.config;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
public class CloudFormationConfig {
    @NotNull
    private String stackName;

    @NotNull
    private String templateFileResource;

    private Map<String, String> parameters;

}
