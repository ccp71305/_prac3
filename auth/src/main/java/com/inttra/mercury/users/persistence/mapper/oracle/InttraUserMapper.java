package com.inttra.mercury.users.persistence.mapper.oracle;

import com.inttra.mercury.users.model.InttraCurrentUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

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

}
