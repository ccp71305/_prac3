package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.WorkflowSummary;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

public class WorkflowSummaryComparator implements Comparator<WorkflowSummary> {

    @Override
    public int compare(WorkflowSummary workflowSummary1, WorkflowSummary workflowSummary2) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
        if (workflowSummary1.getStartTimestamp() == null || workflowSummary2.getStartTimestamp() == null) {
            return 0;
        }
        LocalDateTime dateTime1 = LocalDateTime.parse(workflowSummary1.getStartTimestamp(), formatter);
        LocalDateTime dateTime2 = LocalDateTime.parse(workflowSummary2.getStartTimestamp(), formatter);
        return dateTime1.compareTo(dateTime2);
    }
}
