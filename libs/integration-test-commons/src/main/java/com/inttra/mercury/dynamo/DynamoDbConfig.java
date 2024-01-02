package com.inttra.mercury.dynamo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DynamoDbConfig {

    private String regionEndpoint;

    private String signingRegion;

    private String environment;

    private Long readCapacityUnits = 25L;

    private Long writeCapacityUnits = 25L;

    private boolean sseEnabled = true;

}

