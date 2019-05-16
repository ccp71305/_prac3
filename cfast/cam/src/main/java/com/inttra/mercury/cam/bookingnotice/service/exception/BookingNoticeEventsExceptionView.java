package com.inttra.mercury.cam.bookingnotice.service.exception;

import com.google.common.collect.Streams;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import org.apache.commons.lang3.tuple.ImmutablePair;

import java.util.List;
import java.util.function.Consumer;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;

final class BookingNoticeEventsExceptionView implements BookingEventHandler {
    private final CachingContainerTypeService cachingContainerTypeService;
    private final BookingNoticeExceptionEntry exceptionEntry;

    BookingNoticeEventsExceptionView(
            CachingContainerTypeService cachingContainerTypeService,
            BookingNoticeExceptionEntry exceptionEntry) {
        this.cachingContainerTypeService = cachingContainerTypeService;
        this.exceptionEntry = exceptionEntry;
    }

    @Override
    public void onRequestAccepted(BookingEvent.RequestAccepted requestAccepted) {
        setIfNotNull(exceptionEntry::setCustomer, requestAccepted.getConsignor());

        setIfNotNull(obj -> exceptionEntry.getCarrier().setId(obj), requestAccepted.getCarrierId());
        setIfNotNull(obj -> exceptionEntry.getCarrier().setName(obj), requestAccepted.getCarrierName());

        setIfNotNull(exceptionEntry::setPortOfLoad, requestAccepted.getPortOfLoad());
        setIfNotNull(exceptionEntry::setPortOfDischarge, requestAccepted.getPortOfDischarge());

        exceptionEntry.getHistory().get(0)
                .setContainers(zipToContainerDtos(requestAccepted.getContainerTeus(), requestAccepted.getContainers()));
    }

    @Override
    public void onRequestRejected(BookingEvent.RequestRejected requestRejected) {
        setIfNotNull(exceptionEntry::setCustomer, requestRejected.getConsignor());

        setIfNotNull(obj -> exceptionEntry.getCarrier().setId(obj), requestRejected.getCarrierId());
        setIfNotNull(obj -> exceptionEntry.getCarrier().setName(obj), requestRejected.getCarrierName());

        setIfNotNull(exceptionEntry::setPortOfLoad, requestRejected.getPortOfLoad());
        setIfNotNull(exceptionEntry::setPortOfDischarge, requestRejected.getPortOfDischarge());

        setIfNotNull(exceptionEntry::setErrors, requestRejected.getReasons());

        exceptionEntry.getHistory().get(0)
                .setContainers(zipToContainerDtos(requestRejected.getContainerTeus(), requestRejected.getContainers()));
    }

    @Override
    public void onInttraConfirmed(BookingEvent.InttraConfirmed confirmed) {
        exceptionEntry.getHistory().add(
                BookingNoticeHistory.builder()
                        .status(BookingState.CONFIRM)
                        .received(confirmed.getCreated())
                        .containers(zipToContainerDtos(confirmed.getContainerTeus(), confirmed.getContainers()))
                        .build()
        );
    }

    @Override
    public void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
        List<ContainerDto> containerDtos = zipToContainerDtos(amendConfirmed.getContainerTeus(), amendConfirmed.getContainers());
        exceptionEntry.getHistory().addAll(asList(
                BookingNoticeHistory.builder()
                        .status(BookingState.AMEND)
                        .received(amendConfirmed.getCreated())
                        .containers(containerDtos)
                        .build(),
                BookingNoticeHistory.builder()
                        .status(BookingState.CONFIRM)
                        .received(amendConfirmed.getCreated())
                        .containers(containerDtos)
                        .build()
        ));
    }

    private List<ContainerDto> zipToContainerDtos(List<Integer> containerTeus, List<Container> containers) {
        if (containerTeus == null || containers == null) {
            return emptyList();
        }
        return Streams.zip(containerTeus.stream(), containers.stream(), ImmutablePair::new)
                .map(pair -> ContainerDto.builder()
                        .teuQuantity(pair.getKey())
                        .quantity(pair.getValue().getCount())
                        .containerCode(pair.getValue().getContainerISOCode())
                        .containerDescription(containerDescriptionOrNull(pair.getValue().getContainerISOCode()))
                        .build())
                .collect(toList());
    }

    private String containerDescriptionOrNull(String containerCode) {
        return cachingContainerTypeService.getContainerType(containerCode)
                .map(ContainerType::getShortDescription).orElse(null);
    }

    private <T> void setIfNotNull(Consumer<T> setter, T objectToSet) {
        if (objectToSet != null) {
            setter.accept(objectToSet);
        }
    }
}