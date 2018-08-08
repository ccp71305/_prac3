package com.inttra.mercury.oceanschedules.process.outbound.preference.logger;

import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang.StringUtils;

/**
 * Summary of the preferences used and supporting logging during the export process which is to be stored after each export
 *
 */
public class ScheduleExportSummary implements Serializable {

    protected final ZonedDateTime exportStartTime;
    private final ScheduleExportRequest scheduleExportRequest;
    private final List<String> messageLog;

    public ScheduleExportSummary(ScheduleExportRequest scheduleExportRequest) {
        this.scheduleExportRequest = scheduleExportRequest;
        this.messageLog = new ArrayList<>();
        exportStartTime = ZonedDateTime.now();
    }

    public ZonedDateTime getExportStartTime() {
        return exportStartTime;
    }

    public ScheduleExportRequest getScheduleExportRequest() {
        return scheduleExportRequest;
    }

    public List<String> getMessageLog() {
        return messageLog;
    }

    public void addMessage(String message) {
        if (!StringUtils.isBlank(message)) {
            messageLog.add(message);
        }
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
