package com.inttra.mercury.visibility.inbound.persistence.oracle.mapper;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

@Slf4j
public class ContainerEventSubscriptionSqlBuilder {

    public String buildCoreSubscriptionQuery(@Param("inttraCompanyId") Integer inttraCompanyId,
                                             @Param("subscriptionTransporterId") Integer subscriptionTransporterId,
                                             @Param("subscriptionTransporterStatus") Integer subscriptionTransporterStatus) {
        return new SQL(){{
            SELECT ("subt.detail AS ediId",
                    "tp2.value AS tpCode",
                    "tp3.name AS inttraTpName",
                    "tp.tp_id AS inttraTpId",
                    "subt.company_id AS inttraCompanyId",
                    "subt.subscription_transporter_id AS subscriptionTransporterId",
                    "subt.active AS subscriptionTransporterStatus",
                    "decode(mfmt.description, 'ANSI', '315', 'IFTSTA') AS ediFormat",
                    "fmt.code AS formatCode",
                    "svcs.service_subscription_id AS serviceSubscriptionId",
                    "tpbatchsize.value AS outboundBatchSize",
                    "tpqualifydate.value AS outboundTimeInterval",
                    "tpftp.value AS ftpId");

            FROM("inttra.service svc",
                    "inttra.service_role svcr",
                    "inttra.service_subscription  svcs",
                    "inttra.subscription_interface subi",
                    "inttra.subscription_transporter subt",
                    "inttra.subscription_format  subf",
                    "inttra.tp_attr tp",
                    "inttra.tp_attr tp2",
                    "inttra.tp tp3",
                    "inttra.message_format mfmt",
                    "inttra.format fmt",
                    "inttra.tp_format_attr tpbatchsize",
                    "inttra.tp_format_attr tpqualifydate",
                    "inttra.tp_format_attr tpftp",
                    "inttra.es_company c ");

            // Each line is concatenated wutn AND by default
            WHERE("svc.service_id = svcr.service_id",
                    "svcr.service_role_id = svcs.service_role_id ",
                    "( svcs.service_subscription_id = subi.service_subscription_id AND svcs.active = 1 ) ",
                    "( subi.subscription_interface_id = subt.subscription_interface_id AND subi.active = 1 ) ",
                    "( subt.subscription_format_id = subf.subscription_format_id ) ",
                    "svc.service_code = 'TRACK' ",
                    "tp.value = subt.detail ",
                    "tp.tp_attr_type_id = 1 ",
                    "tp2.tp_attr_type_id = 3 ",
                    "tp2.tp_id = tp.tp_id ",
                    "tp3.tp_id = tp.tp_id ",
                    "mfmt.message_format_id = subf.message_format_id ",
                    "tpbatchsize.tp_id = tp.tp_id ",
                    "tpbatchsize.tp_format_attr_def_id = 39 ",
                    "tpbatchsize.format_id = fmt.format_id ",
                    "tpqualifydate.tp_id = tp.tp_id ",
                    "tpqualifydate.tp_format_attr_def_id = 42 ",
                    "tpqualifydate.format_id = fmt.format_id ",
                    "tpftp.tp_id = tp.tp_id ",
                    "tpftp.tp_format_attr_def_id = 20 ",
                    "tpftp.format_id = fmt.format_id ",
                    "fmt.format_category_id = 11 ",
                    "c.company_id = subt.company_id ",
                    "decode(mfmt.description, 'ANSI', '315', 'IFTSTA') = fmt.format ");
            if (inttraCompanyId != null) {
                WHERE("subt.company_id = #{inttraCompanyId}");
            }
            if (subscriptionTransporterId != null) {
                WHERE("subt.subscription_transporter_id = #{subscriptionTransporterId}");
            }
            if (subscriptionTransporterStatus != null) {
                if (subscriptionTransporterStatus == 1) {
                    WHERE("subt.active = 1");
                } else {
                    WHERE("subt.active = 0");
                }
            }
        }}.toString();

    }
}
