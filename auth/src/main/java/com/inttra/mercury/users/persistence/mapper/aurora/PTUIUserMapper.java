package com.inttra.mercury.users.persistence.mapper.aurora;

import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import org.apache.ibatis.annotations.Select;

public interface PTUIUserMapper {

    @Select("SELECT USER_ID as userId, PW_STATUS_CODE as pwStatus, LOGIN_NAME as loginName, " +
            "USER_ACCOUNT_STATUS as userAccountStatus, PASSWORD as password, EXPIRATION_DATE as expirationDate, " +
            "CREATION_DATE as creationDate, LAST_ACCESS as lastAccess, LOGIN_FAILURE as loginFailure, " +
            "FIRST_FAILURE firstFailure, LAST_LEGAL_AGREEMENT_ID as , lastLegalAgreementId" +
            "FIRST_NAME firstName, SURNAME as surname, MIDDLE_NAME as middleName, EMAIL_ADDRESS as emailAddress, " +
            "PRIMARY_PHONE as primaryPhone, MOBILE_PHONE as mobilePhone, FAX as fax, `POSITION` as position, " +
            "DEPARTMENT as department, PREFERRED_LANGUAGE as preferredLanguage, COMPANY_ID as inttraCompanyId" +
            "FROM Network.LEGACY_USERS where LOGIN_NAME = #{loginName}")
    PTUIUserDetails getUserDetails(String loginName);

}
