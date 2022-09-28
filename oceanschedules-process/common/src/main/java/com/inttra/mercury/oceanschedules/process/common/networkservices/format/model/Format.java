package com.inttra.mercury.oceanschedules.process.common.networkservices.format.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Format {

    @JsonProperty
    private String id;
    @JsonProperty
    private String code;
    @JsonProperty
    private String format;
    @JsonProperty
    private String directionCode;
    @JsonProperty
    private String envelopeCode;
    @JsonProperty
    private String contextCode;
    @JsonProperty
    private String description;
    @JsonProperty
    private String envelopeVersion;
    @JsonProperty
    private String inttraVersion;
    @JsonProperty
    private Boolean grouped;
    @JsonProperty
    private Boolean active;
    @JsonProperty
    private String createdBy;
    @JsonProperty
    private String createdDateUtc;
    @JsonProperty
    private String lastModifiedBy;
    @JsonProperty
    private String lastModifiedDateUtc;

}
