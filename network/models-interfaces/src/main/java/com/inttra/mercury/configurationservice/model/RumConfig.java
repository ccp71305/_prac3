package com.inttra.mercury.configurationservice.model;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RumConfig {
    private boolean enabled;
    private String secretKey;
}
