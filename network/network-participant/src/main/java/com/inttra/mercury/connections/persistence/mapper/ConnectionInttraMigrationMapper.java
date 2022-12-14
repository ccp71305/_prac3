package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatus;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ConnectionInttraMigrationMapper {

    @Select("SELECT bp.BUSINESS_PARTNER_ID, bp.CREATED_DATE, bp.CREATED_BY_USER_ID, bp.MODIFIED_DATE, bp.COMPANY_ID, bp.PARTNER_COMPANY_ID " +
            "FROM INTTRA.BUSINESS_PARTNER bp " +
            "INNER JOIN INTTRA.MAPPING_STATUS ms on bp.MAPPING_STATUS_ID = ms.MAPPING_STATUS_ID " +
            "WHERE bp.COMPANY_ID = #{customerCompanyId, jdbcType=NUMERIC} AND bp.PARTNER_COMPANY_ID = #{carrierCompanyId, jdbcType=NUMERIC} " +
            "AND bp.BUSINESS_PARTNER_TYPE_ID = 1")
    @Results(id = "carrierConnectionResults", value = {
            @Result(column = "BUSINESS_PARTNER_ID", property = "id"),
            @Result(column = "CREATED_DATE", property = "createdDate"),
            @Result(column = "MODIFIED_DATE", property = "lastModifiedDate"),
            @Result(column = "BUSINESS_PARTNER_ID", property = "status", javaType = CarrierConnectionRequest.class, one = @One(select = "getConnectionRequestStatusFromBusinessPartnership")),
            @Result(column = "BUSINESS_PARTNER_ID", property = "sendNotification", javaType = Boolean.class, one = @One(select = "notifyCustomerOnCarrierResponse")),
            @Result(column = "BUSINESS_PARTNER_ID", property = "reasonIds", javaType = List.class, many = @Many(select = "getStatusReasonIdList")),
            @Result(column = "CREATED_BY_USER_ID", property = "notificationEmailAddresses", javaType = List.class, many = @Many(select = "getUserContactEmailAddresses"))

    })
    CarrierConnectionRequest getBusinessPartnershipAsConnectionRequest(@Param("customerCompanyId") Integer customerCompanyId, @Param("carrierCompanyId") Integer carrierCompanyId);


    @Select("SELECT bp.MAPPING_STATUS_ID FROM INTTRA.BUSINESS_PARTNER bp INNER JOIN INTTRA.MAPPING_STATUS ms " +
            " on bp.MAPPING_STATUS_ID = ms.MAPPING_STATUS_ID WHERE bp.BUSINESS_PARTNER_ID  = #{businessPartnerId, jdbcType=NUMERIC} and ROWNUM = 1")
    @ResultType(ConnectionRequestStatus.class)
    @ConstructorArgs({
            @Arg(column = "MAPPING_STATUS_ID", javaType = Integer.class)
    })
    ConnectionRequestStatus getConnectionRequestStatusFromBusinessPartnership(@Param("businessPartnerId") int businessPartnerId);

    @Select("SELECT bpd.NOTIFY_CARRIER_RESPONSE from INTTRA.BUSINESS_PARTNER_DETAIL bpd WHERE bpd.BUSINESS_PARTNER_ID = #{businessPartnerId, jdbcType=NUMERIC}")
    @ResultType(Boolean.class)
    boolean notifyCustomerOnCarrierResponse(@Param("businessPartnerId") int businessPartnerId);

    @Select("SELECT bpd.PARTNER_REQ_STATUS_REASON_ID from INTTRA.BUSINESS_PARTNER_DETAIL bpd " +
            " WHERE bpd.BUSINESS_PARTNER_ID = #{businessPartnerId, jdbcType=NUMERIC} AND bpd.PARTNER_REQ_STATUS_REASON_ID IS NOT NULL")
    List<Integer> getStatusReasonIdList(@Param("businessPartnerId") int businessPartnerId);

    @Select("SELECT ec.EMAIL_ADDRESS FROM INTTRA.ES_USER eu INNER JOIN INTTRA.ES_CONTACT ec " +
            " on eu.CONTACT_ID = ec.CONTACT_ID  where eu.USER_ID = #{legacyUserId, jdbcType=NUMERIC}")
    List<String> getUserContactEmailAddresses(@Param("legacyUserId") int legacyUserId);


    @Select("Select distinct bp.PARTNER_COMPANY_ID from INTTRA.BUSINESS_PARTNER bp WHERE bp.COMPANY_ID = #{customerCompanyId, jdbcType=NUMERIC}")
    List<Integer> getBusinessPartners(@Param("customerCompanyId") Integer customerCompanyId);


    @Select("SELECT bpd.CUSTOMER_COMMENT from INTTRA.BUSINESS_PARTNER_DETAIL bpd " +
            " WHERE bpd.BUSINESS_PARTNER_ID = #{businessPartnerId, jdbcType=NUMERIC}")
    String getCustomerComments(@Param("businessPartnerId") int businessPartnerId);

    @Select("SELECT bp.REJECT_REASON FROM INTTRA.BUSINESS_PARTNER bp " +
            " WHERE bp.BUSINESS_PARTNER_ID = #{businessPartnerId, jdbcType=NUMERIC}")
    String getCarrierComments(@Param("businessPartnerId") int businessPartnerId);

    @Select(" select prcd.PARTNER_REQ_RULE_ATTR_VALUE from INTTRA.PARTNER_REQ_CONN_DETAIL prcd " +
            " WHERE prcd.CUSTOMER_COMPANY_ID = #{customerCompanyId, jdbcType=NUMERIC}  AND prcd.CARRIER_COMPANY_ID = #{carrierCompanyId, jdbcType=NUMERIC}" +
            " AND prcd.PARTNER_REQ_RULE_ATTR_TYPE_ID = #{attributeId, jdbcType=NUMERIC} AND ROWNUM = 1 ")
    String getDataFieldAttribute(@Param("customerCompanyId") Integer customerCompanyId,
                                 @Param("carrierCompanyId") Integer carrierCompanyId,
                                 @Param("attributeId") Integer attributeId);

    @Select("SELECT ec.GOVERNMENT_ID  FROM INTTRA.ES_COMPANY ec WHERE ec.COMPANY_ID = #{customerCompanyId, jdbcType=NUMERIC}")
    String getCompanyGovernmentId(@Param("customerCompanyId") Integer customerCompanyId);

    @Select("SELECT s.SERVICE_CODE from INTTRA.BUSINESS_PARTNER_SERVICE bps INNER JOIN INTTRA.SERVICE s " +
            " ON bps.SERVICE_ID = s.SERVICE_ID WHERE bps.BUSINESS_PARTNER_ID = #{businessPartnerId, jdbcType=NUMERIC}")
    List<String> getServices(@Param("businessPartnerId") int businessPartnerId);

    @Select("Select REPLACE(REPLACE(ea.ALIAS, 'Z16087 '), 'z16087 ') AliasVal from INTTRA.ES_ALIAS ea " +
            " WHERE ea.COMPANY_ID = #{carrierCompanyId, jdbcType=NUMERIC} AND ea.ALIAS_FOR = #{customerCompanyId, jdbcType=NUMERIC} " +
            " AND UPPER (ea.NAME_FLAG) = 'N' AND UPPER (ea.PREFERRED_FLAG) = 'Y' AND ROWNUM = 1")
    String getAlias(@Param("customerCompanyId") Integer customerCompanyId, @Param("carrierCompanyId") Integer carrierCompanyId);

    @Select("SELECT sa.alias FROM INTTRA.SHARED_ALIAS sa WHERE sa.alias_type_id = 13 " +
            " AND sa.active = 1 AND sa.company_id = #{carrierCompanyId, jdbcType=NUMERIC} AND sa.alias_for =#{customerCompanyId, jdbcType=NUMERIC}")
    String getSharedAlias(@Param("customerCompanyId") Integer customerCompanyId, @Param("carrierCompanyId") Integer carrierCompanyId);
}
