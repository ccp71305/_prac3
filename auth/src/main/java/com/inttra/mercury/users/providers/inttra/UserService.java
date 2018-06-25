package com.inttra.mercury.users.providers.inttra;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class UserService {

    public static final String USER_CREATION_FAILED_ERROR_MESSAGE = "User Creation Failed";
    public static final String ROLE_CREATION_FAILED_ERROR_MESSAGE = "Role Creation Failed";

    private final UserDao userDao;
    private final EntitlementsService entitlementsService;
    private final OktaUserService oktaUserService;

    @Inject
    public UserService(UserDao userDao, EntitlementsService entitlementsService, OktaUserService oktaUserService) {
        this.userDao = userDao;
        this.entitlementsService = entitlementsService;
        this.oktaUserService = oktaUserService;
    }

    public User getUser(String loginName) throws WebApplicationException {
        if (Strings.isNullOrEmpty(loginName)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user = userDao.getUserbyLogin(loginName);
        User oktaUser = oktaUserService.getUser(loginName);

        if (user == null || oktaUser == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        setPreferredCompany(user);
        user.setLastLogin(oktaUser.getLastLogin());
        return getUserEntitlementsAndRoles(user);
    }

    private void setPreferredCompany(User user) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(user.getUserId());
        UserCompany preferredCompany = userCompanies.stream().filter((userCompany -> userCompany.getPreferred().equals(true))).findAny().get();

        user.setCompanyId(preferredCompany.getInttraCompanyId());
        user.setNetworkParticipantId(preferredCompany.getNetworkParticipantId());
    }

    public User getUser(int userId) throws WebApplicationException {
        User user = userDao.getUserById(userId);

        if (user == null) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        User oktaUser = oktaUserService.getUser(user.getLoginName());
        setPreferredCompany(user);
        user.setLastLogin(oktaUser.getLastLogin());
        return getUserEntitlementsAndRoles(user);
    }

    private User getUserEntitlementsAndRoles(User user) {
        List<Entitlement> entitlements = entitlementsService.getEntitlements(user.getNetworkParticipantId());
        if (entitlements != null) {
            user.setEntitlements(entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet()));
        }

        List<UserRole> userRoles = userDao.getUserRoles(user.getUserId(), user.getCompanyId());
        if (userRoles != null) {
            user.setRoles(userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet()));
        }

        return user;
    }

    public boolean validateCompanyForUser(Integer userId, Integer switchCompanyId) {
        List<UserCompany> userCompanies = userDao.getUserCompanies(userId);
        return userCompanies.stream().filter((userCompany -> userCompany.getInttraCompanyId().equals(switchCompanyId))).findAny().isPresent();
    }

    public Set<String> getUserCompanyRoles(Integer userId, Integer inttraCompanyId) throws IllegalArgumentException {
        List<UserRole> userRoles = userDao.getUserRoles(userId, inttraCompanyId);
        if (userRoles != null && userRoles.size() > 0) {
            return userRoles.stream().map(UserRole::getRole).collect(Collectors.toSet());
        } else {
            throw new IllegalArgumentException();
        }
    }

    public User createInttraUser(User user) {
        try {
            User newUser = userDao.addUser(user);
            Set<String> roles = user.getRoles();

            try {
                if (roles != null && roles.size() > 0) {
                    newUser.setRoles(new HashSet<>());
                    roles.forEach(role -> {
                        UserRole userRole = UserRole.builder().userId(newUser.getUserId()).inttraCompanyId(user.getCompanyId()).role(role).effectiveStartDateUtc(new Date()).lastModifiedDateUtc(new Date()).build();
                        userDao.addUserRole(userRole);
                        newUser.getRoles().add(role);
                    });
                }
            } catch (PersistenceException pe) {
                log.error("Persistence Error in Role Creation", pe);
                throw new WebApplicationException(ROLE_CREATION_FAILED_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
            }
            return newUser;
        } catch (PersistenceException pe) {
            log.error("Persistence Error", pe);
            throw new WebApplicationException(USER_CREATION_FAILED_ERROR_MESSAGE, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public List<String> getMigratedModulesForCompany(Integer inttraCompanyId) {
        return userDao.getMigratedModulesForCompany(inttraCompanyId);
    }

}
