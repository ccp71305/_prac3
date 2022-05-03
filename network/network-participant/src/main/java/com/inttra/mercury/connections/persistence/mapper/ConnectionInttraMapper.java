package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.CustomerConnection;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.StatementType;

import java.math.BigDecimal;
import java.util.List;


public interface ConnectionInttraMapper {


    String ALIAS_TABLE_NAME = "INTTRA.ES_ALIAS";


    @Select({"SELECT count(1) " +
            " FROM " + ALIAS_TABLE_NAME + " A " +
            " WHERE A.ALIAS_TYPE = 'COMPANY'" +
            " AND A.COMPANY_ID  = #{conn.carrierInttraCompanyId, jdbcType=NUMERIC}" +
            " AND UPPER((A.ALIAS) = #{conn.companyAlias, jdbcType=VARCHAR}" +
            " AND A.ALIAS_FOR = (#{conn.customerInttraCompanyId, jdbcType=NUMERIC})"})
    int getAliasMappingCount(@Param("conn") CustomerConnection connection);


    @Select("CALL INTTRA.PKG_REGISTRATION.PRC_BUSINESS_PARTNER_MAPPING(" +
            " #{carrierId, mode=IN, jdbcType=NUMERIC}," +
            " #{customerId, mode=IN, jdbcType=NUMERIC}," +
            " 1," +
            " ''," +
            " #{userId, mode=IN, jdbcType=NUMERIC}," +
            " #{ipAddress, mode=IN, jdbcType=VARCHAR}," +
            " #{loginUserName, mode=IN, jdbcType=VARCHAR}," +
            " ''," +
            " #{accountQualification, mode=IN, jdbcType=VARCHAR}," +
            " 0," +
            " '')")
    @Options(statementType = StatementType.CALLABLE)
    void approveConnection(@Param("carrierId") BigDecimal carrierId, @Param("customerId") BigDecimal customerId,
                           @Param("userId") BigDecimal userId, @Param("ipAddress") String ipAddress,
                           @Param("loginUserName") String loginUserName,
                           @Param("accountQualification") String accountQualification);


    @Select({"SELECT DISTINCT(SERVICE_CODE)" +
            " FROM SERVICE S " +
            " JOIN BUSINESS_PARTNER_SERVICE BPS ON BPS.SERVICE_ID = S.SERVICE_ID " +
            " JOIN BUSINESS_PARTNER BP ON BP.BUSINESS_PARTNER_ID = BPS.BUSINESS_PARTNER_ID " +
            " WHERE BPS.ACTIVE = 1" +
            " AND BP.COMPANY_ID = #{companyId, jdbcType=NUMERIC} " +
            " AND BP.PARTNER_COMPANY_ID = #{carrierId, jdbcType=NUMERIC}"})
    List<String> getConnectionServices(@Param("companyId") String companyId, @Param("carrierId") String carrierId);
}
