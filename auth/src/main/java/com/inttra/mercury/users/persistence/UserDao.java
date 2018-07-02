package com.inttra.mercury.users.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import org.mybatis.guice.transactional.Transactional;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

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

            List<UserOfacStatus> userOfacStatuses = mapper.getUserOfacStatusForUser(user.getUserId());
            if (userOfacStatuses != null & userOfacStatuses.size() > 0) {
                Comparator<UserOfacStatus> ofacComparator = Comparator.comparing(UserOfacStatus::getLastModifiedDateUtc);
                UserOfacStatus lastestUserOfacStatus = userOfacStatuses.stream().max(ofacComparator).get();
                user.setUserOfacStatus(lastestUserOfacStatus.getOfacStatus().toString());
            }
        }
        return user;
    }

    @Transactional
    public User addUser(User user) {
        mapper.addUser(user);
        User createdUser = getUserById(user.getUserId());

        if (createdUser.getCompanyId() == null || createdUser.getCompanyId().equals(0)) {
            mapper.deleteUser(createdUser.getUserId());
            throw new IllegalArgumentException("Wrong Inttra Company Id");
        }

        UserCompany userCompany = UserCompany.builder().userId(user.getUserId()).inttraCompanyId(user.getCompanyId()).preferred(true).build();
        mapper.addUserCompany(userCompany);
        return createdUser;
    }

    public void deleteUser (int userId) {
        mapper.deleteRoles(userId);
        mapper.deleteUserCompanies(userId);
        mapper.deleteUser(userId);
    }

    public List<UserRole> getAllRoles() {
        return mapper.getAllRoles();
    }

    public List<UserRole> getUserRoles(int userId, Integer inttraCompanyId) {
        return mapper.getUserRoles(UserCompany.builder().userId(userId).inttraCompanyId(inttraCompanyId).build());
    }

    public void addUserRole(UserRole userRole) {
        mapper.addUserRole(userRole);
    }

    public User updateUser(int userId, User user) {
        mapper.updateUser(userId, user);
        return getUserById(user.getUserId());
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

    public List<Integer> getUsersOfCompany(String inttraCompanyId) {
        return mapper.getUserIdsForCompany(inttraCompanyId);
    }

    public List<UserCompany> getUserCompanies(int userId) {
        return mapper.getUserCompanies(userId);
    }

    public List<String> getMigratedModulesForCompany(Integer inttraCompanyId) {
        return mapper.getMigratedModulesForCompany(inttraCompanyId);
    }

    public List<UserOfacStatus> getUserOfacStatus() {
        return mapper.getUserOfacStatus();
    }

    public List<UserOfacStatus> getUserOfacStatusForUserId(Integer userId) {
        return mapper.getUserOfacStatusForUser(userId);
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

    public List<String> getUserCompanyFunctions(Integer inttraCompanyId){
        return mapper.getUserCompanyFunctions(inttraCompanyId);
    }

}
