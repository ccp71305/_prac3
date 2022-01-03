package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail;

import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;

import java.util.List;

public class BookingDetailReport extends Report {

    private BookingDetailDao bookingDetailDao;

    @Override
    protected void preExecute() {
        this.bookingDetailDao = this.injector.getInstance(BookingDetailDao.class);
    }

    @Override
    protected void execute() {

        List<Long> filterBookingVersionList = bookingDetailDao.getFilteredBookingVersionIdList(this.requestParameters);

    }

    @Override
    protected void postExecute() {

    }
}
