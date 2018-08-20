package com.inttra.mercury.users.providers.ptui.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;

import java.util.Date;
import java.util.List;

public class PTUIUserDao {

    @Inject
    private PTUIUserMapper mapper;

    public PTUIUserDetails getUserDetailsForLoginName(String loginName) {
        PTUIUserDetails ptuiUserDetails = mapper.getUserDetailsByLogin(loginName);
        if (ptuiUserDetails != null && ptuiUserDetails.getNetworkParticipantId() != null) {
            Address address = mapper.getAddress(ptuiUserDetails.getNetworkParticipantId());
            ptuiUserDetails.setAddress(address);
        }
        return ptuiUserDetails;
    }

    public List<PTUIUserDetails> getUserForLogin(String loginName) {
        return mapper.getUserForLogin(loginName);
    }

    public PTUIUserDetails getUserDetailsForUserId(int userId) {
        PTUIUserDetails ptuiUserDetails = mapper.getUserDetailsById(userId);
        if (ptuiUserDetails != null && ptuiUserDetails.getNetworkParticipantId() != null) {
            Address address = mapper.getAddress(ptuiUserDetails.getNetworkParticipantId());
            ptuiUserDetails.setAddress(address);
        }
        return ptuiUserDetails;
    }

    public PTUIUserDetails getLegacyUser(Integer userId, Integer inttraCompanyId) {
        return mapper.getMigratedUser(User.builder().userId(userId).companyId(inttraCompanyId).build());
    }

    public Integer getLegacyUserId(Integer userId, Integer inttraCompanyId) {
        return mapper.getLegacyUserId(User.builder().userId(userId).companyId(inttraCompanyId).build());
    }

    public void updateUserLegalAgreement(PTUIUserDetails ptuiUserDetails) {
        ptuiUserDetails.setLastLegalAgreementDate(new Date());
        mapper.updatePTUIUserLegalAgreement(ptuiUserDetails);
    }

    public List<Integer> listUsersOfCompany(String inttraCompanyId) {
        return mapper.listUsersOfCompany(inttraCompanyId);
    }

    public void updateLastLoginDate(String loginName) {
        mapper.updateLastLoginDate(PTUIUserDetails.builder().loginName(loginName).lastAccess(new Date()).build());
    }

    public void incrementLoginFailCounterAndLockUser(String loginName) {
        mapper.incrementLoginFailCounter(loginName);
        mapper.lockUser(loginName);
    }

    public void resetLoginFailCounter(String loginName) {
        mapper.resetLoginFailCounter(loginName);
    }

    public void suspendUser(String loginName) {
        mapper.suspendUser(loginName);
    }

    public void unsuspendUser(String loginName) {
        mapper.activateUser(loginName);
    }

    public void unlockUser(String loginName) {
        mapper.activateUser(loginName);
    }

    public void setPassword(ChangePasswordRequest changePasswordRequest) {
        mapper.setPassword(changePasswordRequest);
    }

    public List<PTUIUserDetails> searchUsers(UserSearchRequest userSearchRequest) {
        List<PTUIUserDetails> users = mapper.searchUsers(userSearchRequest);

        users.forEach(user -> {
            if (user != null && user.getNetworkParticipantId() != null) {
                Address address = mapper.getAddress(user.getNetworkParticipantId());
                user.setAddress(address);
            }
        });

        return users;
    }

    public List<PTUIUserDetails> getLegacyUsersForNetworkUser(Integer userId) {
        return mapper.getLegacyUsersForNetworkUser(userId);
    }

    public PTUIUserDetails createLegacyUser(User user) {
        user.setCreatedDateUtc(new Date());
        mapper.insertUser(user);
        return getUserDetailsForUserId(user.getLegacyUserId());
    }

    public PTUIUserDetails updateLegacyUser(User user) {
        mapper.updateUser(user);
        return getUserDetailsForUserId(user.getLegacyUserId());
    }

    public PTUIUserDetails migrateUser(User user) {
        mapper.updateMigrationStatus(user);
        return getUserDetailsForUserId(user.getLegacyUserId());
    }
}
