package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.reports.Test;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.BookingDetailReport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.NotImplementedException;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REPORT_BK_DETAIL;

@Slf4j
public class ReportRequestMapper {

    public static Report getReport(String reportShortName) {

        switch (reportShortName) {
            case REPORT_BK_DETAIL:
                return new BookingDetailReport();

            default:
                throw new NotImplementedException("Report not yet Implemented: " + reportShortName);
        }
    }
}
