package com.inttra.mercury.txtracking.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;

@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class TxTrackingConfig extends ApplicationConfiguration {

    @Valid
    @JsonProperty("txTrackingElasticSearch")
    private TxTrackingESConfiguration txTrackingElasticSearch;
    @JsonProperty("reprocessConfig")
    private ReprocessConfig reprocessConfig;
    @JsonProperty("txReportConfig")
    private TxReportConfig txReportConfig;
    @JsonProperty("workSpaceConfig")
    private WorkspaceConfig workSpaceConfig;

    @JsonProperty("txReportConfig")
    public TxReportConfig getTxReportConfig() {
        return txReportConfig;
    }

    @JsonProperty("WorkSpaceConfig")
    public WorkspaceConfig gets3WorkspaceConfig() {
        return workSpaceConfig;
    }

    @JsonProperty("txReportConfig")
    public void setTxReportConfig(TxReportConfig config) {
        this.txReportConfig = config;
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

}