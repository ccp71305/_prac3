package com.inttra.mercury.txtracking.service;

        import com.inttra.mercury.txtracking.model.WorkflowSummary;

        import java.time.LocalDateTime;
        import java.time.format.DateTimeFormatter;
        import java.util.Comparator;

public class WorkflowSummaryComparator implements Comparator {

    @Override
    public int compare(Object object1, Object object2) {
        WorkflowSummary workflowSummary1 = (WorkflowSummary)object1;
        WorkflowSummary workflowSummary2 = (WorkflowSummary)object2;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
        LocalDateTime dateTime1 = LocalDateTime.parse(workflowSummary1.getStartTimestamp(), formatter);
        LocalDateTime dateTime2 = LocalDateTime.parse(workflowSummary2.getStartTimestamp(), formatter);
        return dateTime1.compareTo(dateTime2);

    }
}
