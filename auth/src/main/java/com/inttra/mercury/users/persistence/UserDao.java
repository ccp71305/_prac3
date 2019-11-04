package com.inttra.mercury.users.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import jdk.internal.joptsimple.internal.Strings;
import org.apache.ibatis.exceptions.PersistenceException;
import org.mybatis.guice.transactional.Transactional;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserDao {

    @Inject
    private UserMapper mapper;

    public User getUserById(int userId) {
        User user = mapper.getUserById(userId);
        if (user != null && user.getNetworkParticipantId() != null) {
            Address address = mapper.getAddress(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public User getUserbyLogin(String loginName) {
        User user = mapper.getUserByLogin(loginName);
        if (user != null) {
            Address address = mapper.getAddress(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public User validateLoginName(String loginName) {
        return mapper.validateUserLoginName(loginName);
    }

    public User getUserForLogin(String loginName) {
        return mapper.getUserForLogin(loginName);
    }

    public List<User> searchUsers(UserSearchRequest userSearchRequest) {
        List<User> users = mapper.searchUsers(userSearchRequest);

        users.forEach(user -> {
            if (user != null && user.getNetworkParticipantId() != null) {
                Address address = mapper.getAddress(user.getNetworkParticipantId());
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

        User createdUser = getUserById(user.getUserId());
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
        return getUserById(user.getUserId());
    }

    public void deleteUser (int userId) {
        mapper.deleteRoles(userId);
        mapper.deleteUserCompanies(userId);
        mapper.deleteUser(userId);
    }

    public List<UserRole> getAllRoles() {
        return mapper.getAllRoles();
    }

    public List<UserRole> getUserRoles(int userId) {
        return mapper.getUserRoles(UserCompany.builder().userId(userId).build());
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
        return mapper.getPasswordCommonWordMatches(password);
    }

    public List<String> getPasswordSequences(String password) {
        return mapper.getPasswordSequenceMatches("%"+password+"%");
    }

    public List<UserCompany> getUserCompanies(int userId) {
        List<UserCompany> userCompanies =  mapper.getUserCompanies(userId);
        if (userCompanies != null && userCompanies.size() > 0) {
            userCompanies.forEach(userCompany -> {
                if (userCompany.getNetworkParticipantId() != null && userCompany.getNetworkParticipantId() != 0) {
                    Address address = mapper.getAddress(userCompany.getNetworkParticipantId());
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
        return mapper.getMigratedModulesForCompany(inttraCompanyId);
    }

    public List<String> getUserCompanyFunctions(Integer inttraCompanyId){
        return mapper.getUserCompanyFunctions(inttraCompanyId);
    }

    public List<UserOfacStatus> getUserOfacStatus() {
        return mapper.getUserOfacStatus();
    }

    public List<UserOfacStatus> getUserOfacStatusForUserId(Integer userId) {
        return mapper.getUserOfacStatusForUser(userId);
    }

    public UserOfacStatus getLatestUserOfacStatusForUserId(Integer userId) {
        return mapper.getLatestUserOfacStatusForUser(userId);
    }

    public UserOfacStatus getUserOfacStatusById(Integer id) {
        return mapper.getUserOfacStatusById(id);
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

    public void suspendUser(String loginName) {
        mapper.suspendUser(loginName);
    }

    public void unsuspendUser(String loginName) {
        mapper.activateUser(loginName);
    }

    public void activateUser(String loginName) {
        mapper.activateUser(loginName);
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
        UserCompany userCompany = mapper.getCompanyName(inttraCompanyId);
        if (userCompany != null) {
            if ((userCompany.getNetworkParticipantId() != null) && (!userCompany.getNetworkParticipantId().equals(0))) {
                userCompany.setAddress(mapper.getAddress(userCompany.getNetworkParticipantId()));
            }
        }
        return userCompany;
    }

    public boolean validateRelatedCompany(Integer sourceParticipantId, Integer targetParticipantId) {
        List<Integer> relatedCompanies = mapper.getRelatedCompanies(sourceParticipantId);

        if (relatedCompanies != null && relatedCompanies.contains(targetParticipantId)) {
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
     * @param inttraCompanyId
     * @return GLVParticipantModule
     */
    public GLVParticipantModule getGLVParticipant(int inttraCompanyId) {
        return mapper.getGLVParticipant(inttraCompanyId);
    }


    /**
     *  Get the EnitityId for Login
     * @param loginName User login emailaddress
     * @return IDP provider's entityId
     */
    public String getEntityIdForLoginName(String loginName) {
        User user = mapper.getUserByLogin(loginName);
        if (user != null && !Strings.isNullOrEmpty(user.getIdpProvider())) {
            return mapper.getEntityIdForProvider(user.getIdpProvider());
        }
        return null;
    }
}
