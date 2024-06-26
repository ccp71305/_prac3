package com.inttra.mercury.users.providers.ptui.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.persistence.PTUIUserDao;
import com.inttra.mercury.users.providers.ptui.utils.MD5Util;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class PTUIUserService {

    public static final String LEGACY_USER_STATUS_ACTIVE = "ACT";
    public static final String LEGACY_USER_STATUS_SUSPENDED = "SUS";
    public static final String LEGACY_USER_STATUS_LOCKED_OUT = "LKD";
    public static final String LEGACY_USER_STATUS_DELETED = "DEL";
    public static final String USER_STATUS_ACTIVE = "ACTIVE";
    public static final String USER_STATUS_LOCKED_OUT = "LOCKED_OUT";
    public static final String USER_STATUS_SUSPENDED = "SUSPENDED";
    public static final String USER_STATUS_DELETED = "DELETED";
    public static final String INTTRA_IDPPROVIDER = "INTTRA";

    public static final Set<String> DEFAULT_LEGACY_ENTITLEMENTSET = new HashSet<>(Arrays.asList("OceanSchedule", "Network", "Booking"));

    private final PTUIUserDao ptuiUserDao;
    private final TemplateEngine templateEngine;
    private final MD5Util md5Util;
    private final EntitlementsService entitlementsService;

    public static final String WEB_CHANNEL = "WEB";
    public static final String USER_PRINCIPAL_TYPE = "User";

    @Inject
    public PTUIUserService(PTUIUserDao ptuiUserDao, TemplateEngine templateEngine, MD5Util md5Util, EntitlementsService entitlementsService) {
        this.ptuiUserDao = ptuiUserDao;
        this.templateEngine = templateEngine;
        this.md5Util = md5Util;
        this.entitlementsService = entitlementsService;
    }

    public PTUIUserDetails getUserDetailsByLogin(String loginName) {
        return ptuiUserDao.getUserDetailsForLoginName(loginName);
    }

    public PTUIUserDetails getUserDetailsByUserId(int userId) {
        return ptuiUserDao.getUserDetailsForUserId(userId);
    }

    public Integer getLegacyUserId(Integer userId, Integer inttraCompanyId) {
        return ptuiUserDao.getLegacyUserId(userId, inttraCompanyId);
    }

    public PTUIUserDetails getLegacyUser(Integer userId, Integer inttraCompanyId) {
        return ptuiUserDao.getLegacyUser(userId, inttraCompanyId);
    }

    public User getPTUIUser(String loginName) {
        List<PTUIUserDetails> ptuiUserDetailsList = ptuiUserDao.getUserForLogin(loginName);

        if (null == ptuiUserDetailsList || ptuiUserDetailsList.size() == 0) {
            throw new NotFoundException();
        }
        PTUIUserDetails ptuiUserDetails = ptuiUserDetailsList.stream().filter(pud -> pud.getLoginName().equals(loginName)).findFirst().orElse(null);
        return getUserFromLegacyUser(loginAudit(ptuiUserDetails, true));
    }
    public User validateLogin(String loginName, String password) {
        List<PTUIUserDetails> ptuiUserDetailsList = ptuiUserDao.getUserForLogin(loginName);

        if (null == ptuiUserDetailsList || ptuiUserDetailsList.size() == 0) {
            throw new NotFoundException();
        }

        PTUIUserDetails ptuiUserDetails = ptuiUserDetailsList.stream().filter(pud -> pud.getLoginName().equals(loginName)).findFirst().orElse(null);

        if (null == ptuiUserDetails) {
            throw new NotFoundException();
        }

        if (ptuiUserDetails != null && !(Strings.isNullOrEmpty(ptuiUserDetails.getPassword()))) {
            if ((!ptuiUserDetails.getUserAccountStatus().equals(LEGACY_USER_STATUS_ACTIVE))
                    || (ptuiUserDetails.getLoginFailure() >= 10)
                    || ptuiUserDetails.getMigrated()) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
            boolean passwordMatch;
            try {
                passwordMatch = MD5Util.generateDigest(password).equals(ptuiUserDetails.getPassword());
            } catch (Exception e) {
                log.error("MD5 Parse Exception", e);
                throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
            }
            return getUserFromLegacyUser(loginAudit(ptuiUserDetails, passwordMatch));
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private PTUIUserDetails loginAudit(PTUIUserDetails ptuiUserDetails, boolean passwordMatch) {
        if (passwordMatch) {
            setLastLogin(ptuiUserDetails.getUserId());
            if (ptuiUserDetails.getLoginFailure() > 0) {
                resetLoginFailCounter(ptuiUserDetails.getUserId());
            }
            return ptuiUserDetails;
        } else {
            incrementLoginFailCounterAndLockUser(ptuiUserDetails.getUserId());
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }



    public void updateUserLegalAgreement(PTUIUserDetails ptuiUserDetails) {
        ptuiUserDao.updateUserLegalAgreement(ptuiUserDetails);
    }

    public List<User> searchUsers(UserSearchRequest userSearchRequest) {
        userSearchRequest.setStatus(getLegacyUserStatus(userSearchRequest.getStatus()));
        List<PTUIUserDetails> ptuiUserDetailsList = ptuiUserDao.searchUsers(userSearchRequest);
        List<User> userList = new ArrayList<>();
        ptuiUserDetailsList.forEach(ptuiUserDetails -> userList.add(buildUserFromLegacyUser(ptuiUserDetails)));
        userList.forEach(legacyUser -> {
            Set<String> legacyRoles = getUserRoles(legacyUser.getLegacyUserId()).stream().map(UserRole::getRole).collect(Collectors.toSet());
            legacyUser.setLegacyRoles(legacyRoles);
        });
        return userList;
    }

    public User buildUserFromLegacyUser(PTUIUserDetails ptuiUserDetails) {
        User inttraUser = User.builder().loginName(ptuiUserDetails.getLoginName())
                .userId(ptuiUserDetails.getUserId()).loginName(ptuiUserDetails.getLoginName())
                .legacyUserId(ptuiUserDetails.getUserId())
                .companyId(Integer.parseInt(ptuiUserDetails.getInttraCompanyId()))
                .networkParticipantId(ptuiUserDetails.getNetworkParticipantId())
                .companyName(ptuiUserDetails.getCompanyName())
                .primaryPhone(ptuiUserDetails.getPrimaryPhone()).mobilePhone(ptuiUserDetails.getMobilePhone()).fax(ptuiUserDetails.getFax())
                .emailAddress(ptuiUserDetails.getEmailAddress())
                .firstName(ptuiUserDetails.getFirstName()).surName(ptuiUserDetails.getSurname()).middleName(ptuiUserDetails.getMiddleName())
                .position(ptuiUserDetails.getPosition()).department(ptuiUserDetails.getDepartment())
                .preferredLanguage(ptuiUserDetails.getPreferredLanguage()).lastLegalAgreementId(ptuiUserDetails.getLastLegalAgreementId())
                .lastLegalAgreementDate(ptuiUserDetails.getLastLegalAgreementDate())
                .lastLogin(ptuiUserDetails.getLastAccess())
                .userStatus(getUserStatus(ptuiUserDetails.getUserAccountStatus()))
                .address(ptuiUserDetails.getAddress()).migrated(ptuiUserDetails.getMigrated())
                .userOfacStatus(ptuiUserDetails.getUserOfacStatus())
                .legacyAdmin(ptuiUserDetails.isAdmin())
                .forceSecurityUpgrade(ptuiUserDetails.isForceMigration())
                .idpProvider(INTTRA_IDPPROVIDER)
                .globalId(ptuiUserDetails.getGlobalId())
                .build();
        return prepareUser(inttraUser);
    }

    private User getUserFromLegacyUser(PTUIUserDetails ptuiUserDetails) {
        User inttraUser = User.builder()
                .loginName(ptuiUserDetails.getLoginName())
                .userId(ptuiUserDetails.getUserId())
                .legacyUserId(ptuiUserDetails.getUserId())
                .firstName(ptuiUserDetails.getFirstName())
                .surName(ptuiUserDetails.getSurname())
                .primaryPhone(ptuiUserDetails.getPrimaryPhone())
                .emailAddress(ptuiUserDetails.getEmailAddress())
                .userStatus(getUserStatus(ptuiUserDetails.getUserAccountStatus()))
                .companyId(Integer.parseInt(ptuiUserDetails.getInttraCompanyId()))
                .legacyAdmin(ptuiUserDetails.isAdmin())
                .preferredLanguage(ptuiUserDetails.getPreferredLanguage())
                .forceSecurityUpgrade(ptuiUserDetails.isForceMigration())
                .migrated(ptuiUserDetails.getMigrated())
                .idpProvider(INTTRA_IDPPROVIDER)
                .globalId(ptuiUserDetails.getGlobalId())
                .build();
        return prepareUser(inttraUser);
    }
    
    private User prepareUser(User inttraUser) {
        //Todo: This is temporary, should me removed in future. Entitlements are built in Userservice
        Set<String> entitlementSet = new HashSet<>();

        List<Entitlement> entitlementListForCompanyId = entitlementsService.getEntitlements(inttraUser.getCompanyId().toString());
        if (entitlementListForCompanyId != null && !entitlementListForCompanyId.isEmpty()) {
            entitlementSet.addAll(entitlementListForCompanyId.stream().filter(Objects::nonNull)
                    .map(Entitlement::getModule).filter(module -> !Strings.isNullOrEmpty(module))
                    .collect(Collectors.toSet()));
        }
        entitlementSet.addAll(DEFAULT_LEGACY_ENTITLEMENTSET);
        inttraUser.setEntitlements(entitlementSet);
        if (inttraUser.isLegacyAdmin()) {
            inttraUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER", "COMPANY_USER_ADMIN")));
        } else {
            inttraUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_USER", "OCEANSCHEDULE_USER")));
        }
        inttraUser.setLegacyUser(true);
        inttraUser.setId(inttraUser.getUserId().toString());
        inttraUser.setChannel(WEB_CHANNEL);
        inttraUser.setPrincipalType(USER_PRINCIPAL_TYPE);
        return inttraUser;
    }

    private String getUserStatus(String userAccountStatus) {
        if (userAccountStatus.equals(LEGACY_USER_STATUS_ACTIVE)) {
            return USER_STATUS_ACTIVE;
        }
        if (userAccountStatus.equals(LEGACY_USER_STATUS_LOCKED_OUT)) {
            return USER_STATUS_LOCKED_OUT;
        }
        if (userAccountStatus.equals(LEGACY_USER_STATUS_SUSPENDED)) {
            return USER_STATUS_SUSPENDED;
        }
        if (userAccountStatus.equals(LEGACY_USER_STATUS_DELETED)) {
            return USER_STATUS_DELETED;
        }
        throw new InputMismatchException();
    }

    private String getLegacyUserStatus(String userAccountStatus) {
        if (USER_STATUS_ACTIVE.equals(userAccountStatus)) {
            return LEGACY_USER_STATUS_ACTIVE;
        }
        if (USER_STATUS_LOCKED_OUT.equals(userAccountStatus)) {
            return LEGACY_USER_STATUS_LOCKED_OUT;
        }
        if (USER_STATUS_SUSPENDED.equals(userAccountStatus)) {
            return LEGACY_USER_STATUS_SUSPENDED;
        }
        if (USER_STATUS_DELETED.equals(userAccountStatus)) {
            return LEGACY_USER_STATUS_DELETED;
        }
        return userAccountStatus;
    }

    public void setLastLogin(Integer userId) {
        ptuiUserDao.updateLastLoginDate(userId);
    }

    private void incrementLoginFailCounterAndLockUser (Integer userId) {
        ptuiUserDao.incrementLoginFailCounterAndLockUser(userId);
    }

    private void resetLoginFailCounter(Integer userId) {
        ptuiUserDao.resetLoginFailCounter(userId);
    }

    public void suspendUser(int userId) {
        PTUIUserDetails ptuiUserDetails = ptuiUserDao.getUserDetailsForUserId(userId);
        if (ptuiUserDetails.getUserAccountStatus().equals(LEGACY_USER_STATUS_SUSPENDED)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        ptuiUserDao.suspendUser(userId);
    }

    public void unsuspend(int userId) {
        PTUIUserDetails ptuiUserDetails = ptuiUserDao.getUserDetailsForUserId(userId);
        if (ptuiUserDetails.getUserAccountStatus().equals(LEGACY_USER_STATUS_ACTIVE) ||
                ptuiUserDetails.getUserAccountStatus().equals(LEGACY_USER_STATUS_LOCKED_OUT)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        ptuiUserDao.unsuspendUser(userId);
    }

    public User undelete(int userId) {
        PTUIUserDetails ptuiUserDetails = ptuiUserDao.getUserDetailsForUserId(userId);
        if (ptuiUserDetails.getUserAccountStatus().equals(LEGACY_USER_STATUS_ACTIVE) ||
                ptuiUserDetails.getUserAccountStatus().equals(LEGACY_USER_STATUS_LOCKED_OUT)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        PTUIUserDetails updatedUserDetails = ptuiUserDao.undeleteUser(userId);
        return buildUserFromLegacyUser(updatedUserDetails);
    }

    public void unlockUser(String loginName) {
        ptuiUserDao.unlockUser(loginName);
    }

    public void setPassword(ChangePasswordRequest changePasswordRequest) {
        try {
            changePasswordRequest.setNewPassword(md5Util.generateDigest(changePasswordRequest.getNewPassword()));
        } catch (Exception e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
        ptuiUserDao.setPassword(changePasswordRequest);
    }

    public List<UserRole> getLegacyRoles() {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String legacyRolesString = templateEngine.prepareLegacyRolesTemplate();
            return objectMapper.readValue(legacyRolesString, new TypeReference<List<UserRole>>(){});
        } catch (IOException | TemplateException e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public List<User> getLegacyUsersForNetworkUser(Integer userId) {
        List<PTUIUserDetails> ptuiUserDetailsList = ptuiUserDao.getLegacyUsersForNetworkUser(userId);
        List<User> legacyUsers = new ArrayList<>();

        if (ptuiUserDetailsList != null && ptuiUserDetailsList.size() > 0) {
            ptuiUserDetailsList.forEach(ptuiUserDetails -> legacyUsers.add(buildUserFromLegacyUser(ptuiUserDetails)));
        }
        return legacyUsers;
    }

    public List<PTUIUserDetails> getLegacyUsers(int newUserId) {
        return ptuiUserDao.getLegacyUsersForNetworkUser(newUserId);
    }

    public PTUIUserDetails createUser(User user) {
        user.setLoginName(user.getCompanyId() + "_" + user.getLoginName());
        return ptuiUserDao.createLegacyUser(user);
    }

    public User updateUser(User user) {
        return buildUserFromLegacyUser(ptuiUserDao.updateLegacyUser(user));
    }

    public User mergeUser(User user, Integer legacyUserToMerge) {
        return buildUserFromLegacyUser(ptuiUserDao.mergeUser(user, legacyUserToMerge));
    }

    public void unlinkUser(Integer legacyUserId) {
        ptuiUserDao.unlinkUser(legacyUserId);
    }

    public void setPreferredLanguage(User user) {
        ptuiUserDao.setPreferredLanguage(user);
    }

    public void softDeleteUser(Integer userId, String requestingPrincipal) {
        ptuiUserDao.softDeleteUser(userId, requestingPrincipal);
    }

    public List<UserRole> getUserRoles(Integer legacyUserId) {
        if (legacyUserId == null) {
            return Collections.emptyList();
        }
        return ptuiUserDao.getLegacyUserRole(legacyUserId);
    }

    public void updateUserRoles (Integer userId, List<UserRole> roles) {

        if(roles != null && !roles.isEmpty()) {
            roles.forEach(role -> role.setUserId(userId));
        }
        // update the legacy roles in Legacy_UserRole table (Network).
        ptuiUserDao.updateLegacyUserRoles(roles, userId);
    }
}
