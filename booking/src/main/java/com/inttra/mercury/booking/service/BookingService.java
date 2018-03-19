package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.resources.BookingView;
import com.inttra.mercury.booking.validation.ValidationContext;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;


@Singleton
@Slf4j
public class BookingService {

    private BookingDetailDao bookingDetailDao;
    private BookingLocator bookingLocator;
    private BookingEventRelay relay;
    private ValidationService validationService;
    private OutboundService outboundService;

    @Inject
    public BookingService(
            BookingDetailDao bookingDetailDao,
            BookingLocator bookingLocator,
            BookingEventRelay relay,
            ValidationService validationService,
            OutboundService outboundService) {
        this.bookingDetailDao = bookingDetailDao;
        this.bookingLocator = bookingLocator;
        this.relay = relay;
        this.validationService = validationService;
        this.outboundService = outboundService;
    }

    /**
     * Compute a 400 day expiry date from the given instant.
     */
    public static final Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(400);
        return Date.from(expiresOn.toInstant());
    }

    /**
     * Generate a new booking ID as a 32 character hex string without dashes.
     */
    public static final String calcBookingId() {
        return UUID.randomUUID().toString().replaceAll("\\-", "");
    }
    
    /**
     * Calculate the default channel for a given actor. Assumes users are coming in
     * through the web, clients through EDI.
     */
    public static final Channel calcDefaultChannel(InttraPrincipal actor) {
    	return actor instanceof User ? Channel.WEB : Channel.EDI; // XXX how to handle desktop?
    }

    Audit newAudit(InttraPrincipal actor, OffsetDateTime now) {
        Audit a = new Audit();
        a.setCreatedBy(actor.getName());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedBy(actor.getName());
        a.setLastModifiedDateUtc(now.toLocalDate());
        return a;
    }

    public BookingView getBooking(InttraPrincipal actor, String inttraReference) throws Exception {
        Booking booking = bookingLocator.findByBookingId(inttraReference);
        if (booking != null) {
            return new BookingView(booking, bookingDetailDao.findByBookingId(inttraReference));
        } else {
            return null;
        }
    }

    BookingDetail newBookingDetail(
            Contract contract,
            ValidationContext context,
            BookingState to,
            String bookingId,
            Date expiresOn,
            Audit a,
            Channel channel)
            throws Exception {

    	if (channel == null) {
    		throw new IllegalArgumentException("Must specify channel when adding booking detail");
    	}

        BookingDetail detail = new BookingDetail(bookingId, contract, expiresOn);

        detail.setAudit(a);
        detail.setState(to);
        detail.setChannel(channel);

        detail.setCarrierId(context.getCarrier().getPartyId());
        detail.setCarrierName(context.getCarrier().getPartyName());
        detail.setBookerId(context.getBooker() == null ? null : context.getBooker().getPartyId());
        detail.setBookerName(context.getBooker() == null ? null : context.getBooker().getPartyName());
        detail.setCarrierReferenceNumber(contract.getCarrierReferenceNumber());
        detail.setShipmentId(contract.getShipmentId());

        if (contract.getShipperId() != null) {
            detail.setShipperId(context.getShipper().getPartyId());
            detail.setShipperName(context.getShipper().getPartyName());
        }

        if (contract.getForwarderId() != null) {
            detail.setForwarderId(context.getForwarder().getPartyId());
            detail.setForwarderName(context.getForwarder().getPartyName());
        }
        
        if (context.getConsignee() != null) {
        	detail.setConsigneeName(context.getConsignee().getPartyName());
        	detail.setConsigneeId(context.getConsignee().getPartyId());
        }

        if (context.getContractParty() != null) {
        	detail.setContractPartyName(context.getContractParty().getPartyName());
        	detail.setContractPartyId(context.getContractParty().getPartyId());
        }

        bookingDetailDao.save(detail);

        return detail;
    }

    BookingResult create(Contract contract, ValidationContext context, BookingState to, Channel channel)
            throws Exception {
    	
    	log.debug("Creating booking in state {}", to);
        
    	OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(context.getActor(), now);

        BookingDetail detail =
                newBookingDetail(contract, context, to, calcBookingId(), calcExpiresOn(now), a, channel);

        Booking booking = new Booking(detail);

        relay.bookingWasCreated(booking);

        log.info("Created new booking {} in state {}", booking.getBookingId(), to);

        return new BookingResult(booking, detail);
    }

    BookingResult update(Contract contract, ValidationContext context, BookingState to, Channel channel)
            throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(context.getActor(), now);

        Booking booking = context.getBooking();

        BookingDetail detail =
                newBookingDetail(contract, context, to, booking.getBookingId(), booking.getExpiresOn(), a, channel);
        booking.addDetail(detail);

        relay.bookingWasUpdated(booking);

        log.info("Applied action {} to booking {}, current state is {}", contract.getBookingStateValue(),
                booking.getBookingId(), booking.calcState());

        return new BookingResult(booking, booking.getDetails());
    }

    BookingResult ignore(BookingState state, Booking booking) {
        if (booking != null) {
            log.info("Ignoring action {} on booking {} in state {}", state, booking.getBookingId(), booking.calcState());
            return new BookingResult();
        } else {
            log.info("Ignoring action {} on non-existent booking", state);
            return new BookingResult();
        }
    }

    public BookingResult confirm(InttraPrincipal actor, ConfirmPendingMessage contract) throws Exception {
    	return confirm(actor, contract, calcDefaultChannel(actor));
    }
    
    public BookingResult confirm(InttraPrincipal actor, ConfirmPendingMessage contract, Channel channel)
            throws Exception {

        final ValidationContext context = validationService.validate(actor, contract, channel);
        if (context.hasValidationError()) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get(), channel);
        } else {
            return create(contract, context, BookingState.CONFIRM, channel); 
        }
    }

    public BookingResult pending(InttraPrincipal actor, ConfirmPendingMessage contract)
            throws Exception {
    	return pending(actor, contract, calcDefaultChannel(actor));
    }
    
    public BookingResult pending(InttraPrincipal actor, ConfirmPendingMessage contract, Channel channel)
            throws Exception {

        final ValidationContext context = validationService.validate(actor, contract, channel);
        if (context.hasValidationError()) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get(), channel);
        } else {
            return ignore(BookingState.PENDING, booking);
        }
    }

    public BookingResult decline(InttraPrincipal actor, DeclineMessage contract)
            throws Exception {
       	return decline(actor, contract, calcDefaultChannel(actor));
    }
            
    public BookingResult decline(InttraPrincipal actor, DeclineMessage contract, Channel channel)
            throws Exception {

        final ValidationContext context = validationService.validate(actor, contract, channel);
        if (context.hasValidationError()) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            BookingState state = booking.calcState();
            if (state == BookingState.DECLINE
                    || state == BookingState.CANCEL
                    || state == BookingState.REPLACE) {
                return ignore(BookingState.DECLINE, booking);
            } else {
                Optional<BookingState> to =
                        BookingState.calcTransition(state, PartyRole.Carrier, contract.getBookingStateValue());
                return update(contract, context, to.get(), channel);
            }
        } else {
            return ignore(BookingState.DECLINE, booking);
        }
    }
    
    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract)
            throws Exception {
    	return amend(actor, contract, calcDefaultChannel(actor));
    }

    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract, Channel channel)
            throws Exception {
        ValidationContext context = validationService.validate(actor, contract, channel);

        if (context.hasValidationError()) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        Optional<BookingState> to =
                BookingState.calcTransition(
                        booking.calcState(), PartyRole.Carrier_CounterParty, contract.getBookingStateValue());
        BookingResult bookingResult = update(contract, context, to.get(), channel);
        initiateOutbound(contract,context,bookingResult);
        return bookingResult;
    }
    
    public BookingResult cancel(InttraPrincipal actor, CancelMessage contract)
            throws Exception {
    	return cancel(actor, contract, calcDefaultChannel(actor));
    }

    public BookingResult cancel(InttraPrincipal actor, CancelMessage contract, Channel channel)
            throws Exception {
        ValidationContext context = validationService.validate(actor, contract, channel);

        if (context.hasValidationError()) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        BookingState state = booking.calcState();
        Optional<BookingState> to =
                BookingState.calcTransition(state, PartyRole.Carrier_CounterParty, contract.getBookingStateValue());

        if (state == BookingState.CANCEL
                || state == BookingState.DECLINE
                || state == BookingState.REPLACE) {
            return ignore(BookingState.CANCEL, booking);
        } else {
            BookingResult bookingResult = update(contract, context, to.get(), channel);
            initiateOutbound(contract,context,bookingResult);
            return bookingResult;
        }
    }
    
    public BookingResult replace(InttraPrincipal actor, ConfirmPendingMessage contract)
            throws Exception {
    	return replace(actor, contract, calcDefaultChannel(actor));
    }

    public BookingResult replace(InttraPrincipal actor, ConfirmPendingMessage contract, Channel channel)
            throws Exception {

        final ValidationContext context = validationService.validate(actor, contract, channel);
        if (context.hasValidationError()) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get(), channel);
        } else {
            return ignore(BookingState.REPLACE, booking);
        }
    }
    
    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract) throws Exception {
    	return request(actor, contract, calcDefaultChannel(actor));
    }
    
    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract, Channel channel)
            throws Exception {
        final ValidationContext context = validationService.validate(actor, contract, channel);

        if (context.hasValidationError()) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }
        BookingResult bookingResult =  create(contract, context, BookingState.REQUEST, channel);
        initiateOutbound(contract, context,bookingResult);
        return bookingResult;
    }

    private void initiateOutbound(Contract contract, ValidationContext context,BookingResult bookingResult){
        try {
            if(bookingResult.getDisposition() == BookingDisposition.APPLIED || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
                outboundService.processBookingOutbound(contract, getEnrichedAttributes(context,bookingResult));
            }
        }
        catch (Exception ex){
            log.error(ex.getMessage());
        }
    }

    private EnrichedAttributes getEnrichedAttributes(ValidationContext context,BookingResult bookingResult){
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.setTransactionLocationInfoList(context.getTransactionLocationAddInfoList().stream().collect(Collectors.toList()));
        enrichedAttributes.setTransactionPartyList(context.getResolvedParties().entrySet().stream().map(entry -> entry.getValue()).collect(Collectors.toList()));
        enrichedAttributes.setInttraReference(bookingResult.getBooking().getBookingId());
        return enrichedAttributes;
    }

    BookingDetailDao getBookingDetailDao() {
        return bookingDetailDao;
    }

    BookingLocator getBookingLocator() {
        return bookingLocator;
    }

}
