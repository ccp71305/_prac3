package com.inttra.mercury.booking.config;

import com.inttra.mercury.booking.outbound.custom.CustomizationConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.booking.config.BookingEmailConfig;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class BookingConfigTest {

    @Test
    void validationFailsWhenRequiredFieldsAreNull() {
        BookingConfig config = new BookingConfig();
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<BookingConfig>> violations = validator.validate(config);
        assertFalse(violations.isEmpty());
    }

    @Test
    void validationSucceedsWhenAllRequiredFieldsAreValid() {
        BookingConfig config = new BookingConfig();
        BaseDynamoDbConfig dynamoDbConfig = new BaseDynamoDbConfig();
        dynamoDbConfig.setEndpointOverride("http://localhost:8000");
        dynamoDbConfig.setRegion("us-west-2");
        dynamoDbConfig.setEnvironment("test");
        dynamoDbConfig.setReadCapacityUnits(5L);
        dynamoDbConfig.setWriteCapacityUnits(5L);
        config.setDynamoDbConfig(dynamoDbConfig);
        ElasticsearchConfig elasticsearchConfig = new ElasticsearchConfig();
        elasticsearchConfig.setEndpointUrl("http://localhost:9200");
        config.setElasticsearchConfig(elasticsearchConfig);
        config.setS3ArchiveBucket("bucket");
        config.setEmailSenderConfig(mock(BookingEmailConfig.class));
        config.setCustomizationConfig(mock(CustomizationConfig.class));
        config.setInttraRefConfig(Map.of("key", List.of("value")));
        SpotRateConfig spotRateConfig = new SpotRateConfig();
        spotRateConfig.setSpotRatesEnabled("true");
        spotRateConfig.setCarrierScacWithIntegration(Map.of("carrier1", "integration1"));
        spotRateConfig.setConnectTimeout(3000);
        spotRateConfig.setReadTimeout(4000);
        SpotRateCarrierConfig spotRateCarrierConfig = new SpotRateCarrierConfig();
        spotRateCarrierConfig.setAuthToken("authToken");
        spotRateCarrierConfig.setContainerTypesURL("http://example.com/containerTypes");
        spotRateCarrierConfig.setSpotRatesURL("http://example.com/spotRates");
        spotRateCarrierConfig.setTermsAndConditionsUrl("http://example.com/terms");
        spotRateConfig.setIntegrationConfig(Map.of("carrier1", spotRateCarrierConfig));
        config.setSpotRatesConfig(spotRateConfig);
        config.setCargoScreenTrialPeriod("true");
        config.setNonInttraEnabled("true");
        config.setBookingAppIdentity("identity");
        config.setUseSequenceId("true");
        WatermillConfig watermillConfig = new WatermillConfig();
        watermillConfig.setAperakWatermillSQS("aperakQueueUrl");
        config.setWatermillConfig(watermillConfig);
        AppianWayConfig appianWayConfig = new AppianWayConfig();
        appianWayConfig.setDistributorQueueUrl("queueUrl");
        appianWayConfig.setInQueueUrl("inQueueUrl");
        appianWayConfig.setS3WorkSpaceLocation("workspaceLocation");
        appianWayConfig.setTransformerSQSUrl("transformerQueueUrl");
        appianWayConfig.setSnsTopicARN("arn:aws:sns:region:account-id:topic-name");
        config.setAppianWayConfig(appianWayConfig);
        config.setSecurityResources(new SecurityResources());
        
        

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<BookingConfig>> violations = validator.validate(config);
        assertTrue(violations.isEmpty());
    }

    @Test
    void isCargoScreenTrialPeriodReturnsTrueForValidBooleanString() {
        BookingConfig config = new BookingConfig();
        config.setCargoScreenTrialPeriod("true");
        assertTrue(config.isCargoScreenTrialPeriod());
    }

    @Test
    void isCargoScreenTrialPeriodReturnsFalseForInvalidBooleanString() {
        BookingConfig config = new BookingConfig();
        config.setCargoScreenTrialPeriod("invalid");
        assertFalse(config.isCargoScreenTrialPeriod());
    }

    @Test
    void isCargoScreenTrialPeriodReturnsFalseForNullValue() {
        BookingConfig config = new BookingConfig();
        config.setCargoScreenTrialPeriod(null);
        assertFalse(config.isCargoScreenTrialPeriod());
    }

    @Test
    void gettersAndSettersWorkCorrectly() {
        BookingConfig config = new BookingConfig();

        config.setDynamoDbConfig(mock(BaseDynamoDbConfig.class));
        config.setElasticsearchConfig(mock(ElasticsearchConfig.class));
        config.setEnableSwaggerUI(true);
        config.setS3ArchiveBucket("bucket");
        config.setAppianWayConfig(mock(AppianWayConfig.class));
        config.setEmailSenderConfig(mock(BookingEmailConfig.class));
        config.setCustomizationConfig(mock(CustomizationConfig.class));
        config.setInttraRefConfig(Map.of("key", List.of("value")));
        config.setSpotRatesConfig(mock(SpotRateConfig.class));
        config.setCargoScreenTrialPeriod("true");
        config.setNonInttraEnabled("true");
        config.setBookingAppIdentity("identity");
        config.setUseSequenceId("true");
        config.setRemoveNestedEmailTag(true);
        config.setMaxRetries(4);
        config.setMaxDelay(20000);
        config.setBaseDelay(200);
        config.setWatermillConfig(mock(WatermillConfig.class));
        config.setDynamoExceptionMaxRetryCount(5);
        config.setBookingBridgeSQS("sqs");

        assertNotNull(config.getDynamoDbConfig());
        assertNotNull(config.getElasticsearchConfig());
        assertTrue(config.isEnableSwaggerUI());
        assertEquals("bucket", config.getS3ArchiveBucket());
        assertNotNull(config.getAppianWayConfig());
        assertNotNull(config.getEmailSenderConfig());
        assertNotNull(config.getCustomizationConfig());
        assertEquals(Map.of("key", List.of("value")), config.getInttraRefConfig());
        assertNotNull(config.getSpotRatesConfig());
        assertEquals("true", config.getCargoScreenTrialPeriod());
        assertEquals("true", config.getNonInttraEnabled());
        assertEquals("identity", config.getBookingAppIdentity());
        assertEquals("true", config.getUseSequenceId());
        assertTrue(config.isRemoveNestedEmailTag());
        assertEquals(4, config.getMaxRetries());
        assertEquals(20000, config.getMaxDelay());
        assertEquals(200, config.getBaseDelay());
        assertNotNull(config.getWatermillConfig());
        assertEquals(5, config.getDynamoExceptionMaxRetryCount());
        assertEquals("sqs", config.getBookingBridgeSQS());
    }

    @Test
    void toStringReturnsNonNullString() {
        BookingConfig config = new BookingConfig();
        config.setBookingAppIdentity("identity");
        assertNotNull(config.toString());
    }
}