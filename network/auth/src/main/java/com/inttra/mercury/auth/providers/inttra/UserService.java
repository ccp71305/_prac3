package com.inttra.mercury.auth.providers.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserRole;
import com.inttra.mercury.auth.persistence.UserDao;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public class UserService {

    private final UserDao userDao;

    @Inject
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User getUser(String loginName) {
        User user = userDao.getUserbyLogin(loginName);

        if (user == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        } else {
            List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());

            if (userRoles != null) {
                user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
            }

            return user;
        }
    }

    public User getUser(int userId) {
        User user = userDao.getUserById(userId);
        List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());

        if (userRoles != null) {
            user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
        }

        return user;
    }

}
