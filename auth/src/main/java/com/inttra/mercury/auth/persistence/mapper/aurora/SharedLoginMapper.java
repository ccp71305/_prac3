package com.inttra.mercury.auth.persistence.mapper.aurora;

import org.apache.ibatis.annotations.*;
import com.inttra.mercury.auth.model.SharedLoginPreference;

public interface SharedLoginMapper {

    @Select("SELECT `userId`, `userInfoPreference`, `companyInfoPreference`, `inttraEntitlementPreference`, " +
            " FROM `SharedLoginPreferences` WHERE `userId` = #{userId}")
    @Results(id="PreferenceResult", value = {
            @Result(column = "userId", property = "userId"),
            @Result(column = "userInfoPreference", property = "userInfoPreference"),
            @Result(column = "companyInfoPreference", property = "companyInfoPreference"),
            @Result(column = "inttraEntitlementPreference", property = "inttraEntitlementPreference"),
            @Result(column = "lastModifiedDate", property = "lastModifiedDate"),
            @Result(column = "createdDate", property = "createdDate")
    })
    SharedLoginPreference getPreferenceByUserId(int userId);
}
