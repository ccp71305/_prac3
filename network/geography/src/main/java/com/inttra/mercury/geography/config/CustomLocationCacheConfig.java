package com.inttra.mercury.geography.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomLocationCacheConfig {
    @JsonProperty
    @NotEmpty
    private int cacheExpiration;
    
    @JsonProperty
    private int initialCapacity;
    
    @JsonProperty
    private long maxSize;
    
    @JsonProperty
    private String cacheStrategy;
}
