package com.inttra.atlantida;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SimpleAWSEndpointConfig implements AWSEndpointConfig {
    private String serviceEndpoint;
}
