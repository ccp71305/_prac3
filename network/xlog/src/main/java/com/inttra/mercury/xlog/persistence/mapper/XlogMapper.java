package com.inttra.mercury.xlog.persistence.mapper;

import com.inttra.mercury.xlog.model.Xlog;
import com.inttra.mercury.xlog.model.XlogAttribute;
import com.inttra.mercury.xlog.model.XlogEntity;
import com.inttra.mercury.xlog.model.XlogEvent;
import com.inttra.mercury.xlog.model.XlogEventArchive;
import com.inttra.mercury.xlog.model.XlogEventAttribute;
import com.inttra.mercury.xlog.model.XlogEventDetail;
import com.inttra.mercury.xlog.model.XlogRevision;
import com.inttra.mercury.xlog.model.XlogTransaction;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

public interface XlogMapper {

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
            "       FROM Log.xlog where xlog_id = #{id}")
    Xlog getXlog(@Param("id") BigDecimal id);

    @Insert("INSERT INTO Log.XLOG " +
            "(XLOG_ID, XLOG_DATE, OVERALL_XLOG_ID, PARENT_XLOG_ID, XLOG_STATUS_ID, XLOG_TYPE_ID, ACTOR_DIRECTION_ID, ACTOR_ID, INTERFACE_ID, TRANSACTION_DIRECTION_ID, " +
            " SERVICE_ID, TP_ID, CUSTOMER_COMPANY_ID, CUSTOMER_COMPANY_NAME, CARRIER_COMPANY_ID, CARRIER_COMPANY_NAME, ENVELOPE_ID, FORMAT_ID, INTERFACE_DATE, " +
            " XLOG_REVISION_ID, XLOG_TRANSACTION_ID, ARCHIVE_ID, ARCHIVE_SIZE, ARCHIVE_NAME, CHANNEL_ID, TNX_OWNER_COMPANY_ID, TNX_OWNER_COMPANY_NAME) " +
            " VALUES (#{id}, #{logDate}, #{overallId}, #{parentId, jdbcType=NUMERIC}, #{statusId}, #{typeId}, #{actorDirectionId}, #{actorId}, #{interfaceId}, #{transactionDirectionId}, " +
            " #{serviceId}, #{tpId, jdbcType=NUMERIC}, #{customerCompanyId, jdbcType=NUMERIC}, #{customerCompanyName, jdbcType=VARCHAR}, #{carrierCompanyId, jdbcType=NUMERIC}, " +
            " #{carrierCompanyName, jdbcType=VARCHAR}, #{envelopeId, jdbcType=NUMERIC}, #{formatId, jdbcType=NUMERIC}, #{interfaceDate, jdbcType=TIMESTAMP}, " +
            " #{revisionId, jdbcType=NUMERIC}, #{transactionId, jdbcType=NUMERIC}, #{archiveId, jdbcType=NUMERIC}, #{archiveSize, jdbcType=NUMERIC},  " +
            " #{archiveName, jdbcType=VARCHAR}, #{channelId, jdbcType=NUMERIC}, #{transactionOwnerCompanyId, jdbcType=NUMERIC}, #{transactionOwnerCompanyName, jdbcType=VARCHAR})")
    void insertXlog(Xlog xlog);


    @Update( "UPDATE Log.xlog" +
            "    SET" +
            "      xlog_status_id        = ${statusId}," +
            "      customer_company_id   = #{customerCompanyId, jdbcType=NUMERIC}," +
            "      customer_company_name = #{customerCompanyName, jdbcType=VARCHAR}," +
            "      carrier_company_id    = #{carrierCompanyId, jdbcType=NUMERIC}," +
            "      carrier_company_name  = #{carrierCompanyName, jdbcType=VARCHAR}," +
            "      tp_id                 = #{tpId, jdbcType=NUMERIC}," +
            "      format_id             = #{formatId, jdbcType=NUMERIC}," +
            "      interface_date        = #{interfaceDate, jdbcType=TIMESTAMP}," +
            "      xlog_revision_id      = #{revisionId, jdbcType=NUMERIC}," +
            "      xlog_transaction_id   = #{transactionId, jdbcType=NUMERIC}," +
            "      archive_id            = #{archiveId, jdbcType=NUMERIC}," +
            "      archive_name          = #{archiveName, jdbcType=VARCHAR}," +
            "      archive_size          = #{archiveSize, jdbcType=NUMERIC}," +
            "      channel_id            = #{channelId, jdbcType=NUMERIC}," +
            "      service_id            = #{serviceId}," +
            "      envelope_id           = #{envelopeId, jdbcType=NUMERIC}," +
            "      tnx_owner_company_id  = #{transactionOwnerCompanyId, jdbcType=NUMERIC}," +
            "      tnx_owner_company_name = #{transactionOwnerCompanyName, jdbcType=VARCHAR}  WHERE xlog.xlog_id = #{id}")
    void updateXlog(Xlog xlog);

    @Insert("INSERT INTO  Log.xlog_attr (xlog_attr_id, xlog_date, xlog_id, xlog_attr_type_id, VALUE)" +
            "  VALUES (#{attributeId}, #{logDate}, #{xlogId}, #{attributeTypeId}, #{attributeValue, jdbcType=VARCHAR} )")
    void insertXlogAttribute(XlogAttribute xlogAttribute);

    @Update("update Log.xlog_attr set xlog_date = #{logDate}, xlog_id = #{xlogId}, xlog_attr_type_id = #{attributeTypeId}," +
            "  VALUE = #{attributeValue, jdbcType=VARCHAR} where xlog_attr_id = #{attributeId}")
    void updateXlogAttribute(XlogAttribute xlogAttribute);

    @Select("SELECT xlog_attr_id as attributeId, xlog_date as logDate, xlog_id as xlogId," +
            "  xlog_attr_type_id as attributeTypeId, xlog_attr.VALUE as attributeValue" +
            "  FROM Log.xlog_attr where xlog_id = #{id} ORDER BY xlog_attr_id desc")
    List<XlogAttribute> getXlogAttributeByXlogId(@Param("id") BigDecimal id);

    @Select("SELECT xlog_entity_id as xlogEntityId, xlog_date as logDate, xlog_id as xlogId," +
            "  entity_type_id as entityTypeId, entity_id as entityId" +
            "  FROM Log.xlog_entity WHERE xlog_entity_id = #{xlogEntityId}")
    XlogEntity getXlogEntityById(@Param("xlogEntityId") BigDecimal xlogEntityId);

    @Select("SELECT xlog_entity_id as xlogEntityId, xlog_date as logDate, xlog_id as xlogId," +
            "  entity_type_id as entityTypeId, entity_id as entityId" +
            "  FROM Log.xlog_entity WHERE xlog_id = #{xlogId}")
    List<XlogEntity> getXlogEntitiesByXlogId(@Param("xlogId") BigDecimal xlogId);

    @Insert("INSERT INTO Log.xlog_entity (xlog_entity_id, xlog_date, xlog_id, entity_type_id, entity_id)" +
            "  VALUES (#{xlogEntityId}, #{logDate}, #{xlogId}, #{entityTypeId}, #{entityId})")
    void insertXlogEntity(XlogEntity xlogEntity);

    @Select("SELECT xlog_transaction_id as xlogTransactionId, service_id as serviceId, transaction_id as transactionId  , " +
            "created_date as createdDate FROM Log.xlog_transaction WHERE xlog_transaction_id = #{xlogTransactionId}")
    XlogTransaction getXlogTransactionById(@Param("xlogTransactionId") BigDecimal xlogTransactionId);

    @Select("SELECT xlog_transaction_id as xlogTransactionId, service_id as serviceId, transaction_id as transactionId, " +
            "created_date as createdDate FROM Log.xlog_transaction " +
            "WHERE transaction_id = #{transactionId} AND service_id = #{serviceId}")
    XlogTransaction getXlogTransactionByTransactionId(@Param("transactionId") String transactionId,@Param("serviceId") int serviceId);

    @Insert("INSERT INTO Log.xlog_transaction (xlog_transaction_id, service_id, transaction_id, created_date)" +
            "VALUES (#{xlogTransactionId}, #{serviceId}, #{transactionId}, sysdate )")
    void insertXlogTransaction(XlogTransaction xlogTransaction);

    @Select("SELECT xlog_revision_id as xlogRevisionId, revision_id as revisionId, xlog_transaction_id as xlogTransactionId, " +
            "created_date as createdDate FROM Log.xlog_revision WHERE xlog_revision_id = #{xlogRevisionId}")
    XlogRevision getXlogRevisionById(@Param("xlogRevisionId") BigDecimal xlogRevisionId);

    @Select("SELECT xlog_revision_id as xlogRevisionId, revision_id as revisionId, xlog_transaction_id as xlogTransactionId, " +
            "created_date as createdDate FROM Log.xlog_revision WHERE revision_id = #{revisionId} AND xlog_transaction_id = #{xlogTransactionId}")
    List<XlogRevision> getXlogRevisionsByRevisionId(@Param("revisionId") String revisionId, @Param("xlogTransactionId") BigDecimal xlogTransactionId);

    @Insert("INSERT INTO Log.xlog_revision (xlog_revision_id, revision_id, xlog_transaction_id, created_date)" +
            "  VALUES (#{xlogRevisionId} , #{revisionId}, #{xlogTransactionId}, sysdate)")
    void insertXlogRevision(XlogRevision xlogRevision);

    @Select("SELECT xlog_event_id as xlogEventId, xlog_date as logDate, xlog_id as xlogId, xlog_event_type_id as eventTypeId, " +
            "detail_count as detailCount, xlog_event_status_id as eventStatusId, start_date as startDate, end_date as endDate" +
            "  FROM Log.xlog_event where xlog_event_id = #{xlogEventId}")
    XlogEvent getXlogEventByXlogEventId(@Param("xlogEventId") BigDecimal xlogEventId);

    @Select("SELECT xlog_event_id as xlogEventId, xlog_date as logDate, xlog_id as xlogId, xlog_event_type_id as eventTypeId, " +
            "detail_count as detailCount, xlog_event_status_id as eventStatusId, start_date as startDate, end_date as endDate" +
            "  FROM Log.xlog_event where xlog_id = #{xlogId}")
    List<XlogEvent> getXlogEventByXlogId(@Param("xlogId") BigDecimal xlogId);


    @Insert("INSERT INTO Log.xlog_event (xlog_event_id, xlog_date, xlog_id,xlog_event_type_id, detail_count, xlog_event_status_id, start_date, end_date)" +
            " VALUES(#{xlogEventId}, #{logDate}, #{xlogId}, #{eventTypeId}, #{detailCount}, #{eventStatusId}, #{startDate}, #{endDate})")
    void insertXlogEvent(XlogEvent xlogEvent);

    @Insert("INSERT INTO Log.xlog_event_detail (xlog_event_detail_id, xlog_date, xlog_id, xlog_event_type_id, xlog_event_id, xlog_code_id, comments,token_values) " +
            " VALUES (#{xlogEventDetailId, jdbcType=NUMERIC}, #{xlogDate, jdbcType=DATE}, #{xlogId, jdbcType=NUMERIC}, " +
            " #{xlogEventTypeId, jdbcType=NUMERIC}, #{xlogEventId, jdbcType=NUMERIC}, #{xlogCodeId, jdbcType=NUMERIC}, " +
            " #{comments, jdbcType=VARCHAR}, #{tokenValues, jdbcType=VARCHAR})")
    void insertXlogEventDetail(XlogEventDetail xlogEventDetail);

    @Select("SELECT XLOG_EVENT_DETAIL_ID as xlogEventDetailId, XLOG_DATE as xlogDate, XLOG_ID as xlogId, XLOG_EVENT_TYPE_ID as xlogEventTypeId, " +
            " XLOG_EVENT_ID as xlogEventId, XLOG_CODE_ID as xlogCodeId, COMMENTS as comments, TOKEN_VALUES as tokenValues" +
            " FROM LOG.XLOG_EVENT_DETAIL WHERE XLOG_EVENT_ID = #{xlogEventId}")
    List<XlogEventDetail> getXlogEventDetailListByEventId(@Param("xlogEventId") BigDecimal xlogEventId);

    @Insert("INSERT INTO Log.xlog_event_attr (xlog_event_attr_id, xlog_date,xlog_id, xlog_event_type_id, xlog_event_attr_type_id, xlog_event_id,VALUE)" +
            " VALUES (#{xlogEventAttributeId}, #{xlogDate}, #{xlogId}, #{xlogEventTypeId}, #{xlogEventAttributeTypeId}, #{xlogEventId}, #{value})")
    void insertXlogEventAttribute(XlogEventAttribute xlogEventAttribute);

    @Select("SELECT XLOG_EVENT_ATTR_ID as xlogEventAttributeId, XLOG_DATE as xlogDate, XLOG_ID as xlogId, XLOG_EVENT_TYPE_ID as xlogEventTypeId, " +
            " XLOG_EVENT_ATTR_TYPE_ID as xlogEventAttributeTypeId, XLOG_EVENT_ID as xlogEventId, VALUE as value" +
            " FROM LOG.XLOG_EVENT_ATTR WHERE XLOG_EVENT_ID = #{xlogEventId}")
    List<XlogEventAttribute> getXlogEventAttributeListByEventId(@Param("xlogEventId") BigDecimal xlogEventId);


    @Insert("INSERT INTO Log.XLOG_EVENT_ARCHIVE (XLOG_EVENT_ARCHIVE_ID, XLOG_DATE, XLOG_ID, XLOG_EVENT_TYPE_ID, XLOG_EVENT_ID, XLOG_EVENT_ARCHIVE_TYPE_ID, ARCHIVE_ID, ARCHIVE_SIZE, NAME)" +
            " VALUES (#{xlogEventArchiveId}, #{xlogDate}, #{xlogId}, #{xlogEventTypeId}, #{xlogEventId}, #{xlogEventArchiveTypeId}, #{archiveId}, #{archiveSize}, #{name} )")
    void insertXlogEventArchive(XlogEventArchive xlogEventArchive);

    @Select("SELECT XLOG_EVENT_ARCHIVE_ID AS xlogEventArchiveId, XLOG_DATE as xlogDate, XLOG_ID as xlogId, XLOG_EVENT_TYPE_ID as xlogEventTypeId, " +
            " XLOG_EVENT_ID as xlogEventId, XLOG_EVENT_ARCHIVE_TYPE_ID as xlogEventArchiveTypeId, ARCHIVE_ID as archiveId, ARCHIVE_SIZE as archiveSize, NAME as name" +
            " FROM LOG.XLOG_EVENT_ARCHIVE WHERE XLOG_EVENT_ID = #{xlogEventId}")
    List<XlogEventArchive> getXlogEventArchiveListByEventId(@Param("xlogEventId") BigDecimal xlogEventId);


    @Select("SELECT Log.xlog_seq.nextval FROM dual")
    BigDecimal getXlogSequenceFromDB();

    @Select("SELECT Log.xlog_transaction_seq.nextval FROM dual")
    BigDecimal getXlogTransactionSequenceFromDB();

    @Select("SELECT Log.xlog_revision_seq.nextval FROM dual")
    BigDecimal getXlogRevisionSequenceFromDB();

    @Select("SELECT Log.xlog_attr_seq.nextval FROM dual")
    BigDecimal getXlogAttributeSequenceFromDB();

    @Select("SELECT Log.xlog_entity_seq.nextval FROM dual")
    BigDecimal getXlogEntitySequenceFromDB();

    @Select("SELECT Log.xlog_event_detail_seq.nextval FROM dual")
    BigDecimal getXlogEventDetailSequenceFromDB();

    @Select("SELECT Log.xlog_event_attr_seq.nextval FROM dual")
    BigDecimal getXlogEventAttributeSequenceFromDB();

    @Select("SELECT Log.xlog_event_archive_seq.nextval FROM dual")
    BigDecimal getXlogEventArchiveSequenceFromDB();

    @Select("SELECT Log.xlog_event_seq.nextval FROM dual")
    BigDecimal getXlogEventSequenceFromDB();


}
