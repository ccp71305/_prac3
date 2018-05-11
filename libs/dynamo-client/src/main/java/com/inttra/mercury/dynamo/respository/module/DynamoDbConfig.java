package com.inttra.mercury.dynamo.respository.module;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class DynamoDbConfig {

    private String regionEndpoint;

    private String signingRegion;

	@NotEmpty(message = "dynamo environment prefix should not be empty")
    private String environment;

    private Long readCapacityUnits = 25L;

    private Long writeCapacityUnits = 25L;
    
    private boolean sseEnabled = true;

}
