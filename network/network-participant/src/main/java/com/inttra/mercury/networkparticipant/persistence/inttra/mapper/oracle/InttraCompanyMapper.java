package com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle;

import com.inttra.mercury.networkparticipant.model.InttraAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESApproveProcess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessAddress;
import com.inttra.mercury.networkparticipant.persistence.inttra.model.ESRequestForAccessContact;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.mapping.StatementType;


public interface InttraCompanyMapper {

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

  @Select("CALL INTTRA.PKG_REGISTRATIONV2.PRC_WS_APPROVE(#{requestAccessId, mode=IN, jdbcType=NUMERIC}, " +
          " #{sessionUserId, mode=IN, jdbcType=NUMERIC}, #{updateStatus, mode=IN, jdbcType=VARCHAR}, " +
          " #{globalCompanyId, mode=IN, jdbcType=NUMERIC}, #{activityType, mode=IN, jdbcType=VARCHAR}, " +
          " #{clientHost, mode=IN, jdbcType=VARCHAR}, #{responseMessage, mode=OUT, jdbcType=VARCHAR}, " +
          " #{companyId, mode=IN, jdbcType=NUMERIC}, #{userId, mode=OUT, jdbcType=NUMERIC}, #{contactId, mode=OUT, jdbcType=NUMERIC})")
  @Options(statementType = StatementType.CALLABLE)
  ESApproveProcess approveCompany(ESApproveProcess approveProcess);

  @Select("SELECT INTTRA.ES_COMPANY_SEQ.NEXTVAL as InttraCompanyId FROM dual")
  long getNextInttraCompanyId();

  @Select("SELECT cl.LANGUAGE_ID FROM INTTRA.COMMUNICATION_LANGUAGE cl , INTTRA.\"LANGUAGE\" l "
          + "WHERE cl.LANGUAGE = l.name AND l.ISO_LANG_CODE_2CHAR = #{languagecode, jdbcType=VARCHAR}")
  Integer getLanguageId(@Param("languagecode") String languagecode);

  @Update({"UPDATE INTTRA.ES_COMPANY SET status = 'DEN', DELETE_DATE = SYSDATE, ",
          "status_date = SYSDATE, LAST_MODIFIED_BY = #{lastModifiedBy, jdbcType=NUMERIC}",
          "WHERE company_id = #{inttraCompanyId}"})
  void deactivateCompany(@Param("inttraCompanyId")Integer inttraCompanyId,@Param("lastModifiedBy")Integer userId);


  @Update({"UPDATE INTTRA.ES_COMPANY SET status = 'APR', DELETE_DATE = NULL, ",
          "status_date = SYSDATE, LAST_MODIFIED_BY = #{lastModifiedBy, jdbcType=NUMERIC}",
          "WHERE company_id = #{inttraCompanyId}"})
  void activateCompany(@Param("inttraCompanyId")Integer inttraCompanyId,@Param("lastModifiedBy")Integer userId);


  @Update({"UPDATE INTTRA.ES_COMPANY SET COMPANY_NAME = #{companyName, jdbcType=VARCHAR},",
          "STATUS_DATE = SYSDATE, LAST_MODIFIED_BY = #{lastModifiedBy, jdbcType=NUMERIC}",
          "WHERE company_id = #{inttraCompanyId}"})
  int updateCompanyName(@Param("inttraCompanyId")Integer inttraCompanyId,@Param("lastModifiedBy")Integer userId,@Param("companyName")String companyName);

  @Select("SELECT ea.ADDRESS_ID " +
          " FROM INTTRA.ES_COMPANY ec " +
          " JOIN INTTRA.ES_SHIPPING_ADDRESS esa ON esa.COMPANY_ID = ec.COMPANY_ID " +
          " JOIN INTTRA.ES_ADDRESS ea ON esa.ADDRESS_ID = ea.ADDRESS_ID " +
          " WHERE ec.COMPANY_ID = #{inttraCompanyId} AND ROWNUM = 1")
  Long getCompanyAddressId(@Param("inttraCompanyId")Integer inttraCompanyId);

  @Update("UPDATE INTTRA.ES_ADDRESS" +
          " SET ADDRESS_1  = #{ia.addressLine1, jdbcType=VARCHAR}," +
          " ADDRESS_2 = #{ia.addressLine2, jdbcType=VARCHAR}," +
          " ADDRESS_3 = #{ia.addressLine3, jdbcType=VARCHAR}," +
          " POSTAL_CODE_ID  = #{ia.postalCode, jdbcType=VARCHAR}, " +
          " GEOGRAPHY_AREA_ID  = #{ia.geoArea, jdbcType=VARCHAR}" +
          " WHERE ADDRESS_ID  = #{ia.addressId}  ")
  int updateCompanyAddress(@Param("ia")InttraAddress inttraAddress);

