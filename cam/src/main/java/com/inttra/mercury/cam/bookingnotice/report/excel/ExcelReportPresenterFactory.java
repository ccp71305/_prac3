package com.inttra.mercury.cam.bookingnotice.report.excel;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.report.DailyReportPresenter;
import com.inttra.mercury.cam.bookingnotice.report.ReportPresenterFactory;

@Singleton
public class ExcelReportPresenterFactory implements ReportPresenterFactory {
    @Override
    public DailyReportPresenter createDailyReportPresenter() {
        return new ExcelDailyReportPresenter();
    }
}
