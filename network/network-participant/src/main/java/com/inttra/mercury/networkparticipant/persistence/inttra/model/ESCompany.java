package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ESCompany {
    private Long inttraCompanyId;
    private String companyFunction;
    private String companyName;
    private Long parentId;
    private String scac;
    private Long carrierId;
    private Date creationDate;
    private Date statusDate;
    private Date deleteDate;
    private String legacyStatus;
    private Long tenderAdminUserId;
    private String duns;
    private Long globalId;
    private String cuit;
    private String cnpj;
    private String governmentId;
}
