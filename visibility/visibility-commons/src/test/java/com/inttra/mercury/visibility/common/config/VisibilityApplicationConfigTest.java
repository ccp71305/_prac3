package com.inttra.mercury.visibility.common.config;

import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisibilityApplicationConfigTest {

    @Spy
    VisibilityApplicationConfig visibilityApplicationConfig;

    @Test
    void setDynamoDbConfig() {
        visibilityApplicationConfig.setDynamoDbConfig(null);
        assertNull(visibilityApplicationConfig.getDynamoDbConfig());
        visibilityApplicationConfig.setDynamoDbConfig(new DynamoDbConfig());
        assertNotNull(visibilityApplicationConfig.getDynamoDbConfig());
    }

    @Test
    void setEventLoggingConfig() {
        visibilityApplicationConfig.setEventLoggingConfig(null);
        assertNull(visibilityApplicationConfig.getEventLoggingConfig());
        visibilityApplicationConfig.setEventLoggingConfig(new EventLoggingConfig());
        assertNotNull(visibilityApplicationConfig.getEventLoggingConfig());
    }

    @Test
    void setEsConfiguration() {
        visibilityApplicationConfig.setEsConfiguration(null);
        assertNull(visibilityApplicationConfig.getEsConfiguration());
        visibilityApplicationConfig.setEsConfiguration(new ESConfiguration());
        assertNotNull(visibilityApplicationConfig.getEsConfiguration());
    }

    @Test
    void getTableConfig(){
        assertThrows(NullPointerException.class, () -> visibilityApplicationConfig.getTableConfig(null));
        DynamoDbTableCreationCommandConfig tableConfig = new DynamoDbTableCreationCommandConfig();
        tableConfig.setTableName("test");
        when(visibilityApplicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(List.of(tableConfig));
        assertEquals(tableConfig, visibilityApplicationConfig.getTableConfig("test"));
        assertNull(visibilityApplicationConfig.getTableConfig("123"));
    }
}