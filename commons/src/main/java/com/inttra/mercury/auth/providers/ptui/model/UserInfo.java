package com.inttra.mercury.auth.providers.ptui.model;

import lombok.Data;

/**
 * WARN: do not change field name, name is associated with json field
 */
@Data
public class UserInfo {
    private Integer userId;
    private String firstName;
    private String surName;
    private String activityId;
    private String companyName;
    private Integer companyId;
    private Boolean newUser;
    private Boolean checkLegalAgreement;
    private Object companyAddress; // TODO: not used for now
    private String loginName;
    private String lastAccess;

}