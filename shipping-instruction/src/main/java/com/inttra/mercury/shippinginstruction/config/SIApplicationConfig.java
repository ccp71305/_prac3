package com.inttra.mercury.shippinginstruction.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class SIApplicationConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private ESConfiguration siElasticSearch;

    @JsonProperty
    @NotNull
    private ESReindexConfiguration reindexESConfiguration;

    @Valid
    @NotNull
    @JsonProperty
    private DataSourceFactory database = new DataSourceFactory();

    @Valid
    @NotNull
    private DynamoDbConfig dynamoDbConfig;

    @JsonProperty
    @NotNull
    private boolean usePassThrough;

    @JsonProperty
    @NotNull
    private CloudFormationConfig cloudFormationConfig;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    private List<DynamoDbTableCreationCommandConfig> dynamoDbTableConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory inttraDatabase;
}

