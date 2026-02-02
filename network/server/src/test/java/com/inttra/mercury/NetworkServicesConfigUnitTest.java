package com.inttra.mercury;

import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.configurationservice.config.UIServiceConfig;
import com.inttra.mercury.connections.model.ConnectionNotificationServiceConfig;
import com.inttra.mercury.excel.config.ExcelConfiguration;
import com.inttra.mercury.externalservice.module.ExternalServiceConfiguration;
import com.inttra.mercury.geography.config.CustomLocationCacheConfig;
import com.inttra.mercury.manage.geography.model.GeographyManagementConfig;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import io.dropwizard.db.DataSourceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

@ExtendWith(MockitoExtension.class)
@DisplayName("NetworkServicesConfig - Unit Tests")
class NetworkServicesConfigUnitTest {

    private NetworkServicesConfig config;

    @Mock
    private DataSourceFactory mockDataSourceFactory;

    @Mock
    private DataSourceFactory mockReadOnlyDatabase;

    @Mock
    private DataSourceFactory mockXlogDatabase;

    @Mock
    private DataSourceFactory mockInttraDatabase;

    @Mock
    private BaseDynamoDbConfig mockDynamoDbConfig;

    @Mock
    private SubscriptionConfig mockSubscriptionConfig;

    @Mock
    private CustomLocationCacheConfig mockCustomLocationCacheConfig;

    @Mock
    private ServiceDefinition mockServiceDefinition;

    @Mock
    private CompanyCreationConfig mockCompanyCreationConfig;

    @Mock
    private ConnectionNotificationServiceConfig mockConnectionNotificationServiceConfig;

    @Mock
    private ExcelConfiguration mockExcelConfiguration;

    @Mock
    private GeographyManagementConfig mockGeographyManagementConfig;

    @Mock
    private UIServiceConfig mockUiServiceConfig;

    @Mock
    private ExternalServiceConfiguration mockExternalServiceConfiguration;

    @BeforeEach
    void setUp() {
        config = new NetworkServicesConfig();
    }

    @Test
    @DisplayName("constructor - should create instance")
    void constructor_shouldCreateInstance() {
        assertNotNull(config);
    }

    @Test
    @DisplayName("setDatabase and getDatabase - should set and get database")
    void setDatabaseAndGetDatabase_shouldSetAndGetDatabase() {
        config.setDatabase(mockDataSourceFactory);
        assertSame(mockDataSourceFactory, config.getDatabase());
    }

    @Test
    @DisplayName("setReadOnlyDatabase and getReadOnlyDatabase - should set and get readOnlyDatabase")
    void setReadOnlyDatabaseAndGetReadOnlyDatabase_shouldSetAndGetReadOnlyDatabase() {
        config.setReadOnlyDatabase(mockReadOnlyDatabase);
        assertSame(mockReadOnlyDatabase, config.getReadOnlyDatabase());
    }

    @Test
    @DisplayName("setXlogDatabase and getXlogDatabase - should set and get xlogDatabase")
    void setXlogDatabaseAndGetXlogDatabase_shouldSetAndGetXlogDatabase() {
        config.setXlogDatabase(mockXlogDatabase);
        assertSame(mockXlogDatabase, config.getXlogDatabase());
    }

    @Test
    @DisplayName("setInttraDatabase and getInttraDatabase - should set and get inttraDatabase")
    void setIntraDatabaseAndGetInttraDatabase_shouldSetAndGetInttraDatabase() {
        config.setInttraDatabase(mockInttraDatabase);
        assertSame(mockInttraDatabase, config.getInttraDatabase());
    }

    @Test
    @DisplayName("setDynamoDbConfig and getDynamoDbConfig - should set and get dynamoDbConfig")
    void setDynamoDbConfigAndGetDynamoDbConfig_shouldSetAndGetDynamoDbConfig() {
        config.setDynamoDbConfig(mockDynamoDbConfig);
        assertSame(mockDynamoDbConfig, config.getDynamoDbConfig());
    }

    @Test
    @DisplayName("setSubscriptionConfig and getSubscriptionConfig - should set and get subscriptionConfig")
    void setSubscriptionConfigAndGetSubscriptionConfig_shouldSetAndGetSubscriptionConfig() {
        config.setSubscriptionConfig(mockSubscriptionConfig);
        assertSame(mockSubscriptionConfig, config.getSubscriptionConfig());
    }

