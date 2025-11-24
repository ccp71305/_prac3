package com.inttra.mercury.shippinginstruction.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Basic tests for {@link DynamoSIDraftTableCommand} ensuring safe no-op
 * behavior when table config list is null.
 */
class DynamoSIDraftTableCommandTest {

    @Test
    @DisplayName("Run should complete without exception when table config list is null")
    void testRunWithNullTableList() {
        SIApplicationConfig appCfg = new SIApplicationConfig();
        // Leave dynamoDbTableConfig null to exercise early return path
        DynamoSIDraftTableCommand cmd = new DynamoSIDraftTableCommand();
        assertDoesNotThrow(() -> cmd.run(null, null, appCfg));
    }
}
