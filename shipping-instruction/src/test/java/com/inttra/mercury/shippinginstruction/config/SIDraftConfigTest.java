package com.inttra.mercury.shippinginstruction.config;

import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link SIDraftConfig} covering basic getters/setters.
 */
class SIDraftConfigTest {

    @Test
    @DisplayName("Setting DynamoDbConfig and table list should be retrievable")
    void testSettersAndGetters() {
        SIDraftConfig cfg = new SIDraftConfig();
        DynamoDbConfig dynamoCfg = new DynamoDbConfig();
        cfg.setDynamoDbConfig(dynamoCfg);
        DynamoDbTableCreationCommandConfig tableCfg = new DynamoDbTableCreationCommandConfig();
        tableCfg.setTableName("SIDraft");
        cfg.setDynamoDbTableConfig(List.of(tableCfg));
        assertSame(dynamoCfg, cfg.getDynamoDbConfig());
        assertEquals(1, cfg.getDynamoDbTableConfig().size());
        assertEquals("SIDraft", cfg.getDynamoDbTableConfig().get(0).getTableName());
    }

    @Test
    @DisplayName("Null table list remains null")
    void testNullTableList() {
        SIDraftConfig cfg = new SIDraftConfig();
        assertNull(cfg.getDynamoDbTableConfig());
    }
}
