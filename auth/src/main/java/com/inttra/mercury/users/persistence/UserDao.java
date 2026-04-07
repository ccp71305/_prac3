package com.inttra.mercury.users.persistence;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.CompanyDomainWhitelist;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import org.apache.ibatis.exceptions.PersistenceException;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UserDao {

    @Inject
    private UserMapper mapper;

    @Inject
    private UserMapperReadOnly mapperReadOnly;

    public User getUserById(int userId) {
        User user = mapperReadOnly.getUserById(userId);
        if (user != null && user.getNetworkParticipantId() != null) {
            Address address = mapperReadOnly.getAddress(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public List<UserAttribute> getUserAttributes(int userId, boolean isLegacyUser) {
        //return mapperReadOnly.getUserAttribute(userId, isLegacyUser);
        return Collections.emptyList();
    }

    public User getUserbyLogin(String loginName) {
        User user = mapperReadOnly.getUserByLogin(loginName);
        if (user != null) {
            Address address = mapperReadOnly.getAddress(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public User getUserbyLogin(String loginName, String idpProvider) {
        User user = mapperReadOnly.getUserByLoginAndProvider(loginName, idpProvider);
        if (user != null) {
            Address address = mapperReadOnly.getAddress(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public User validateLoginName(String loginName) {
        return mapperReadOnly.validateUserLoginName(loginName);
    }

    public User getUserForLogin(String loginName) {
        return mapperReadOnly.getUserForLogin(loginName);
    }

    public List<User> searchUsers(UserSearchRequest userSearchRequest) {
        List<User> users = mapperReadOnly.searchUsers(userSearchRequest);

        users.forEach(user -> {
            if (user != null && user.getNetworkParticipantId() != null) {
                Address address = mapperReadOnly.getAddress(user.getNetworkParticipantId());
                user.setAddress(address);
            }
        });

        return users;
    }

    @Transactional
    public User addUser(User user) {
        mapper.addUser(user);
        UserCompany userCompany = UserCompany.builder().userId(user.getUserId()).inttraCompanyId(user.getCompanyId()).preferred(true).build();
        mapper.addUserCompany(userCompany);

        User createdUser = getUserByIdForUpsert(user.getUserId());
        if (createdUser.getCompanyId() == null || createdUser.getCompanyId().equals(0)) {
            mapper.deleteUser(createdUser.getUserId());
            throw new IllegalArgumentException("Incorrect Inttra Company Id");
        }

        try {
            Set<String> roles = user.getRoles();
            if (roles != null && roles.size() > 0) {
                createdUser.setRoles(new HashSet<>());
                roles.forEach(role -> {
                    UserRole userRole = UserRole.builder().userId(createdUser.getUserId()).inttraCompanyId(user.getCompanyId()).role(role).effectiveStartDateUtc(new Date()).lastModifiedDateUtc(new Date()).build();
                    addUserRole(userRole);
                    createdUser.getRoles().add(role);
                });
            }
        } catch (PersistenceException pe) {
            deleteUser(createdUser.getUserId());
            throw pe;
        }

        return createdUser;
    }

    public User updateUser(User user) {
        mapper.updateUser(user);
        return getUserByIdForUpsert(user.getUserId());
    }

    public User updateIdpProvider(User user) {
        mapper.updateIdpProvider(user);
        return getUserByIdForUpsert(user.getUserId());
    }

    public void deleteUser (int userId) {
        mapper.deleteRoles(userId);
        mapper.deleteUserCompanies(userId);
        mapper.deleteUser(userId);
    }

    public List<UserRole> getAllRoles(boolean displayOnly) {
        return displayOnly ? mapperReadOnly.getAllDisplayRoles() : mapperReadOnly.getAllRoles();
    }
    public List<String> getAllRoles(){
        return mapperReadOnly.getAllCloudRoles();
    }

    public List<UserRole> getUserRoles(int userId) {
        return mapperReadOnly.getUserRoles(UserCompany.builder().userId(userId).build());
    }

    public void addUserRole(UserRole userRole) {
        mapper.addUserRole(userRole);
    }

    public void deleteRoles(int userId) {
        mapper.deleteRoles(userId);
    }

    public void updateUserLegalAgreement(User user) {
        user.setLastLegalAgreementDate(new Date());
        mapper.updateUserLegalAgreement(user);
    }

    public List<String> getPasswordCommonWords(String password) {
        return mapperReadOnly.getPasswordCommonWordMatches(password);
    }

    public List<String> getPasswordSequences(String password) {
        return mapperReadOnly.getPasswordSequenceMatches("%" + password + "%");
    }

    public List<UserCompany> getUserCompanies(int userId) {
        List<UserCompany> userCompanies = mapperReadOnly.getUserCompanies(userId);
        if (userCompanies != null && userCompanies.size() > 0) {
            userCompanies.forEach(userCompany -> {
                if (userCompany.getNetworkParticipantId() != null && userCompany.getNetworkParticipantId() != 0) {
                    Address address = mapperReadOnly.getAddress(userCompany.getNetworkParticipantId());
                    userCompany.setAddress(address);
                }
            });
        }
        return userCompanies;
    }

    public void addUserCompany(UserCompany userCompany) {
        mapper.addUserCompany(userCompany);
    }

    public void updateUserCompany(UserCompany userCompany) {
        mapper.updateUserCompany(userCompany);
    }

    public void deleteUserCompany(Integer userId, Integer linkedCompany) {
        mapper.deleteUserCompany(User.builder().userId(userId).companyId(linkedCompany).build());
    }

    public List<String> getMigratedModulesForCompany(Integer inttraCompanyId) {
        return mapperReadOnly.getMigratedModulesForCompany(inttraCompanyId);
    }

    public List<String> getUserCompanyFunctions(Integer inttraCompanyId) {
        return mapperReadOnly.getUserCompanyFunctions(inttraCompanyId);
    }

    public List<UserOfacStatus> getUserOfacStatus() {
        return mapperReadOnly.getUserOfacStatus();
    }

    public List<UserOfacStatus> getUserOfacStatusForUserId(Integer userId) {
        return mapperReadOnly.getUserOfacStatusForUser(userId);
    }

    public UserOfacStatus getLatestUserOfacStatusForUserId(Integer userId) {
        return mapperReadOnly.getLatestUserOfacStatusForUser(userId);
    }

    public UserOfacStatus getUserOfacStatusById(Integer id) {
        return mapperReadOnly.getUserOfacStatusById(id);
    }

    public void addUserOfacStatus(UserOfacStatus userOfacStatus) {
        mapper.insertOfacStatusForUser(userOfacStatus);
    }

    public void updateUserOfacStatus(UserOfacStatus userOfacStatus) {
        userOfacStatus.setLastModifiedDateUtc(new Date());
        mapper.updateOfacStatusForUser(userOfacStatus);
    }

    public void updateLastLoginDate(Integer userId) {
        mapper.updateLastLoginDate(User.builder().userId(userId).lastLogin(new Date()).build());
    }

    public void incrementLoginFailCounterAndLockUser(Integer userId) {
        mapper.incrementLoginFailCounter(userId);
        mapper.lockUser(userId);
    }

    public void resetLoginFailCounter(Integer userId) {
        mapper.resetLoginFailCounter(userId);
    }

    public void suspendUser(int userId) {
        mapper.suspendUser(userId);
    }

    public void unsuspendUser(int userId) {
        mapper.activateUserById(userId);
    }

    public User undeleteUser(int userId) {
        mapper.undeleteUserById(userId);
        return getUserByIdForUpsert(userId);
    }

    public void activateUser(String loginName) {
        mapper.activateUser(loginName);
    }

    public User activateUser(int userId) {
        mapper.activateUserById(userId);
        return getUserByIdForUpsert(userId);
    }

    public void unlockUser(String loginName) {
        mapper.activateUser(loginName);
    }

    public void setPassword(ChangePasswordRequest changePasswordRequest) {
        mapper.setPassword(changePasswordRequest);
    }

    public void setPasswordAndActivateUser(ChangePasswordRequest changePasswordRequest) {
        mapper.setPasswordAndActivateUser(changePasswordRequest);
    }

    public UserCompany getCompany(Integer inttraCompanyId) {
        UserCompany userCompany = mapperReadOnly.getCompanyName(inttraCompanyId);
        if (userCompany != null) {
            if ((userCompany.getNetworkParticipantId() != null) && (!userCompany.getNetworkParticipantId().equals(0))) {
                userCompany.setAddress(mapperReadOnly.getAddress(userCompany.getNetworkParticipantId()));
            }
        }
        return userCompany;
    }

    public boolean validateRelatedCompany(Integer sourceParticipantId, Integer targetParticipantId) {
        List<Integer> relatedCompanies = mapperReadOnly.getRelatedCompanies(sourceParticipantId);

        if (relatedCompanies != null && relatedCompanies.contains(targetParticipantId)) {
            return true;
        }

        return false;
    }

    public boolean validateChildCompany(int parentInttraCompanyId , Integer childInttraCompanyId) {
        List<Integer> childCompanies = mapperReadOnly.getChildrenInttraCompanyIds(parentInttraCompanyId);

        if (childCompanies != null && childCompanies.contains(childInttraCompanyId)) {
            System.out.println("inside if ");
            return true;
        }

        return false;
    }

    public void setPreferredLanguage(User user) {
        mapper.setPreferredLanguage(user);
    }

    public void softDeleteUser(Integer userId, String requestingPrincipal) {
        mapper.softDeleteUser(User.builder().userId(userId).lastModifiedBy(requestingPrincipal).build());
    }

    /**
     * Get GLV participants
     *
     * @param inttraCompanyId
     * @return GLVParticipantModule
     */
    public GLVParticipantModule getGLVParticipant(int inttraCompanyId) {
        return mapperReadOnly.getGLVParticipant(inttraCompanyId);
    }


    /**
     * Get the EnitityId for Login
     *
     * @param loginName User login emailaddress
     * @return IDP provider's entityId
     */
    public String getEntityIdForLoginName(String loginName) {
        User user = mapperReadOnly.getUserByLogin(loginName);
        if (user != null && !Strings.isNullOrEmpty(user.getIdpProvider())) {
            return mapperReadOnly.getEntityIdForProvider(user.getIdpProvider());
        }
        return null;
    }

    public UserAttribute getUserAttribute(int userId, boolean isLegacyUser, String attributeCodeType) {
        return mapperReadOnly.getUserAttribute(userId, isLegacyUser, attributeCodeType);
    }
    public List<String> getAllLegacyRoles(){
        return mapperReadOnly.getAllLegacyUsers();
    }
    public List<String> getAllLegacyRolesToCheck(){
        return mapperReadOnly.getAllLegacyRoles();
    }

    private User getUserByIdForUpsert(int userId) {
        User user = mapper.getUserById(userId);
        if (user != null && user.getNetworkParticipantId() != null) {
            Address address = mapper.getAddress(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public List<Integer>  getChildrenInttraCompanyIds(int parentInttraCompanyId) {
        return mapperReadOnly.getChildrenInttraCompanyIds(parentInttraCompanyId);
    }

    public String getUserPassword(int userId) {
        return mapperReadOnly.getUserPassword(userId);
    }

    public String getLegacyUserPassword(int legacyUserId) {
        return mapperReadOnly.getLegacyUserPassword(legacyUserId);
    }

    public CompanyDomainWhitelist getDomainWhitelist(String domain, Integer companyId) {

        return mapperReadOnly.getDomainWhitelist(domain, companyId);
    }

    public List<Integer> getAllRelatedINTTRACompanyIds(int networkParticipantId) {
        return mapperReadOnly.getAllRelatedINTTRACompanyIds(networkParticipantId);
    }

    public int getNetworkParticipantIdForCompany(Integer inttraCompanyId) {
        return mapperReadOnly.getNetworkParticipantIdForCompany(inttraCompanyId);
    }

    /**
     * Fetches submodule entitlements for a network participant scoped by module name.
     */
    public List<String> getSubmodulesForNetworkParticipant(int networkParticipantId, String moduleName) {
        return mapperReadOnly.getSubmodulesForNetworkParticipant(networkParticipantId, moduleName);
    }

    public Integer getGlobalParentInttraCompanyId(int networkParticipantId) {
        return mapperReadOnly.getGlobalParentInttraCompanyId(networkParticipantId);
    }

    public void auditSuspendOrUnSuspendedUser(Integer userId, String loggedInUserId) {
        mapper.auditSuspendOrUnSuspendedUser(userId, loggedInUserId);
    }

    public String getNetworkParticipantIdentifier(int networkParticipantId, String identifierType) {
        return mapperReadOnly.getNetworkParticipantIdentifier(networkParticipantId, identifierType);
    }

}
