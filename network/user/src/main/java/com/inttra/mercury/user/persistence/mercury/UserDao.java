package com.inttra.mercury.user.persistence.mercury;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.user.model.CompanyDomainWhitelist;
import com.inttra.mercury.user.model.UserSearchRequest;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.user.utils.Constants.MODULE_CONTAINER_EVENT;
import static com.inttra.mercury.user.utils.Constants.MODULE_RATES;
import static com.inttra.mercury.user.utils.Constants.MODULE_VAS;
import static com.inttra.mercury.user.utils.Constants.ROOT_PATH_RATES;
import static com.inttra.mercury.user.utils.Constants.ROOT_PATH_VAS;

@Slf4j
public class UserDao {

    private UserReadOnlyMapper userReadOnlyMapper;
    private UserMapper userMapper;

    private final List<Entitlement> defaultEntitlements;


    @Inject
    public UserDao(UserReadOnlyMapper userReadOnlyMapper, UserMapper userMapper) {
        this.userReadOnlyMapper = userReadOnlyMapper;
        this.userMapper = userMapper;
        this.defaultEntitlements = getDefaultEntitlements();
    }

    private List<Entitlement> getDefaultEntitlements() {
        return Arrays.asList(
                Entitlement.builder().module(MODULE_VAS).rootPath(ROOT_PATH_VAS).build(),
                Entitlement.builder().module(MODULE_RATES).rootPath(ROOT_PATH_RATES).build(),
                Entitlement.builder().module(MODULE_CONTAINER_EVENT).build());  // ContainerEvents does not have root path (as of now)
    }

