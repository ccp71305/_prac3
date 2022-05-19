package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConnectionRequest {

    private String carrierId;
    private String userId;
    private String userLoginName;
    private String partnerCompanyId;
    private String existingSharedAlias;
    private String newSharedAlias;
    private String newCompanyAlias;
    private String currentCompanyAlias;
    private String defaultSharedAlias;
    private String nonDefaultSharedAlias;
    private String currentMappingStatus;
    private String sharedAliasOperation;
    private String approvalAction;
    private String businessPartnerId;
    private String rejectReason;
    private String reasonStatusInfoVal;
    private String reasonStatusInfoValStr;
    private String busServiceCheckBox;
    private String reasonStatusDeclinedVal;
    private String reasonStatusDeclinedValStr;
}
