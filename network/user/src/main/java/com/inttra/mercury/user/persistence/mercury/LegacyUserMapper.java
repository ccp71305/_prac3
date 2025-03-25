package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Set;

import static com.inttra.mercury.user.persistence.mercury.UserConstant.SELECT_LEGACY_USER;

public interface LegacyUserMapper {

    @Insert("INSERT INTO Network.LEGACY_USERS " +
            "(USER_ID, NEW_USER_ID, MIGRATED, PW_STATUS_CODE, LOGIN_NAME, USER_ACCOUNT_STATUS, PASSWORD, " +
            "FIRST_NAME, SURNAME, MIDDLE_NAME, EMAIL_ADDRESS, PRIMARY_PHONE, MOBILE_PHONE, " +
            "FAX, PREFERRED_LANGUAGE, COMPANY_ID, CREATION_DATE) " +
            "VALUES(#{legacyUserId}, #{userId}, 1, null, #{loginName}, 'ACT', null, #{firstName}, #{surName}, #{middleName}, " +
            "#{emailAddress}, #{primaryPhone}, #{mobilePhone}, #{fax}, #{preferredLanguage}, #{companyId}, #{createdDateUtc})")
    @Options(useGeneratedKeys = true, keyProperty = "legacyUserId")
    void insertUser(User user);

    @Update("UPDATE Network.LEGACY_USERS " +
            "SET FIRST_NAME=#{user.firstName}, SURNAME=#{user.surName}, MIDDLE_NAME=#{user.middleName}, EMAIL_ADDRESS=#{user.emailAddress}, " +
            " PRIMARY_PHONE=#{user.primaryPhone}, MOBILE_PHONE=#{user.mobilePhone}, FAX=#{user.fax}, PREFERRED_LANGUAGE=#{user.preferredLanguage}, LAST_MODIFIED_BY= #{user.lastModifiedBy} " +
            " WHERE USER_ID=#{userId}")
    void updateUser(@Param("user") User user, @Param("userId") int userId);

    @Insert({
            "<script>",
            "INSERT INTO Network.Legacy_UserRole (userId, inttraCompanyId, role_id, createdBy, lastModifiedBy) VALUES ",
            "<foreach item='userRole' collection='userRoles' open='' separator=',' close=''>",
            "(",
                "#{userRole.userId,jdbcType=INTEGER}, #{userRole.inttraCompanyId,jdbcType=VARCHAR}, #{userRole.role,jdbcType=INTEGER}",
                ", #{userRole.lastModifiedBy,jdbcType=VARCHAR}, #{userRole.lastModifiedBy,jdbcType=VARCHAR}",
            ")",
            "</foreach>",
            "</script>"
    })
    void insertLegacyUserRoles(@Param("userRoles") List<UserRole> userRoles);

    @Delete("DELETE FROM Network.Legacy_UserRole WHERE userId=#{userId}")
    void deleteLegacyUserRoles(@Param("userId") int userId);

    @Select(SELECT_LEGACY_USER + "where LU.USER_ID = #{userId}")
    LegacyUserDetails getUserDetailsById(int userId);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);


    @Select("SELECT COMPANY_ID from Network.LEGACY_USERS WHERE NEW_USER_ID = #{newuserId}")
    Set<Integer> getCompaniesFromLegacyUser(@Param("newuserId") int newUserId);
}
