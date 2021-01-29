package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class ESRequestForAccess {
    private Long requestForAccessId;
    private String companyName;
    private String companyAbbrevation;
    private String companySubCorp;
    private String status;
    private String comments;
    private Date statusDate;
    private String dunsNumber;
    private Long verificationCarrierId;
    private String loginName;
    private String password;
    private Date createdDate;
    private String role;
    private String contactWebsite;
    private Integer dsiFlag;
    private Long dsiSponsorId;
    private Long legalAgreementId;
    private String clientHost;
    private Long bulkRegistrationId;
    private Integer accessTypeId;
    private Integer industryId;
    private String globalAccountAssoc;
    private Integer alliancePartnerId;
    private Integer preferredLanguageId;
    private String cuit;
    private String cnpj;
    private String governmentId;
    private Boolean integrate3rdParty;
    private String otherProvider;
    private String externalReferenceId;
    private Long globalCompanyId;

}
