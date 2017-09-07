package com.inttra.mercury.auth.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.security.Principal;
import java.util.Set;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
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
    private String sessionId;
    private String lastAccess;
    private Set<String> roles;

    public User(Integer userId, String firstName, String surName, String companyName, Integer companyId,
                String loginName, String primaryPhone, String emailAddress, String activityId, Boolean newUser,
                Boolean checkLegalAgreement, String sessionId, String lastAccess, Set<String> roles) {
        this.userId = userId;
        this.firstName = firstName;
        this.surName = surName;
        this.companyName = companyName;
        this.companyId = companyId;
        this.loginName = loginName;
        this.primaryPhone = primaryPhone;
        this.emailAddress = emailAddress;
        this.activityId = activityId;
        this.newUser = newUser;
        this.checkLegalAgreement = checkLegalAgreement;
        this.sessionId = sessionId;
        this.lastAccess = lastAccess;
        this.roles = roles;
    }

    public User() {
    }

    /**
     * Returns the name of this principal.
     *
     * @return the name of this principal.
     */
    @Override
    public String getName() {
        return null;
    }
}
