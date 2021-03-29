package com.inttra.mercury.visibility.persistence.mapper;

import org.apache.ibatis.annotations.Insert;

public interface ContainerEventOutboundThresholdMapper {
    // Execute stored function from Select statement
    @Insert({"INSERT INTO ContainerEvent.OutboundThreshold",
            "(integrationProfileFormatId, transactionCount, lastExecutionDatetime, lastTransactionCreationDatetime, locked) ",
            "VALUES (#{integrationProfileFormatId}, 1, 0, 0, 0",
            "ON DUPLICATE KEY UPDATE transactionCount = transactionCount + 1"
    })
    int incrementOutboundThreshold(Integer integrationProfileFormatId);
}
