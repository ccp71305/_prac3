package com.inttra.mercury.cam.bookingnotice.report;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.mappers.ContainerToRichContainerMapper;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.RichContainer;
import com.inttra.mercury.cam.bookingnotice.service.ContainerCalculator;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class ReportItem implements BookingEventHandler {
    enum ReportRecordType {
        RECONCILED,
        EXCEPTION
    }

    private ReportRecordType reportRecordType = ReportRecordType.EXCEPTION;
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

    ReportItem(BookingNotice bookingNotice) {
        freightForwarderRef = bookingNotice.getFreightForwarderReference();
        sailYearAndWeek = new YearAndWeek(bookingNotice.getCreatedDateTimeUTC());
        sailDateUtc = bookingNotice.getCreatedDateTimeUTC();
        received = bookingNotice.getSubmittedDateUtc();
        status = bookingNotice.getState();
        if (bookingNotice.getCarrier() != null) {
            carrierScac = bookingNotice.getCarrier().getScac();
        }
        contractNumber = bookingNotice.getContractNumber();
    }

    @Override
    public void onRequestAccepted(BookingEvent.RequestAccepted requestAccepted) {
        carrierId = requestAccepted.getCarrierId();
        carrierName = requestAccepted.getCarrierName();
        portOfLoad = requestAccepted.getPortOfLoad();
        portOfDischarge = requestAccepted.getPortOfDischarge();
        consignee = requestAccepted.getConsignee();
        consignor = requestAccepted.getConsignor();
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        reportRecordType = ReportRecordType.RECONCILED;
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        reportRecordType = ReportRecordType.RECONCILED;
    }

    public void withContainers(List<Container> containers,
                               ContainerToRichContainerMapper containerToRichContainerMapper,
                               ContainerCalculator containerCalculator) {
        totalTeu = containerCalculator.getTotalTeuQuantity(containers);
        containerList = containers.stream()
                .map(containerToRichContainerMapper::toRich)
                .collect(Collectors.toList());
    }
}
