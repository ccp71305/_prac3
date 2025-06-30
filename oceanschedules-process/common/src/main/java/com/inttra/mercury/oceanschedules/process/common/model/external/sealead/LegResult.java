package com.inttra.mercury.oceanschedules.process.common.model.external.sealead;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class LegResult {
    @JsonProperty("__metadata")
    private LegMetadata metadata;
    @JsonProperty("Arrivalcityname")
    private String arrivalcityname;
    @JsonProperty("Arrivalcountry")
    private String arrivalCountry;
    @JsonProperty("Arrivaldate")
    private String arrivalDate;
    @JsonProperty("Arrivalterminal")
    private String arrivalTerminal;
    @JsonProperty("Arrivalunloc")
    private String arrivalunloc;
    @JsonProperty("Departurecityname")
    private String departurecityname;
    @JsonProperty("Departurecountry")
    private String departureCountry;
    @JsonProperty("Departuredate")
    private String departureDate;
    @JsonProperty("Departureterminal")
    private String departureTerminal;
    @JsonProperty("Departureunloc")
    private String departureunloc;
    @JsonProperty("Sequence")
    private Integer sequence;
    @JsonProperty("Servicename")
    private String serviceName;
    @JsonProperty("Voyagenumber")
    private String voyageNumber;
    @JsonProperty("Imonumber")
    private String imoNumber;
    @JsonProperty("Vesselname")
    private String vesselName;
    @JsonProperty("Zkey")
    private String zKey;
}