  @Select("SELECT GEOGRAPHY_AREA_ID" +
          " FROM INTTRA.ES_GEOGRAPHY_AREA" +
          " WHERE area_type_name = 'CITY'" +
          " AND ROWNUM = 1" +
          " AND UPPER (CITY_NAME) = #{ia.city}" +
          " AND UPPER (STATE_NAME) = #{ia.state}" +
          " AND UPPER (COUNTRY_NAME) = #{ia.country}")
  Integer getExistingGeoArea(@Param("ia")InttraAddress inttraAddress);

  @Update("UPDATE INTTRA.ES_GEOGRAPHY_AREA" +
          " SET CITY_NAME = #{ia.city, jdbcType=VARCHAR}," +
          " STATE_NAME = #{ia.state, jdbcType=VARCHAR}, " +
          " COUNTRY_NAME = #{ia.country, jdbcType=VARCHAR}" +
          " WHERE GEOGRAPHY_AREA_ID  = #{ia.geoArea}  ")
  void updateGeographyArea(@Param("ia")InttraAddress inttraAddress);

  @Insert("INSERT INTO INTTRA.ES_GEOGRAPHY_AREA " +
          " (GEOGRAPHY_AREA_ID, AREA_TYPE_NAME, APPROVED_FLAG, ACTIVE_FLAG, " +
          " CITY_NAME, CITY_TIME_ZONE, CITY_DST_TIME_ZONE, STATE_NAME, " +
          " COUNTRY_NAME, EXCLUDE_FLAG)" +
          " VALUES " +
          " (#{id, jdbcType=NUMERIC}, 'CITY', 'N', 'N'," +
          " #{ia.city, jdbcType=VARCHAR}, 'GMT', 'GMT', #{ia.state, jdbcType=VARCHAR}," +
          " #{ia.country, jdbcType=VARCHAR},'N')")
  int createGeographyArea(@Param("ia")InttraAddress inttraAddress, @Param("id")Long id);


  @Select("SELECT POSTAL_CODE_ID " +
          " FROM INTTRA.ES_POSTAL_CODE " +
          " WHERE POSTAL_CODE_ID = #{ia.postalCode}")
  String getExistingPostalCode(@Param("ia")InttraAddress inttraAddress);


  @Select("SELECT 1 as count " +
          " FROM INTTRA.ES_GEOGRAPHY_AREA_POSTAL_CODE" +
          " WHERE POSTAL_CODE_ID  = #{ia.postalCode}" +
          " AND GEOGRAPHY_AREA_ID  = #{ia.geoArea}")
  Integer isGeoAreaAndPostalCodeComboExist(@Param("ia")InttraAddress inttraAddress);

  @Insert("INSERT INTO INTTRA.ES_POSTAL_CODE " +
          " (POSTAL_CODE_ID, APPROVED_FLAG) " +
          " VALUES " +
          " (#{ia.postalCode, jdbcType=VARCHAR}, 0)")
  int createPostalCode(@Param("ia")InttraAddress inttraAddress);


  @Insert("INSERT INTO INTTRA.ES_GEOGRAPHY_AREA_POSTAL_CODE " +
          "(POSTAL_CODE_ID, GEOGRAPHY_AREA_ID) " +
          "VALUES (#{ia.postalCode, jdbcType=VARCHAR}, #{ia.geoArea, jdbcType=NUMERIC})")
  void createPostalCodeAndGeographyAreaIdCombo(@Param("ia")InttraAddress inttraAddress);

  @Update({"UPDATE INTTRA.ES_COMPANY SET GOVERNMENT_ID = #{governmentId, jdbcType=NUMERIC},",
          "LAST_MODIFIED_BY = #{lastModifiedBy, jdbcType=NUMERIC}",
          "WHERE company_id = #{inttraCompanyId}"})
  void updateCompanyGovernmentId(@Param("governmentId") String governmentId,
                                 @Param("inttraCompanyId")Integer inttraCompanyId,
                                 @Param("lastModifiedBy")Integer userId);

  @Delete("DELETE FROM INTTRA.ES_COMPANY_PREDECESSOR " +
          "WHERE PREDECESSOR_COMPANY_ID = #{inttraCompany} AND COMPANY_LEVEL = #{companyLevel}")
  int removeParent(@Param("inttraCompany") int inttraCompany, @Param("companyLevel") int companyLevel);

  @Insert("INSERT INTO INTTRA.ES_COMPANY_PREDECESSOR (COMPANY_ID, PREDECESSOR_COMPANY_ID, COMPANY_LEVEL) " +
          "VALUES (#{inttraParentCompany}, #{inttraCompany}, #{companyLevel})")
  int insertParent(@Param("inttraParentCompany") int inttraParentCompany, @Param("inttraCompany") int inttraCompany, @Param("companyLevel") int companyLevel);
}
