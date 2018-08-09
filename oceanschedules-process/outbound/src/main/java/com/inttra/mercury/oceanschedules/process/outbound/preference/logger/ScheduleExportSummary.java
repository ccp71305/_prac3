package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * Summary of the preferences used and supporting logging during the export process which is to be stored after each export
 *
 */
public class ScheduleExportSummary implements Serializable {

    protected final ZonedDateTime exportStartTime;
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;

    public ScheduleExportSummary(ScheduleExportRequest scheduleExportRequest) {
        this.scheduleExportRequest = scheduleExportRequest;
        this.logContext = new LogContext();
        exportStartTime = ZonedDateTime.now();
    }

    public ZonedDateTime getExportStartTime() {
        return exportStartTime;
    }

    public ScheduleExportRequest getScheduleExportRequest() {
        return scheduleExportRequest;
    }

    public LogContext getLogContext() {
        return logContext;
    }


    @Override
    public String toString() {
        return "ScheduleExportSummary{" +
                "exportStartTime=" + exportStartTime +
                ", scheduleExportRequest=" + scheduleExportRequest +
                ", messageLog=" + messageLog +
                '}';
    }
}