    public String getInttraCompanyIdForUserLogin(String loginName) {
        return userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName);
    }

    public User getUserByLoginName(String loginName) {
        return userReadOnlyMapper.getUserByLoginName(loginName);
    }

    @Transactional
    public User addUser(InttraPrincipal inttraPrincipal, User user) {
        userMapper.addUser(user);
        userMapper.addUserCompany(UserCompany.builder().userId(user.getUserId()).inttraCompanyId(user.getCompanyId()).preferred(true).build());

        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            List<UserRole> userRoles = user.getRoles().stream()
                    .map(role -> UserRole.builder()
                            .userId(user.getUserId())
                            .inttraCompanyId(user.getCompanyId())
                            .role(role)
                            .effectiveStartDateUtc(new Date())
                            .lastModifiedDateUtc(new Date())
                            .lastModifiedBy(inttraPrincipal.calcFullName())
                            .build())
                    .collect(Collectors.toList());
            userMapper.addUserRoles(userRoles);
        }

        return user;
    }

    public User prepUserForUpsert(User user) {
        Address address = null;
        if (user.getNetworkParticipantId() != null) {
            address = userReadOnlyMapper.getAddressByNetworkParticipantId(user.getNetworkParticipantId());
        } else if (user.getCompanyId() != null && user.getCompanyId() > 0) {
            address = userReadOnlyMapper.getAddressByInttraCompanyId(user.getCompanyId().toString());
        }
        user.setAddress(address);
        user.setEntitlements(new HashSet<>());
        user.getEntitlements().addAll(getEntitlementModules(user.getCompanyId().toString()));
        return user;
    }

    public User validateLoginName(String loginName, String idpProvider) {
        return userReadOnlyMapper.validateUserLoginName(loginName, idpProvider);
    }

    public List<Entitlement> getEntitlements(String inttraCompanyId) {
        List<Entitlement> entitlements = userReadOnlyMapper.getEntitlementsForCompany(inttraCompanyId);
        final int networkParticipantId = (entitlements != null && entitlements.size() > 0) ? entitlements.get(0).getNetworkParticipantId() : 0;
        defaultEntitlements.stream().forEach(entitlement -> {
            if (!entitlements.stream().anyMatch(entment -> entment.getModule().equalsIgnoreCase(entitlement.getModule()))) {
                Entitlement defEntitlement = JsonSupport.deepCopy(entitlement);
                defEntitlement.setNetworkParticipantId(networkParticipantId);
                entitlements.add(defEntitlement);
            }
        });
        return entitlements;
    }

    public Set<String> getEntitlementModules(String inttraCompanyId) {
        List<Entitlement> entitlements = getEntitlements(inttraCompanyId);
        if (entitlements != null && entitlements.size() > 0) {
            return entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet());
        } else {
            return Collections.emptySet();
        }
    }

    public List<UserRole> getLegacyUserRole(int userId) {
        return userReadOnlyMapper.getLegacyRoles(userId);
    }


    public List<UserCompany> getUserCompanies(int userId, boolean readConsistent) {
        List<UserCompany> userCompanies = readConsistent ? userMapper.getUserCompanies(userId) : userReadOnlyMapper.getUserCompanies(userId);
        if (userCompanies != null && userCompanies.size() > 0) {
            userCompanies.forEach(userCompany -> {
                if (userCompany.getNetworkParticipantId() != null && userCompany.getNetworkParticipantId() != 0) {
                    Address address = userReadOnlyMapper.getAddressByNetworkParticipantId(userCompany.getNetworkParticipantId());
                    userCompany.setAddress(address);
                }
            });
        }
        return userCompanies;
    }

    public List<UserCompany> getUserListBasedOnInttraCompanyIdPreferredZero(int inttraCompanyId) {
        return userMapper.getUserListBasedOnInttraCompanyIdPreferredZero(inttraCompanyId);
    }

    public void addUserCompany(UserCompany userCompany) {
        userMapper.addUserCompany(userCompany);
    }

    public void updateUserCompany(UserCompany userCompany) {
        userMapper.updateUserCompany(userCompany);
    }

    public void deleteUserCompany(int userId, int inttraCompanyId) {
        userMapper.deleteUserCompany(userId, inttraCompanyId);
    }

    public UserOfacStatus getLatestUserOfacStatusForUserId(int userId) {
        return userReadOnlyMapper.getLatestUserOfacStatusForUser(userId);
    }

    public void addUserOfacStatus(UserOfacStatus userOfacStatus) {
        userMapper.insertOfacStatusForUser(userOfacStatus);
    }

    public void updateUserOfacStatus(UserOfacStatus userOfacStatus) {
        userMapper.updateOfacStatusForUser(userOfacStatus);
    }

    public User getUserById(int userId, boolean writeConsistent) {
        User user = writeConsistent ? userMapper.getUserById(userId) : userReadOnlyMapper.getUserById(userId);
        if (user != null && user.getNetworkParticipantId() != null) {
            Address address = userReadOnlyMapper.getAddressByNetworkParticipantId(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public List<String> getUserCompanyFunctions(Integer inttraCompanyId) {
        return userReadOnlyMapper.getUserCompanyFunctions(inttraCompanyId);
    }

    public List<String> getMigratedModulesForCompany(Integer inttraCompanyId) {
        return userReadOnlyMapper.getMigratedModulesForCompany(inttraCompanyId);
    }

    public List<UserRole> getUserRoles(int userId) {
        return userReadOnlyMapper.getUserRoles(UserCompany.builder().userId(userId).build());
    }

    public void activateUser(int userId) {
        userMapper.activateUser(userId);
    }

    public LinkedUser addLinkedUser(LinkedUser linkedUser) {
        userMapper.insertLinkedUser(linkedUser);
        return userMapper.getLinkedUser(linkedUser.getId());
    }

    public LinkedUser updateLinkedUser(LinkedUser linkedUser) {
        userMapper.updateLinkedUser(linkedUser);
        return userMapper.getLinkedUser(linkedUser.getId());
    }

    public void deleteLinkedUser(int id) {
        userMapper.deleteLinkedUser(id);
    }

    public LinkedUser getLinkedUserById(int id) {
        return userReadOnlyMapper.getLinkedUserById(id);
    }

    public LinkedUser getLinkedUser(int userId, int linkedUserId) {
        return userReadOnlyMapper.getLinkedUser(userId, linkedUserId);
    }

    public void insertOrUpdateUserAttribute(UserAttribute userAttribute) {
        List<UserAttribute> userAttributes = userMapper.getUserAttribute(userAttribute.getUserId(),
                userAttribute.isLegacyUser(),
                userAttribute.getAttributeTypeCode());
        if (userAttributes != null && userAttributes.size() > 0) {
            UserAttribute userAttr = userAttributes.get(0);
            userAttribute.setId(userAttr.getId());
            userMapper.updateUserAttribute(userAttribute);
        } else {
            userMapper.insertUserAttribute(userAttribute);
        }
    }

    public Optional<UserAttribute> getSingleUserAttribute(int userId, boolean isLegacyUser, String attributeType) {
        return userMapper.getUserAttribute(userId, isLegacyUser, attributeType).stream().findFirst();
    }

    public void removeUser (int userId) {
        userMapper.deleteRoles(userId);
        userMapper.deleteUserCompanies(userId);
        userMapper.deleteUser(userId);
    }

    public List<User> getCompanyAdmins(int networkParticpantId) {
        return userReadOnlyMapper.getCompanyAdmins(networkParticpantId);
    }

    public CompanyDomainWhitelist getDomainWhitelist(String domain, Integer companyId) {

        return userReadOnlyMapper.getDomainWhitelist(domain, companyId);
    }

    public List<User> searchUsers(UserSearchRequest userSearchRequest) {
        List<User> users = userReadOnlyMapper.searchUsers(userSearchRequest);
        users.forEach(user -> {
            if (user != null && user.getNetworkParticipantId() != null) {
                Address address = userReadOnlyMapper.getAddress(user.getNetworkParticipantId());
                user.setAddress(address);
            }
        });
        return users;
    }

    public void updateUserProfile(User user) {
        userMapper.updateUser(user);
    }

    public void updateUserRoles(int userId, List<UserRole> userRoles) {
        userMapper.deleteRoles(userId);
        userMapper.addUserRoles(userRoles);
    }

    public void updateUserLinkedCompanies(int userId, List<UserCompany> linkedCompanies) {
        userMapper.deleteUserLinkedCompanies(userId);
        linkedCompanies.forEach(linkedCompany -> userMapper.addUserCompany(linkedCompany));
    }

    public List<String> getAllRoles(){
        return userReadOnlyMapper.getAllRoles();
    }

    public List<String> getAllLegacyRoles(){
        return userReadOnlyMapper.getAllLegacyRoles();
    }

    public int getInttracompanyIdForUserWithPreferredCompany(Integer userId) {
        return userMapper.getUserListBasedOnInttraCompanyIdPreferredOne(userId);
    }

    public void deleteUserCompanyById(Integer userCompanyId) {
        userMapper.deleteUserCompanyById(userCompanyId);
    }

    public List<UserCompany> getPreferredOneUserDetailsForInttraCompanyId(int parentInttraCompanyId) {
        return userReadOnlyMapper.getPreferredOneUserDetailsForInttraCompanyId(parentInttraCompanyId);
    }

    public List<UserCompany> getLinkedUserByUserId(Integer userId) {
        return userMapper.getUserCompaniesForParent(userId);
    }
}
