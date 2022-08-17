package com.inttra.mercury.visibility.inbound.persistence.oracle.mapper;

import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ContainerEventSubscriptionMapper {
    @SelectProvider(type = ContainerEventSubscriptionSqlBuilder.class, method = "buildCoreSubscriptionQuery")
    @Results(id="ContainerEventSubscription", value = {
            @Result(column = "ediId", property = "ediId"),
            @Result(column = "inttraTpId", property = "inttraTpId"),
            @Result(column = "inttraCompanyId", property = "inttraCompanyId"),
            @Result(column = "subscriptionTransporterId", property = "subscriptionTransporterId"),
            @Result(column = "subscriptionTransporterStatus", property = "subscriptionTransporterStatus"),
            @Result(column = "inttraTpName", property = "inttraTpName"),
            @Result(column = "tpCode", property = "tpCode"),
            @Result(column = "ediFormat", property = "ediFormat"),
            @Result(column = "formatCode", property = "formatCode"),
            @Result(column = "serviceSubscriptionId", property = "serviceSubscriptionId"),
            @Result(column = "outboundBatchSize", property = "outboundBatchSize"),
            @Result(column = "outboundTimeInterval", property = "outboundTimeInterval"),
            @Result(column = "ftpId", property = "ftpId")
    })
    public List<CoreContainerEventSubscription> getSubscriptions(@Param("inttraCompanyId") Integer inttraCompanyId,
                                                                 @Param("subscriptionTransporterId") Integer subscriptionTransporterId,
                                                                 @Param("subscriptionTransporterStatus") Integer subscriptionTransporterStatus);

    // When getting the preference for References types (serviceAttrDefinitionId = 13)
    // the Query should use "svao.description" as the preference value
    // For all other preferences, use "svao.value" as the preference value
    @Select({"<script>",
            "SELECT DISTINCT ",
            "<choose>",
            "  <when test='serviceAttrDefinitionId == 13'>svao.description AS pref_value </when>",
            "  <otherwise>svao.value AS pref_value </otherwise>",
            "</choose>",
            "FROM ",
            "    inttra.service_attr_def            svad,",
            "    inttra.service_attr_option         svao,",
            "    inttra.service_interface_attr      svia,",
            "    inttra.service_subscription_attr   svsa ",
            "WHERE ",
            "    svad.service_attr_def_id = svia.service_attr_def_id ",
            "    AND svia.service_interface_attr_id = svsa.service_interface_attr_id ",
            "    AND svsa.service_attr_option_id = svao.service_attr_option_id ",
            "    AND svsa.service_subscription_id = #{serviceSubscriptionId} ",
            "    AND svad.service_attr_def_id = #{serviceAttrDefinitionId}  ",
            "</script>"})
    public List<String> getSubscriptionPreferences(@Param("serviceSubscriptionId") Integer serviceSubscriptionId,
                                                   @Param("serviceAttrDefinitionId") Integer serviceAttrDefinitionId);

    // For consistency, convert an integer to a string so that a List<String> can be returned
    @Select("SELECT DISTINCT " +
            "    to_char(bp.partner_company_id) AS carrierCompanyId " +
            "FROM " +
            "    inttra.business_partner_service   bps, " +
            "    inttra.business_partner           bp, " +
            "    inttra.service_interface_attr     sia, " +
            "    inttra.service_attr_option        sao, " +
            "    inttra.partner_service_attr       psa, " +
            "    inttra.service_attr_def           sad " +
            "WHERE " +
            "    bp.business_partner_id = bps.business_partner_id " +
            "    AND bp.active = 1 " +
            "    AND bps.active = 1 " +
            "    AND sia.service_interface_attr_id = psa.service_interface_attr_id " +
            "    AND psa.service_attr_option_id = sao.service_attr_option_id " +
            "    AND psa.business_partner_service_id = bps.business_partner_service_id " +
            "    AND sia.service_interface_attr_id = 29 " +
            "    AND sad.service_attr_def_id = sia.service_attr_def_id " +
            "    AND sad.service_attr_def_id = 22 " +
            "    AND bps.service_subscription_id = #{serviceSubscriptionId}")
    public List<String> getSubscriptionPreferencesForExcludedCarriers(@Param("serviceSubscriptionId")  Integer serviceSubscriptionId);

    @Update("UPDATE inttra.subscription_transporter subt " +
            "SET active = #{active}, modified_by_user_id = 1000, modified_date = SYSDATE " +
            "WHERE subt.subscription_transporter_id = #{subscriptionTransporterId}")
    public Integer updateSubscriptionStatus(@Param("subscriptionTransporterId")  Integer subscriptionTransporterId,
                                            @Param("active")  Integer active);
}
