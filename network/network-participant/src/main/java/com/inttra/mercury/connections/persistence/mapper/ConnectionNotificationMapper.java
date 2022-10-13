package com.inttra.mercury.connections.persistence.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ConnectionNotificationMapper {

    @Update("Update `Network`.`CarrierConnection_Request` ccr SET notifiedByInstanceId = #{uniqueInstanceId, jdbcType=VARCHAR} " +
            " WHERE status = 'PENDING_APPROVAL'" +
            " AND timesCarrierNotified < #{maxTimesCarrierNotified, jdbcType=NUMERIC} " +
            " AND DATEDIFF(CURRENT_TIMESTAMP(), lastModifiedDate) >= #{sendEmailAfterDays, jdbcType=NUMERIC} " +
            " AND ccr.connectionRuleId IS NOT NULL " +
            " AND EXISTS (SELECT 1 FROM `Network`.`ConnectionRule` cr WHERE cr.id = ccr.connectionRuleId " +
            " AND cr.active = 1 AND cr.sendNotificationForNewRequests = 1) " +
            " AND ccr.notifiedByInstanceId IS NULL LIMIT 10")
    void updateConnectionRequestsForCarrierNotification(@Param("uniqueInstanceId") String uniqueInstanceId,
                                                        @Param("maxTimesCarrierNotified") int maxTimesCarrierNotified,
                                                        @Param("sendEmailAfterDays") int sendEmailAfterDays);


    @Select("SELECT id FROM `Network`.`CarrierConnection_Request` WHERE notifiedByInstanceId =  #{uniqueInstanceId, jdbcType=VARCHAR} " +
            " AND status = 'PENDING_APPROVAL'")
    List<Integer> getConnectionRequestIdsForCarrierNotification(@Param("uniqueInstanceId") String uniqueInstanceId);

    @Update("Update `Network`.`CarrierConnection_Request` SET notifiedByInstanceId = NULL, " +
            " timesCarrierNotified = #{timesCarrierNotified} where id = #{id}")
    void updateConnectionRequestsAfterCarrierNotification(@Param("id") int id, @Param("timesCarrierNotified") int timesCarrierNotified);
}
