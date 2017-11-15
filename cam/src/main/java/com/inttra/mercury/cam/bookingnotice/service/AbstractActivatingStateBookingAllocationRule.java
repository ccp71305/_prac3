package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.redshift.model.BookingState;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType.External;
import static com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType.INTTRA;
import static com.inttra.mercury.cam.redshift.model.BookingState.CONFIRM;
import static com.inttra.mercury.cam.redshift.model.BookingState.REQUEST;

public abstract class AbstractActivatingStateBookingAllocationRule implements BookingAllocationRule {
    protected ContainerTypeService containerTypeService;

    @Inject
    public AbstractActivatingStateBookingAllocationRule(ContainerTypeService containerTypeService) {
        this.containerTypeService = containerTypeService;
    }

    protected double calculateTotalTEU(List<Container> containers) {
        double total = 0;
        for (Container container : containers) {
            Optional<ContainerType> containerType = containerTypeService.getContainerType(container.getContainerISOCode());
            if (containerType.isPresent()) {
                total = total + container.getCount() * containerType.get().getTeu();
            } else {
                throw new RuntimeException("Container Type Not in List");
            }
        }
        return total;
    }

    protected boolean isExternalSource(BookingNotice bookingNotice) {
        return External == BookingNoticeSourceType.valueOf(bookingNotice.getSource());
    }

    protected boolean isRequest(BookingNotice bookingNotice) {
        return REQUEST == BookingState.getByCode(bookingNotice.getState());
    }

    protected boolean isConfirm(BookingNotice bookingNotice) {
        return CONFIRM == BookingState.getByCode(bookingNotice.getState());
    }

    protected boolean isINTTRASource(BookingNotice bookingNotice) {
        return INTTRA == BookingNoticeSourceType.valueOf(bookingNotice.getSource());
    }
}
