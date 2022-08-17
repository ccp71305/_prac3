package com.inttra.mercury.visibility.common.networkservices.integrationprofile.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

/**
 * Integration Profile Object
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class IntegrationProfile {
    private int integrationProfileId;
    private int networkParticipantId;
    private String name;
    private String integrationProtocolCode;
    private List<IntegrationProfileAttribute> integrationProfileAttributes;
    private String status;
    private String createdBy;
    private String createdDateUtc;
    private String lastModifiedBy;
    private String lastModifiedByDateUtc;

    @JsonIgnore
    public String getEDIId() {
        if(this.integrationProfileAttributes != null) {
            return this.integrationProfileAttributes.stream().filter(ipAtt -> "ediId".equalsIgnoreCase(ipAtt.getCode()))
                    .filter(Objects::nonNull)
                    .map(IntegrationProfileAttribute::getValue).findFirst().orElse("");
        }
        return "";
    }

    @JsonIgnore
    public String getMFTId() {
        if(this.integrationProfileAttributes != null) {
            return this.integrationProfileAttributes.stream().filter(ipAtt -> "mftId".equalsIgnoreCase(ipAtt.getCode()))
                    .filter(Objects::nonNull)
                    .map(IntegrationProfileAttribute::getValue).findFirst().orElse("");
        }
        return "";
    }

}
