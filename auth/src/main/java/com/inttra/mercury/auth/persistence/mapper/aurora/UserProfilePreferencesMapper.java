package com.inttra.mercury.auth.persistence.mapper.aurora;

import org.apache.ibatis.annotations.*;
import com.inttra.mercury.users.model.UserProfilePreference;

public interface UserProfilePreferencesMapper {

    @Select("SELECT `userId`, `userInfoPreference`, `companyInfoPreference`, `inttraEntitlementPreference`, " +
            "`createdDate` , `lastModifiedDate`" +
            " FROM `UserProfilePreferences` WHERE `userId` = #{userId}")
    @Results(id="PreferenceResult", value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "userInfoPreference", property = "userInfoPreference"),
            @Result(column = "companyInfoPreference", property = "companyInfoPreference"),
            @Result(column = "inttraEntitlementPreference", property = "inttraEntitlementPreference"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "createdDate", property = "createdDate")
    })
    UserProfilePreference getPreferenceByUserId(int userId);


    @Insert("INSERT INTO `UserProfilePreferences` (`userId`, `userInfoPreference`, `companyInfoPreference`, " +
            "`inttraEntitlementPreference`,`createdDate`) " +
            "VALUES (#{userId}, #{userInfoPreference}, #{companyInfoPreference}, " +
            "#{inttraEntitlementPreference}, #{createdDate})")
    void insert(UserProfilePreference preference);

    @Update("UPDATE `UserProfilePreferences` SET `userInfoPreference` = #{userInfoPreference}, " +
            "`companyInfoPreference` = #{companyInfoPreference}," +
            "`inttraEntitlementPreference` = #{inttraEntitlementPreference}," +
            "`lastModifiedDate` = #{lastModifiedDate}, `createdDate` = #{createdDate} " +
            "WHERE `userId` = #{userId}")
    void update(UserProfilePreference preference);
}
