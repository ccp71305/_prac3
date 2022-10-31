package com.inttra.mercury.visibility.common.persistence.mapper;

import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;


public interface ContainerEventOutboundThresholdMapper {
    // Insert (add new IPF) defaulting create time to 10 minutes in the past from current time, and 0 for last execution time
    @Options(useCache=false, flushCache= Options.FlushCachePolicy.TRUE)
    @Insert({"INSERT INTO ContainerEvent.OutboundThreshold",
            "(integrationProfileFormatId, transactionCount, lastExecutionDatetime, lastTransactionCreationDatetime, ",
            "locked, transactionsPerFile, timeLimitInMinutes) ",
            "VALUES (#{integrationProfileFormatId}, 1, 0, (ROUND(UNIX_TIMESTAMP(NOW(3))*1000) - 120000), ",
            "0, #{transactionsPerFile}, #{timeLimitInMinutes})",
            "ON DUPLICATE KEY UPDATE transactionCount = transactionCount + 1"
    })
    int addOutboundThreshold(@Param("integrationProfileFormatId") Integer integrationProfileFormatId,
                             @Param("transactionsPerFile") Integer transactionsPerFile,
                             @Param("timeLimitInMinutes") Integer timeLimitInMinutes);

    // Update counter (increment by 1)
    @Options(useCache=false, flushCache= Options.FlushCachePolicy.TRUE)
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
    @Options(useCache=false, flushCache= Options.FlushCachePolicy.TRUE)
    @Update({"UPDATE ContainerEvent.OutboundThreshold ",
            "SET transactionCount = GREATEST(transactionCount - #{processedTransactionCount},0) ",
            ", lastExecutionDatetime = #{lastExecutionDatetime}",
            ", lastTransactionCreationDatetime = #{lastTransactionCreationDatetime}",
            ", locked = #{locked}",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId}"
    })
    int updateOutboundThreshold(@Param("integrationProfileFormatId") Integer integrationProfileFormatId,
                                @Param("processedTransactionCount") Integer processedTransactionCount,
                                @Param("lastExecutionDatetime") Long lastExecutionDatetime,
                                @Param("lastTransactionCreationDatetime") Long lastTransactionCreationDatetime,
                                @Param("locked") Integer locked);

    // Lock IPF
    @Options(useCache=false, flushCache= Options.FlushCachePolicy.TRUE)
    @Update({"UPDATE ContainerEvent.OutboundThreshold ",
            "SET locked = 1 ",
            ", lastExecutionDatetime = #{newExecutionDatetime}",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId} ",
            "AND locked = 0"})
    int lock(@Param("integrationProfileFormatId") Integer integrationProfileFormatId,
             @Param("newExecutionDatetime") Long newExecutionDatetime);

    // Unlock IPF
    @Options(useCache=false, flushCache= Options.FlushCachePolicy.TRUE)
    @Update({"UPDATE ContainerEvent.OutboundThreshold ",
            "SET locked = 0 ",
            ", lastExecutionDatetime = #{newExecutionDatetime}",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId} ",
            "AND locked = 1",
            "AND lastExecutionDatetime = #{lastExecutionDatetime} "})
    int forcedUnlock(@Param("integrationProfileFormatId") Integer integrationProfileFormatId,
                     @Param("lastExecutionDatetime") Long lastExecutionDatetime,
                     @Param("newExecutionDatetime") Long newExecutionDatetime);

    // Get thresholds
    @Options(useCache=false, flushCache= Options.FlushCachePolicy.TRUE)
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
    List<OutboundThreshold> getOutboundThresholds();

    @Options(useCache=false, flushCache= Options.FlushCachePolicy.TRUE)
    @Select({"SELECT integrationProfileFormatId, transactionCount, lastExecutionDatetime, " +
            "lastTransactionCreationDatetime, locked, transactionsPerFile, timeLimitInMinutes",
            "FROM ContainerEvent.OutboundThreshold",
            "WHERE integrationProfileFormatId = #{integrationProfileFormatId} ",
    })
    @Results(id="OutboundThresholdResult", value = {
            @Result(column = "integrationProfileFormatId", property = "integrationProfileFormatId", id = true),
            @Result(column = "transactionCount", property = "transactionCount"),
            @Result(column = "lastExecutionDatetime", property = "lastExecutionDatetime"),
            @Result(column = "lastTransactionCreationDatetime", property = "lastTransactionCreationDatetime"),
            @Result(column = "locked", property = "locked"),
            @Result(column = "transactionsPerFile", property = "transactionsPerFile"),
            @Result(column = "timeLimitInMinutes", property = "timeLimitInMinutes")
    })
    OutboundThreshold getOutboundThreshold(@Param("integrationProfileFormatId") Integer integrationProfileFormatId);
}
