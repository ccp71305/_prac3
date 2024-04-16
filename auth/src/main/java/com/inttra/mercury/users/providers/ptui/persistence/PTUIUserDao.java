package com.inttra.mercury.users.providers.ptui.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapperReadOnly;
import org.mybatis.guice.transactional.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class PTUIUserDao {

    private PTUIUserMapper mapper;
    private PTUIUserMapperReadOnly mapperReadOnly;

    @Inject
    public PTUIUserDao(PTUIUserMapper mapper, PTUIUserMapperReadOnly mapperReadOnly) {
        this.mapper = mapper;
        this.mapperReadOnly = mapperReadOnly;
    }


    public PTUIUserDetails getUserDetailsForLoginName(String loginName) {
        List<PTUIUserDetails> ptuiUserDetailsList = mapperReadOnly.getUserDetailsByLogin(loginName);
        if (null == ptuiUserDetailsList || ptuiUserDetailsList.size() == 0) {
            return null;
        }

        PTUIUserDetails ptuiUserDetails = ptuiUserDetailsList.stream().filter(pud -> pud.getLoginName().equals(loginName)).findFirst().orElse(null);

        if (ptuiUserDetails != null && ptuiUserDetails.getNetworkParticipantId() != null) {
            Address address = mapperReadOnly.getAddress(ptuiUserDetails.getNetworkParticipantId());
            ptuiUserDetails.setAddress(address);
        }
        return ptuiUserDetails;
    }

    public List<PTUIUserDetails> getUserForLogin(String loginName) {
        return mapperReadOnly.getUserForLogin(loginName);
    }

    public PTUIUserDetails getUserDetailsForUserId(int userId) {
        PTUIUserDetails ptuiUserDetails = mapperReadOnly.getUserDetailsById(userId);
        if (ptuiUserDetails != null && ptuiUserDetails.getNetworkParticipantId() != null) {
            Address address = mapperReadOnly.getAddress(ptuiUserDetails.getNetworkParticipantId());
            ptuiUserDetails.setAddress(address);
        }
        return ptuiUserDetails;
    }

    public PTUIUserDetails getLegacyUser(Integer userId, Integer inttraCompanyId) {
        return mapperReadOnly.getMigratedUser(User.builder().userId(userId).companyId(inttraCompanyId).build());
    }

    public Integer getLegacyUserId(Integer userId, Integer inttraCompanyId) {
        return mapperReadOnly.getLegacyUserId(User.builder().userId(userId).companyId(inttraCompanyId).build());
    }

    public void updateUserLegalAgreement(PTUIUserDetails ptuiUserDetails) {
        ptuiUserDetails.setLastLegalAgreementDate(new Date());
        mapper.updatePTUIUserLegalAgreement(ptuiUserDetails);
    }

    public List<Integer> listUsersOfCompany(String inttraCompanyId) {
        return mapperReadOnly.listUsersOfCompany(inttraCompanyId);
    }

    public void updateLastLoginDate(Integer userId) {
        mapper.updateLastLoginDate(PTUIUserDetails.builder().userId(userId).lastAccess(new Date()).build());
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

    public PTUIUserDetails undeleteUser(int userId) {
        mapper.undeleteById(userId);
        return getUserDetailsForUserIdForUpsert(userId);
    }

    public void unlockUser(String loginName) {
        mapper.activateUser(loginName);
    }

    public void setPassword(ChangePasswordRequest changePasswordRequest) {
        mapper.setPassword(changePasswordRequest);
    }

    public List<PTUIUserDetails> searchUsers(UserSearchRequest userSearchRequest) {
        List<PTUIUserDetails> users = mapperReadOnly.searchUsers(userSearchRequest);

        users.forEach(user -> {
            if (user != null && user.getNetworkParticipantId() != null) {
                Address address = mapperReadOnly.getAddress(user.getNetworkParticipantId());
                user.setAddress(address);
            }
        });

        return users;
    }

    public List<PTUIUserDetails> getLegacyUsersForNetworkUser(Integer userId) {
        return mapperReadOnly.getLegacyUsersForNetworkUser(userId);
    }

    @Transactional
    public PTUIUserDetails createLegacyUser(User user) {
        user.setCreatedDateUtc(new Date());
        mapper.insertUser(user);
        if (user.getLegacyRoles() != null && !user.getLegacyRoles().isEmpty()) {
            List<UserRole> legacyUserRoleList = user.getLegacyRoles().stream()
                    .map(legacyRoleId -> UserRole.builder()
                            .userId(user.getLegacyUserId())
                            .inttraCompanyId(user.getCompanyId())
                            .role(legacyRoleId)
                            .lastModifiedBy(user.getCreatedBy())
                            .build())
                    .collect(Collectors.toList());
            mapper.insertLegacyUserRoles(legacyUserRoleList);
        }
        return getUserDetailsForUserIdForUpsert(user.getLegacyUserId());
    }

    public PTUIUserDetails updateLegacyUser(User user) {
        mapper.updateUser(user);
        return getUserDetailsForUserIdForUpsert(user.getLegacyUserId());
    }

    public PTUIUserDetails mergeUser(User user, Integer legacyUserToMerge) {
        user.setLegacyUserId(legacyUserToMerge);
        mapper.updateMigrationStatus(user);
        return getUserDetailsForUserIdForUpsert(user.getLegacyUserId());
    }

    public void unlinkUser(Integer legacyUserId) {
        mapper.unlinkUser(legacyUserId);
    }

    public void setPreferredLanguage(User user) {
        mapper.setPreferredLanguage(user);
    }

    public void softDeleteUser(Integer userId, String requestingPrincipal) {
        mapper.softDeleteUser(User.builder().userId(userId).lastModifiedBy(requestingPrincipal));
    }

    private PTUIUserDetails getUserDetailsForUserIdForUpsert(int userId) {
        PTUIUserDetails ptuiUserDetails = mapper.getUserDetailsById(userId);
        if (ptuiUserDetails != null && ptuiUserDetails.getNetworkParticipantId() != null) {
            Address address = mapper.getAddress(ptuiUserDetails.getNetworkParticipantId());
            ptuiUserDetails.setAddress(address);
        }
        return ptuiUserDetails;
    }

    public List<UserRole> getLegacyUserRole(int userId) {
        return mapperReadOnly.getLegacyRoles(userId);
    }

    @Transactional
    public void updateLegacyUserRoles(List<UserRole> userRolesToUpdate, int legacyUserId) {

        List<UserRole> rolesToAdd =  new ArrayList<>();
        List<UserRole> rolesToRemove = new ArrayList<>();

        // Mybatis always return empty list when no results is found. hence no null check.
        List<UserRole> rolesFromDB = mapper.getLegacyRoles(legacyUserId);

        // add new roles not present in DB, but in update list
        rolesToAdd = userRolesToUpdate.stream().filter(role ->
                !rolesFromDB.stream().anyMatch(dbRole -> dbRole.getRole().equalsIgnoreCase(role.getRole()))).collect(Collectors.toList());

        // remove roles present in DB, but not un update list
        rolesToRemove = rolesFromDB.stream().filter(dbRole ->
                !userRolesToUpdate.stream().anyMatch(roleToUpdate -> roleToUpdate.getRole().equalsIgnoreCase(dbRole.getRole()))).collect(Collectors.toList());

        if(rolesToRemove != null && !rolesToRemove.isEmpty()) {
            mapper.deleteLegacyUserRoles(rolesToRemove, legacyUserId);
        }

        if(rolesToAdd != null && !rolesToAdd.isEmpty()) {
            mapper.insertLegacyUserRoles(rolesToAdd);
        }
    }

    public List<Integer>  getChildrenInttraCompanyIds(int parentInttraCompanyId) {
        return mapperReadOnly.getChildrenInttraCompanyIds(parentInttraCompanyId);
    }
}
