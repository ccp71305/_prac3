package com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IntegrationProfileFormatAttribute {
    public enum ATTRIBUTES {
        receiverEDIId,
        transactionsPerFile,
        timeLimitInMinutes,
    }
    private Integer integrationProfileFormatAttributeId;
    private String code;
    private String value;
    private String createdBy;
    private String createdDateUtc;
    private String lastModifiedBy;
    private String lastModifiedByDateUtc;
}
