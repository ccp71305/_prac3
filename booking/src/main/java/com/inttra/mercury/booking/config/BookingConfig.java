package com.inttra.mercury.booking.config;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.inttra.mercury.config.ApplicationConfiguration;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class BookingConfig extends ApplicationConfiguration {

	@Valid
	@NotNull
	private DynamoDbConfig dynamoDbConfig;
	
	@Valid
	@NotNull
	private ElasticsearchConfig elasticsearchConfig;
	
	private boolean enableSwaggerUI = false;


	@Valid
    @NotNull
    private TransformerRouterConfig transformerRouterConfig;


	@Valid
    @NotNull
    private TransformerRouterConfig transformerRouterConfig;

}
