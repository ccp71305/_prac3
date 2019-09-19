package com.inttra.mercury.booking.config;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.inttra.mercury.booking.outbound.custom.CustomizationConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.email.module.EmailSenderConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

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
	private String s3ArchiveBucket;

	@Valid
    @NotNull
    private AppianWayConfig appianWayConfig;

	@NotNull
	private EmailSenderConfig emailSenderConfig;
	
	@NotNull
	private ContainerTrackingConfig containerEventsConfig;
	
	@NotNull
	private CustomizationConfig customizationConfig;

	@NotNull
	private Map<String, List<String>> inttraRefConfig;

	@NotNull
	private Map<String, List<String>> spotRatesConfig;

	@NotNull
	private String nonInttraEnabled;

	@NotNull
	private String spotRatesEnabled;

	@NotNull
	private String maerskAPIToken;

	@NotNull
	private String useSequenceId;

}