    @Test
    @DisplayName("setCustomLocationCacheConfig and getCustomLocationCacheConfig - should set and get customLocationCacheConfig")
    void setCustomLocationCacheConfigAndGetCustomLocationCacheConfig_shouldSetAndGetCustomLocationCacheConfig() {
        config.setCustomLocationCacheConfig(mockCustomLocationCacheConfig);
        assertSame(mockCustomLocationCacheConfig, config.getCustomLocationCacheConfig());
    }

    @Test
    @DisplayName("setRpsServiceDefinition and getRpsServiceDefinition - should set and get rpsServiceDefinition")
    void setRpsServiceDefinitionAndGetRpsServiceDefinition_shouldSetAndGetRpsServiceDefinition() {
        config.setRpsServiceDefinition(mockServiceDefinition);
        assertSame(mockServiceDefinition, config.getRpsServiceDefinition());
    }

    @Test
    @DisplayName("setCompanyCreationConfig and getCompanyCreationConfig - should set and get companyCreationConfig")
    void setCompanyCreationConfigAndGetCompanyCreationConfig_shouldSetAndGetCompanyCreationConfig() {
        config.setCompanyCreationConfig(mockCompanyCreationConfig);
        assertSame(mockCompanyCreationConfig, config.getCompanyCreationConfig());
    }

    @Test
    @DisplayName("setConnectionNotificationServiceConfig and getConnectionNotificationServiceConfig - should set and get connectionNotificationServiceConfig")
    void setConnectionNotificationServiceConfigAndGetConnectionNotificationServiceConfig_shouldSetAndGetConnectionNotificationServiceConfig() {
        config.setConnectionNotificationServiceConfig(mockConnectionNotificationServiceConfig);
        assertSame(mockConnectionNotificationServiceConfig, config.getConnectionNotificationServiceConfig());
    }

    @Test
    @DisplayName("setExcelConfiguration and getExcelConfiguration - should set and get excelConfiguration")
    void setExcelConfigurationAndGetExcelConfiguration_shouldSetAndGetExcelConfiguration() {
        config.setExcelConfiguration(mockExcelConfiguration);
        assertSame(mockExcelConfiguration, config.getExcelConfiguration());
    }

    @Test
    @DisplayName("setGeographyManagementConfig and getGeographyManagementConfig - should set and get geographyManagementConfig")
    void setGeographyManagementConfigAndGetGeographyManagementConfig_shouldSetAndGetGeographyManagementConfig() {
        config.setGeographyManagementConfig(mockGeographyManagementConfig);
        assertSame(mockGeographyManagementConfig, config.getGeographyManagementConfig());
    }

    @Test
    @DisplayName("setUiServiceConfig and getUiServiceConfig - should set and get uiServiceConfig")
    void setUiServiceConfigAndGetUiServiceConfig_shouldSetAndGetUiServiceConfig() {
        config.setUiServiceConfig(mockUiServiceConfig);
        assertSame(mockUiServiceConfig, config.getUiServiceConfig());
    }

    @Test
    @DisplayName("setExternalService and getExternalService - should set and get externalService")
    void setExternalServiceAndGetExternalService_shouldSetAndGetExternalService() {
        config.setExternalService(mockExternalServiceConfiguration);
        assertSame(mockExternalServiceConfiguration, config.getExternalService());
    }

    @Test
    @DisplayName("setDataSourceFactory and getDataSourceFactory - should set and get via JsonProperty alias")
    void setDataSourceFactoryAndGetDataSourceFactory_shouldSetAndGetViaJsonPropertyAlias() {
        config.setDataSourceFactory(mockDataSourceFactory);
        assertSame(mockDataSourceFactory, config.getDataSourceFactory());
        assertSame(mockDataSourceFactory, config.getDatabase());
    }

    @Test
    @DisplayName("getDataSourceFactory - should return same as getDatabase")
    void getDataSourceFactory_shouldReturnSameAsGetDatabase() {
        config.setDatabase(mockDataSourceFactory);
        assertSame(config.getDatabase(), config.getDataSourceFactory());
    }
}
