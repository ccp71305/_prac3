package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.configurationservice.config.UIServiceConfig;
import com.inttra.mercury.connections.model.ConnectionNotificationServiceConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.excel.config.ExcelConfiguration;
import com.inttra.mercury.geography.config.CustomLocationCacheConfig;
import com.inttra.mercury.manage.geography.model.GeographyManagementConfig;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.externalservice.module.ExternalServiceConfiguration;
import io.dropwizard.db.DataSourceFactory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

public class NetworkServicesConfig extends ApplicationConfiguration
        implements DatabaseAppConfig {

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory database;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory readOnlyDatabase;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory xlogDatabase;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory inttraDatabase;

    private DynamoDbConfig dynamoDbConfig;

    @JsonProperty("subscriptionConfig")
    private SubscriptionConfig subscriptionConfig;
    
    @JsonProperty("customLocationCacheConfig")
    private CustomLocationCacheConfig customLocationCacheConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    private ServiceDefinition rpsServiceDefinition;

    @Valid
    @NotNull
    @Getter
    @Setter
    private CompanyCreationConfig companyCreationConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    private ConnectionNotificationServiceConfig connectionNotificationServiceConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    private ExcelConfiguration excelConfiguration;

    @Valid
    @NotNull
    @Getter
    @Setter
    private GeographyManagementConfig geographyManagementConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    private UIServiceConfig uiServiceConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    @JsonProperty("external-service")
    private ExternalServiceConfiguration externalService;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("subscriptionConfig")
    public SubscriptionConfig getSubscriptionConfig() {
        return subscriptionConfig;
    }

    public void setSubscriptionConfig(SubscriptionConfig config) {
        this.subscriptionConfig = config;
    }

    public DynamoDbConfig getDynamoDbConfig() {
        return this.dynamoDbConfig;
    }
    
    @JsonProperty("customLocationCacheConfig")
    public CustomLocationCacheConfig getCustomLocationCacheConfig() {
        return customLocationCacheConfig;
    }
    
    public void setCustomLocationCacheConfig(CustomLocationCacheConfig config) {
        this.customLocationCacheConfig = config;
    }
}
