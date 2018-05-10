package com.inttra.mercury.auth.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.util.CollectionSupport;

import lombok.Builder;
import lombok.Data;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@Data
@Builder
public class User extends InttraPrincipal {

    private Integer userId;
    private String firstName;
    private String surName;
    private String companyName;
    private Integer networkParticipantId;
    private Integer companyId;
    private String loginName;
    private String primaryPhone;
    private String emailAddress;
    private String secondaryEmailAddress;
    private String taxId;
    private String vatId;
    private Address address;
    private Set<String> entitlements;
    private Set<String> roles;
    private int lastLegalAgreementId;

    public User() {
    }

    public User(Integer userId, String firstName, String surName, String companyName, Integer networkParticipantId, Integer companyId, String loginName, String primaryPhone, String emailAddress, String secondaryEmailAddress, String taxId, String vatId, Address address, Set<String> entitlements, Set<String> roles, int lastLegalAgreementId) {
        this.userId = userId;
        this.firstName = firstName;
        this.surName = surName;
        this.companyName = companyName;
        this.networkParticipantId = networkParticipantId;
        this.companyId = companyId;
        this.loginName = loginName;
        this.primaryPhone = primaryPhone;
        this.emailAddress = emailAddress;
        this.secondaryEmailAddress = secondaryEmailAddress;
        this.taxId = taxId;
        this.vatId = vatId;
        this.address = address;
        this.entitlements = entitlements;
        this.roles = roles;
        this.lastLegalAgreementId = lastLegalAgreementId;
    }

    /**
     * Returns the name of this principal.
     *
     * @return the name of this principal.
     */
    @Override
    @JsonIgnore
    public String getName() {
        return loginName;
    }
    
    @Override
    public String calcFullName() {
    	return String.join(" ",  CollectionSupport.list(firstName, surName));
    }
}
