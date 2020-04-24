package com.inttra.mercury.registration.persistence.inttra.mapper.oracle;

import com.inttra.mercury.registration.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccessCarriers;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccessContact;
import com.inttra.mercury.registration.persistence.inttra.model.InttraCarrier;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.mapping.StatementType;

import java.util.Set;

public interface InttraCompanyMapper {

    @Select("select count(1) from inttra.es_request_for_access where external_reference_id = #{externalId}")
    int getRequestAccessCountByExternalId(String externalId);

  @Insert("INSERT INTO INTTRA.ES_REQUEST_FOR_ACCESS " +
          " (REQUEST_FOR_ACCESS_ID, COMPANY_NAME, COMPANY_ABBREVIATION, COMPANY_SUBCORP, STATUS, COMMENTS, STATUS_DATE, " +
          " DUNNS_NUMBER, VERIFICATION_CARRIER_ID, LOGIN_NAME, PASSWORD, CREATED_DATE, \"ROLE\", CONTACT_WEBSITE, DSI_FLAG, " +
          " DSI_SPONSOR_ID, LEGAL_AGREEMENT_ID, CLIENT_HOST, BULK_REGISTRATION_ID, REQUEST_FOR_ACCESS_TYPE_ID, INDUSTRY_ID, " +
          " GLOBAL_ACCOUNT_ASSOCIATION, ALLIANCE_PARTNER_ID, PREFERRED_LANGUAGE_ID, CUIT, CNPJ, GOVERNMENT_ID, INTEGRATE_THIRD_PARTY_SW, " +
          " OTHER_SW_PROVIDER, EXTERNAL_REFERENCE_ID, GLOBAL_COMPANY_ID) " +
          " VALUES (#{requestForAccessId, jdbcType=NUMERIC}, #{companyName, jdbcType=VARCHAR}, #{companyAbbrevation, jdbcType=VARCHAR}, #{companySubCorp, jdbcType=VARCHAR}, " +
          " #{status, jdbcType=VARCHAR}, #{comments, jdbcType=VARCHAR}, SYSDATE, #{dunsNumber, jdbcType=VARCHAR}, #{verificationCarrierId, jdbcType=NUMERIC}, " +
          " #{loginName, jdbcType=VARCHAR}, #{password, jdbcType=VARCHAR}, SYSDATE, #{role, jdbcType=VARCHAR}, " +
          " #{contactWebsite, jdbcType=VARCHAR}, #{dsiFlag, jdbcType=NUMERIC}, #{dsiSponsorId, jdbcType=NUMERIC}, #{legalAgreementId, jdbcType=NUMERIC}, " +
          " #{clientHost, jdbcType=VARCHAR}, #{bulkRegistrationId, jdbcType=NUMERIC}, #{accessTypeId, jdbcType=NUMERIC}, #{industryId, jdbcType=NUMERIC}, " +
          " #{globalAccountAssoc, jdbcType=VARCHAR}, #{alliancePartnerId, jdbcType=NUMERIC}, #{preferredLanguageId, jdbcType=NUMERIC}, " +
          " #{cuit, jdbcType=VARCHAR}, #{cnpj, jdbcType=VARCHAR}, #{governmentId, jdbcType=VARCHAR}, #{integrate3rdParty, jdbcType=NUMERIC}, " +
          " #{otherProvider, jdbcType=VARCHAR}, #{externalReferenceId, jdbcType=VARCHAR}, #{globalCompanyId, jdbcType=NUMERIC})")
  void insertESRequestForAccess(ESRequestForAccess esRequestForAccess);

  @Select("SELECT INDUSTRY_ID FROM INTTRA.INDUSTRY WHERE UPPER(INDUSTRY_NAME) = #{industryNameUpperCase} ")
  int getIndustryIdByName(String industryNameUpperCase);

  @Insert(" INSERT INTO INTTRA.ES_REQUEST_FOR_ACCESS_ADDRESSE" +
          " (REQUEST_FOR_ACCESS_ID, ADDRESS_ID, DESCRIPTION, ADDRESS_LINE1, ADDRESS_LINE2, ADDRESS_LINE3, CITY_NAME, STATE_NAME, " +
          " COUNTRY_NAME, POSTAL_CODE, TIME_ZONE, OFFICE_HOURS, ADDRESS_TYPE)" +
          " VALUES( #{requestForAccessId, jdbcType=NUMERIC}, #{addressId, jdbcType=NUMERIC}, #{description, jdbcType=VARCHAR}, " +
          " #{addressLine1, jdbcType=VARCHAR}, #{addressLine2, jdbcType=VARCHAR}, #{addressLine3, jdbcType=VARCHAR}, " +
          " #{cityName, jdbcType=VARCHAR}, #{stateName, jdbcType=VARCHAR}, #{countryName, jdbcType=VARCHAR}, #{postalCode, jdbcType=VARCHAR}, " +
          " #{timeZone, jdbcType=VARCHAR}, #{officeHours, jdbcType=VARCHAR}, #{addressType, jdbcType=VARCHAR})")
  void insertESRequestForAccessAddress(ESRequestForAccessAddress esRequestForAccessAddress);

