package com.inttra.mercury.users.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;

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

    public void addUserLegalAgreement(UserLegalAgreement userLegalAgreement) {
        mapper.addUserLegalAgreement(userLegalAgreement);
    }

    public UserLegalAgreement getLatestUserLegalAgreement(int userId) {
        return mapper.getLatestUserLegalAgreement(userId);
    }

    public List<UserLegalAgreement> getAllUserLegalAgreements(int userId) {
        return mapper.getAllUserLegalAgreements(userId);
    }
}
