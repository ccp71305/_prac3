package com.inttra.mercury.cam.bookingnotice.report;

import java.io.InputStream;
import java.util.List;

public interface ReportPresenter {
    InputStream createReport(List<ReportItem> reportItems);
}
