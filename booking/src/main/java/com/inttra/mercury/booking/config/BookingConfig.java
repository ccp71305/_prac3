package com.inttra.mercury.booking.config;

import com.inttra.mercury.booking.outbound.custom.CustomizationConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.email.module.EmailSenderConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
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
    private CustomizationConfig customizationConfig;

    @NotNull
    private Map<String, List<String>> inttraRefConfig;

    @NotNull
    private SpotRateConfig spotRatesConfig;

    @NotNull
    private String cargoScreenTrialPeriod;

    @NotNull
    private String nonInttraEnabled;
    
    @NotNull
    private String bookingAppIdentity;

    @NotNull
    private String useSequenceId;

    public boolean isCargoScreenTrialPeriod() {
        try {
            return Boolean.valueOf(this.cargoScreenTrialPeriod);
        } catch (Exception ex) {
            return false;
        }
    }
    
    private boolean removeNestedEmailTag = false;
    
    @Max(5)
    private int maxRetries =3; 
    
    private int maxDelay = 10000; 
    
    private int baseDelay = 100;

    @Valid
    @NotNull
    private WatermillConfig watermillConfig;

    private int dynamoExceptionMaxRetryCount;

    private String bookingBridgeSQS;
}
