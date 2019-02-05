package com.inttra.mercury.cam.bookingnotice.service.exception;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeUtil;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.model.Carrier;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.FirstMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.LastMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.Party;
import com.inttra.mercury.cam.bookingnotice.model.PartyType;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.customer.model.CustomerUnit;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toList;

@Singleton
public class BookingNoticeExceptionEntryMapper {
    private final ViewRecovery viewRecovery;
    private final BookingNoticeEventsExceptionViewFactory exceptionViewFactory;

    @Inject
    BookingNoticeExceptionEntryMapper(
            ViewRecovery viewRecovery,
            BookingNoticeEventsExceptionViewFactory exceptionViewFactory) {
        this.viewRecovery = viewRecovery;
        this.exceptionViewFactory = exceptionViewFactory;
    }

    public BookingNoticeExceptionEntry map(BookingNotice bookingNotice) {
        BookingNoticeExceptionEntry bookingNoticeExceptionEntry = mapFromAttributes(bookingNotice);
        updateFromEvents(bookingNoticeExceptionEntry, bookingNotice);
        return bookingNoticeExceptionEntry;
    }

    private void updateFromEvents(BookingNoticeExceptionEntry bookingNoticeExceptionEntry, BookingNotice bookingNotice) {
        viewRecovery.recover(bookingNotice, () -> exceptionViewFactory.create(bookingNoticeExceptionEntry));
    }

    private BookingNoticeExceptionEntry mapFromAttributes(BookingNotice bookingNotice) {
        return BookingNoticeExceptionEntry.builder()
                .uniqueId(bookingNotice.getUniqueId())
                .contractNumber(bookingNotice.getContractNumber())
                .lastProcessed(mapOrNull(bookingNotice.getAudit(), Audit::getLastModifiedDateUtc))
                .freightForwarderReferenceNumber(bookingNotice.getFreightForwarderReference())
                .received(bookingNotice.getSubmittedDateUtc())
                .sailDate(mapOrNull(bookingNotice.getFirstMainCarriage(), FirstMainCarriage::getEstimatedDepartureDateTimeUTC))
                .carrier(CarrierDto.builder().scac(mapOrNull(bookingNotice.getCarrier(), Carrier::getScac)).build())
                .customer(CustomerUnit.builder().alias(customerAliasOrNull(bookingNotice)).build())
                .portOfDischarge(Seaport.builder().unlocCode(mapOrNull(bookingNotice.getLastMainCarriage(), LastMainCarriage::getPortOfDischargeUNLoc)).build())
                .portOfLoad(Seaport.builder().unlocCode(mapOrNull(bookingNotice.getFirstMainCarriage(), FirstMainCarriage::getPortOfLoadUNLoc)).build())
                .errors(emptyList())
                .history(new ArrayList<>(singletonList(BookingNoticeHistory.builder()
                        .received(bookingNotice.getSubmittedDateUtc())
                        .status(BookingState.REQUEST)
                        .containers(containersOrEmpty(bookingNotice.getContainers()))
                        .build())))
                .build();
    }

    private List<ContainerDto> containersOrEmpty(List<Container> containers) {
        if (containers == null) {
            return emptyList();
        }
        return containers.stream()
                .map(container ->
                        ContainerDto.builder()
                                .containerCode(container.getContainerISOCode())
                                .quantity(container.getCount())
                                .build())
                .collect(toList());
    }

    private String customerAliasOrNull(BookingNotice bookingNotice) {
        return BookingNoticeUtil.getParty(bookingNotice, PartyType.Shipper)
                .map(Party::getPartnerAlias).orElse(null);
    }

    private <T, R> R mapOrNull(T object, Function<T, R> mapper) {
        return Optional.ofNullable(object).map(mapper).orElse(null);
    }
}