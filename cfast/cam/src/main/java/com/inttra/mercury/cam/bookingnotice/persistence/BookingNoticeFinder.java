package com.inttra.mercury.cam.bookingnotice.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import static java.util.stream.Collectors.toList;

public class BookingNoticeFinder {
    private final BookingNoticeService bookingNoticeService;
    private final ViewRecovery viewRecovery;

    @Inject
    public BookingNoticeFinder(BookingNoticeService bookingNoticeService,
                               ViewRecovery viewRecovery) {
        this.bookingNoticeService = bookingNoticeService;
        this.viewRecovery = viewRecovery;
    }

    public List<BookingNotice> findRelatedBookingNotices(TenantContext tenantContext, BookingNotice bookingNotice) {
        final Set<BookingNotice> relatedBookingNotices =
                findRelatedBookingNotices(tenantContext,
                        new HashSet<>(Collections.singletonList(bookingNotice)),
                        EnumSet.allOf(IdentifierType.class));

        return filterOutInvalidBookingNotices(new ArrayList<>(relatedBookingNotices));
    }

    public Optional<BookingNotice> findRelatedBookingNoticeRequest(TenantContext tenantContext, BookingNotice bookingNotice) {
        return findRelatedBookingNotices(tenantContext, bookingNotice).stream()
                .filter(BookingState::isRequest)
                .filter(BookingState::isExternalSource)
                .findFirst();
    }

    private Set<BookingNotice> findRelatedBookingNotices(TenantContext tenantContext,
                                                         Set<BookingNotice> relatedBookingNotices,
                                                         EnumSet<IdentifierType> identifiersToSearchBy) {
        if (identifiersToSearchBy.contains(IdentifierType.FREIGHT_FORWARDER_REF)) {
            final Optional<String> freightForwarderReference =
                    getIdentifierFrom(relatedBookingNotices, BookingNotice::getFreightForwarderReference);
            if (freightForwarderReference.isPresent()) {
                final List<BookingNotice> bookingNoticesByFreightForwarderReference =
                        bookingNoticeService.findByFreightForwarderRef(tenantContext, freightForwarderReference.get());
                relatedBookingNotices.addAll(filterOutInvalidBookingNotices(bookingNoticesByFreightForwarderReference));
                identifiersToSearchBy.remove(IdentifierType.FREIGHT_FORWARDER_REF);
                return findRelatedBookingNotices(tenantContext, relatedBookingNotices, identifiersToSearchBy);
            }
        }

        if (identifiersToSearchBy.contains(IdentifierType.INTTRA_REF)) {
            final Optional<String> inttraReference =
                    getIdentifierFrom(relatedBookingNotices, BookingNotice::getInttraReference);
            if (inttraReference.isPresent()) {
                final List<BookingNotice> bookingNoticesByInttraReference =
                        bookingNoticeService.findByINTTRARef(tenantContext, inttraReference.get());
                relatedBookingNotices.addAll(filterOutInvalidBookingNotices(bookingNoticesByInttraReference));
                identifiersToSearchBy.remove(IdentifierType.INTTRA_REF);
                return findRelatedBookingNotices(tenantContext, relatedBookingNotices, identifiersToSearchBy);
            }
        }

        if (identifiersToSearchBy.contains(IdentifierType.CARRIER_BOOKING_NUMBER)) {
            final Optional<String> carrierBookingNumber =
                    getIdentifierFrom(relatedBookingNotices, BookingNotice::getCarrierBookingNumber);
            if (carrierBookingNumber.isPresent()) {
                final List<BookingNotice> bookingNoticesByCarrierBookingNumber =
                        bookingNoticeService.findByCarrierBookingNumber(tenantContext, carrierBookingNumber.get());
                relatedBookingNotices.addAll(filterOutInvalidBookingNotices(bookingNoticesByCarrierBookingNumber));
                identifiersToSearchBy.remove(IdentifierType.CARRIER_BOOKING_NUMBER);
                return findRelatedBookingNotices(tenantContext, relatedBookingNotices, identifiersToSearchBy);
            }
        }

        return relatedBookingNotices;
    }

    private List<BookingNotice> filterOutInvalidBookingNotices(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(bookingNotice -> viewRecovery.recover(bookingNotice, BookingNoticeView::new).isValid())
                .collect(toList());
    }

    private Optional<String> getIdentifierFrom(Set<BookingNotice> bookingNotices,
                                               Function<BookingNotice, String> identifierGetter) {
        return bookingNotices.stream()
                .filter(bookingNotice -> identifierGetter.apply(bookingNotice) != null)
                .findFirst().map(identifierGetter);
    }

    private enum IdentifierType {
        FREIGHT_FORWARDER_REF,
        INTTRA_REF,
        CARRIER_BOOKING_NUMBER
    }
}
