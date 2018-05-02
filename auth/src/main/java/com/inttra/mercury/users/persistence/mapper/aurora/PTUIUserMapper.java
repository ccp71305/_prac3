package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.auth.providers.ptui.model.UserDetails;
import org.apache.ibatis.annotations.Select;

public interface PTUIUserMapper {

    @Select("SELECT USER_ID as userId, PW_STATUS_CODE as , LOGIN_NAME, USER_ACCOUNT_STATUS, PASSWORD, EXPIRATION_DATE, CREATION_DATE, " +
            "DATE_SET, LAST_ACCESS, LOGIN_FAILURE, FIRST_FAILURE, DELETED_DATE, LAST_LEGAL_AGREEMENT_ID, " +
            "FIRST_NAME, SURNAME, MIDDLE_NAME, EMAIL_ADDRESS, PRIMARY_PHONE, MOBILE_PHONE, ALTERNATE_PHONE, " +
            "FAX, `POSITION`, DEPARTMENT, PREFERRED_LANGUAGE, COMPANY_ID " +
            "FROM Network.LEGACY_USERS where LOGIN_NAME = #{loginName}")
    UserDetails getUserDetails(String loginName);
}
