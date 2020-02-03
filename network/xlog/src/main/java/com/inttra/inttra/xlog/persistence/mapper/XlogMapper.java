package com.inttra.inttra.xlog.persistence.mapper;

import com.inttra.inttra.xlog.model.Xlog;
import com.inttra.inttra.xlog.model.XlogAttribute;
import com.inttra.inttra.xlog.model.XlogCode;
import com.inttra.inttra.xlog.model.XlogEntity;
import com.inttra.inttra.xlog.model.XlogEvent;
import com.inttra.inttra.xlog.model.XlogRevision;
import com.inttra.inttra.xlog.model.XlogTransaction;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

public interface XlogMapper {

    @Select("select xlog_code_id as codeId, description, detail, xlog_severity_id as severityId, xlog_code_group_id groupId " +
            " from xlog_code where xlog_code_id = #{codeId}")
    List<XlogCode> getXlogCodesByCodeId(String codeId);

    @Select("select xlog_code_id as codeId, description, detail, xlog_severity_id as severityId, xlog_code_group_id groupId " +
            " from xlog_code xlog_code_group_id = #{groupId}")
    List<XlogCode> getXlogCodesByGroupId(String groupId);

    @Select("select xlog_code_id as codeId, description, detail, xlog_severity_id as severityId, xlog_code_group_id groupId " +
            " from xlog_code where xlog_severity_id = 4 and xlog_code_id = #{codeId}")
    List<XlogCode> getFatalXlogCodesByCodeId(String codeId);

    @Select("SELECT xlog_id AS id, xlog_date as logDate, overall_xlog_id AS overallId," +
            "       parent_xlog_id AS parentId, xlog_status_id AS statusId, xlog_type_id AS typeId," +
            "       actor_direction_id AS actorDirectionId, actor_id AS actorId, interface_id AS interfaceId," +
            "       transaction_direction_id AS transactionDirectionId, service_id AS serviceId, customer_company_id AS customerCompanyId," +
            "       customer_company_name AS customerCompanyName, carrier_company_name AS carrierCompanyName," +
            "       carrier_company_id AS carrierCompanyId, tp_id AS tpId," +
            "       envelope_id AS envelopeId, format_id AS formatId, interface_date AS interfaceDate," +
            "       xlog_revision_id AS revisionId, xlog_transaction_id AS transactionId," +
            "       archive_id AS archiveId, archive_name AS archiveId,archive_size AS archiveSize , channel_id AS channelId," +
            "       tnx_owner_company_id AS transactionOwnerCompanyId , tnx_owner_company_name AS transactionOwnerCompanyName" +
            "  FROM xlog where xlog_id = #{id}")
    Xlog getXlog(BigDecimal id);

    @Insert("INSERT INTO xlog" +
            " (xlog_id, xlog_date,  overall_xlog_id, parent_xlog_id, xlog_status_id, xlog_type_id, actor_direction_id, actor_id, interface_id, transaction_direction_id," +
            "  service_id, customer_company_id, carrier_company_id, tp_id, envelope_id, format_id, interface_date, xlog_revision_id, customer_company_name, carrier_company_name," +
            "  xlog_transaction_id, archive_id, archive_name,archive_size,channel_id, tnx_owner_company_id , tnx_owner_company_name) " +
            " VALUES (#{id}, #{logDate}, #{overallId}, #{parentId}, #{statusId}, #{typeId}, #{actorDirectionId}, #{actorId}, #{interfaceId}, #{transactionDirectionId}, " +
            " #{serviceId}, #{customerCompanyId}, #{customerCompanyName}, #{carrierCompanyName}, #{carrierCompanyId}, #{tpId}, #{envelopeId}, #{formatId}, #{interfaceDate}, " +
            " #{revisionId}, #{transactionId}, #{archiveId}, #{archiveName}, #{archiveSize}, #{channelId}, #{transactionOwnerCompanyId}, #{transactionOwnerCompanyName} )")
    void insertXlog(Xlog xlog);


    @Update( "UPDATE xlog" +
            "    SET" +
            "      xlog_status_id        = ${statusId}," +
            "      customer_company_id   = #{customerCompanyId}," +
            "      customer_company_name = #{customerCompanyName}," +
            "      carrier_company_id    = #{carrierCompanyId}," +
            "      carrier_company_name  = #{carrierCompanyName}," +
            "      tp_id                 = #{tpId}," +
            "      format_id             = #{formatId}," +
            "      interface_date        = #{interfaceDate}," +
            "      xlog_revision_id      = #{revisionId}," +
            "      xlog_transaction_id   = #{transactionId}," +
            "      archive_id            = #{archiveId}," +
            "      archive_name          = #{archiveName}," +
            "      archive_size          = #{archiveSize}," +
            "      channel_id            = #{channelId}," +
            "      service_id            = #{serviceId}," +
            "      envelope_id           = #{envelopeId}," +
            "      tnx_owner_company_id  = #{transactionOwnerCompanyId}," +
            "      tnx_owner_company_name = #{transactionOwnerCompanyName}  WHERE xlog.xlog_id = #{id}")
    void updateXlog(Xlog xlog);

    @Insert("INSERT INTO  xlog_attr (xlog_attr_id, xlog_date, xlog_id, xlog_attr_type_id, VALUE)" +
            "  VALUES (#{attributeId}, #{logDate}, #{xlogId}, #{attributeTypeId}, #{attributeValue} )")
    void insertXlogAttribute(XlogAttribute xlogAttribute);

