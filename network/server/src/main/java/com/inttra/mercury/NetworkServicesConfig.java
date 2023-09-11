package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.connections.model.ConnectionNotificationServiceConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.excel.config.ExcelConfiguration;
import com.inttra.mercury.geography.config.CustomLocationCacheConfig;
import com.inttra.mercury.manage.geography.model.GeographyManagementConfig;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.txtracking.config.ReprocessConfig;
import com.inttra.mercury.txtracking.config.TxReportConfig;
import com.inttra.mercury.txtracking.config.TxTrackingESConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class NetworkServicesConfig extends ApplicationConfiguration
        implements DatabaseAppConfig, ElasticSearchServiceConfig {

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


    @Valid
    //@NotNull <-- Commented until all environments are setup.
    @JsonProperty("txTrackingElasticSearch")
    private TxTrackingESConfiguration txTrackingElasticSearch;
    @JsonProperty("reprocessConfig")
    private ReprocessConfig reprocessConfig;

    @JsonProperty("txReportConfig")
    private TxReportConfig txReportConfig;

    @JsonProperty("txReportConfig")
    public TxReportConfig getTxReportConfig() {
        return txReportConfig;
    }

    @JsonProperty("txReportConfig")
    public void setTxReportConfig(TxReportConfig config) {
        this.txReportConfig = config;
    }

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

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("reprocessConfig")
    public ReprocessConfig getReprocessConfig() {
        return reprocessConfig;
    }

    public void setReprocessConfig(ReprocessConfig config) {
        this.reprocessConfig = config;
    }

    @JsonProperty("txTrackingElasticSearch")
    public TxTrackingESConfiguration getTxTrackingElasticSearch() {
        return txTrackingElasticSearch;
    }

    public void setTxTrackingElasticSearch(TxTrackingESConfiguration config) {
        this.txTrackingElasticSearch = config;
    }

    @JsonProperty("subscriptionConfig")
    public SubscriptionConfig getSubscriptionConfig() {
        return subscriptionConfig;
    }

    public void setSubscriptionConfig(SubscriptionConfig config) {
        this.subscriptionConfig = config;
    }

    public String getEndpointUrl() {
        return getTxTrackingElasticSearch().getEndpointUrl();
    }

    public String getRegion() {
        return getTxTrackingElasticSearch().getRegion();
    }

    public String getService() {
        return getTxTrackingElasticSearch().getService();
    }

    public String getUsername() {
        return getTxTrackingElasticSearch().getUsername();
    }

    public String getPassword() {
        return getTxTrackingElasticSearch().getPassword();
    }

    public int getConnTimeoutMillis() {
        return getTxTrackingElasticSearch().getConnTimeoutMillis();
    }

    public int getReadTimeoutMillis() {
        return getTxTrackingElasticSearch().getReadTimeoutMillis();
    }

    public DynamoDbConfig getDynamoDbConfig() {
        return this.dynamoDbConfig;
    }

    public int getMaxRetries() {
	return getTxTrackingElasticSearch().getMaxRetries();
    }
    
    @JsonProperty("customLocationCacheConfig")
    public CustomLocationCacheConfig getCustomLocationCacheConfig() {
        return customLocationCacheConfig;
    }
    
    public void setCustomLocationCacheConfig(CustomLocationCacheConfig config) {
        this.customLocationCacheConfig = config;
    }
}
