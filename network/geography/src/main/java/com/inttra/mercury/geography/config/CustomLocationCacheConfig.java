package com.inttra.mercury.geography.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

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
