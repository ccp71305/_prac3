package com.inttra.mercury.connections.persistence.model.inttra;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PartnerMapping {

    private String companyId;
    private String partnerCompanyId;
    private int mappingStatus;
    private String serviceIdStr;
    private BigDecimal userId;
    private String hostName;
    private String loginName;
    private String rejectReason;
    private String accountQualification;
    private int statusReasonId;
    private String errorMessageOut;

    private String businessPartnerId;
}
