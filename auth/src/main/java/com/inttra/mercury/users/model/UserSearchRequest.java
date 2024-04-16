package com.inttra.mercury.users.model;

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
    public Boolean isChildIncluded;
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

    // used for all related companyIds
    private List<Integer> childrenCompanyIds;

}
