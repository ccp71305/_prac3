package com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ReportMapper {

    // Add REPORT_ID filter
    @Select("SELECT RPT_REQUESTS_ID FROM INTTRA.RPT_REQUESTS WHERE RPT_REQUESTS_ID IN ( "
          + " SELECT  req.RPT_REQUESTS_ID "
          + " FROM INTTRA.RPT_REQUESTS req INNER JOIN INTTRA.RPT_REPORTS rep ON req.RPT_REPORTS_ID = rep.RPT_REPORTS_ID "
          + " WHERE req.REPORT_STATUS  = 'SUBMITTED' AND rep.ENGINE_VERSION = 2 AND ROWNUM <= #{batchsize} "
          + " ) ORDER BY RPT_REQUESTS_ID "
          + " FOR UPDATE SKIP LOCKED ")
    @Results(id = "ReportRequest", value = {
          @Result(column = "RPT_REQUESTS_ID", property = "reportId")
    })
    List<ReportRequest> getReportRequests(@Param("batchsize") int batchsize);


    @Update({
          "<script>",
          "UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'QUEUED' WHERE RPT_REQUESTS_ID IN ",
          "<foreach item='reportRequest' collection='reportRequestList' open='( ' separator=',' close=' )'>",
            "#{reportRequest.reportId, jdbcType=BIGINT}",
            "</foreach>",
          "</script>"
    })
    void updateRequestToQueued(@Param("reportRequestList") List<ReportRequest> reportRequestList);
}
