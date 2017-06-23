package com.inttra.mercury.authentication;

import lombok.Builder;
import lombok.Data;

import java.security.Principal;
import java.util.List;
import java.util.Set;

@Data
@Builder
public class User implements Principal {

    private Integer userId;
    private String firstName;
    private String surName;
    private String companyName;
    private Integer companyId;
    private String loginName;
    private String primaryPhone;
    private String emailAddress;
    private String activityId;
    private Boolean newUser;
    private Boolean checkLegalAgreement;
    private String lastAccess;
    private Set<String> roles;

    @Override
    public String getName() {
        return loginName;
    }

}
