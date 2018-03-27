package com.inttra.mercury.dynamo.respository.module;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import lombok.Data;

@Data
public class DynamoDbConfig {

    private String regionEndpoint;

    private String signingRegion;

	@NotNull
	@NotEmpty
    private String environment;

    private Long readCapacityUnits = 25L;

    private Long writeCapacityUnits = 25L;

}
