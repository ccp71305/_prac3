package com.inttra.mercury.users.persistence.mapper.oracle;

import com.inttra.mercury.users.model.ESUserContact;
import com.inttra.mercury.users.model.InttraCurrentUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

public interface InttraUserMapper {

    @Insert("INSERT INTO INTTRA.CURRENT_USER " +
            "( CURRENT_USER_ID, USER_ID, SESSION_KEY, LOGIN_DATE, LAST_REQUEST_DATE, COMPANY_ID, " +
            "IW_SESSION_KEY, LOGIN_NAME, SERVER, TIMEZONE_OFFSET, BEHALF_OF_COMPANY_ID, BEHALF_OF_USER_ID) " +
            "VALUES( #{currentUserId, jdbcType=NUMERIC}, #{userId, jdbcType=NUMERIC}, #{sessionKey, jdbcType=VARCHAR}, #{loginDate, jdbcType=DATE}, #{lastRequestDate, jdbcType=DATE}, #{companyId, jdbcType=VARCHAR}, " +
            "#{iwSessionKey, jdbcType=VARCHAR}, #{loginName, jdbcType=VARCHAR}, #{server, jdbcType=VARCHAR}, 0, #{behalfUserId, jdbcType=NUMERIC}, #{behalfCompanyId, jdbcType=NUMERIC} ) ")
    void createInttraUser(InttraCurrentUser inttraCurrentUser);

    @Select("SELECT CURRENT_USER_ID AS currentUserId, USER_ID AS userId, SESSION_KEY AS sessionKey, LOGIN_DATE AS loginDate, " +
            "LAST_REQUEST_DATE AS lastRequestDate, COMPANY_ID AS companyId, IW_SESSION_KEY AS iwSessionKey, LOGIN_NAME AS loginName, " +
            "SERVER AS server, BEHALF_OF_USER_ID AS behalfUserId, BEHALF_OF_COMPANY_ID AS behalfCompanyId FROM INTTRA.CURRENT_USER " +
            "WHERE CURRENT_USER_ID = #{id}")
    InttraCurrentUser getInttraUser(BigDecimal currentUserId);

    @Select("SELECT INTTRA.CURRENT_USER_SEQ.NEXTVAL FROM DUAL")
    BigDecimal getCurrentUserSequenceFromDB();

    @Select("SELECT CONTACT_ID FROM INTTRA.ES_USER " +
            "WHERE USER_ID = #{userId, jdbcType=NUMERIC}")
    Integer getESContactId(@Param("userId") Integer userId);

    @Update("update INTTRA.es_contact " +
            "set  " +
            " first_name = #{esUserContact.firstName, jdbcType=VARCHAR}, " +
            " middle_name = #{esUserContact.middleName, jdbcType=VARCHAR}, " +
            " surname = #{esUserContact.surName, jdbcType=VARCHAR}, " +
            " primary_phone = #{esUserContact.primaryPhone, jdbcType=VARCHAR}, " +
            " mobile_phone = #{esUserContact.mobilePhone, jdbcType=VARCHAR}, " +
            " email_address = #{esUserContact.emailAddress, jdbcType=VARCHAR}, " +
            " fax = #{esUserContact.fax, jdbcType=VARCHAR} " +
            " where contact_id = #{contactId}")
    void updateESContact(@Param("esUserContact") ESUserContact esUserContact, @Param("contactId") Integer contactId);

}
