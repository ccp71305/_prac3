package com.inttra.mercury.globalcompany.persistence;

import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface InttraGlobalCompanyMapper {

    @Select("SELECT GLOBAL_COMPANY_NAME as globalCompanyName FROM INTTRA.GLOBAL_COMPANY " +
            "WHERE GLOBAL_COMPANY_ID = #{id} ")
    GlobalCompany getGlobalCompanyById(@Param("id") Long id);

    @Select("SELECT GLOBAL_COMPANY_NAME as globalCompanyName FROM INTTRA.GLOBAL_COMPANY " +
            "WHERE GLOBAL_COMPANY_NAME = #{companyName} ")
    GlobalCompany getGlobalCompanyByName(@Param("companyName") String companyName);

    @Insert(" INSERT INTO INTTRA.GLOBAL_COMPANY" +
            " (GLOBAL_COMPANY_ID, GLOBAL_COMPANY_NAME, CREATED_BY_USER_ID, CREATED_DATE, MODIFIED_BY_USER_ID, MODIFIED_DATE)" +
            " VALUES( #{id, jdbcType=NUMERIC}, #{globalCompanyName, jdbcType=VARCHAR}, " +
            " #{legacyUserId, jdbcType=VARCHAR}, #{createdDate, jdbcType=DATE}, #{legacyUserId, jdbcType=VARCHAR}, #{createdDate, jdbcType=DATE})")
    void insertGlobalCompany(GlobalCompany globalCompany);

    @Update(" UPDATE INTTRA.GLOBAL_COMPANY " +
            "SET GLOBAL_COMPANY_NAME = #{globalCompanyName, jdbcType=VARCHAR}, MODIFIED_BY_USER_ID = #{legacyUserId, jdbcType=VARCHAR}, MODIFIED_DATE =  #{lastModifiedDate, jdbcType=DATE}" +
            "  WHERE GLOBAL_COMPANY_ID = #{id, jdbcType=NUMERIC}")
    void updateGlobalCompany(GlobalCompany globalCompany);

    @Delete(" DELETE FROM INTTRA.GLOBAL_COMPANY WHERE GLOBAL_COMPANY_ID = #{globalCompanyId, jdbcType=NUMERIC}")
    int deleteGlobalCompany(Long globalCompanyId);

    @Select("SELECT COUNT(*) FROM INTTRA.ES_COMPANY " +
            "WHERE COMPANY_ID = #{id} ")
    int getCompanyById(@Param("id") Long id);

    @Update(" UPDATE INTTRA.ES_COMPANY " +
            "SET GLOBAL_COMPANY_ID = #{globalId, jdbcType=NUMERIC}, LAST_MODIFIED_BY = #{lastModifiedBy, jdbcType=VARCHAR}" +
            "  WHERE COMPANY_ID = #{inttraCompanyId, jdbcType=NUMERIC}")
    void updateCompany(NetworkParticipant company);
}
