package com.inttra.mercury.visibility.common.persistence.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.jdbc.SQL;

/**
 *
 */
@Slf4j
public class ContainerEventOutboundThresholdSqlBuilder {

    public String buildOutboundThresholdUpdate(OutboundThreshold outboundThreshold) {

        return new SQL(){{
            UPDATE ("ContainerEvent.OutboundThreshold");

            if (outboundThreshold.getTransactionCount() != null) {
                SET("transactionCount = #{transactionCount}");
            }
            if (outboundThreshold.getLastExecutionDatetime() != null) {
                SET("lastExecutionDatetime = #{lastExecutionDatetime}");
            }
            if (outboundThreshold.getLastTransactionCreationDatetime() != null) {
                SET("lastTransactionCreationDatetime = #{lastTransactionCreationDatetime}");
            }
            if (outboundThreshold.getLocked() != null) {
                SET("locked = #{locked}");
            }
            if (outboundThreshold.getTransactionsPerFile() != null) {
                SET("transactionsPerFile = #{transactionsPerFile}");
            }
            if (outboundThreshold.getTimeLimitInMinutes() != null) {
                SET("timeLimitInMinutes = #{timeLimitInMinutes}");
            }
            WHERE("integrationProfileFormatId = #{integrationProfileFormatId}");
        }}.toString();
    }
}
