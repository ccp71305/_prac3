package com.inttra.mercury.user.persistence.mercury;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class LegacyUserDao {

    private LegacyUserMapper mapper;
    private LegacyUserReadOnlyMapper readOnlyMapper;


    @Inject
    public LegacyUserDao(LegacyUserMapper mapper, LegacyUserReadOnlyMapper readOnlyMapper) {
        this.mapper = mapper;
        this.readOnlyMapper = readOnlyMapper;
    }

    @Transactional
    public LegacyUserDetails createLegacyUser(User user) {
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
        return getUserDetails(user.getLegacyUserId());
    }

    public LegacyUserDetails getUserDetailsForLoginName(String loginName) {
        List<LegacyUserDetails> legacyUserDetailsList = readOnlyMapper.getUserDetailsByLogin(loginName);
        if (null == legacyUserDetailsList || legacyUserDetailsList.size() == 0) {
            return null;
        }

        LegacyUserDetails legacyUserDetails = legacyUserDetailsList.stream().filter(pud -> pud.getLoginName().equals(loginName)).findFirst().orElse(null);

        if (legacyUserDetails != null && legacyUserDetails.getNetworkParticipantId() != null) {
            Address address = readOnlyMapper.getAddress(legacyUserDetails.getNetworkParticipantId());
            legacyUserDetails.setAddress(address);
        }
        return legacyUserDetails;
    }

    private LegacyUserDetails getUserDetails(int userId) {
        LegacyUserDetails legacyUserDetails = mapper.getUserDetailsById(userId);
        if (legacyUserDetails != null && legacyUserDetails.getNetworkParticipantId() != null) {
            Address address = mapper.getAddress(legacyUserDetails.getNetworkParticipantId());
            legacyUserDetails.setAddress(address);
        }
        return legacyUserDetails;
    }

    public Set<Integer> getCompaniesFromLegacyUser(int newUserId) {
        return mapper.getCompaniesFromLegacyUser(newUserId);
    }
}
