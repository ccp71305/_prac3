package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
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


    @Select({"SELECT DISTINCT(SERVICE_CODE)" +
            " FROM SERVICE S " +
            " JOIN BUSINESS_PARTNER_SERVICE BPS ON BPS.SERVICE_ID = S.SERVICE_ID " +
            " JOIN BUSINESS_PARTNER BP ON BP.BUSINESS_PARTNER_ID = BPS.BUSINESS_PARTNER_ID " +
            " WHERE BPS.ACTIVE = 1" +
            " AND BP.COMPANY_ID = #{companyId, jdbcType=NUMERIC} " +
            " AND BP.PARTNER_COMPANY_ID = #{carrierId, jdbcType=NUMERIC}"})
    List<String> getConnectionServices(@Param("companyId") String companyId, @Param("carrierId") String carrierId);

    @Select("{CALL INTTRA.PKG_AUDIT.PRC_INSERT_AUDIT_TRAIL(#{atrail.auditTrailId, mode=IN, jdbcType=NUMERIC}, #{atrail.entityId, mode=IN, jdbcType=NUMERIC}, " +
            " #{atrail.entityTypeId, mode=IN, jdbcType=NUMERIC}, #{atrail.loginName, mode=IN, jdbcType=VARCHAR}, " +
            " #{atrail.sessionContextTypeId, mode=IN, jdbcType=NUMERIC}, #{atrail.hostName, mode=IN, jdbcType=VARCHAR})}")
    @Options(statementType = StatementType.CALLABLE)
    void addAuditTrail(@Param("atrail") AuditTrail auditTrail);

    @Select("{CALL INTTRA.PKG_AUDIT.PRC_INSERT_AUDIT_TRAIL_VALUES(#{atrailValues.auditTrailId, mode=IN, jdbcType=NUMERIC}, #{atrailValues.action, mode=IN, jdbcType=VARCHAR}, " +
            " #{atrailValues.fieldName, mode=IN, jdbcType=VARCHAR}, #{atrailValues.fieldValue, mode=IN, jdbcType=VARCHAR}, #{atrailValues.tableName, mode=IN, jdbcType=VARCHAR}, " +
            " #{atrailValues.tableColumnName, mode=IN, jdbcType=VARCHAR})}")
    @Options(statementType = StatementType.CALLABLE)
    void addAuditTrailValues(@Param("atrailValues") AuditTrailValues auditTrailValues);

    @Select("SELECT BUSINESS_PARTNER_ID FROM INTTRA.BUSINESS_PARTNER " +
            " WHERE COMPANY_ID = #{companyId, mode=IN, jdbcType=NUMERIC} AND PARTNER_COMPANY_ID = #{partnerCompanyId, mode=IN, jdbcType=NUMERIC}")
    BigDecimal getBusinessPartnerId(@Param("companyId") BigDecimal companyId, @Param("partnerCompanyId") BigDecimal partnerCompanyId);

    @Select({"SELECT INTTRA.AUDIT_TRAIL_SEQ.NEXTVAL FROM DUAL"})
    Long getAuditTrailNextSequenceNumber();
}
