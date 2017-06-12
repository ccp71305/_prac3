package com.inttra.mercury.authentication;

import lombok.Builder;
import lombok.Data;

import java.security.Principal;
import java.util.List;

@Data
@Builder
public class User implements Principal {

    private Integer userId;
    private String firstName;
    private String surName;
    private String companyName;
    private Integer companyId;
    private String loginName;
    private String activityId;
    private Boolean newUser;
    private Boolean checkLegalAgreement;
    private String lastAccess;
    private List<String> roles;

    @Override
    public String getName() {
        return loginName;
    }

}
