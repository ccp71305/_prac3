package com.inttra.mercury.visibility.common.persistence.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface ContainerEventOutboundThresholdReadOnlyMapper {
    // Get thresholds
    @Select({"SELECT integrationProfileFormatId, transactionCount, lastExecutionDatetime, " +
            "lastTransactionCreationDatetime, locked, transactionsPerFile, timeLimitInMinutes",
            "FROM ContainerEvent.OutboundThreshold"
    })
    @Results(id="OutboundThresholdResults", value = {
            @Result(column = "integrationProfileFormatId", property = "integrationProfileFormatId", id = true),
            @Result(column = "transactionCount", property = "transactionCount"),
            @Result(column = "lastExecutionDatetime", property = "lastExecutionDatetime"),
            @Result(column = "lastTransactionCreationDatetime", property = "lastTransactionCreationDatetime"),
            @Result(column = "locked", property = "locked"),
            @Result(column = "transactionsPerFile", property = "transactionsPerFile"),
            @Result(column = "timeLimitInMinutes", property = "timeLimitInMinutes")
    })
    List<OutboundThreshold> getOutboundThreshold();
}
