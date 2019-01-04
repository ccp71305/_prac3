package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Summary of the preferences used and supporting logging during the export process which is to be stored after each export
 *
 */
public class ScheduleExportSummary implements Serializable {

    private ZonedDateTime exportStartTime;
    private final ScheduleExportRequest scheduleExportRequest;
    private LogContext logContext;
    private String integrationProfileFormatId;

    public ScheduleExportSummary(ScheduleExportRequest scheduleExportRequest) {
        this.scheduleExportRequest = scheduleExportRequest;
        exportStartTime = ZonedDateTime.now(ZoneId.of("UTC"));
    }

    public ZonedDateTime getExportStartTime() {
        return exportStartTime;
    }

    public void setExportStartTime(ZonedDateTime exportStartTime) {
        this.exportStartTime = exportStartTime;
    }

    public ScheduleExportRequest getScheduleExportRequest() {
        return scheduleExportRequest;
    }

    public LogContext getLogContext() {
        return logContext;
    }

    public void setLogContext(LogContext logContext) {
        this.logContext = logContext;
    }

    public String getIntegrationProfileFormatId() {
        return integrationProfileFormatId;
    }

    public void setIntegrationProfileFormatId(String integrationProfileFormatId) {
        this.integrationProfileFormatId = integrationProfileFormatId;
    }

    @Override
    public String toString() {
        return "ScheduleExportSummary{" +
                "exportStartTime=" + exportStartTime +
                ", scheduleExportRequest=" + scheduleExportRequest +
                ", logContext=" + logContext +
                '}';
    }
}
