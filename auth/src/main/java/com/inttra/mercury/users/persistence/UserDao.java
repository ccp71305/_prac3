package com.inttra.mercury.users.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;

import java.util.Date;
import java.util.List;

public class UserDao {

    @Inject
    private UserMapper mapper;

    public User getUserById(int userId) {
        return mapper.getUserById(userId);
    }

    public User getUserbyLogin(String loginName) {
        return mapper.getUserByLogin(loginName);
    }

    public User addUser(User user) {
        int id = mapper.addUser(user);
        return getUserById(user.getUserId());
    }

    public void deleteUser (int userId) {
        mapper.deleteUser(userId);
    }

    public List<UserRole> getUserRoles(int userId) {
        return mapper.getUserRoles(userId);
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
}
