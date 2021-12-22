package com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import org.apache.ibatis.annotations.*;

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
          @Result(column = "RPT_REQUESTS_ID", property = "requestId")
    })
    List<ReportRequest> getReportRequests(@Param("batchSize") int batchSize);


    @Update({
          "<script>",
          "UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'QUEUED' WHERE RPT_REQUESTS_ID IN ",
          "<foreach item='reportRequest' collection='reportRequestList' open='( ' separator=',' close=' )'>",
            "#{reportRequest.reportId, jdbcType=BIGINT}",
            "</foreach>",
          "</script>"
    })
    void updateRequestToQueued(@Param("reportRequestList") List<ReportRequest> reportRequestList);

    @Select("SELECT PARAMETER_NAME AS name, PARAMETER_VALUE AS value, PARAMETER_DISP_VALUE AS displayValue " +
            " FROM INTTRA.RPT_PARAMETERS rp WHERE RPT_REQUESTS_ID  = #{requestId} ")
    List<RequestParameter> getReportParameterList(@Param("requestId") long requestId);


    @Select("SELECT  rep.REPORT_NAME reportName, rep.REPORT_SHORT_NAME reportShortName, rep.REPORT_DESC reportDescription, req.RPT_REQUESTS_ID requestId " +
            "   FROM INTTRA.RPT_REPORTS rep INNER JOIN INTTRA.RPT_REQUESTS req ON rep.RPT_REPORTS_ID = req.RPT_REPORTS_ID " +
            "   WHERE req.RPT_REQUESTS_ID = #{requestId} ")
    @Results(id = "RequestParameters", value = {
            @Result(column = "reportName", property = "reportName"),
            @Result(column = "reportShortName", property = "reportShortName"),
            @Result(column = "reportDescription", property = "reportDescription"),
            @Result(property = "reportParameterList", column = "requestId", javaType = List.class,
                    many = @Many(select = "getReportParameterList"))
    })
    RequestParameters getRequestParameters(@Param("requestId") long requestId);

    @Update("UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'BEGIN_PROCESSING', BEGIN_PROCESSING_DATETIME = SYSDATE WHERE RPT_REQUESTS_ID = #{requestId} ")
    void updateRequestToBeginProcessing(@Param("requestId") long requestId);

    @Update("UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'END_PROCESSING', END_PROCESSING_DATETIME = SYSDATE WHERE RPT_REQUESTS_ID = #{requestId} ")
    void updateRequestToEndProcessing(@Param("requestId") long requestId);

    @Insert("INSERT INTO INTTRA.RPT_RESULTS (RPT_RESULTS_ID, RPT_REQUESTS_ID, OUTPUT_TYPE, OUTPUT_SIZE, OUTPUT_ID, REPORT_OUTPUT, REPORT_VERSION) VALUES " +
            " ( INTTRA.RPT_RESULTS_SEQ.nextval, #{requestId, jdbcType=NUMERIC}, #{outputType, jdbcType=VARCHAR}, " +
            " #{outputSize, jdbcType=NUMERIC}, 0, #{output, jdbcType=BLOB})")
    void insertReportResult(@Param("requestId") long requestId, @Param("outputType") String outputType,
                            @Param("outputSize") long outputSize, @Param("output") byte[] output);


}
