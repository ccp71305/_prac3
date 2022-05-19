package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.StatementType;

import java.util.List;


public interface ConnectionInttraMapper {

    @Select({"SELECT DISTINCT S.SERVICE_ID as serviceId, S.SERVICE_CODE as serviceCode" +
            " FROM INTTRA.SERVICE S " +
            " JOIN INTTRA.BUSINESS_PARTNER_SERVICE BPS ON BPS.SERVICE_ID = S.SERVICE_ID " +
            " JOIN INTTRA.BUSINESS_PARTNER BP ON BP.BUSINESS_PARTNER_ID = BPS.BUSINESS_PARTNER_ID " +
            " WHERE BPS.ACTIVE = 1" +
            " AND BP.COMPANY_ID = #{companyId, jdbcType=NUMERIC} " +
            " AND BP.PARTNER_COMPANY_ID = #{carrierId, jdbcType=NUMERIC}"})
    List<Service> getConnectionServices(@Param("companyId") String companyId, @Param("carrierId") String carrierId);

    @Select({
                "<script>",
                " SELECT DISTINCT SERVICE_ID as serviceId, SERVICE_CODE as serviceCode" +
                " FROM INTTRA.SERVICE WHERE SERVICE_ID IN ",
                    " <foreach item='serviceId' collection='serviceIdList' open='( ' separator=',' close=' )'>",
                    "   #{serviceId, jdbcType=NUMERIC}",
                    " </foreach>",
                "</script>"
            })
    List<Service> getConnectionServicesByIds(@Param("serviceIdList") List<Integer> serviceIdList);

    @Select(" {CALL INTTRA.PKG_REGISTRATION.PRC_BUSINESS_PARTNER_MAPPING(#{pm.companyId, mode=IN, jdbcType=VARCHAR}, #{pm.partnerCompanyId, mode=IN, jdbcType=VARCHAR}, " +
            " #{pm.mappingStatus, mode=IN, jdbcType=NUMERIC}, #{pm.serviceIdStr, mode=IN, jdbcType=VARCHAR}, #{pm.userId, mode=IN, jdbcType=NUMERIC}, " +
            " #{pm.hostName, mode=IN, jdbcType=VARCHAR}, #{pm.loginName, mode=IN, jdbcType=VARCHAR}, #{pm.rejectReason, mode=IN, jdbcType=VARCHAR}, " +
            " #{pm.accountQualification, mode=IN, jdbcType=VARCHAR}, #{pm.statusReasonId, mode=IN, jdbcType=NUMERIC}, #{pm.errorMessageOut, mode=OUT, jdbcType=VARCHAR}) }")
    @Options(statementType = StatementType.CALLABLE)
    void updatePartnerMapping(@Param("pm") PartnerMapping partnerMapping);
}
