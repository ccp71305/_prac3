package com.inttra.mercury.auth.providers.ptui.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDetails {
    private String dbUpdateDate;
    private CompanyAddress companyAddress;
    private String countryName;
    private String legalAgreementId;
    private String sessionTimeOut;
    private String lastAccessedDate;
    private String cityName;
    private String primaryPhone;
    private String emailAddress;
    private String surName;
    private Boolean checkLegalAgreement;
    private String companyName;
    private String activityId;
    private String username;
    private Integer userId;
    private Integer currentUserId;
    private String sessionKey;
    private Integer companyId;
    private String firstName;
    private Object oboInfo;
    private String loginName;
    private UserAccess userAccess;
    private Boolean isNewUser;
}
