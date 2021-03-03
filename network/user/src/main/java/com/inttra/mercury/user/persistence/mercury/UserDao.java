package com.inttra.mercury.user.persistence.mercury;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class UserDao {

    private UserReadOnlyMapper userReadOnlyMapper;
    private UserMapper mapper;

    @Inject
    public UserDao(UserReadOnlyMapper userReadOnlyMapper, UserMapper userMapper) {
        this.userReadOnlyMapper = userReadOnlyMapper;
        this.mapper = userMapper;
    }

    public String getInttraCompanyIdForUserLogin(String loginName) {
        return userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName);
    }

    public User getUserByLoginName(String loginName){
        return userReadOnlyMapper.getUserByLoginName(loginName);
    }

    @Transactional
    public User addUser(InttraPrincipal inttraPrincipal,  User user) {
        mapper.addUser(user);
        mapper.addUserCompany(UserCompany.builder().userId(user.getUserId()).inttraCompanyId(user.getCompanyId()).preferred(true).build());

        if(user.getRoles() != null && !user.getRoles().isEmpty()) {
            List<UserRole> userRoles = user.getRoles().stream()
                    .map(role -> UserRole.builder()
                                .userId(user.getUserId())
                                .inttraCompanyId(user.getCompanyId())
                                .role(role)
                                .effectiveStartDateUtc(new Date())
                                .lastModifiedDateUtc(new Date())
                                .lastModifiedBy(inttraPrincipal.calcFullName())
                                .build())
                    .collect(Collectors.toList());
            mapper.addUserRoles(userRoles);
        }

        return getUser(user.getUserId());
    }

    private User getUser(int userId) {
        User user = mapper.getUserById(userId);
        if (user != null && user.getNetworkParticipantId() != null) {
            Address address = mapper.getAddress(user.getNetworkParticipantId());
            user.setAddress(address);
        }
        return user;
    }

    public User validateLoginName(String loginName) {
        return userReadOnlyMapper.validateUserLoginName(loginName);
    }

    public List<Entitlement> getEntitlements(String inttraCompanyId) {
        return userReadOnlyMapper.getEntitlementsForCompany(inttraCompanyId);
    }
}
