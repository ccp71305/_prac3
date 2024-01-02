package com.inttra.mercury.integrationprofile.model;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Integration Profile Object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IntegrationProfile {

    private int integrationProfileId;

    private int networkParticipantId;

    private String name;

    private String integrationProtocolCode;

    private List<IntegrationProfileAttribute> integrationProfileAttributes;

    private String status;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedByDateUtc;

    @JsonIgnore
    private Long version;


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

    @JsonIgnore
    public static IntegrationProfileBuilder buildWithAttribute(@NotEmpty String attributeCode, @NotEmpty String attributeValue) {
        return IntegrationProfile.builder().integrationProfileAttributes(Collections.singletonList(IntegrationProfileAttribute.builder()
                .code(attributeCode)
                .value(attributeValue)
                .build()));
    }

}
