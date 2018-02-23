package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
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

import java.time.Clock;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.math.BigInteger;
import java.net.InetAddress;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.Optional;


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
     * Generate a new booking ID as a 25 character hex string as "16282-161441519-358590514".
     */
    public static final String calcBookingId() throws Exception {
        return getInstanceName() + "-"
                + getUniqueID().substring(0, 9) + "-"
                + getUniqueID().substring(9, 18);
    }

    Audit newAudit(InttraPrincipal actor) {
        Audit a = new Audit();
        a.setCreatedById(actor.getId());
        a.setCreatedByType(actor.getPrincipalType());
        a.setCreatedBy(actor.getName());
        a.setCreatedByChannel(actor.getChannel());
        a.setCreatedDateUtc(OffsetDateTime.now(Clock.systemUTC()));
        return a;
    }

    public BookingView getBooking(InttraPrincipal actor, String inttraReference) {
        Booking booking = bookingLocator.findByBookingId(inttraReference);
        if (booking != null) {
            return new BookingView(booking, bookingDetailDao.findByBookingId(inttraReference));
        } else {
            return null;
        }
    }

    BookingDetail newBookingDetail(Contract contract, ValidationContext context, BookingState to, String bookingId,
                                   Date expiresOn, Audit a, Channel channel) {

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
        if (!(to.equals(BookingState.CONFIRM) || to.equals(BookingState.PENDING))) {
            detail.setShipmentId(contract.getShipmentId());
        }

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

    BookingResult create(Contract contract, ValidationContext context, BookingState to, Channel channel) {
    	
    	log.debug("Creating booking in state {}", to);
        Audit a = newAudit(context.getActor());
        BookingDetail detail = newBookingDetail(contract, context, to, calcBookingId(), calcExpiresOn(a.getCreatedDateUtc()), a, channel);
        Booking booking = new Booking(detail);
        relay.bookingWasCreated(booking, context);
        log.info("Created new booking {} in state {}", booking.getBookingId(), to);

        return new BookingResult(booking, detail);
    }

    BookingResult update(Contract contract, ValidationContext context, BookingState to, Channel channel) {

        Audit a = newAudit(context.getActor());
        Booking booking = context.getBooking();
        BookingDetail detail =
                newBookingDetail(contract, context, to, booking.getBookingId(), booking.getExpiresOn(), a, channel);
        booking.addDetail(detail);
        relay.bookingWasUpdated(booking, context);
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
    
    public BookingResult confirm(InttraPrincipal actor, ConfirmPendingMessage contract, Channel channel) {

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
    
    public BookingResult pending(InttraPrincipal actor, ConfirmPendingMessage contract, Channel channel) {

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
            
    public BookingResult decline(InttraPrincipal actor, DeclineMessage contract, Channel channel) {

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

    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract, Channel channel) {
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

    public BookingResult cancel(InttraPrincipal actor, CancelMessage contract, Channel channel) {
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

    public BookingResult cancelByInttraReference(InttraPrincipal actor, CancelMessage cancelMessage, Channel channel) {
       final Booking booking = bookingLocator.getBooking(cancelMessage.getInttraReference());
       return  cancel(actor,validationService.requestToCancel(cancelMessage,booking),channel);
    }

    public BookingResult replace(InttraPrincipal actor, ConfirmPendingMessage contract, Channel channel) {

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
    
    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract, Channel channel) {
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

    // get a unique string comprising only integers by combining pid and timestamp.18 chars
    private static String getUniqueID() throws Exception {
        return getPID()+getEpochTime();
    }

    //Get instance name of AWS Container where API is running - hash it to 10 digit integer.
    //Substring to krrp only 5 characters
    private static String getInstanceName() throws Exception {
        String instanceName = InetAddress.getLocalHost().getHostName();
        instanceName =  String.format("%010d",new BigInteger(instanceName.getBytes())).substring(0,5);
        return instanceName;
    }

    // get process id of current thread as 5 chars
    private static String getPID() throws Exception {
        java.lang.management.RuntimeMXBean runtime =
                java.lang.management.ManagementFactory.getRuntimeMXBean();
        java.lang.reflect.Field jvm = runtime.getClass().getDeclaredField("jvm");
        jvm.setAccessible(true);
        sun.management.VMManagement mgmt =
                (sun.management.VMManagement) jvm.get(runtime);
        java.lang.reflect.Method pid_method =
                mgmt.getClass().getDeclaredMethod("getProcessId");
        pid_method.setAccessible(true);
        return String.format("%05d",(Integer) pid_method.invoke(mgmt));
    }

    // get epoch time in milli sec as 13 chars
    private static String getEpochTime() throws Exception {
        Long ts = Instant.now().toEpochMilli();
        return ts.toString();
    }

}
