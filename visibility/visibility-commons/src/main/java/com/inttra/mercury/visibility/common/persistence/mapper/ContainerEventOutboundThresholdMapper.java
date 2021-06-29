package com.inttra.mercury.visibility.common.persistence.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;


public interface ContainerEventOutboundThresholdMapper {
    // Execute insert or update statement
    @Insert({"INSERT INTO ContainerEvent.OutboundThreshold",
            "(integrationProfileFormatId, transactionCount, lastExecutionDatetime, lastTransactionCreationDatetime, ",
            "locked, transactionsPerFile, timeLimitInMinutes) ",
            "VALUES (#{integrationProfileFormatId}, 1, 0, 0, 0, #{transactionsPerFile}, #{timeLimitInMinutes})",
            "ON DUPLICATE KEY UPDATE transactionCount = transactionCount + 1"
    })
    int addOutboundThreshold(@Param("integrationProfileFormatId") Integer integrationProfileFormatId,
                             @Param("transactionsPerFile") Integer transactionsPerFile,
                             @Param("timeLimitInMinutes") Integer timeLimitInMinutes);

    // Update counter
    @Update({"UPDATE ContainerEvent.OutboundThreshold",
            "SET transactionCount = transactionCount + 1, ",
            "transactionsPerFile = #{transactionsPerFile}, ",
            "timeLimitInMinutes = #{timeLimitInMinutes} ",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId}"
    })
    int incrementTransactionCount(@Param("integrationProfileFormatId") Integer integrationProfileFormatId,
                                  @Param("transactionsPerFile") Integer transactionsPerFile,
                                  @Param("timeLimitInMinutes") Integer timeLimitInMinutes);

    // Unlock with details
    @Update({"UPDATE ContainerEvent.OutboundThreshold ",
            "SET transactionCount = GREATEST(transactionCount - #{outboundTransactionCount},0) ",
            ", lastExecutionDatetime = #{lastExecutionDatetime}",
            ", lastTransactionCreationDatetime = #{lastTransactionCreationDatetime}",
            ", locked = #{locked}",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId}"
    })
    int updateOutboundThreshold(@Param("integrationProfileFormatId") Integer integrationProfileFormatId,
                                @Param("outboundTransactionCount") Integer outboundTransactionCount,
                                @Param("lastExecutionDatetime") Long lastExecutionDatetime,
                                @Param("lastTransactionCreationDatetime") Long lastTransactionCreationDatetime,
                                @Param("locked") Integer locked);

    // Lock IPF
    @Update({"UPDATE ContainerEvent.OutboundThreshold ",
            "SET locked = 1 ",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId} ",
            "AND locked = 0"})
    int lock(@Param("integrationProfileFormatId") Integer integrationProfileFormatId);

    // Unlock IPF
    @Update({"UPDATE ContainerEvent.OutboundThreshold ",
            "SET locked = 0 ",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId} "})
    int unlock(@Param("integrationProfileFormatId") Integer integrationProfileFormatId);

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
