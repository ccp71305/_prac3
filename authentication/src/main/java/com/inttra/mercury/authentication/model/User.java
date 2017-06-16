package com.inttra.mercury.authentication.model;

import lombok.Builder;
import lombok.Data;

import java.security.Principal;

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

    @Override
    public String getName() {
        return loginName;
    }

}
