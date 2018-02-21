package com.inttra.mercury.booking.config;

import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.NotEmpty;

import lombok.Data;

@Data
public class DynamoDbConfig {

	@NotNull
	@NotEmpty
    private String regionEndpoint;

	@NotNull
	@NotEmpty
    private String signingRegion;

	@NotNull
	@NotEmpty
    private String environment;

    private Long readCapacityUnits = 25L;

    private Long writeCapacityUnits = 25L;

}
