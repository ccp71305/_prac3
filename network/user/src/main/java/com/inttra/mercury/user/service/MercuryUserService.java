package com.inttra.mercury.user.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.user.persistence.mercury.LegacyUserDao;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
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
public class MercuryUserService {

    public static final String LEGACY_USER_STATUS_ACTIVE = "ACT";
    public static final String LEGACY_USER_STATUS_SUSPENDED = "SUS";
    public static final String LEGACY_USER_STATUS_LOCKED_OUT = "LKD";
    public static final String LEGACY_USER_STATUS_DELETED = "DEL";
    public static final String USER_STATUS_ACTIVE = "ACTIVE";
    public static final String USER_STATUS_LOCKED_OUT = "LOCKED_OUT";
    public static final String USER_STATUS_SUSPENDED = "SUSPENDED";
    public static final String USER_STATUS_DELETED = "DELETED";
    private static final String USER_STATUS_STAGED = "STAGED" ;
    public static final Set<String> DEFAULT_LEGACY_ENTITLEMENTSET = new HashSet<>(Arrays.asList("OceanSchedule", "Network", "Booking"));
    public static final String WEB_CHANNEL = "WEB";
    public static final String USER_PRINCIPAL_TYPE = "User";


    private UserDao userDao;
    private LegacyUserDao legacyUserDao;
    private final CryptoLib cryptoLib;

    @Inject
    public MercuryUserService(UserDao userDao, LegacyUserDao legacyUserDao, CryptoLib cryptoLib) {
        this.userDao = userDao;
        this.legacyUserDao = legacyUserDao;
        this.cryptoLib = cryptoLib;
    }


    @Transactional
    public User createUser(InttraPrincipal inttraPrincipal, User user) {
        User newUser = createMercuryUser(inttraPrincipal, user);
        createLegacyUser(newUser);
        return userDao.prepUserForUpsert(newUser);
    }


    @Transactional
    private User createMercuryUser(InttraPrincipal inttraPrincipal, User user) {
        User newUser = null;

        try {
            log.debug("Mercury user creation started for user:  " + user.getLoginName());
            long startTime = System.currentTimeMillis();
            if (!Strings.isNullOrEmpty(user.getPassword())) {
                user.setPassword(cryptoLib.hash(user.getPassword()));
            }
            newUser = userDao.addUser(inttraPrincipal, user);
            newUser.setUserStatus(USER_STATUS_STAGED);
            log.debug("Mercury user creation ended for user:  " + user.getLoginName());
            log.info(String.format("Time taken create Mercury user %s is %s ms", user.getLoginName(), System.currentTimeMillis() - startTime));

        } catch (Exception ex) {
            log.error("Exception during Inttra User creation Error", ex);
            throw new RuntimeException(ex);
        }

        return newUser;
    }


    @Transactional
    public void createLegacyUser(User user) {
        try {
            log.debug("Mercury Legacy user creation started for user:  " + user.getLoginName());
            long startTime = System.currentTimeMillis();

            User legacyUser = JsonSupport.fromJson(JsonSupport.toJson(user), User.class); // clone user object
            legacyUser.setLoginName(user.getCompanyId() + "_" + user.getLoginName());
            legacyUserDao.createLegacyUser(legacyUser);

            log.debug("Mercury Legacy user creation ended for user:  " + user.getLoginName());
            log.info(String.format("Time taken create Mercury Legacy user %s is %s ms", user.getLoginName(), System.currentTimeMillis() - startTime));
        }catch (Exception ex) {
            log.error("Exception during Legacy User creation Error", ex);
            throw new RuntimeException(ex);
        }
    }


    public String getInttraCompanyIdForUserLogin(String loginName) {
        return userDao.getInttraCompanyIdForUserLogin(loginName);
    }

    public boolean emailAddressExists(String emailAddress) {
        return userDao.getUserByLoginName(emailAddress) != null;
    }

    public LegacyUserDetails getUserDetailsByLogin(String loginName) {
        return legacyUserDao.getUserDetailsForLoginName(loginName);
    }


