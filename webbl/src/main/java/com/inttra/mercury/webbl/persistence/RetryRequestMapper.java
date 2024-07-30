package com.inttra.mercury.webbl.persistence;

import com.inttra.mercury.webbl.model.RetryRequest;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

public interface RetryRequestMapper {

    @Select("SELECT id, workspaceFilePath, retryCount, nextRetryDate, workflowId " +
            "FROM RetryRequest WHERE nextRetryDate < SYSDATE() AND status = 'IN_QUEUE'")
    List<RetryRequest> getRetryRequests();

    @Select("SELECT SYSDATE() FROM Dual")
    Date getDBDate();

    @Insert("INSERT INTO RetryRequest (workspaceFilePath, retryCount, nextRetryDate, workflowId, status) " +
            "VALUES(#{workspaceFilePath}, #{retryCount}, #{nextRetryDate}, #{workflowId}, #{queueStatus})")
    void insertRetryRequest(RetryRequest retryRequest);

    @Update("UPDATE RetryRequest rr set rr.retryCount = #{retryCount}, rr.nextRetryDate = #{nextRetryDate}, rr.status = #{queueStatus}" +
            " WHERE rr.id = #{id}")
    void updateRetryRequest(RetryRequest retryRequest);

    @Delete("DELETE FROM RetryRequest WHERE id = #{id}")
    void deleteRetryRequest(RetryRequest retryRequest);
}
