package com.inttra.mercury.cam.bookingnotice.report;

import java.io.InputStream;
import java.util.List;

public interface DailyReportPresenter {
    InputStream createReport(List<ReportItem> reconciledItems, List<ReportItem> exceptionItems);
}
