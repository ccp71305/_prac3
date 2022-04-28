package com.inttra.mercury.connections.persistence.mapper;

import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.StatementType;

import java.math.BigDecimal;
import java.util.List;


public interface ConnectionInttraMapper {


    String ALIAS_TABLE_NAME = "INTTRA.ES_ALIAS";


    @Select({"SELECT A.ALIAS_FOR " +
            " FROM " + ALIAS_TABLE_NAME + " A " +
            " WHERE A.ALIAS_TYPE = 'COMPANY'" +
            " AND A.COMPANY_ID  = #{carrierId, jdbcType=NUMERIC}" +
            " AND UPPER((A.ALIAS) = #{alias, jdbcType=VARCHAR}" +
            " AND A.ALIAS_FOR NOT IN (#{companyId, jdbcType=NUMERIC})"})
    List<String> getExistingConnectionForCompanyAlias(@Param("carrierId") String carrierId,
                                                      @Param("companyId") String companyId,
                                                      @Param("alias") String alias);


    @Select("CALL INTTRA.PKG_REGISTRATION.PRC_BUSINESS_PARTNER_MAPPING(" +
            " #{carrierId, mode=IN, jdbcType=NUMERIC}," +
            " #{customerId, mode=IN, jdbcType=NUMERIC}," +
            " #{status, mode=IN, jdbcType=NUMERIC}," +
            " #{serviceId, mode=IN, jdbcType=VARCHAR}," +
            " #{userId, mode=IN, jdbcType=NUMERIC}," +
            " #{ipAddress, mode=IN, jdbcType=VARCHAR}," +
            " #{loginUserName, mode=IN, jdbcType=VARCHAR}," +
            " #{rejectionReason, mode=IN, jdbcType=VARCHAR}," +
            " #{accountQualification, mode=IN, jdbcType=VARCHAR}," +
            " #{declineReasonId, mode=IN, jdbcType=NUMERIC}," +
            " #{errorMessage, mode=OUT, jdbcType=VARCHAR})")
    @Options(statementType = StatementType.CALLABLE)
    void approveConnection(@Param("carrierId") BigDecimal carrierId, @Param("customerId") BigDecimal customerId,
                           @Param("status") int status, @Param("serviceId") String serviceId,
                           @Param("userId") BigDecimal userId, @Param("ipAddress") String ipAddress,
                           @Param("loginUserName") String loginUserName, @Param("rejectionReason") String rejectionReason,
                           @Param("accountQualification") String accountQualification, @Param("declineReasonId") int declineReasonId,
                           @Param("errorMessage") String errorMessage);


    @Select({"SELECT DESCRIPTION FROM INTTRA.SERVICE WHERE SERVICE_ID IN (" +
            " SELECT SERVICE_ID FROM INTTRA.BUSINESS_PARTNER_SERVICE WHERE Active = 1 AND BUSINESS_PARTNER_ID  IN (" +
            " SELECT BUSINESS_PARTNER_ID FROM INTTRA.BUSINESS_PARTNER WHERE COMPANY_ID = #{companyId, jdbcType=NUMERIC} " +
            " AND PARTNER_COMPANY_ID IN (#{carrierId, jdbcType=NUMERIC})))"})
    List<String> getConnectionServices(@Param("companyId") String companyId, @Param("carrierId") String carrierId);
}
