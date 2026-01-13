package com.inttra.mercury.user.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.user.model.CompanyDomainWhitelist;
import com.inttra.mercury.user.model.AccountUser;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.persistence.mercury.LegacyUserDao;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import java.util.Date;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.user.utils.Constants.BOOKING_CPD_ROLE;
import static com.inttra.mercury.user.utils.Constants.BOOKING_MODULE;
import static com.inttra.mercury.user.utils.Constants.BOOKING_RAC_ROLE;
import static com.inttra.mercury.user.utils.Constants.CARRIER_NVO_FUNCTION;
import static com.inttra.mercury.user.utils.Constants.CARRIER_VO_FUNCTION;
import static com.inttra.mercury.user.utils.Constants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.user.utils.Constants.NETWORK_ADMIN_ROLE;
import static com.inttra.mercury.user.utils.Constants.NETWORK_USER_ROLE;
import static com.inttra.mercury.user.utils.Constants.OCEANSCHEDULE_USER_ROLE;
import static com.inttra.mercury.user.utils.Constants.PAYCARGO_PAYNOW_LEGAL_AGREEMENT_ATTR_CODE;
import static com.inttra.mercury.user.utils.Constants.SUDO_ADMIN_ROLE;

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
    private static final Integer INTTRA_ADMIN = 1000;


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
    public User updateMecuryUser(InttraPrincipal inttraPrincipal, User user) {
        User userFromDB = getUserById(user.getUserId());
        if(userFromDB == null) {
            throw new NotFoundException("No user found with id: " + user.getUserId());
        }

        AccountUser comparableRequestUser = AccountUser.getComparableUser(user);
        if(comparableRequestUser.hasProfileChanged(userFromDB)) {
            user.setLastModifiedBy(inttraPrincipal.getId());
            userDao.updateUserProfile(user);
        }

        if(comparableRequestUser.hasCloudRolesChanges(user,userFromDB)) {
            List<UserRole> rolesToUpdate = Optional.ofNullable(user.getRoles()).orElse(Collections.emptySet())
                    .stream().map(role -> UserRole.builder()
                            .userId(user.getUserId())
                            .inttraCompanyId(user.getCompanyId())
                            .role(role)
                            .lastModifiedBy(inttraPrincipal.getId())
                            .build()).collect(Collectors.toList());
            userDao.updateUserRoles(user.getUserId(), rolesToUpdate);
        }
        if (!userFromDB.getCompanyId().equals(INTTRA_ADMIN) && comparableRequestUser.hasLinkedCompaniesChanges(user,userFromDB)) {

                List<UserCompany> linkedCompanies = user.getLinkedCompanies().stream()
                    .filter(linkedCompany -> !linkedCompany.equals(user.getCompanyId())) // Filter out linked company that matches inttra company id
                    .map(linkedCompany -> UserCompany.builder()
                        .userId(user.getUserId())
                        .inttraCompanyId(linkedCompany)
                        .preferred(false)
                        .lastModifiedBy(inttraPrincipal.getId())
                        .build()).collect(Collectors.toList());
                userDao.updateUserLinkedCompanies(user.getUserId(), linkedCompanies);
        }
        return getUserById(user.getUserId(), true);
    }

    public void updateLegacyUser(InttraPrincipal inttraPrincipal, User user) {
        user.setLastModifiedBy(inttraPrincipal.getId());
        user.setLastModifiedDateUtc(new Date());
        if (user.getLegacyUserId() != null && user.getLegacyUserId() != 0) {
            legacyUserDao.updateLegacyUser(user);
        }
    }


    public List<LegacyUserDetails> getUserDetailsByMercuryUserId(int userId) {
        return legacyUserDao.getUserDetailsByNewUserId(userId);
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


    public boolean checkLoginExists(String loginName, String idpProvider) {
        if (Strings.isNullOrEmpty(loginName) || Strings.isNullOrEmpty(idpProvider)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        if (userDao.validateLoginName(loginName, idpProvider) != null) {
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
        return prepareLegacyUser(inttraUser);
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

    private User prepareLegacyUser(User inttraUser) {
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

    public List<UserCompany> getUserCompanies(int userId) {
        return userDao.getUserCompanies(userId, true);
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

    public User getUserById(int userId) {
        return getUserById(userId, false);
    }

    public User getUserByLoginName(String loginName) {
        User user = userDao.getUserByLoginName(loginName);
        if (user == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return user;
    }

    public User getUserById(int userId, boolean writeConsistent) {
        User user;
        LegacyUserDetails legacyUserDetails = legacyUserDao.getUserDetails(userId);
        if(legacyUserDetails != null) {
            user = buildUserFromLegacyUser(legacyUserDetails);
            user.setLegacyRoles(getLegacyRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet()));
            user.setRoles(getRolesForMigratedUser(user.getCompanyId(), user.isLegacyAdmin()));
            return user;
        } else {
            user = userDao.getUserById(userId, writeConsistent);
            if (user == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            prepareUser(user);
        }
        return user;
    }

    // Only used for Email Based Users.
    private User prepareUser(User user) {
        setPreferredCompany(user);
        setUserEntitlementsAndRoles(user);
        user.setPassword(null);
        user.setId(user.getUserId().toString());
        user.setChannel(WEB_CHANNEL);
        user.setPrincipalType(USER_PRINCIPAL_TYPE);
        return user;
    }

    private void setPreferredCompany(User user) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(user.getUserId(), false);
        UserCompany preferredCompany = userCompanies.stream().filter((userCompany -> userCompany.getPreferred().equals(true))).findFirst().get();
        user.setCompanyId(preferredCompany.getInttraCompanyId());
        user.setNetworkParticipantId(preferredCompany.getNetworkParticipantId());
        user.setLegacyUserId(preferredCompany.getLegacyUserId());
    }

    private User setUserEntitlementsAndRoles(User user) {
        user.setEntitlements(userDao.getEntitlementModules(user.getCompanyId().toString()));
        List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());
        if (userRoles != null) {
            user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
        }
        user.setLegacyRoles(getLegacyRoleObjects(user).stream().map(UserRole::getRole).collect(Collectors.toSet()));
        return user;
    }

    public void addUserOfacStatus(UserOfacStatus ofacStatus) {
        userDao.addUserOfacStatus(ofacStatus);
    }

    public void updateUserOfacStatus(UserOfacStatus ofacStatus) {
        userDao.updateUserOfacStatus(ofacStatus);
    }

    public void activateUser(User user) {
        if(user.getUserId() != null) {
            userDao.activateUser(user.getUserId());
        }
    }

    public LinkedUser addLinkedUser(InttraPrincipal loggedInUser, int userId, int linkedUserId) {
        validateUserById(userId);
        validateUserById(linkedUserId);

        if(userDao.getLinkedUser(userId, linkedUserId) != null) {
            throw new BadRequestException("UserId link already exists");
        }

        LinkedUser linkedUser = LinkedUser.builder()
                .userId(userId)
                .linkedUserId(linkedUserId)
                .active(true)
                .createdBy(loggedInUser.getName())
                .lastModifiedBy(loggedInUser.getName())
                .build();
        return userDao.addLinkedUser(linkedUser);
    }

    public LinkedUser updateLinkedUser(InttraPrincipal loggedInUser, LinkedUser linkedUser) {

        if(linkedUser == null || linkedUser.getId() == 0) {
            throw new IllegalArgumentException("LinkedUser.id has invalid value");
        }

        if(userDao.getLinkedUserById(linkedUser.getId()) == null) {
            throw new NotFoundException("No linked user found for id: " + linkedUser.getId());
        }

        if(userDao.getLinkedUser(linkedUser.getUserId(), linkedUser.getLinkedUserId()) != null) {
            throw new BadRequestException("UserId link already exists");
        }

        validateUserById(linkedUser.getUserId());
        validateUserById(linkedUser.getLinkedUserId());
        linkedUser.setLastModifiedBy(loggedInUser.getName());
        return userDao.updateLinkedUser(linkedUser);
    }

    public void deleteLinkedUser(int id) {
        if(id == 0) {
            throw new IllegalArgumentException("LinkedUser.id has invalid value");
        }

        if(userDao.getLinkedUserById(id) == null) {
            throw new NotFoundException("No linked user found for id: " + id);
        }

        userDao.deleteLinkedUser(id);
    }

    public LinkedUser getLinkedUserById(int id) {
        return userDao.getLinkedUserById(id);
    }


    private void validateUserById(int userId) {
        if(userDao.getUserById(userId, true) == null) {
            throw new NotFoundException("No user found for id: " + userId);
        }
    }



    private Set<String> getRolesForMigratedUser(Integer companyId, boolean isLegacyAdmin) {

        List<String> companyFunctions = getUserCompanyFunctions(companyId);

        Set<String> roles;
        roles = new HashSet<>(Arrays.asList(NETWORK_USER_ROLE, OCEANSCHEDULE_USER_ROLE));

        if (companyFunctions != null && companyFunctions.size() > 0
                && (companyFunctions.contains(CARRIER_VO_FUNCTION) || companyFunctions.contains(CARRIER_NVO_FUNCTION))) {
            roles.add(BOOKING_CPD_ROLE);
        } else {
            List<String> migratedModules = getMigratedModulesForCompany(companyId);
            if ((migratedModules != null && migratedModules.size() > 0 && migratedModules.contains(BOOKING_MODULE)) || (INTTRA_COMPANY_ID.equalsIgnoreCase(companyId.toString()))) {
                roles.add(BOOKING_RAC_ROLE);
            }
        }

        if (INTTRA_COMPANY_ID.equalsIgnoreCase(companyId.toString())) {
            roles.add(NETWORK_ADMIN_ROLE);
            roles.add(SUDO_ADMIN_ROLE);
        }

        if (isLegacyAdmin) {
            roles.add(COMPANY_USER_ADMIN_ROLE);
        }

        return roles;
    }

    private List<String> getUserCompanyFunctions(Integer inttraCompanyId){
        List<String> userCompanyFunctions = userDao.getUserCompanyFunctions(inttraCompanyId);
        if (INTTRA_COMPANY_ID.equalsIgnoreCase(inttraCompanyId.toString())) {
            userCompanyFunctions.add("INTTRA");
        }
        return userCompanyFunctions;
    }

    private List<String> getMigratedModulesForCompany(Integer inttraCompanyId) {
        return userDao.getMigratedModulesForCompany(inttraCompanyId);
    }

    public boolean updatePayCargoLegal(User user, boolean accepted) {
        Integer userId;
        if (user.isLegacyUser()) {
            userId = user.getLegacyUserId();
        } else {
            userId = user.getUserId();
        }

        UserAttribute userAttribute = UserAttribute.builder().userId(userId)
                .legacyUser(user.isLegacyUser())
                .attributeTypeCode(PAYCARGO_PAYNOW_LEGAL_AGREEMENT_ATTR_CODE)
                .value(String.valueOf(accepted))
                .createdBy(String.valueOf(userId))
                .lastModifiedBy(String.valueOf(userId))
                .build();
        userDao.insertOrUpdateUserAttribute(userAttribute);
        return true;
    }

    public void removeUser(Integer userId) {
        userDao.removeUser(userId);
    }

    public void upsertCookieConsentAttributes(int userId, Map<CookieConsentAttributeType, Object> consentAttributes) {
        User user = getUserById(userId);
        Integer user_Id = user.isLegacyUser() ?  user.getLegacyUserId() : user.getUserId();
        consentAttributes.put(CookieConsentAttributeType.Cookie_Consent, true); // force to true
        consentAttributes.entrySet().forEach(consentAttribute -> {
            UserAttribute userAttribute = UserAttribute.builder().userId(user_Id)
                    .legacyUser(user.isLegacyUser())
                    .attributeTypeCode(consentAttribute.getKey().name())
                    .value(consentAttribute.getValue() == null ? String.valueOf(false) : String.valueOf(consentAttribute.getValue()))
                    .createdBy(String.valueOf(userId))
                    .lastModifiedBy(String.valueOf(userId))
                    .build();
            userDao.insertOrUpdateUserAttribute(userAttribute);
        });
    }

    public Map<CookieConsentAttributeType, Object> getCookieConsentAttributes(User user) {
        Integer user_Id = user.isLegacyUser() ?  user.getLegacyUserId() : user.getUserId();
        Map<CookieConsentAttributeType, Object> cookieConsentAttributes = new HashMap<>();
        Arrays.stream(CookieConsentAttributeType.values())
                .map(cookieConsentAttributeType -> userDao.getSingleUserAttribute(user_Id, user.isLegacyUser(), cookieConsentAttributeType.name()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(userAttribute ->
                        cookieConsentAttributes.put(CookieConsentAttributeType.valueOf(userAttribute.getAttributeTypeCode()), Boolean.valueOf(userAttribute.getValue())));
        return cookieConsentAttributes;
    }

    public List<User> getCompanyAdmins(int networkParticipantId) {
        return userDao.getCompanyAdmins(networkParticipantId);
    }

    public boolean isWhitelistedDomain(String emailAddress, Integer companyId) {
        String domain = emailAddress.substring(emailAddress.indexOf("@") + 1).trim().toLowerCase();
        CompanyDomainWhitelist companyDomainWhitelist = userDao.getDomainWhitelist(domain, companyId);
        if (companyDomainWhitelist != null) {
            return true;
        }
        return false;
    }

}
