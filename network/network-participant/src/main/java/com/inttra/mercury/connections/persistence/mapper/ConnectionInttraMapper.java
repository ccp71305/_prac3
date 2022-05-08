package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.StatementType;

import java.math.BigDecimal;
import java.util.List;


public interface ConnectionInttraMapper {

    @Select("CALL INTTRA.PKG_REGISTRATION.PRC_BUSINESS_PARTNER_MAPPING(" +
            " #{carrierId, mode=IN, jdbcType=NUMERIC}," +
            " #{customerId, mode=IN, jdbcType=NUMERIC}," +
            " 1," +  // Status = 1 (Approved)
            " #{serviceId, mode=IN, jdbcType=VARCHAR}," + // ServiceId = '' for bulkrequest
            " #{userId, mode=IN, jdbcType=NUMERIC}," +
            " #{ipAddress, mode=IN, jdbcType=VARCHAR}," +
            " #{loginUserName, mode=IN, jdbcType=VARCHAR}," +
            " ''," +  // Reject Reason
            " null ," +
            " 0," + // decline reasonId
            " '')")
    @Options(statementType = StatementType.CALLABLE)
    void approveConnection(@Param("carrierId") BigDecimal carrierId, @Param("customerId") BigDecimal customerId,
                           @Param("userId") BigDecimal loggedInUser, @Param("ipAddress") String ipAddress,
                           @Param("loginUserName") String loginUserName,
                           @Param("serviceId") String serviceId,
                           @Param("accountQualification") String accountQualification);


    @Select({"SELECT DISTINCT SERVICE_ID as serviceId, SERVICE_CODE as serviceCode" +
            " FROM SERVICE S " +
            " JOIN BUSINESS_PARTNER_SERVICE BPS ON BPS.SERVICE_ID = S.SERVICE_ID " +
            " JOIN BUSINESS_PARTNER BP ON BP.BUSINESS_PARTNER_ID = BPS.BUSINESS_PARTNER_ID " +
            " WHERE BPS.ACTIVE = 1" +
            " AND BP.COMPANY_ID = #{companyId, jdbcType=NUMERIC} " +
            " AND BP.PARTNER_COMPANY_ID = #{carrierId, jdbcType=NUMERIC}"})
    List<Service> getConnectionServices(@Param("companyId") String companyId, @Param("carrierId") String carrierId);

    @Select({" SELECT DISTINCT SERVICE_ID as serviceId, SERVICE_CODE as serviceCode" +
            " FROM SERVICE WHERE SERVICE_ID IN (#{serviceIds, mode=IN, jdbcType=VARCHAR}) "})
    List<Service> getConnectionServices(@Param("serviceIdStr") String serviceIds);

    @Select(" {CALL PKG_REGISTRATION.PRC_BUSINESS_PARTNER_MAPPING(#{pm.companyId, mode=IN, jdbcType=VARCHAR}, #{pm.partnerCompanyId, mode=IN, jdbcType=VARCHAR}, " +
            " #{pm.mappingStatus, mode=IN, jdbcType=NUMERIC}, #{pm.serviceIdStr, mode=IN, jdbcType=VARCHAR}, #{pm.userId, mode=IN, jdbcType=NUMERIC}, " +
            " #{pm.hostName, mode=IN, jdbcType=VARCHAR}, #{pm.loginName, mode=IN, jdbcType=VARCHAR}, #{pm.rejectReason, mode=IN, jdbcType=VARCHAR}, " +
            " #{pm.accountQualification, mode=IN, jdbcType=VARCHAR}, #{pm.statusReasonId, mode=IN, jdbcType=NUMERIC}, #{pm.errorMessageOut, mode=OUT, jdbcType=VARCHAR}) }")
    void updatePartnerMapping(@Param("pm") PartnerMapping partnerMapping);
}
