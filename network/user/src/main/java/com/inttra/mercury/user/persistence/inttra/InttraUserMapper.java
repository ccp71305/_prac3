package com.inttra.mercury.user.persistence.inttra;

import com.inttra.mercury.user.persistence.inttra.model.ESDataSecurityDetail;
import com.inttra.mercury.user.persistence.inttra.model.ESUser;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface InttraUserMapper {

    @Select("select user_group_id from inttra.es_user_group where delete_date is null and company_id=#{companyId, jdbcType=VARCHAR} and name='DEFAULT'")
    Long getUserGroupIdForCompany(@Param("companyId") String companyId);

    @Select("select user_id from inttra.es_user where login_name = #{loginName, jdbcType=VARCHAR} and rownum = 1")
    Long getUserId(@Param("loginName") String loginName);

    @Insert("INSERT INTO inttra.es_data_security (security_key,resource_id) VALUES (#{securityKeyValue, jdbcType=NUMERIC},#{resourceId, jdbcType=NUMERIC})")
    void insertDataSecurity(@Param("securityKeyValue") long securityKeyValue, @Param("resourceId") int resourceId);

    @Insert("INSERT INTO inttra.es_data_security_detail (security_key, exchange_id, company_id, user_group_id, user_id, perspective)"
          + " VALUES (#{esDataSecurityDetail.securityKey, jdbcType=NUMERIC}, #{esDataSecurityDetail.exchangeId, jdbcType=NUMERIC}, " +
          " #{esDataSecurityDetail.companyId, jdbcType=NUMERIC}, #{esDataSecurityDetail.userGroupId, jdbcType=NUMERIC}, " +
          " #{esDataSecurityDetail.userId, jdbcType=NUMERIC}, #{esDataSecurityDetail.perspective, jdbcType=VARCHAR})")
    void insertDataSecurityDetail(@Param("esDataSecurityDetail") ESDataSecurityDetail esDataSecurityDetail);

    @Insert("insert into inttra.es_contact (contact_id, incompany_role_id, first_name, middle_name, surname, " +
          " primary_phone, alternate_phone, mobile_phone, email_address, fax, security_key) " +
          " values (" +
          " #{esUserContact.contactId, jdbcType=NUMERIC}," +
          " #{esUserContact.inCompanyRoleId, jdbcType=VARCHAR}, " +
          " #{esUserContact.firstName, jdbcType=VARCHAR}, " +
          " #{esUserContact.middleName, jdbcType=VARCHAR}, " +
          " #{esUserContact.surName, jdbcType=VARCHAR}, " +
          " #{esUserContact.primaryPhone, jdbcType=VARCHAR}, " +
          " #{esUserContact.alternatePhone, jdbcType=VARCHAR}, " +
          " #{esUserContact.mobilePhone, jdbcType=VARCHAR}, " +
          " #{esUserContact.emailAddress, jdbcType=VARCHAR}, " +
          " #{esUserContact.fax, jdbcType=VARCHAR}, " +
          " #{esUserContact.securityKey, jdbcType=NUMERIC} )")
    void insertESContact(@Param("esUserContact") ESUserContact esUserContact);

    @Update("update inttra.es_contact " +
            "set incompany_role_id = #{esUserContact.inCompanyRoleId, jdbcType=VARCHAR}, " +
            " first_name = #{esUserContact.firstName, jdbcType=VARCHAR}, " +
            " middle_name = #{esUserContact.middleName, jdbcType=VARCHAR}, " +
            " surname = #{esUserContact.surName, jdbcType=VARCHAR}, " +
            " primary_phone = #{esUserContact.primaryPhone, jdbcType=VARCHAR}, " +
            " alternate_phone = #{esUserContact.alternatePhone, jdbcType=VARCHAR}, " +
            " mobile_phone = #{esUserContact.mobilePhone, jdbcType=VARCHAR}, " +
            " email_address = #{esUserContact.emailAddress, jdbcType=VARCHAR}, " +
            " fax = #{esUserContact.fax, jdbcType=VARCHAR} " +
            " where contact_id = #{esUserContact.contactId, jdbcType=NUMERIC}")
    void updateESContact(@Param("esUserContact") ESUserContact esUserContact);

    @SelectProvider(type = SequenceQueryBuilder.class, method = "buildSequenceNumberQuery")
    Long getNextSequenceNumber(@Param("sequenceName") String sequenceName);

    @Insert("INSERT INTO inttra.es_user (user_id, contact_id, login_name, password, creation_date, pw_status_code, date_set, " +
          " last_access, login_failure, user_account_status, LAST_LEGAL_AGREEMENT_ID) " +
          " values (" +
          " #{esUser.userId, jdbcType=NUMERIC}, " +
          " #{esUser.contactId, jdbcType=NUMERIC}, " +
          " #{esUser.loginName, jdbcType=VARCHAR}, " +
          " #{esUser.password, jdbcType=VARCHAR}, " +
          " sysdate, " +
          " #{esUser.passwordStatusCode, jdbcType=VARCHAR}, " +
          " sysdate, " +
          " sysdate, " +
          " 0, " +
          " #{esUser.accountStatus, jdbcType=VARCHAR}, " +
          " 1 " +
          " )")
    void insertESUser(@Param("esUser") ESUser esUser);


    @Insert("insert into inttra.es_user_group_users (user_id, user_group_id) " +
            "   values(#{userId, jdbcType=NUMERIC}, #{userGroupId, jdbcType=NUMERIC})")
    void insertIntoGroupUsers(@Param("userId") long userId, @Param("userGroupId") long userGroupId);


    @Update("update inttra.es_user_group_users set user_group_id = #{userGroupId, jdbcType=NUMERIC} where user_id = #{userId, jdbcType=NUMERIC}" )
    void updateGroupUsers(@Param("userId") long userId, @Param("userGroupId") long userGroupId);

    @Insert({
            "<script>",
            " insert into inttra.es_user_role (role_id,user_id,user_group_id,company_id,exchange_id) ",
            " with esroles as ( " +
                    " <foreach item='role' collection='roleIdList' separator=' UNION ALL'> " +
                    " select #{role, jdbcType=NUMERIC} roleId, #{userId, jdbcType=NUMERIC} userId, " +
                    " #{userGroupId, jdbcType=NUMERIC} userGroupId, #{companyId, jdbcType=NUMERIC} companyId from dual " +
                    "</foreach> )",
            " select roleId, userId, userGroupId, companyId, 0 exchange_id from esroles",
            "</script>"
    })
    void insertESRoles(@Param("userId") long userId, @Param("userGroupId") long userGroupId,
                     @Param("companyId") long companyId, @Param("roleIdList") List<Long> roleIdList);

//    @Delete("delete from inttra.es_user_role where user_id = #{userId, jdbcType=NUMERIC} " +
//            " and role_id not in (800154,800155,800156,800157,800158)") // default OS Roles
//    void deleteESRoles(@Param("userId") long userId);
    @Delete("delete from inttra.es_user_role where user_id = #{userId, jdbcType=NUMERIC} ")
    void deleteESRoles(@Param("userId") long userId);// default OS Roles is handled in service layer


    @Select("select count(1) cnt from inttra.es_user where user_id = #{userId, jdbcType=NUMERIC}")
    int getUserCount(@Param("userId") long userId);

    @Update("update inttra.es_data_security_detail set user_id = #{newuserId, jdbcType=NUMERIC} where " +
            "security_key = #{securityKey, jdbcType=NUMERIC} and company_id = #{companyId, jdbcType=NUMERIC} " +
            "and user_id = #{userId, jdbcType=NUMERIC}")
    void updateUserIdOnDataSecurityDetail(@Param("newuserId") long newUserId, @Param("userId") long oldUserId,
                                          @Param("companyId") long companyId, @Param("securityKey") long securityKey);
    @Update("update inttra.es_data_security_detail set company_id = #{companyId, jdbcType=NUMERIC} ," +
            " user_group_id = #{userGroupId, jdbcType=NUMERIC} WHERE user_id = #{userId, jdbcType=NUMERIC} ")
    void updateESDataSecurityDetail(@Param("companyId") long companyId, @Param("userGroupId") long userGroupId, @Param("userId") long userId);

    @Select("SELECT contact_id FROM inttra.es_user WHERE user_id = #{userId, jdbcType=NUMERIC}")
    Long getESContactId(long userId);

}
