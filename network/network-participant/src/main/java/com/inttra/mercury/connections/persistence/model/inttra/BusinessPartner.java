package com.inttra.mercury.connections.persistence.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BusinessPartner {
    private Long businessPartnerId;
    private Integer companyId;
    private Integer partnerCompanyId;
    private Integer active;
    private Long createdById;
    private Date createdDate;
    private Long modifiedById;
    private Date modifiedDate;
    private Integer businessPartnerTypeId;
    private Integer mappingStatusId;
    private Date mappedDate;
    private String rejectReason;
    private String accountQualification;
}
