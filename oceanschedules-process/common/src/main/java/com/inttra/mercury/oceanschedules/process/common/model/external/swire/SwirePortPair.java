package com.inttra.mercury.oceanschedules.process.common.model.external.swire;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SwirePortPair {
    @JsonProperty("schedule_type")
    private String scheduleType;
    private String pod;
    @JsonProperty("vessel_code")
    private String vesselCode;
    @JsonProperty("service_name")
    private String serviceName;
    @JsonProperty("vessel_imo")
    private String vesselImo;
    private String bound;
    @JsonProperty("voyage_number")
    private String voyageNumber;
    @JsonProperty("vessel_owner_type")
    private String vesselOwnerType;
    private String pol;
    @JsonProperty("vessel_name")
    private String vesselName;
    @JsonProperty("pol_name")
    private String polName;
    @JsonProperty("pod_name")
    private String podName;
    private String eta;
    private String etd;
    @JsonProperty("service_code")
    private String serviceCode;
    @JsonProperty("pol_terminal")
    private String polTerminal;
    @JsonProperty("pol_terminal_name")
    private String polTerminalName;
    @JsonProperty("vessel_operator_name")
    private String vesselOperatorName;
    @JsonProperty("pod_terminal")
    private String podTerminal;
    @JsonProperty("pod_terminal_name")
    private String podTerminalName;
    @JsonProperty("vessel_operator")
    private String vesselOperator;
    private String polCountry;
    private String podCountry;
    @JsonProperty("pol_arrdock")
    private String polArrdock;
    @JsonProperty("pod_dep_dock")
    private String podDepDock;
}