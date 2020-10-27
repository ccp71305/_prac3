package com.inttra.mercury.registration.persistence.mercury.mapper.aurora;

import com.inttra.mercury.registration.model.RegistrationInfo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface RegistrationMapper {

    @Insert("INSERT INTO Network.RegistrationDetails(RegistrationId, InttraCompanyId, UserId, Status, Registrationdate) " +
            "VALUES(#{registrationInfo.registrationId, jdbcType=VARCHAR}, #{registrationInfo.inttraCompanyid, jdbcType=NUMERIC}," +
            " #{registrationInfo.userId, jdbcType=VARCHAR}, 'REGISTERED', CURRENT_TIMESTAMP)")
    void insertRegistrationDetails(@Param("registrationInfo") RegistrationInfo registrationInfo);

    @Update("UPDATE Network.RegistrationDetails SET Status = 'OFAC-CHECKED',  OFACStatus= #{ofacStatus}, OfacCheckDateTime=CURRENT_TIMESTAMP " +
          "WHERE RegistrationId = #{registrationId} AND InttraCompanyId= #{inttraCompanyId}")
    void updateOfacStatus(@Param("registrationId") String registrationId, @Param("inttraCompanyId") long inttraCompanyId, @Param("ofacStatus") String ofacStatus);


    @Update("UPDATE Network.RegistrationDetails SET Status = #{status}, CompanyCreationDateTime = CURRENT_TIMESTAMP " +
            "WHERE RegistrationId = #{registrationId} AND InttraCompanyId= #{inttraCompanyId}")
    void updateCompanyCreationStatus(@Param("registrationId") String registrationId, @Param("inttraCompanyId") long inttraCompanyId, @Param("status") String status);


    @Update("UPDATE Network.RegistrationDetails SET Status = 'DISABLED' " +
            "WHERE RegistrationId = #{registrationId} AND InttraCompanyId= #{inttraCompanyId}")
    void disableCompanyRegistration(@Param("registrationId") String registrationId, @Param("inttraCompanyId") long inttraCompanyId);

    @Select("SELECT InttraCompanyId FROM Network.RegistrationDetails WHERE RegistrationId = #{registrationId} and Status <> 'DISABLED'")
    Long getInttraCompanyId(@Param("registrationId") String registrationId);


    @Select("SELECT count(1) cnt FROM Network.RegistrationDetails WHERE RegistrationId = #{registrationId}")
    int getRegistrationIdCount(@Param("registrationId") String registrationId);

}
