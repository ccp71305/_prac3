package com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora;

import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Persist Integration Profile to MySQL using MyBatis
 */
public interface IntegrationProfileFormatInttraMapper {

    @Select("select inttra.TP_FORMAT.CREATED_DATE AS createdDate,inttra.TP_FORMAT.MODIFIED_DATE AS modifiedDate,inttra.format.DESCRIPTION AS desc1,inttra.TP_FORMAT.FORMAT_ID AS formatId,inttra.TP_ATTR.VALUE AS attrValue,inttra.ENVELOPE.DESCRIPTION AS desc2 from inttra.tp, inttra.tp_format, inttra.format, inttra.envelope,inttra.tp_attr where tp.tp_id = tp_format.tp_id and " +
            "  tp_format.format_id = format.format_id and service_id = #{serviceId, jdbcType=NUMERIC} and transaction_direction_id = 2 and format.envelope_id = envelope.envelope_id and tp.tp_id = tp_attr.tp_id and tp_attr.tp_attr_type_id = 1 and deleted = 0 and tp_format_status_id = 1")
    @Results(id="SubscriptionIPFResult", value = {
          @Result(property = "actionType", column = "desc1"),
          @Result(property = "refId", column = "formatId"),
          @Result(property = "ediId", column = "attrValue"),
          @Result(property = "envelope", column = "desc2"),
          @Result(property = "createdDateUtc", column = "createdDate"),
          @Result(property = "lastModifiedByDateUtc", column = "modifiedDate"),
    })
    List<SubscriptionIPF> selectAll(int serviceId);
}
