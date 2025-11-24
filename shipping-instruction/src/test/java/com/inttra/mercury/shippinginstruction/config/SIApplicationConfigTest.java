package com.inttra.mercury.shippinginstruction.config;

import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import io.dropwizard.db.DataSourceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SIApplicationConfig} focusing on simple POJO aspects (no
 * full validation of DataSourceFactory constraints).
 */
class SIApplicationConfigTest {

    @Test
    @DisplayName("All required nested config objects can be set and retrieved")
    void testNestedConfigs() {
        SIApplicationConfig appCfg = new SIApplicationConfig();
        ESConfiguration es = new ESConfiguration();
        es.setEndpointUrl("https://endpoint");
        appCfg.setSiElasticSearch(es);
        ESReindexConfiguration re = new ESReindexConfiguration();
        re.setSourceIndex("src");
        re.setTargetIndex("tgt");
        appCfg.setReindexESConfiguration(re);
        CloudFormationConfig cf = new CloudFormationConfig();
        cf.setStackName("stack");
        cf.setTemplateFileResource("template.yaml");
        appCfg.setCloudFormationConfig(cf);
        DynamoDbConfig dynamoCfg = new DynamoDbConfig();
        appCfg.setDynamoDbConfig(dynamoCfg);
        DataSourceFactory primaryDb = new DataSourceFactory();
        appCfg.setDatabase(primaryDb);
        DataSourceFactory inttraDb = new DataSourceFactory();
        appCfg.setInttraDatabase(inttraDb);
        appCfg.setUsePassThrough(true);
        DynamoDbTableCreationCommandConfig tableCfg = new DynamoDbTableCreationCommandConfig();
        tableCfg.setTableName("SIDraft");
        appCfg.setDynamoDbTableConfig(List.of(tableCfg));
        assertSame(es, appCfg.getSiElasticSearch());
        assertSame(re, appCfg.getReindexESConfiguration());
        assertSame(cf, appCfg.getCloudFormationConfig());
        assertSame(dynamoCfg, appCfg.getDynamoDbConfig());
        assertSame(primaryDb, appCfg.getDatabase());
        assertSame(inttraDb, appCfg.getInttraDatabase());
        assertTrue(appCfg.isUsePassThrough());
        assertEquals(1, appCfg.getDynamoDbTableConfig().size());
    }

    @Test
    @DisplayName("Getter and setter for database JSON property mapping works")
    void testDatabaseJsonPropertyMapping() {
        SIApplicationConfig appCfg = new SIApplicationConfig();
        DataSourceFactory ds = new DataSourceFactory();
        appCfg.setDatabase(ds);
        assertSame(ds, appCfg.getDatabase());
    }
}
