package com.inttra.mercury.user.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSearchRequest {

    public Integer userId;
    public Integer companyId;
    public Integer globalId;
    public String loginName;
    private String firstName;
    private String surName;
    private String middleName;
    private String emailAddress;
    private String status;
    private String ofacStatus;
    private Integer daysSinceLastLogin;
    private Boolean legacyUser;
    private Integer offset;
    private boolean exactMatch = false; // default is false

    // used for all related companyIds
    private List<Integer> inttraCompanyIdList;

}