package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionParty;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionReference;

import java.util.List;

public abstract class BookingDetailDao {

    public abstract List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList);

    public abstract List<BookingDetail> getBookingDetails(RequestParameters requestParameters, List<LocationCode> locationCodeList, int revisionBatchSize);

    protected abstract List<TransactionParty> getTransactionParties(BookingDetail bookingDetail);

    protected abstract List<TransactionReference> getTransactionReferences(BookingDetail bookingDetail);

    protected abstract void prepAdditionalInfo(BookingDetail bookingDetail);

    protected  abstract void prepBookingDetails(List<BookingDetail> bookingDetailList);

    protected void setInTransitValue(BookingDetail bookingDetail) {
        bookingDetail.setInTransit(!Strings.isNullOrEmpty(bookingDetail.getLastReportedEvent()) ? "YES" : "NO");
    }

}
