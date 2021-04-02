package com.inttra.mercury.visibility.persistence.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;

public interface ContainerEventOutboundThresholdMapper {
    // Execute insert or update statement
    @Insert({"INSERT INTO ContainerEvent.OutboundThreshold",
            "(integrationProfileFormatId, transactionCount, lastExecutionDatetime, lastTransactionCreationDatetime, locked) ",
            "VALUES (#{integrationProfileFormatId}, 1, 0, 0, 0",
            "ON DUPLICATE KEY UPDATE transactionCount = transactionCount + 1"
    })
    int addOutboundThreshold(Integer integrationProfileFormatId);

    // Update counter
    @Update({"UPDATE ContainerEvent.OutboundThreshold",
            "SET transactionCount = transactionCount + 1",
            "WHERE integrationProfileFormatId = (#{integrationProfileFormatId}"
    })
    int incrementOutboundThreshold(Integer integrationProfileFormatId);
}
