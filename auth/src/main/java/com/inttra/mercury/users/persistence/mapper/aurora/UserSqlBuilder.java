package com.inttra.mercury.users.persistence.mapper.aurora;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.User;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;

import static com.inttra.mercury.users.providers.inttra.UserService.IDP_PROVIDER_INTTRA;

@Slf4j
public class UserSqlBuilder {

    public String buildUserUpdateQuery(User user) {
        return new SQL() {
            {
                UPDATE("`User`")
                .SET("firstName=#{firstName}, middleName=#{middleName}, surName=#{surName}, secondaryEmailAddress=#{secondaryEmailAddress}, " +
                        "primaryPhone=#{primaryPhone}, mobilePhone=#{mobilePhone}, fax=#{fax}, lastModifiedDate=CURRENT_TIMESTAMP, " +
                        "lastModifiedBy=#{lastModifiedBy}, preferredLanguage = #{preferredLanguage} ");

                if (!Strings.isNullOrEmpty(user.getLoginName())) {
                    SET("login=#{loginName}");
                }

                if (!Strings.isNullOrEmpty(user.getEmailAddress()) && !IDP_PROVIDER_INTTRA.equalsIgnoreCase(user.getIdpProvider())) {
                    SET("emailAddress=#{emailAddress}");
                }

                WHERE("userId=#{userId}");
            }
        }.toString();
    }
}
