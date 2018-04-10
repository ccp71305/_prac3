package com.inttra.mercury.users.providers.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

public class UserService {

    private final UserDao userDao;
    private final EntitlementsService entitlementsService;

    @Inject
    public UserService(UserDao userDao, EntitlementsService entitlementsService) {
        this.userDao = userDao;
        this.entitlementsService = entitlementsService;
    }

    public User getUser(String loginName) {
        User user = userDao.getUserbyLogin(loginName);

        if (user == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        } else {
            List<Entitlement> entitlements = entitlementsService.getEntitlements(user.getNetworkParticipantId());

            if (entitlements != null) {
                user.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
            }

            List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());

            if (userRoles != null) {
                user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
            }

            return user;
        }
    }

    public User getUser(int userId) {
        User user = userDao.getUserById(userId);

        List<Entitlement> entitlements = entitlementsService.getEntitlements(user.getNetworkParticipantId());

        if (entitlements != null) {
            user.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
        }

        List<UserRole> userRoles = userDao.getUserRoles(user.getUserId());

        if (userRoles != null) {
            user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
        }

        return user;
    }

    public void triggerResetPwdEmail(String userName) {

    }


}
