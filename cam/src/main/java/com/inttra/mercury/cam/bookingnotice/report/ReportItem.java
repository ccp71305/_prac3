package com.inttra.mercury.cam.bookingnotice.report;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.RichContainer;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReportItem implements BookingEventHandler {
    enum ReportRecordType {
        RECONCILED,
        EXCEPTION
    }

    ReportItem(BookingNotice bookingNotice) {
        this.bookingNotice = bookingNotice;

        freightForwarderRef = bookingNotice.getFreightForwarderReference();
        sailYearAndWeek = new YearAndWeek(bookingNotice.getCreatedDateTimeUTC());
        sailDateUtc = bookingNotice.getCreatedDateTimeUTC();
        received = bookingNotice.getSubmittedDateUtc();
        status = bookingNotice.getState();
    }

    private final BookingNotice bookingNotice;

    private ReportRecordType reportRecordType = ReportRecordType.RECONCILED;

    private String status;

    private int carrierId;
    private String carrierName;
    private String carrierScac;
    private String contractNumber;
    private Seaport portOfLoad;
    private Seaport portOfDischarge;
    private LocalDateTime sailDateUtc;
    private YearAndWeek sailYearAndWeek;
    private int totalTeu;
    private List<RichContainer> containerList;
    private String freightForwarderRef;
    private CustomerUnit consignor;
    private CustomerUnit consignee;
    private LocalDateTime received;

    @Override
    public void onRequestAccepted(BookingEvent.RequestAccepted requestAccepted) {
        carrierId = requestAccepted.getCarrierId();
        carrierName = requestAccepted.getCarrierName();
        carrierScac = bookingNotice.getCarrier().getScac();
        contractNumber = bookingNotice.getContractNumber();
        portOfLoad = requestAccepted.getPortOfLoad();
        portOfDischarge = requestAccepted.getPortOfDischarge();
        consignee = requestAccepted.getConsignee();
        consignor = requestAccepted.getConsignor();
    }

    @Override
    public void onRequestRejected(BookingEvent.RequestRejected requestRejected) {
        reportRecordType = ReportRecordType.EXCEPTION;
    }

    @Override
    public void onNoSupplyMatched(BookingEvent.NoSupplyMatched noSupplyMatched) {
        reportRecordType = ReportRecordType.EXCEPTION;
    }
}
