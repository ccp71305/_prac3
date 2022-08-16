package com.inttra.mercury.visibility.inbound.persistence.oracle.mapper;

import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ContainerEventSubscriptionMapper {
    @Select("SELECT " +
            "  subt.detail AS ediId, " +
            "  tp2.value AS tpCode, " +
            "  tp3.name AS inttraTpName, " +
            "  tp.tp_id AS inttraTpId, " +
            "  subt.company_id AS inttraCompanyId, " +
            "  subt.subscription_transporter_id AS subscriptionTransporterId, " +
            "  subt.active AS subscriptionTransporterStatus, " +
            "  decode(mfmt.description, 'ANSI', '315', 'IFTSTA') AS ediFormat, " +
            "  fmt.code AS formatCode, " +
            "  svcs.service_subscription_id AS serviceSubscriptionId, " +
            "  tpbatchsize.value    AS outboundBatchSize, " +
            "  tpqualifydate.value  AS outboundTimeInterval, " +
            "  tpftp.value          AS ftpId " +
            "FROM " +
            "  inttra.service          svc, " +
            "  inttra.service_role        svcr, " +
            "  inttra.service_subscription    svcs, " +
            "  inttra.subscription_interface   subi, " +
            "  inttra.subscription_transporter  subt, " +
            "  inttra.subscription_format    subf, " +
            "  inttra.tp_attr          tp, " +
            "  inttra.tp_attr          tp2, " +
            "  inttra.tp               tp3, " +
            "  inttra.message_format       mfmt, " +
            "  inttra.format           fmt, " +
            "  inttra.tp_format_attr       tpbatchsize, " +
            "  inttra.tp_format_attr       tpqualifydate, " +
            "  inttra.tp_format_attr       tpftp, " +
            "  inttra.es_company         c " +
            "WHERE " +
            "  svc.service_id = svcr.service_id " +
            "  AND svcr.service_role_id = svcs.service_role_id " +
            "  AND ( svcs.service_subscription_id = subi.service_subscription_id AND svcs.active = 1 ) " +
            "  AND ( subi.subscription_interface_id = subt.subscription_interface_id AND subi.active = 1 ) " +
            "  AND ( subt.subscription_format_id = subf.subscription_format_id ) " +
            "  AND svc.service_code = 'TRACK' " +
            "  AND tp.value = subt.detail " +
            "  AND tp.tp_attr_type_id = 1 " +
            "  AND tp2.tp_attr_type_id = 3 " +
            "  AND tp2.tp_id = tp.tp_id " +
            "  AND tp3.tp_id = tp.tp_id " +
            "  AND mfmt.message_format_id = subf.message_format_id " +
            "  AND tpbatchsize.tp_id = tp.tp_id " +
            "  AND tpbatchsize.tp_format_attr_def_id = 39 " +
            "  AND tpbatchsize.format_id = fmt.format_id " +
            "  AND tpqualifydate.tp_id = tp.tp_id " +
            "  AND tpqualifydate.tp_format_attr_def_id = 42 " +
            "  AND tpqualifydate.format_id = fmt.format_id " +
            "  AND tpftp.tp_id = tp.tp_id " +
            "  AND tpftp.tp_format_attr_def_id = 20 " +
            "  AND tpftp.format_id = fmt.format_id " +
            "  AND fmt.format_category_id = 11 " +
            "  AND c.company_id = subt.company_id " +
            "  AND decode(mfmt.description, 'ANSI', '315', 'IFTSTA') = fmt.format " +
            "  AND subt.company_id = #{inttraCompanyId} " +
            "GROUP BY " +
            "  subt.detail, " +
            "  tp2.value, " +
            "  tp3.name, " +
            "  tp.tp_id, " +
            "  subt.company_id, " +
            "  subt.subscription_transporter_id, " +
            "  subt.active, " +
            "  decode(mfmt.description, 'ANSI', '315', 'IFTSTA'), " +
            "  fmt.code, " +
            "  svcs.service_subscription_id, " +
            "  tpbatchsize.value, " +
            "  tpqualifydate.value, " +
            "  tpftp.value")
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
    public List<CoreContainerEventSubscription> getSubscriptionsByInttraCompanyId(Integer inttraCompanyId);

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
    public List<String> getSubscriptionPreferencesForExcludedCarriers(Integer serviceSubscriptionId);

    @Update("UPDATE inttra.subscription_transporter subt" +
            "SET active = #{active}, modified_by_user_id = 1000, modified_date = SYSDATE " +
            "WHERE subt.subscription_transporter_id = #{subscriptionTransporterId}")
    public Integer updateSubscriptionStatus(Integer subscriptionTransporterId, Integer active);
}
