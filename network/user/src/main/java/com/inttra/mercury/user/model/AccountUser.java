package com.inttra.mercury.user.model;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.model.CompareField;
import com.inttra.mercury.audittrail.model.Field;
import com.inttra.mercury.audittrail.service.ComparableObject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;


@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
public class AccountUser extends ComparableObject<AccountUser> {

    private Integer userId;
    private Integer legacyUserId;

    @CompareField(displayName = "First Name")
    private String firstName;
    @CompareField(displayName = "Last Name")
    private String surName;
    @CompareField(displayName = "Middle Name")
    private String middleName;
    @CompareField(displayName = "Primary Phone")
    private String primaryPhone;
    @CompareField(displayName = "Mobile Phone")
    private String mobilePhone;
    @CompareField(displayName = "Fax")
    private String fax;
    @CompareField(displayName = "Email Address")
    private String emailAddress;
    @CompareField(displayName = "Secondary Email Address")
    private String secondaryEmailAddress;
    @CompareField(displayName = "Preferred Language")
    private String preferredLanguage;
    @CompareField(displayName = "Roles")
    private Set<String> roles;
    @CompareField(displayName = "Legacy Roles")
    private Set<String> legacyRoles;
    @CompareField(displayName = "Linked Companies")
    private Set<Integer> linkedCompanies;
    @CompareField(displayName = "Idp Provider")
    private String idpProvider;

    public static AccountUser getComparableUser(User user) {
        return AccountUser.builder()
                .userId(user.getUserId())
                .legacyUserId(user.getLegacyUserId())
                .firstName(user.getFirstName())
                .surName(user.getSurName())
                .middleName(user.getMiddleName())
                .primaryPhone(user.getPrimaryPhone())
                .mobilePhone(user.getMobilePhone())
                .fax(user.getFax())
                .emailAddress(user.getEmailAddress())
                .secondaryEmailAddress(user.getSecondaryEmailAddress())
                .preferredLanguage(user.getPreferredLanguage())
                .roles(user.getRoles())
                .legacyRoles(user.getLegacyRoles())
                .linkedCompanies(user.getLinkedCompanies())
                .idpProvider(user.getIdpProvider())
                .build();
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, AccountUser objectToCompare) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, this, objectToCompare);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, null, this);
    }

    @Override
    public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalAccessException {
        return getAuditTrails(inttraPrincipal, this, null);
    }

    private List<AuditTrail> getAuditTrails(InttraPrincipal inttraPrincipal, AccountUser previousObject, AccountUser newObject) {
        List<Field> diffList = compare(previousObject, newObject, AccountUser.class);
        String entityId = String.valueOf(previousObject != null ? previousObject.getUserId() : newObject.getUserId());
        if(!diffList.isEmpty()) {
            return Collections.singletonList(AuditTrail.builder()
                    .type(AccountUser.class)
                    .displayName("User")
                    .entityId(entityId)
                    .attributeName("User")
                    .previousValue(previousObject == null ? "" : previousObject.toString())
                    .newValue(newObject == null ? "" : newObject.toString())
                    .createdById(String.valueOf(inttraPrincipal.getId()))
                    .createdByName(inttraPrincipal.getName())
                    .createdDate(new Date())
                    .previousEntity(previousObject)
                    .build());
        }
        else {
            return Collections.emptyList();
        }
    }

    @Override
    public String toString() {
        return String.format("User: FirstName: %s , LastName: %s, MiddleName: %s, PrimaryPhone: %s, MobilePhone: %s, Fax: %s," +
                        " EmailAddress: %s, SecondaryEmailAddress: %s, PreferredLanguage: %s, Roles: %s, LegacyRoles: %s, LinkedCompanies: %s, IdpProvider: %s",
                Strings.nullToEmpty(this.firstName), Strings.nullToEmpty(this.surName), Strings.nullToEmpty(this.middleName),
                Strings.nullToEmpty(this.primaryPhone), Strings.nullToEmpty(this.mobilePhone),
                Strings.nullToEmpty(this.fax), Strings.nullToEmpty(this.emailAddress), Strings.nullToEmpty(this.secondaryEmailAddress),
                Strings.nullToEmpty(this.preferredLanguage), Strings.nullToEmpty(getStrValue(this.roles)), Strings.nullToEmpty(getStrValue(this.legacyRoles)),
                Strings.nullToEmpty(getStrValue(this.linkedCompanies)), Strings.nullToEmpty(this.idpProvider));
    }

    public boolean hasProfileChanged(User userFromDB) {
        return !compare(getComparableUser(userFromDB), this, AccountUser.class).isEmpty();
    }

    public boolean hasCloudRolesChanges(User userFromRequest, User userFromDB) {
        Set<String> requestRoles = userFromRequest != null ? userFromRequest.getRoles() : Collections.emptySet();
        Set<String> dbRoles = userFromDB != null ? userFromDB.getRoles() : Collections.emptySet();
        requestRoles = requestRoles != null ? requestRoles : Collections.emptySet();
        dbRoles = dbRoles != null ? dbRoles : Collections.emptySet();
        return !Sets.difference(requestRoles, dbRoles).isEmpty() || !Sets.difference(dbRoles, requestRoles).isEmpty();
    }

    public boolean hasLegacyRolesChanges(User userFromDB) {
        return !Sets.difference(this.legacyRoles, userFromDB.getLegacyRoles()).isEmpty();
    }

    public boolean hasLinkedCompaniesChanges(User userFromRequest,User userFromDB) {
        Set<Integer> linkedCompaniesFromDB = userFromDB.getLinkedCompanies();
        Set<Integer> linkedCompaniesFromRequest = userFromRequest.getLinkedCompanies();
        linkedCompaniesFromDB = linkedCompaniesFromDB != null ? linkedCompaniesFromDB : Collections.emptySet();
        linkedCompaniesFromRequest = linkedCompaniesFromRequest != null ? linkedCompaniesFromRequest : Collections.emptySet();
        if(linkedCompaniesFromRequest.size() != linkedCompaniesFromDB.size()) {
            return true;
        }
        return !Sets.difference(linkedCompaniesFromRequest, linkedCompaniesFromDB).isEmpty() ||
        !Sets.difference(this.linkedCompanies, userFromDB.getLinkedCompanies()).isEmpty();
    }


}
