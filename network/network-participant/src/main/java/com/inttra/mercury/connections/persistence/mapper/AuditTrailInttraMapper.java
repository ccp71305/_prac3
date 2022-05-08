package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.mapping.StatementType;

import java.math.BigDecimal;

public interface AuditTrailInttraMapper {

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

    @Update("UPDATE INTTRA.BUSINESS_PARTNER " +
            " SET MODIFIED_BY_USER_ID = #{userId, mode=IN, jdbcType=NUMERIC}, MODIFIED_DATE = SYSDATE " +
            " WHERE COMPANY_ID = #{companyId, mode=IN, jdbcType=VARCHAR} AND PARTNER_COMPANY_ID = #{partnerCompanyId, mode=IN, jdbcType=VARCHAR}  ")
    void updateBusinessPartnerAudit(@Param("companyId") String companyId, @Param("partnerCompanyId") String partnerCompanyId, @Param("userId") BigDecimal userId);
}
