package com.inttra.mercury.integrationprofileformat.persistence.mapper;

import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Search Integration Profile to Oracle using MyBatis
 */
public interface IntegrationProfileFormatInttraMapper {

    @Select("select distinct inttra.TP_ATTR.VALUE AS EDIID, inttra.ENVELOPE.DESCRIPTION AS ENVELOPE, inttra.ENVELOPE.DESCRIPTION ||'_'|| inttra.TP_ATTR.VALUE as REFID from inttra.tp, inttra.tp_format, inttra.format, " +
            "inttra.envelope,inttra.tp_attr where tp.tp_id = tp_format.tp_id and tp_format.format_id = format.format_id and service_id = #{serviceId, jdbcType=NUMERIC} " +
            "and transaction_direction_id = 2 and format.envelope_id = envelope.envelope_id and tp.tp_id = tp_attr.tp_id and tp_attr.tp_attr_type_id = 1 " +
            "and deleted = 0 and tp_format_status_id = 1 and  inttra.tp.company_id = #{inntraCompanyId, jdbcType=NUMERIC}")
    @Results(id="SubscriptionIPFResult", value = {
            @Result(property = "refId", column = "REFID"),
            @Result(property = "ediId", column = "EDIID"),
            @Result(property = "envelope", column = "ENVELOPE"),
    })
    List<SubscriptionIPF> getIntegrationProfileFormatsByCompany(@Param("inntraCompanyId") int inntraCompanyId, @Param("serviceId")int serviceId);

    @Select("select distinct " +
                "inttra.TP_ATTR.VALUE ||'_'|| inttra.ENVELOPE.DESCRIPTION ||'_'||  inttra.FORMAT.FORMAT as REFID, " +
                "inttra.TP_ATTR.VALUE AS EDIID, " +
                "inttra.ENVELOPE.DESCRIPTION AS ENVELOPE, " +
                "inttra.FORMAT.FORMAT AS FORMATCODE " +
            "from inttra.tp, inttra.tp_format, inttra.format, inttra.envelope,inttra.tp_attr " +
            "where tp.tp_id = tp_format.tp_id " +
                "and tp_format.format_id = format.format_id " +
                "and format.envelope_id = envelope.envelope_id " +
                "and tp.tp_id = tp_attr.tp_id " +
                "and inttra.format.format in ('IFTMIN', 'APERAK', '304') " +
                "and deleted = 0 " +
                "and tp_format_status_id = 1 " +
                "and tp_attr.tp_attr_type_id = 1 " +
                "and inttra.format.service_id in (2,100) " +
                "and inttra.ENVELOPE.DESCRIPTION != 'APERAKB_D99B_OUT'")
    @Results(id="SubscriptionIPFResults", value = {
            @Result(property = "refId", column = "REFID"),
            @Result(property = "ediId", column = "EDIID"),
            @Result(property = "envelope", column = "ENVELOPE"),
            @Result(property = "formatCode", column = "FORMATCODE"),
    })
    List<SubscriptionIPF> getAllShippingInstructionIntegrationProfileFormats();
}
