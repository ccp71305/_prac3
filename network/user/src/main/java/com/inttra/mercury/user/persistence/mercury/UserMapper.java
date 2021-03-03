package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

import static com.inttra.mercury.user.persistence.mercury.UserConstant.SELECT_USER;

public interface UserMapper {

    @Insert("INSERT INTO `User` " +
            "(userId, login, password, networkParticipantId, firstName, middleName, surName, companyName, " +
            "emailAddress, secondaryEmailAddress, primaryPhone, mobilePhone, fax, " +
            "lastLegalAgreementId, lastLegalAgreementDate, preferredLanguage, createdDate, createdBy, userStatus, loginFailure, userType, idpProvider) " +
            "VALUES(null, #{loginName}, #{password}, (Select Id from NetworkParticipant where inttraCompanyId=#{companyId} AND status='Active')," +
            " #{firstName}, #{middleName}, #{surName}, #{companyName}, " +
            "#{emailAddress}, #{secondaryEmailAddress}, #{primaryPhone}, #{mobilePhone}, #{fax}, " +
            "#{lastLegalAgreementId}, #{lastLegalAgreementDate}, #{preferredLanguage}, CURRENT_TIMESTAMP, #{createdBy}, 'STAGED', 0, #{userType}, #{idpProvider})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int addUser(User user);


    @Insert("INSERT INTO UserCompany " +
            "(userId, inttraCompanyId, preferred, lastModifiedBy, lastModifiedDate) " +
            "VALUES(#{userId}, #{inttraCompanyId}, #{preferred}, #{lastModifiedBy}, CURRENT_TIMESTAMP) ")
    void addUserCompany(UserCompany userCompany);


    @Insert({
            "<script>",
            "INSERT INTO UserRole (userId, inttraCompanyId, `role`, effectiveStartDt, effectiveEndDt, lastModifiedBy, lastModifiedDt) ",
            "Values ",
            "<foreach item='userRole' collection='userRoles' separator=','>",
                "(#{userRole.userId}, #{userRole.inttraCompanyId}, #{userRole.role}, #{userRole.effectiveStartDateUtc}, " +
                        " #{userRole.effectiveEndDateUtc}, #{userRole.lastModifiedBy}, #{userRole.lastModifiedDateUtc})",
            "</foreach> )",
            ";",
            "</script>"
    })
    void addUserRoles(@Param("userRoles") List<UserRole> userRoles);


    @Select(SELECT_USER + "where u.userId = #{userId}")
    User getUserById(int userId);

    @Select("select a.street1 as street1, a.street2 as street2, a.street3 as street3," +
            "a.city as city, a.subdivision as state, a.country as country, a.postalCode as zip from Address a " +
            "where a.NetworkParticipantId = #{id}")
    Address getAddress(int id);
}
