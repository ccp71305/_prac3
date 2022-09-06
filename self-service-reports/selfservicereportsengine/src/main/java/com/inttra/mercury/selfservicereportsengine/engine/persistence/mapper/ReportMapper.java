package com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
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
          + " WHERE req.REPORT_STATUS  = 'SUBMITTED' AND rep.ENGINE_VERSION = 3 AND ROWNUM <= #{batchSize} "
          + " ) ORDER BY RPT_REQUESTS_ID "
          + " FOR UPDATE SKIP LOCKED ")
    @Results(id = "ReportRequest", value = {
          @Result(column = "RPT_REQUESTS_ID", property = "requestId")
    })
    List<ReportRequest> getReportRequests(@Param("batchSize") int batchSize);


    @Select("SELECT COUNT(1) request_count FROM INTTRA.RPT_REQUESTS WHERE RPT_REQUESTS_ID = #{requestId}")
    int getRequestCount(@Param("requestId") long requestId);

    @Select("SELECT DECODE(REPROCESS, NULL, 0, REPROCESS) REPROCESS_COUNT FROM INTTRA.RPT_REQUESTS WHERE RPT_REQUESTS_ID = #{requestId}")
    int getReprocessCount(@Param("requestId") long requestId);

    @Update("UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS  = 'SUBMITTED' , REPROCESS = DECODE(REPROCESS, NULL, 0, REPROCESS) + 1 " +
            " WHERE RPT_REQUESTS_ID = #{requestId}")
    void updateRequestToSubmitted(@Param("requestId") long requestId);


    @Select({
            "<script>",
            " SELECT  req.RPT_REQUESTS_ID, rep.REPORT_NAME, rep.REPORT_SHORT_NAME, " ,
                      "eu.USER_ID ,ec.EMAIL_ADDRESS,req.REQUESTED_BY_COMPANY_NAME," ,
                      "req.CREATED_FROM_TEMPLATE " ,
            " FROM INTTRA.RPT_REQUESTS req " ,
            " INNER JOIN INTTRA.RPT_REPORTS rep ON req.RPT_REPORTS_ID = rep.RPT_REPORTS_ID " ,
            " INNER JOIN ES_USER eu ON req.REQUESTED_BY_USER_ID = eu.USER_ID " ,
            " INNER JOIN ES_CONTACT ec ON eu.CONTACT_ID =ec.CONTACT_ID " ,
            " WHERE req.RPT_REQUESTS_ID IN" ,
            " <foreach item='requestId' collection='requestIdList' open='( ' separator=',' close=' )'>",
            "   #{requestId, jdbcType=BIGINT}",
            " </foreach>",
            "</script>"
    })
    @Results(id = "ReportRequestDetail", value = {
            @Result(column = "RPT_REQUESTS_ID", property = "requestId"),
            @Result(column = "REPORT_NAME", property = "reportName"),
            @Result(column = "REPORT_SHORT_NAME", property = "reportShortName"),
            @Result(column = "USER_ID", property = "userId"),
            @Result(column = "EMAIL_ADDRESS", property = "emailAddress"),
            @Result(column = "REQUESTED_BY_COMPANY_NAME", property = "requestedByCompanyName"),
            @Result(column = "CREATED_FROM_TEMPLATE", property = "createdFromTemplate")
    })
    List<ReportRequest> getReportRequestDetails(@Param("requestIdList") List<Long> requestIdList);


    @Update({
          "<script>",
          "UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'QUEUED' WHERE RPT_REQUESTS_ID IN ",
          "<foreach item='reportRequest' collection='reportRequestList' open='( ' separator=',' close=' )'>",
            "#{reportRequest.requestId, jdbcType=BIGINT}",
            "</foreach>",
          "</script>"
    })
    void updateRequestToQueued(@Param("reportRequestList") List<ReportRequest> reportRequestList);

    @Select("SELECT rp.PARAMETER_NAME AS name, rp.PARAMETER_VALUE AS value, rp.PARAMETER_DISP_VALUE AS displayValue, " +
            " (SELECT PARAMETER_DISP_NAME FROM INTTRA.RPT_REPORT_DETAILS rrd WHERE rrd.RPT_REPORTS_ID = rr.RPT_REPORTS_ID " +
            " AND rrd.PARAMETER_NAME = rp.PARAMETER_NAME AND  rrd.DISPLAYED_IND = 'Y' AND ROWNUM = 1) displayName" +
            " FROM INTTRA.RPT_PARAMETERS rp INNER JOIN INTTRA.RPT_REQUESTS rr ON rp.RPT_REQUESTS_ID = rr.RPT_REQUESTS_ID " +
            " WHERE rp.RPT_REQUESTS_ID  = #{requestId} ")
    List<RequestParameter> getReportParameterList(@Param("requestId") long requestId);


    @Select("SELECT req.RPT_REQUESTS_ID , rep.REPORT_NAME , rep.REPORT_SHORT_NAME , rep.REPORT_DESC " +
            "   FROM INTTRA.RPT_REPORTS rep INNER JOIN INTTRA.RPT_REQUESTS req ON rep.RPT_REPORTS_ID = req.RPT_REPORTS_ID " +
            "   WHERE req.RPT_REQUESTS_ID = #{requestId} ")
    @Results(id = "RequestParameters", value = {
            @Result(column = "REPORT_NAME", property = "reportName"),
            @Result(column = "REPORT_SHORT_NAME", property = "reportShortName"),
            @Result(column = "REPORT_DESC", property = "reportDescription"),
            @Result(column = "RPT_REQUESTS_ID", property = "requestId"),
            @Result(column = "RPT_REQUESTS_ID", property = "requestParameterList", javaType = List.class,
                    many = @Many(select = "getReportParameterList"))
    })
    RequestParameters getRequestParameters(@Param("requestId") long requestId);

    @Update("UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'BEGIN_PROCESSING', BEGIN_PROCESSING_DATETIME = SYSDATE WHERE RPT_REQUESTS_ID = #{requestId} ")
    void updateRequestToBeginProcessing(@Param("requestId") long requestId);

    @Update("UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'END_PROCESSING', END_PROCESSING_DATETIME = SYSDATE WHERE RPT_REQUESTS_ID = #{requestId} ")
    void updateRequestToEndProcessing(@Param("requestId") long requestId);

    @Update("UPDATE INTTRA.RPT_REQUESTS SET REPORT_STATUS = 'ERRORED' WHERE RPT_REQUESTS_ID = #{requestId} ")
    void updateRequestToErrored(@Param("requestId") long requestId);

    @Insert("INSERT INTO INTTRA.RPT_RESULTS (RPT_RESULTS_ID, RPT_REQUESTS_ID, OUTPUT_TYPE, OUTPUT_SIZE, OUTPUT_ID, REPORT_OUTPUT, REPORT_VERSION) VALUES " +
            " ( INTTRA.RPT_RESULTS_SEQ.nextval, #{requestId, jdbcType=NUMERIC}, #{outputType, jdbcType=VARCHAR}, " +
            " #{outputSize, jdbcType=NUMERIC}, 0, #{output, jdbcType=BLOB}, 3)")
    void insertReportResult(@Param("requestId") long requestId, @Param("outputType") String outputType,
                            @Param("outputSize") long outputSize, @Param("output") byte[] output);

    @Update("UPDATE INTTRA.RPT_RESULTS RS SET " +
            "       RS.OUTPUT_TYPE =  #{outputType, jdbcType=VARCHAR}," +
            "       RS.OUTPUT_SIZE = #{outputSize, jdbcType=NUMERIC}," +
            "       RS.REPORT_OUTPUT = #{output, jdbcType=BLOB}," +
            "       RS.REPORT_VERSION = 3 WHERE RS.RPT_REQUESTS_ID = #{requestId, jdbcType=NUMERIC}")
    void updateReportResult(@Param("requestId") long requestId, @Param("outputType") String outputType,
                            @Param("outputSize") long outputSize, @Param("output") byte[] output);

    @Select(" SELECT COUNT(1) CNT FROM INTTRA.RPT_RESULTS RS WHERE RS.RPT_REQUESTS_ID = #{requestId, jdbcType=NUMERIC}")
    int hasResult(@Param("requestId") long requestId);

    @Insert("BEGIN PKG_SYSLOG.error(6, #{requestId, jdbcType=NUMERIC}, #{message, jdbcType=VARCHAR}); END;")
    void logDBError(@Param("requestId") long requestId, @Param("message") String message);

    @Insert("BEGIN INTTRA.notification.prc_raise_event(1, #{requestId, jdbcType=NUMERIC}); END;")
    void create_ReportGenerated_NotificationEvent(@Param("requestId") long requestId);

    @Select("SELECT email_override FROM inttra.rpt_schedule WHERE rpt_requests_id = #{requestId}")
    String getEmailOverrides(@Param("requestId") Long requestId);
}
