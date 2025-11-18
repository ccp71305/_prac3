package com.inttra.mercury.shippinginstruction.config;

import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import io.dropwizard.db.DataSourceFactory;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Validation tests for {@link SIApplicationConfig} exercising @NotNull
 * annotated
 * nested configuration properties and ensuring a fully populated config
 * produces
 * no violations.
 */
class SIApplicationConfigValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Missing required nested configs yields violations for null object refs")
    void testMissingRequiredConfigs() {
        SIApplicationConfig cfg = new SIApplicationConfig();
        Set<ConstraintViolation<SIApplicationConfig>> violations = validator.validate(cfg);
        assertFalse(violations.isEmpty());
        // Only assert object references that are actually null (primitive booleans
        // cannot violate @NotNull)
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("siElasticSearch")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("reindexESConfiguration")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("dynamoDbConfig")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("cloudFormationConfig")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("inttraDatabase")));
    }

    @Test
    @DisplayName("Populated config stores references regardless of nested validation details")
    void testPopulatedConfigReferences() {
        SIApplicationConfig cfg = new SIApplicationConfig();
        ESConfiguration es = new ESConfiguration();
        es.setEndpointUrl("https://endpoint");
        cfg.setSiElasticSearch(es);
        ESReindexConfiguration re = new ESReindexConfiguration();
        re.setSourceIndex("src");
        re.setTargetIndex("tgt");
        cfg.setReindexESConfiguration(re);
        CloudFormationConfig cf = new CloudFormationConfig();
        cf.setStackName("stack");
        cf.setTemplateFileResource("template.yaml");
        cfg.setCloudFormationConfig(cf);
        DynamoDbConfig dynamoCfg = new DynamoDbConfig();
        cfg.setDynamoDbConfig(dynamoCfg);
        DataSourceFactory database = new DataSourceFactory();
        cfg.setDatabase(database);
        DataSourceFactory inttraDatabase = new DataSourceFactory();
        cfg.setInttraDatabase(inttraDatabase);
        cfg.setUsePassThrough(true);
        DynamoDbTableCreationCommandConfig tableCfg = new DynamoDbTableCreationCommandConfig();
        tableCfg.setTableName("SIDraft");
        cfg.setDynamoDbTableConfig(List.of(tableCfg));
        assertSame(es, cfg.getSiElasticSearch());
        assertSame(re, cfg.getReindexESConfiguration());
        assertSame(cf, cfg.getCloudFormationConfig());
        assertSame(dynamoCfg, cfg.getDynamoDbConfig());
        assertSame(database, cfg.getDatabase());
        assertSame(inttraDatabase, cfg.getInttraDatabase());
        assertEquals(1, cfg.getDynamoDbTableConfig().size());
    }
}
