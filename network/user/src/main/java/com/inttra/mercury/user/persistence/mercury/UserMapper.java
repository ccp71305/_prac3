package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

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
            "</foreach>",
            "</script>"
    })
    void addUserRoles(@Param("userRoles") List<UserRole> userRoles);


    @Select(SELECT_USER + "where u.userId = #{userId}")
    User getUserById(int userId);

    @Update("Update UserCompany set preferred = #{preferred}, lastModifiedBy = #{lastModifiedBy}, lastModifiedDate = CURRENT_TIMESTAMP " +
            "where userId = #{userId} and inttraCompanyId = #{inttraCompanyId}")
    void updateUserCompany(UserCompany userCompany);

    @Delete("Delete from UserCompany where userId = #{userId} and inttraCompanyId = #{inttraCompanyId}")
    void deleteUserCompany(@Param("userId") int userId, @Param("inttraCompanyId") int inttraCompanyId);

    @Select("SELECT uc.userId, uc.inttraCompanyId, np.Id as networkParticipantId, LU.USER_ID as legacyUserId, np.name as companyName, uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
            "FROM UserCompany uc " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = uc.userId and LU.COMPANY_ID = uc.inttraCompanyId " +
            "where uc.userId = #{userId}")
    List<UserCompany> getUserCompanies(int userId);

    @Select("SELECT uc.id, uc.userId, uc.inttraCompanyId, np.Id as networkParticipantId, LU.USER_ID as legacyUserId, np.name as companyName, uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
            "FROM UserCompany uc " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = uc.userId and LU.COMPANY_ID = uc.inttraCompanyId " +
            "where uc.inttraCompanyId = #{inttraCompanyId} and uc.preferred =0")
    List<UserCompany> getUserListBasedOnInttraCompanyIdPreferredZero(int inttraCompanyId);

    @Insert("INSERT INTO Network.UserOfacStatus " +
            "(id, userId, firstName, middleName, surName, ofacStatus, lastModifiedDate, lastModifiedBy) " +
            "VALUES(null, #{userId}, #{firstName}, #{middleName}, #{surName}, #{ofacStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, CURRENT_TIMESTAMP, #{lastModifiedBy})")
    void insertOfacStatusForUser(UserOfacStatus userOfacStatus);

    @Update({"UPDATE Network.UserOfacStatus " +
            "SET userId=#{userId}, firstName=#{firstName}, middleName=#{middleName}, surName=#{surName}, " +
            "ofacStatus=#{ofacStatus, typeHandler=org.apache.ibatis.type.EnumTypeHandler}, lastModifiedDate=#{lastModifiedDateUtc}, lastModifiedBy=#{lastModifiedBy} " +
            "WHERE id=#{id}"})
    void updateOfacStatusForUser(UserOfacStatus userOfacStatus);

    @Update("Update Network.`User` set userStatus = 'ACTIVE', loginFailure = 0 where userId = #{userId}")
    void activateUser(int userId);

    @Insert("INSERT INTO Network.LinkedUsers" +
            "(userId, linkedUserId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy) " +
            "VALUES(#{linkedUser.userId}, #{linkedUser.linkedUserId}, #{linkedUser.active}, CURRENT_TIMESTAMP, #{linkedUser.createdBy}, CURRENT_TIMESTAMP, #{linkedUser.lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertLinkedUser(@Param("linkedUser") LinkedUser linkedUser);

    @Update("UPDATE Network.LinkedUsers" +
            " SET linkedUserId = #{linkedUser.linkedUserId},  active = #{linkedUser.active}, lastModifiedDate=CURRENT_TIMESTAMP, lastModifiedBy=#{linkedUser.lastModifiedBy}" +
            " WHERE id = #{linkedUser.id}")
    void updateLinkedUser(@Param("linkedUser") LinkedUser linkedUser);

    @Delete("DELETE FROM Network.LinkedUsers WHERE id = #{id}")
    void deleteLinkedUser(@Param("id") int id);

    @Select("SELECT id, userId, linkedUserId, active, createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            " FROM Network.LinkedUsers where id = #{id}")
    LinkedUser getLinkedUser(@Param("id") int id);

    @Insert("INSERT INTO Network.UserAttribute " +
            "(Id, userId, legacyUser, attributeTypeCode, value, createdBy, lastModifiedBy) " +
            "VALUES (null, #{userId}, #{legacyUser},  #{attributeTypeCode} , #{value}, #{createdBy}, #{lastModifiedBy})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertUserAttribute(UserAttribute userAttribute);

    @Update("UPDATE Network.UserAttribute " +
            "SET " +
            "`value` = #{value}, `lastModifiedDate` = NOW(), `lastModifiedBy` = #{lastModifiedBy}  " +
            "WHERE `Id` = #{id}")
    int updateUserAttribute(UserAttribute userAttribute);

    @Select("select Id, userId, legacyUser, attributeTypeCode, value, " +
            "createdDate, createdBy, lastModifiedDate, lastModifiedBy " +
            "FROM Network.UserAttribute where userId = #{userId} and legacyUser = #{legacyUser} and attributeTypeCode = #{code}")
    List<UserAttribute> getUserAttribute(@Param("userId") int userId,
                                         @Param("legacyUser") boolean legacyUser, @Param("code") String code);

    @Delete("Delete from UserRole where userId=#{userId}")
    void deleteRoles(int userId);

    @Delete("Delete from User where userId=#{userId}")
    void deleteUser(int userId);

    @Delete("Delete from UserCompany where userId = #{userId}")
    void deleteUserCompanies(int userId);

    @Delete("Delete from UserCompany where userId = #{userId} and preferred = 0")
    void deleteUserLinkedCompanies(int userId);

    @Update("UPDATE Network.`User` SET firstName=#{user.firstName}, middleName=#{user.middleName}, surName=#{user.surName}, " +
            " secondaryEmailAddress=#{user.secondaryEmailAddress}, primaryPhone=#{user.primaryPhone}, " +
            " mobilePhone=#{user.mobilePhone}, fax=#{user.fax}, lastModifiedDate=CURRENT_TIMESTAMP, " +
            " lastModifiedBy=#{user.lastModifiedBy}, preferredLanguage=#{user.preferredLanguage} " +
            " WHERE userId=#{user.userId};")
    void updateUser(@Param("user") User user);

    @Select("SELECT uc.inttraCompanyId " +
            "FROM UserCompany uc " +
            "JOIN NetworkParticipant np on np.inttraCompanyId = uc.inttraCompanyId AND np.status = 'Active' " +
            "LEFT OUTER JOIN LEGACY_USERS LU on LU.NEW_USER_ID = uc.userId and LU.COMPANY_ID = uc.inttraCompanyId " +
            "where uc.userId = #{userId} and uc.preferred =1")

    int getUserListBasedOnInttraCompanyIdPreferredOne(Integer userId);

    @Delete("DELETE FROM Network.UserCompany uc "+
            "WHERE uc.id = #{userCompanyId}")
    void deleteUserCompanyById(Integer userCompanyId);

    @Select("SELECT uc.id, uc.userId, uc.inttraCompanyId,  uc.preferred, uc.lastModifiedBy, uc.lastModifiedDate as lastModifiedDateUtc " +
            "FROM UserCompany uc " +
            "where uc.userId = #{userId} and preferred =0")
    List<UserCompany> getUserCompaniesForParent(Integer userId);}