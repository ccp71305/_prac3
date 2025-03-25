package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.user.model.UserSearchRequest;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

import static com.inttra.mercury.user.persistence.mercury.UserConstant.SELECT_LEGACY_USER;

public interface LegacyUserReadOnlyMapper {

    @Select(SELECT_LEGACY_USER + "where LU.LOGIN_NAME = #{loginName} and LU.MIGRATED = 0 and LU.USER_ACCOUNT_STATUS <> 'DEL' ")
    List<LegacyUserDetails> getUserDetailsByLogin(String loginName);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);

    @Select(SELECT_LEGACY_USER + "where LU.NEW_USER_ID = #{newUserId}")
    List<LegacyUserDetails> getUserDetailsByNewUserId(@Param("newUserId") int newUserId);
}
