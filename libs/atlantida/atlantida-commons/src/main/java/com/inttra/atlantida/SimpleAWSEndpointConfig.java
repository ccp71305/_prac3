package com.inttra.atlantida;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SimpleAWSEndpointConfig implements AWSEndpointConfig {
    private String serviceEndpoint;
    private String signingRegion;
}