    public boolean checkLoginExists(String loginName) {
        if (Strings.isNullOrEmpty(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (userDao.validateLoginName(loginName) != null) {
            return true;
        } else {
            return false;
        }
    }


    private User buildUserFromLegacyUser(LegacyUserDetails legacyUserDetails) {
        User inttraUser = User.builder().loginName(legacyUserDetails.getLoginName())
                .userId(legacyUserDetails.getUserId()).loginName(legacyUserDetails.getLoginName())
                .legacyUserId(legacyUserDetails.getUserId())
                .companyId(Integer.parseInt(legacyUserDetails.getInttraCompanyId()))
                .networkParticipantId(legacyUserDetails.getNetworkParticipantId())
                .companyName(legacyUserDetails.getCompanyName())
                .primaryPhone(legacyUserDetails.getPrimaryPhone()).mobilePhone(legacyUserDetails.getMobilePhone()).fax(legacyUserDetails.getFax())
                .emailAddress(legacyUserDetails.getEmailAddress())
                .firstName(legacyUserDetails.getFirstName()).surName(legacyUserDetails.getSurname()).middleName(legacyUserDetails.getMiddleName())
                .position(legacyUserDetails.getPosition()).department(legacyUserDetails.getDepartment())
                .preferredLanguage(legacyUserDetails.getPreferredLanguage()).lastLegalAgreementId(legacyUserDetails.getLastLegalAgreementId())
                .lastLegalAgreementDate(legacyUserDetails.getLastLegalAgreementDate())
                .lastLogin(legacyUserDetails.getLastAccess())
                .userStatus(getUserStatus(legacyUserDetails.getUserAccountStatus()))
                .address(legacyUserDetails.getAddress()).migrated(legacyUserDetails.getMigrated())
                .userOfacStatus(legacyUserDetails.getUserOfacStatus())
                .legacyAdmin(legacyUserDetails.isAdmin())
                .forceSecurityUpgrade(legacyUserDetails.isForceMigration())
                .build();
        return prepareUser(inttraUser);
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

    private User prepareUser(User inttraUser) {
        Set<String> entitlementSet = new HashSet<>();

        List<Entitlement> entitlementListForCompanyId = userDao.getEntitlements(inttraUser.getCompanyId().toString());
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

    private List<UserRole> getLegacyRoleObjects(User user) {
        List<UserRole> legacyRoles = new ArrayList<>();
        if (user.getLegacyUserId() != null && (!user.getLegacyUserId().equals(0))) {
            legacyRoles.addAll(userDao.getLegacyUserRole(user.getLegacyUserId()));
        }
        return legacyRoles;
    }

    public Set<Integer> getCompaniesFromLegacyUser(int userId) {
        Set<Integer> companiesSet = legacyUserDao.getCompaniesFromLegacyUser(userId);
        return companiesSet == null ? Collections.emptySet() : companiesSet;
    }

    /**
     * Linked companies (preferred = false)
     * @param userId
     * @return
     */
    public Set<Integer> getUserLinkedCompanies(int userId) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(userId, true);
        return userCompanies == null ? Collections.emptySet() : userCompanies.stream().filter(Objects::nonNull)
                .filter(userCompany -> !userCompany.getPreferred())
                .map(UserCompany::getInttraCompanyId)
                .collect(Collectors.toSet());
    }

    public void addUserCompany(UserCompany userCompany, int userId) {
        userCompany.setUserId(userId);
        userDao.addUserCompany(userCompany);
    }

    public void updateUserCompany(UserCompany userCompany, int userId) {
        userCompany.setUserId(userId);
        userDao.updateUserCompany(userCompany);
    }

    public void deleteUserCompany(int userId, int inttraCompanyId) {
        userDao.deleteUserCompany(userId, inttraCompanyId);
    }

    public UserOfacStatus getLatestUserOfacStatusForUserId(int userId){
        return userDao.getLatestUserOfacStatusForUserId(userId);
    }

    public void addUserOfacStatus(UserOfacStatus ofacStatus) {
        userDao.addUserOfacStatus(ofacStatus);
    }

    public void updateUserOfacStatus(UserOfacStatus ofacStatus) {
        userDao.updateUserOfacStatus(ofacStatus);
    }
}
