package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
import com.inttra.mercury.cam.redshift.model.BookingState;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType.External;
import static com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType.INTTRA;
import static com.inttra.mercury.cam.redshift.model.BookingState.AMEND;
import static com.inttra.mercury.cam.redshift.model.BookingState.CONFIRM;
import static com.inttra.mercury.cam.redshift.model.BookingState.REQUEST;

public abstract class AbstractActivatingStateBookingProjectionRule implements BookingProjectionRule {
    protected ContainerTypeServiceClient containerTypeService;

    @Inject
    public AbstractActivatingStateBookingProjectionRule(ContainerTypeServiceClient containerTypeService) {
        this.containerTypeService = containerTypeService;
    }

    int calculateTotalTEU(List<Container> containers) {
        Container container = containers.get(0);
        Optional<ContainerType> containerType = containerTypeService.getContainerType(container.getContainerISOCode());

        if (containerType.isPresent()) {
            return TeuUtil.calculateRoundedUpTeu(containerType.get(), container.getCount());
        } else {
            throw new RuntimeException("unknown Container type.");
        }
    }

    boolean isExternalSource(BookingNotice bookingNotice) {
        return External == BookingNoticeSourceType.valueOf(bookingNotice.getSource());
    }

    boolean isRequest(BookingNotice bookingNotice) {
        return REQUEST == BookingState.getByCode(bookingNotice.getState());
    }

    boolean isConfirm(BookingNotice bookingNotice) {
        return CONFIRM == BookingState.getByCode(bookingNotice.getState());
    }

    boolean isAmend(BookingNotice bookingNotice) {
        return AMEND == BookingState.getByCode(bookingNotice.getState());
    }

    boolean isINTTRASource(BookingNotice bookingNotice) {
        return INTTRA == BookingNoticeSourceType.valueOf(bookingNotice.getSource());
    }
}
