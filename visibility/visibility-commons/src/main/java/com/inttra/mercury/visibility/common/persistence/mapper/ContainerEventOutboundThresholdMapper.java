package com.inttra.mercury.visibility.common.persistence.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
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

    // Update thresholds
    @Update({"UPDATE ContainerEvent.OutboundThreshold",
            "SET transactionCount = transactionCount - (#{outboundTransactionCount}",
            ", lastExecutionDatetime = (#{lastExecutionDatetime}",
            ", lastTransactionCreationDatetime = (#{lastTransactionCreationDatetime}",
            "WHERE integrationProfileFormatId = (#{integrationProfileFormatId}"
    })
    int updateOutboundThreshold(Integer integrationProfileFormatId,
                                Long outboundTransactionCount,
                                Long lastExecutionDatetime,
                                Long lastTransactionCreationDatetime);

    // Get thresholds
    @Select({"SELECT integrationProfileFormatId, transactionCount, lastExecutionDatetime, lastTransactionCreationDatetime, locked",
            "FROM ContainerEvent.OutboundThreshold",
            "WHERE integrationProfileFormatId = (#{integrationProfileFormatId}"
    })
    @Results(id="OutboundThresholdResults", value = {
            @Result(column = "integrationProfileFormatId", property = "integrationProfileFormatId", id = true),
            @Result(column = "transactionCount", property = "transactionCount"),
            @Result(column = "lastExecutionDatetime", property = "lastExecutionDatetime"),
            @Result(column = "lastTransactionCreationDatetime", property = "lastTransactionCreationDatetime"),
            @Result(column = "locked", property = "locked", javaType = Boolean.class)
    })
    OutboundThreshold getOutboundThreshold(Integer integrationProfileFormatId);
}