  @SelectProvider(type = InttraCompanyQueryBuilder.class, method = "buildSequenceNumberQuery")
  Long getNextSequenceNumber(@Param("sequenceName") String sequenceName);

  @Insert( "INSERT INTO INTTRA.ES_REQUEST_ACCESS_CONTACT_INFO " +
          " (CONTACT_ID, CONTACT_FIRST_NAME, CONTACT_LAST_NAME, CONTACT_ADDRESS1, CONTACT_ADDRESS2, CONTACT_ADDRESS3, CONTACT_EMAIL, CONTACT_CITY, CONTACT_COUNTRY, CONTACT_ZIP, CONTACT_PHONE, CONTACT_FAX, DEPARTMENT, POSITION, MOBILE_PHONE_NUMBER, REQUEST_ACCESS_ID) " +
          " VALUES(#{contactId, jdbcType=NUMERIC}, #{firstName, jdbcType=VARCHAR}, #{lastName, jdbcType=VARCHAR}, #{address1, jdbcType=VARCHAR}, " +
          " #{address2, jdbcType=VARCHAR}, #{address3, jdbcType=VARCHAR}, #{email, jdbcType=VARCHAR}, #{city, jdbcType=VARCHAR}, " +
          " #{country, jdbcType=VARCHAR}, #{zip, jdbcType=VARCHAR}, #{phone, jdbcType=VARCHAR}, #{fax, jdbcType=VARCHAR}, " +
          " #{department, jdbcType=VARCHAR}, #{position, jdbcType=VARCHAR}, #{mobile, jdbcType=VARCHAR}, #{requestForAccessId, jdbcType=NUMERIC})")
  void insertESRequestForAccessContactInfo(ESRequestForAccessContact esRequestForAccessContact);

  @Select("SELECT STATIC_ATTRIBUTE_VALUE as carrierId, UPPER(DESCRIPTION) carrierName FROM INTTRA.STATIC_ATTRIBUTE_OPTION " +
          " WHERE STATIC_ATTRIBUTE_ID = 21")
  Set<InttraCarrier> getInttraCarriers();

  @Insert( "INSERT INTO INTTRA.ES_REQUEST_FOR_ACCESS_CARRIERS " +
          " (REQUEST_FOR_ACCESS_ID, CARRIER_ID, CARRIER_NAME, MEMBER_FLAG, CREATOR_USER_NAME, CREATED_BY_COMPANY_ID, CREATED_DATE, CREATOR_USER_ID) " +
          " VALUES(#{requestAccessId, jdbcType=NUMERIC}, #{carrierId, jdbcType=NUMERIC}, #{carrierName, jdbcType=VARCHAR}, " +
          " #{memberFlag, jdbcType=NUMERIC}, #{creatorUserName, jdbcType=VARCHAR}, #{createdByCompanyId, jdbcType=NUMERIC}, " +
          " #{createdDate, jdbcType=DATE}, #{creatorUserId, jdbcType=NUMERIC})")
  void insertESRequestForAccessCarriers(ESRequestForAccessCarriers esRequestForAccessCarriers);


  @Select("CALL INTTRA.PKG_REGISTRATION.PRC_WS_APPROVE(#{requestAccessId, mode=IN, jdbcType=NUMERIC}, " +
          " #{sessionUserId, mode=IN, jdbcType=NUMERIC}, #{updateStatus, mode=IN, jdbcType=VARCHAR}, " +
          " #{globalCompanyId, mode=IN, jdbcType=NUMERIC}, #{activityType, mode=IN, jdbcType=VARCHAR}, " +
          " #{clientHost, mode=IN, jdbcType=VARCHAR}, #{responseMessage, mode=OUT, jdbcType=VARCHAR}, " +
          " #{companyId, mode=OUT, jdbcType=NUMERIC}, #{userId, mode=OUT, jdbcType=NUMERIC}, #{contactId, mode=OUT, jdbcType=NUMERIC})")
  @Options(statementType = StatementType.CALLABLE)
  ESApproveProcess approveCompany(ESApproveProcess approveProcess);

}
