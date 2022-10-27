package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartner;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerDetail;
import com.inttra.mercury.connections.persistence.model.inttra.BusinessPartnerService;
import com.inttra.mercury.connections.persistence.model.inttra.PartnerMapping;
import com.inttra.mercury.connections.persistence.model.inttra.PartnershipRequestConnectionDetail;
import com.inttra.mercury.connections.persistence.model.inttra.Service;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectKey;
import org.apache.ibatis.annotations.Update;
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


    @Select(" SELECT DISTINCT s.SERVICE_CODE FROM INTTRA.service_subscription ss, " +
            " INTTRA.service_role sr, INTTRA.service_subscription ss1, INTTRA.service_role sr1," +
            " INTTRA.service_usage su, INTTRA.SERVICE s WHERE ss.company_id = #{customerCompanyId, jdbcType=NUMERIC} " +
            " AND sr.SERVICE_ID = s.SERVICE_ID AND ss1.company_id = #{carrierCompanyId, jdbcType=NUMERIC} " +
            " AND ss.service_role_id = sr.service_role_id " +
            " AND ss1.service_role_id = sr1.service_role_id " +
            " AND sr.service_id = sr1.service_id " +
            " AND sr.service_id = su.service_id " +
            " AND sr1.service_id = su.service_id " +
            " AND ss.active = 1 " +
            " AND ss1.active = 1 ")
    List<String> getServiceCodes(@Param("customerCompanyId") Integer customerCompanyId, @Param("carrierCompanyId") Integer carrierCompanyId);

    @Select(" SELECT BUSINESS_PARTNER_ID, COMPANY_ID, PARTNER_COMPANY_ID, ACTIVE, CREATED_BY_USER_ID, CREATED_DATE, " +
            " MODIFIED_BY_USER_ID, MODIFIED_DATE, BUSINESS_PARTNER_TYPE_ID, MAPPING_STATUS_ID, MAPPED_DATE, " +
            " REJECT_REASON, ACCOUNT_QUALIFICATION FROM INTTRA.BUSINESS_PARTNER WHERE PARTNER_COMPANY_ID = #{partnerCompanyId, jdbcType=NUMERIC} " +
            " AND COMPANY_ID = #{companyId, jdbcType=NUMERIC} AND ROWNUM = 1")
    @Results(id = "BusinessPartnerResult", value = {
            @Result(column = "BUSINESS_PARTNER_ID", property = "businessPartnerId"),
            @Result(column = "COMPANY_ID", property = "companyId"),
            @Result(column = "PARTNER_COMPANY_ID", property = "partnerCompanyId"),
            @Result(column = "ACTIVE", property = "active"),
            @Result(column = "CREATED_BY_USER_ID", property = "createdById"),
            @Result(column = "CREATED_DATE", property = "createdDate"),
            @Result(column = "MODIFIED_BY_USER_ID", property = "modifiedById"),
            @Result(column = "MODIFIED_DATE", property = "modifiedDate"),
            @Result(column = "BUSINESS_PARTNER_TYPE_ID", property = "businessPartnerTypeId"),
            @Result(column = "MAPPING_STATUS_ID", property = "mappingStatusId"),
            @Result(column = "MAPPED_DATE", property = "mappedDate"),
            @Result(column = "REJECT_REASON", property = "rejectReason"),
            @Result(column = "ACCOUNT_QUALIFICATION", property = "accountQualification")
    })
    BusinessPartner getBusinessPartner(@Param("companyId") Integer companyId, @Param("partnerCompanyId") Integer partnerCompanyId);


    @Insert(" INSERT INTO INTTRA.BUSINESS_PARTNER (BUSINESS_PARTNER_ID, COMPANY_ID, PARTNER_COMPANY_ID, ACTIVE, " +
            " CREATED_BY_USER_ID, CREATED_DATE, MODIFIED_BY_USER_ID, MODIFIED_DATE, BUSINESS_PARTNER_TYPE_ID, " +
            " MAPPING_STATUS_ID) VALUES " +
            " (#{businessPartnerId}, #{companyId, jdbcType=NUMERIC}, #{partnerCompanyId, jdbcType=NUMERIC}" +
            " , #{active, jdbcType=NUMERIC}, #{createdById, jdbcType=NUMERIC}, SYSDATE, #{modifiedById, jdbcType=NUMERIC}" +
            " , SYSDATE, #{businessPartnerTypeId, jdbcType=NUMERIC}, #{mappingStatusId, jdbcType=NUMERIC})")
    @SelectKey(statement = "SELECT INTTRA.BUSINESS_PARTNER_SEQ.nextval as businessPartnerId FROM DUAL", keyProperty = "businessPartnerId", before = true, resultType = Long.class)
    long insertBusinessPartner(BusinessPartner businessPartner);


    @Update("UPDATE INTTRA.BUSINESS_PARTNER SET ACTIVE = #{bp.active, jdbcType=NUMERIC}, MODIFIED_BY_USER_ID = #{bp.modifiedById, jdbcType=NUMERIC}, " +
            " MODIFIED_DATE=SYSDATE, MAPPING_STATUS_ID=#{bp.mappingStatusId, jdbcType=NUMERIC} " +
            " WHERE COMPANY_ID=#{bp.companyId, jdbcType=NUMERIC} AND PARTNER_COMPANY_ID=#{bp.partnerCompanyId, jdbcType=NUMERIC}")
    int updateBusinessPartner(@Param("bp") BusinessPartner businessPartner);


    @Select(" SELECT bps.BUSINESS_PARTNER_SERVICE_ID, bps.SERVICE_SUBSCRIPTION_ID, bps.BUSINESS_PARTNER_ID, " +
            " bps.SERVICE_ID, bps.ACTIVE, bps.MODIFIED_BY_USER_ID, bps.MODIFIED_DATE FROM INTTRA.BUSINESS_PARTNER_SERVICE bps, INTTRA.BUSINESS_PARTNER bp, " +
            " INTTRA.SERVICE_SUBSCRIPTION ss, INTTRA.SERVICE_ROLE sr WHERE bps.business_partner_id = bp.business_partner_id " +
            " AND bps.service_subscription_id  = ss.service_subscription_id AND ss.service_role_id = sr.service_role_id " +
            " AND bp.company_id = #{companyId, jdbcType=NUMERIC} AND bp.partner_company_id = #{partnerCompanyId, jdbcType=NUMERIC} " +
            " AND sr.service_id = #{serviceId, jdbcType=NUMERIC} AND ss.active = 1 AND ROWNUM = 1 ")
    @Results(id = "BusinessPartnerService", value = {
            @Result(column = "BUSINESS_PARTNER_SERVICE_ID", property = "businessPartnerServiceId"),
            @Result(column = "SERVICE_SUBSCRIPTION_ID", property = "serviceSubscriptionId"),
            @Result(column = "BUSINESS_PARTNER_ID", property = "businessPartnerId"),
            @Result(column = "SERVICE_ID", property = "serviceId"),
            @Result(column = "ACTIVE", property = "active"),
            @Result(column = "MODIFIED_BY_USER_ID", property = "modifiedById"),
            @Result(column = "MODIFIED_DATE", property = "modifiedDate")
    })
    BusinessPartnerService getBusinessPartnerService(@Param("companyId") Integer companyId,
                                                       @Param("partnerCompanyId") Integer partnerCompanyId,
                                                       @Param("serviceId") Integer serviceId);

    @Select("SELECT service_subscription_id FROM INTTRA.SERVICE_SUBSCRIPTION ss, INTTRA.SERVICE_ROLE sr " +
            " WHERE ss.service_role_id = sr.service_role_id AND ss.company_id = #{companyId, jdbcType=NUMERIC} " +
            " AND sr.service_id = #{serviceId, jdbcType=NUMERIC} AND ss.active = 1 AND ROWNUM = 1")
    Long getServiceSubscriptionOfCompanyByServiceId(@Param("companyId") Integer companyId, @Param("serviceId") Integer serviceId);


    @Insert("INSERT INTO INTTRA.BUSINESS_PARTNER_SERVICE (BUSINESS_PARTNER_SERVICE_ID, SERVICE_SUBSCRIPTION_ID, " +
            " BUSINESS_PARTNER_ID, SERVICE_ID, ACTIVE, MODIFIED_BY_USER_ID, MODIFIED_DATE) " +
            " VALUES (#{businessPartnerServiceId} , #{serviceSubscriptionId, jdbcType=NUMERIC}, #{businessPartnerId, jdbcType=NUMERIC}, " +
            " #{serviceId, jdbcType=NUMERIC}, #{active, jdbcType=NUMERIC}, #{modifiedById, jdbcType=NUMERIC}, SYSDATE)")
    @SelectKey(statement = "SELECT INTTRA.BUSINESS_PARTNER_SERVICE_SEQ.nextval as businessPartnerServiceId FROM DUAL", keyProperty = "businessPartnerServiceId", keyColumn = "businessPartnerServiceId", before = true, resultType = Long.class)
    int insertBusinessPartnerService(BusinessPartnerService businessPartnerService);

    @Update(" UPDATE INTTRA.BUSINESS_PARTNER_SERVICE SET MODIFIED_BY_USER_ID = #{bps.modifiedById, jdbcType=NUMERIC}, " +
            " MODIFIED_DATE = SYSDATE, ACTIVE = #{bps.active, jdbcType=NUMERIC}" +
            " WHERE BUSINESS_PARTNER_SERVICE_ID = #{bps.businessPartnerServiceId, jdbcType=NUMERIC}")
    int updateBusinessPartnerService(@Param("bps") BusinessPartnerService businessPartnerService);


    @Select("SELECT BUSINESS_PARTNER_DETAIL_ID, BUSINESS_PARTNER_ID, NOTIFY_CARRIER_RESPONSE, CUSTOMER_COMMENT, " +
            " PARTNER_REQ_STATUS_REASON_ID, CREATED_BY, CREATED_DATE, MODIFIED_DATE, MODIFIED_BY, ACTIVE " +
            " FROM INTTRA.BUSINESS_PARTNER_DETAIL WHERE BUSINESS_PARTNER_ID = #{businessPartnerId, jdbcType=NUMERIC} AND ROWNUM = 1")
    @Results(id = "businessPartnerDetailResults", value = {
            @Result(column = "BUSINESS_PARTNER_DETAIL_ID", property = "businessPartnerDetailId"),
            @Result(column = "BUSINESS_PARTNER_ID", property = "businessPartnerId"),
            @Result(column = "NOTIFY_CARRIER_RESPONSE", property = "notifyCarrierResponse"),
            @Result(column = "CUSTOMER_COMMENT", property = "customerComments"),
            @Result(column = "PARTNER_REQ_STATUS_REASON_ID", property = "partnerRequestStatusReasonId"),
            @Result(column = "CREATED_BY", property = "createdById"),
            @Result(column = "CREATED_DATE", property = "createdDate"),
            @Result(column = "MODIFIED_DATE", property = "modifiedDate"),
            @Result(column = "MODIFIED_BY", property = "modifiedById"),
            @Result(column = "ACTIVE", property = "active")
    })
    BusinessPartnerDetail getBusinessPartnerDetail(@Param("businessPartnerId") Long businessPartnerId);


    @Insert(" INSERT INTO INTTRA.BUSINESS_PARTNER_DETAIL (BUSINESS_PARTNER_DETAIL_ID, BUSINESS_PARTNER_ID, NOTIFY_CARRIER_RESPONSE, " +
            " CUSTOMER_COMMENT, PARTNER_REQ_STATUS_REASON_ID, CREATED_BY, CREATED_DATE, MODIFIED_DATE, MODIFIED_BY, ACTIVE) " +
            " VALUES (#{businessPartnerDetailId}, #{businessPartnerId, jdbcType=NUMERIC}, #{notifyCarrierResponse, jdbcType=NUMERIC}," +
            "  #{customerComments, jdbcType=VARCHAR},  #{partnerRequestStatusReasonId, jdbcType=NUMERIC}, #{createdById, jdbcType=NUMERIC}," +
            " SYSDATE, SYSDATE, #{modifiedById, jdbcType=NUMERIC}, #{active, jdbcType=NUMERIC}) ")
    @SelectKey(statement = "SELECT INTTRA.BUSINESS_PARTNER_DETAIL_SEQ.nextval as businessPartnerDetailId FROM DUAL", keyProperty = "businessPartnerDetailId", before = true, resultType = Long.class)
    int insertBusinessPartnerDetail(BusinessPartnerDetail businessPartnerDetail);


    @Update("UPDATE INTTRA.BUSINESS_PARTNER_DETAIL SET MODIFIED_BY = #{bpd.modifiedById, jdbcType=NUMERIC}, " +
            " MODIFIED_DATE = SYSDATE, ACTIVE = #{bpd.active, jdbcType=NUMERIC}, NOTIFY_CARRIER_RESPONSE = #{bpd.notifyCarrierResponse, jdbcType=NUMERIC}," +
            " CUSTOMER_COMMENT = #{bdp.customerComments, jdbcType=VARCHAR} WHERE BUSINESS_PARTNER_DETAIL_ID = #{bpd.businessPartnerDetailId, jdbcType=NUMERIC}")
    int updateBusinessPartnerDetail(@Param("bpd") BusinessPartnerDetail businessPartnerDetail);

    @Insert("INSERT INTO INTTRA.PARTNER_REQ_CONN_DETAIL (PARTNER_REQ_CONN_DETAIL_ID, CUSTOMER_COMPANY_ID, CARRIER_COMPANY_ID, " +
            " PARTNER_REQ_RULE_ATTR_TYPE_ID, PARTNER_REQ_RULE_ATTR_VALUE, CREATED_BY, CREATED_DATE, MODIFIED_DATE, MODIFIED_BY) " +
            " VALUES(#{partnerShipRequestConnectionDetailId}, #{customerCompanyId, jdbcType=NUMERIC}, #{carrierCompanyId, jdbcType=NUMERIC}, " +
            " #{partnerRequestAttributeTypeId, jdbcType=NUMERIC}, #{partnerRequestAttributeValue, jdbcType=VARCHAR}, " +
            " #{createdById, jdbcType=NUMERIC}, SYSDATE, SYSDATE, #{modifiedById, jdbcType=NUMERIC})")
    @SelectKey(statement = "SELECT INTTRA.PARTNER_REQ_CONN_DETAIL_SEQ.nextval FROM DUAL", keyProperty = "partnerShipRequestConnectionDetailId", before = true, resultType = Long.class)
    int insertPartnerRequestConnectionDetail(PartnershipRequestConnectionDetail partnershipRequestConnectionDetail);

    @Delete("DELETE FROM INTTRA.PARTNER_REQ_CONN_DETAIL WHERE CUSTOMER_COMPANY_ID = #{customerCompanyId, jdbcType=NUMERIC} " +
            " AND CARRIER_COMPANY_ID = #{carrierCompanyId, jdbcType=NUMERIC} ")
    void deletePartnerRequestConnectionDetail(@Param("customerCompanyId") Integer customerCompanyId, @Param("carrierCompanyId") Integer carrierCompanyId);

    @Update("UPDATE INTTRA.ES_COMPANY set government_id = #{governmentId, jdbcType=VARCHAR} where company_id = #{companyId, jdbcType=NUMERIC}")
    void updateCompanyGovernmentTaxId(@Param("companyId") Integer companyId, @Param("governmentId") String governmentTaxId);

}