    @Update("update xlog_attr set xlog_date = #{logDate}, xlog_id = #{xlogId}, xlog_attr_type_id = #{attributeTypeId}," +
            "  VALUE = #{attributeValue} where xlog_attr_id = #{attributeId}")
    void updateXlogAttribute(XlogAttribute xlogAttribute);

    @Select("SELECT xlog_attr_id as attributeId, xlog_date as logDate, xlog_id as xlogId," +
            "  xlog_attr_type_id as attributeTypeId, xlog_attr.VALUE as attributeValue" +
            "  FROM xlog_attr where xlog_id = #{id} ORDER BY xlog_attr_id desc")
    List<XlogAttribute> getXlogAttributeByXlogId(BigDecimal id);

    @Select("SELECT xlog_entity_id as xlogEntityId, xlog_date as logDate, xlog_id as xlogId," +
            "  entity_type_id as entityTypeId, entity_id as entityId" +
            "  FROM xlog_entity WHERE xlog_entity_id = #{xlogEntityId}")
    XlogEntity getXlogEntityById(BigDecimal xlogEntityId);

    @Select("SELECT xlog_entity_id as xlogEntityId, xlog_date as logDate, xlog_id as xlogId," +
            "  entity_type_id as entityTypeId, entity_id as entityId" +
            "  FROM xlog_entity WHERE xlog_id = #{xlogId}")
    List<XlogEntity> getXlogEntitiesByXlogId(BigDecimal xlogId);

    @Insert("INSERT INTO xlog_entity (xlog_entity_id, xlog_date, xlog_id, entity_type_id, entity_id)" +
            "  VALUES (xlog_entity_seq.nextval, #{logDate}, #{xlogId}, #{entityTypeId}, #{entityId})")
    void insertXlogEntity(XlogEntity xlogEntity);

    @Select("SELECT xlog_transaction_id as xlogTransactionId, service_id as serviceId, transaction_id as transactionId, " +
            "created_date as createdDate FROM xlog_transaction WHERE xlog_transaction_id = #{xlogTransactionId}")
    XlogTransaction getXlogTransactionById(BigDecimal xlogTransactionId);

    @Select("SELECT xlog_transaction_id as xlogTransactionId, service_id as serviceId, transaction_id as transactionId, " +
            "created_date as createdDate FROM xlog_transaction " +
            "WHERE transaction_id = #{transactionId} AND service_id = #{serviceId}")
    List<XlogTransaction> getXlogTransactionsByTransactionId(String transactionId, int serviceId);

    @Insert("INSERT INTO xlog_transaction (xlog_transaction_id, service_id, transaction_id, created_date)" +
            "VALUES (#{xlogTransactionId}, #{serviceId}, #{transactionId}, sysdate )")
    void insertXlogTransaction(XlogTransaction xlogTransaction);

    @Select("SELECT xlog_revision_id as xlogRevisionId, revision_id as revisionId, xlog_transaction_id as xlogTransactionId, " +
            "created_date as createdDate FROM xlog_revision WHERE xlog_revision_id = #{xlogRevisionId}")
    List<XlogRevision> getXlogRevisionById(String xlogRevisionId);

    @Select("SELECT xlog_revision_id as xlogRevisionId, revision_id as revisionId, xlog_transaction_id as xlogTransactionId, " +
            "created_date as createdDate FROM xlog_revision WHERE revision_id = #{revisionId} AND xlog_transaction_id = #{xlogTransactionId}")
    List<XlogRevision> getXlogRevisionsByRevisionId(String revisionId, BigDecimal xlogRevisionId);

    @Insert("INSERT INTO xlog_revision (xlog_revision_id, revision_id, xlog_transaction_id, created_date)" +
            "  VALUES (#{xlogRevisionId} , #{revisionId}, #{xlogTransactionId}, sysdate)")
    void insertXlogRevision(XlogRevision xlogRevision);

    @Select("SELECT xlog_event_id as xlogEventId, xlog_date as logDate, xlog_id as xlogId, xlog_event_type_id as eventTypeId, " +
            "detail_count as detailCount, xlog_event_status_id as eventStatusId, start_date as startDate, end_date as endDate" +
            "  FROM xlog_event where xlog_event_id = #{xlogEventId}")
    XlogEvent getXlogEventByXlogEventId(BigDecimal xlogEventId);

    @Select("SELECT xlog_event_id as xlogEventId, xlog_date as logDate, xlog_id as xlogId, xlog_event_type_id as eventTypeId, " +
            "detail_count as detailCount, xlog_event_status_id as eventStatusId, start_date as startDate, end_date as endDate" +
            "  FROM xlog_event where xlog_id = #{xlogId}")
    List<XlogEvent> getXlogEventByXlogId(BigDecimal xlogId);


    @Insert("INSERT INTO xlog_event (xlog_event_id, xlog_date, xlog_id,xlog_event_type_id, detail_count, xlog_event_status_id, start_date, end_date)" +
            " VALUES(#{xlogEventId}, #{logDate}, #{xlogId}, #{eventTypeId}, #{detailCount}, #{eventStatusId}, #{startDate}, #{endDate})")
    void insertXlogEvent(XlogEvent xlogEvent);


    @Select("SELECT xlog_seq.nextval FROM dual")
    BigDecimal getXlogSequenceFromDB();

    @Select("SELECT xlog_transaction_seq.nextval FROM dual")
    BigDecimal getXlogTransactionSequenceFromDB();

    @Select("SELECT xlog_revision_seq.nextval FROM dual")
    BigDecimal getXlogRevisionSequenceFromDB();

    @Select("SELECT xlog_attr_seq.nextval FROM dual")
    BigDecimal getXlogAttributeSequenceFromDB();

}
