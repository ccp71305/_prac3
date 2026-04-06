package com.inttra.mercury.booking.service;

import com.amazonaws.services.dynamodbv2.model.AmazonDynamoDBException;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SaveSpotRateRef;
import com.inttra.mercury.booking.carrierspotrates.service.CarrierSpotRatesService;
import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventGenerator;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.lambda.S3ArchiveHandler;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.ValueAddedServiceOffer;
import com.inttra.mercury.booking.model.Common.Artifacts.ValueAddedServiceOfferLog;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.MultiVersionAttributes;
import com.inttra.mercury.booking.outbound.model.NotificationCollector;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.service.RapidReservationService;
import com.inttra.mercury.booking.util.BackwardCompatibilityUtil;
import com.inttra.mercury.booking.util.BookingServiceUtil;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.util.CollectionSupport;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.validation.constraints.Size;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Singleton
@Slf4j
public class BookingService {

    private BookingDetailDao bookingDetailDao;
    private BookingLocator bookingLocator;
    private BookingEventRelay relay;
    private ValidationService validationService;
    private OutboundServiceImpl outboundService;
    private IdGenerator idGenerator;
    private EventLogger eventLogger;
    private S3ArchiveHandler s3ArchiveHandler;
    private RapidReservationService rapidReservationService;
    private MigrationLogic migrationLogic;
    private CarrierSpotRatesService spotRatesService;
    private NetworkParticipantService networkParticipantService;
    private BookingConfig config;
    private S3WorkspaceService s3WorkspaceService;
    private AppianWayConfig appianWayConfig;
    private static final int MAX_RR_ATTEMPTS = 3;
    private static final MessageSupport messages = new MessageSupport("BookingState");
    public static final String ERROR_213001 = "213001";
    private BookingReinstatementService bookingReinstatementService;

    @Inject
    public BookingService(
            BookingDetailDao bookingDetailDao,
            BookingLocator bookingLocator,
            BookingEventRelay relay,
            ValidationService validationService,
            OutboundServiceImpl outboundService,
            IdGenerator idGenerator,
            EventLogger eventLogger,
            S3ArchiveHandler s3ArchiveHandler,
            RapidReservationService rapidReservationService,
            MigrationLogic migrationLogic,
            CarrierSpotRatesService spotRatesService,
            NetworkParticipantService networkParticipantService,
            BookingConfig config,
            S3WorkspaceService s3WorkspaceService,
            AppianWayConfig appianWayConfig,
            BookingReinstatementService bookingReinstatementService) {
        this.bookingDetailDao = bookingDetailDao;
        this.bookingLocator = bookingLocator;
        this.relay = relay;
        this.validationService = validationService;
        this.outboundService = outboundService;
        this.idGenerator = idGenerator;
        this.eventLogger = eventLogger;
        this.s3ArchiveHandler = s3ArchiveHandler;
        this.rapidReservationService = rapidReservationService;
        this.migrationLogic = migrationLogic;
        this.spotRatesService = spotRatesService;
        this.networkParticipantService = networkParticipantService;
        this.config = config;
        this.s3WorkspaceService = s3WorkspaceService;
        this.appianWayConfig = appianWayConfig;
        this.bookingReinstatementService = bookingReinstatementService;
    }

    /**
     * Compute a 400 day expiry date from the given instant.
     */
    static final Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(400);
        return Date.from(expiresOn.toInstant());
    }

    /**
     * Generate a new booking ID as a 32 character hex string without dashes.
     */
    static final String calcBookingId() {
        return UUID.randomUUID().toString().replaceAll("\\-", "");
    }

    public Booking getBooking(String inttraReference) {
    	return bookingLocator.findByInttraReferenceNumber(inttraReference);
    }
    
    public Booking getBooking(InttraPrincipal actor, String inttraReference) {
        Booking booking = bookingLocator.findByInttraReferenceNumber(inttraReference);

        if(booking != null ) {
            if(booking.getDetails() != null){
                //SEGREGATION GROUP BACKWARD COMPATIBILITY - START
                List<BookingDetail> details = booking.getDetails();
                for(BookingDetail detail:details) {
                    BackwardCompatibilityUtil.mergeSegregationGroups(detail.getPayload());
                }
                //SEGREGATION GROUP BACKWARD COMPATIBILITY - END
            }
            if (hasAccess(actor.getCompanyId(), booking)) {
                fixAddressMess(booking);
                return booking;
            }else{
                return null;
            }
        }
        else {
        	return null;
        }
    }

    /**
     * 
     * Change Date: 10/29/2018
     * 
     * Can be Safely removed after 6 mos ~ 5/1/2019
     * 
     * This is in place due:
     * - EnrichedAttributes contains TransactionParty instead of NetworkParticipant. Which means address fields should be
     * populated in Unstructured Street fields and not Street fields.
     * - The change in PartyLocator.getFirstAddressFromNetwork() fixes go forward transactions but Amends from Requests
     * prior to change would still contain Address information in Street01 & Street02 fields. 
     * 
     * The larger issue of EnrichedAttributes containing TransactionParty remains unaddressed because its a sizeable fix
     * that would be difficult to manage and excecute with little benefit. 
     *
     *
     */
    private void fixAddressMess(Booking booking) {
        
        BookingDetail customer = booking.getLatestCustomerBookingDetail();
        BookingDetail carrier = booking.getLatestCarrierBookingDetail();
        
        if (customer != null && 
                customer.getEnrichedAttributes() != null && 
                customer.getEnrichedAttributes().getTransactionPartyList() != null) {
            customer.getEnrichedAttributes().getTransactionPartyList().stream().forEach(party -> {
                Address address = party.getAddress();
                if (address != null) {
                    if (address.getStreet01() != null) {
                        address.setUnstructuredAddress01(address.getStreet01());
                        address.setStreet01(null);
                    }
                    if (address.getStreet02() != null) {
                        address.setUnstructuredAddress02(address.getStreet02());
                        address.setStreet02(null);
                    }
                }
            });
        }

        if (carrier != null && 
                carrier.getEnrichedAttributes() != null && 
                carrier.getEnrichedAttributes().getTransactionPartyList() != null) {
            carrier.getEnrichedAttributes().getTransactionPartyList().stream().forEach(party -> {
                Address address = party.getAddress();
                if (address != null) {
                    if (address.getStreet01() != null) {
                        address.setUnstructuredAddress01(address.getStreet01());
                        address.setStreet01(null);
                    }
                    if (address.getStreet02() != null) {
                        address.setUnstructuredAddress02(address.getStreet02());
                        address.setStreet02(null);
                    }
                }
            });
        }
        
    }

    public List<Booking> getBookings(String carrierId, String carrierReferenceNumber) {
    	return bookingLocator.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
    }

    public List<Booking> getBookings(InttraPrincipal actor, String carrierId, String carrierReferenceNumber) {
    	List<Booking> bookings = getBookings(carrierId, carrierReferenceNumber);
    	if (bookings != null) {
    		return bookings.stream().filter(x -> hasAccess(actor.getCompanyId(), x)).collect(Collectors.toList());
    	}
    	else {
    		return Collections.emptyList();
    	}
    }

    BookingDetail newBookingDetail(Contract contract, EnrichedAttributes enrichedAttributes, MetaData metaData, ValidationContext context,
    		BookingState to, String bookingId, String inttraReferenceNumber, Date expiresOn, Audit a, boolean nonInttraBooking) {
    	
    	return newBookingDetail(contract, enrichedAttributes, metaData, context, to, bookingId, inttraReferenceNumber, expiresOn, a, null, nonInttraBooking);
    	
    }

    BookingDetail newBookingDetail(Contract contract, EnrichedAttributes enrichedAttributes, MetaData metaData,  ValidationContext context,
    		BookingState to, String bookingId, String inttraReferenceNumber, Date expiresOn, Audit a,
    		String originalInttraReferenceNumber, boolean nonInttraBooking) {

        contract.setInttraReference(inttraReferenceNumber);

        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, contract, expiresOn);

        detail.setAudit(a);
        detail.setState(to);
        detail.setEnrichedAttributes(enrichedAttributes);
        detail.setCarrierId(context.getCarrier().getPartyId());
        detail.setCarrierName(context.getCarrier().getPartyName());
        detail.setCarrierScac(context.getCarrier().getPartyScac());
        detail.setBookerName(context.getBooker() == null ? null : context.getBooker().getPartyName());
        detail.setCarrierReferenceNumber(contract.getCarrierReferenceNumber());
        detail.setOriginalInttraReferenceNumber(originalInttraReferenceNumber);
        detail.setNonInttraBooking(nonInttraBooking);

        if (context.getBooking() != null) {
            detail.setBookerId(context.getBooking().getBookerId());
        } else {
            if (context.getBooker() != null) {
                detail.setBookerId(context.getBooker().getPartyId());
            } else {
                // For Non-Inttra Only - Temp Patch to Stop NPE.
                detail.setBookerId("-1");
            }
        }


        if (!contract.getBookingStateValue().isCarrierStatus()) {
            detail.setShipmentId(contract.getShipmentId());
        }

        Party shipper = context.getShipper(contract);
        if (shipper != null) {
            detail.setShipperId(shipper.getPartyId());
            detail.setShipperName(shipper.getPartyName());
        }

        Party forwarder = context.getForwarder(contract);
        if (forwarder != null) {
            detail.setForwarderId(forwarder.getPartyId());
            detail.setForwarderName(forwarder.getPartyName());
        }

        Party consignee = context.getConsignee(contract);
        if (consignee != null) {
            detail.setConsigneeName(consignee.getPartyName());
            detail.setConsigneeId(consignee.getPartyId());
        }

        Party contractParty = context.getContractParty(contract);
        if (contractParty != null) {
            detail.setContractPartyName(contractParty.getPartyName());
            detail.setContractPartyId(contractParty.getPartyId());
        }

        detail.setMetaData(metaData);

        int noOfRetries = 1;
        while (noOfRetries <= config.getDynamoExceptionMaxRetryCount()) {
            try {
                log.info("Saving to db for workflowId {}",Booking.getWorkflowId(metaData));
                bookingDetailDao.save(detail);
                break;
            } catch (AmazonDynamoDBException awsException) {
                ++noOfRetries;
                if (noOfRetries > config.getDynamoExceptionMaxRetryCount()) {
                    log.error("Retries exhausted for workflowId {}", Booking.getWorkflowId(metaData));
                    try {
                    log.error("Error occurred for workflowId {} and data {} "
                            , Booking.getWorkflowId(metaData), Json.toJsonString(detail));
                    //save failed txns to s3
                        s3WorkspaceService.putObject(appianWayConfig.getS3WorkSpaceLocation(), "dynamo_error/" + Booking.getWorkflowId(metaData), Json.toJsonString(detail));
                    } catch (Exception ex) {
                        log.error("Exception while calling S3 putObject / serialization for workflowId {} " , Booking.getWorkflowId(metaData), ex);
                    }
                    throw awsException; //will throw only when retries are exhausted
                }
                log.error("Attempting Retry number {} for workflowId {}", noOfRetries, Booking.getWorkflowId(metaData));
            }
        }


        return detail;
    }

    BookingResult create(Contract contract, EnrichedAttributes attributes, MetaData metaData, ValidationContext context, BookingState to) {
    	
    	log.debug("Creating booking in state {}", to);
        Audit a = new Audit(context.getActor());
        String inttraReferenceNumber = idGenerator.getUniqueId(context.getCarrier() == null ? null : context.getCarrier().getPartyId());
        contract.setInttraReference(inttraReferenceNumber);
        BookingDetail detail = newBookingDetail(contract, attributes, metaData, context, to, calcBookingId(),
                inttraReferenceNumber, calcExpiresOn(a.getCreatedDateUtc()), a, to != BookingState.REQUEST);
        Booking booking = new Booking(detail);
        relay.bookingWasCreated(booking, context);
        log.info("Created new booking {} in state {} for workflowId {}", booking.getInttraReferenceNumber(), to,Booking.getWorkflowId(metaData));

        return new BookingResult(booking, detail);
    }
    BookingResult update(Contract contract, EnrichedAttributes attributes, MetaData metaData, ValidationContext context, BookingState to) {
    	return update(contract, attributes, metaData, context, to, context.getBooking().getOriginalInttraReferenceNumber());
    }

    BookingResult update(Contract contract, EnrichedAttributes attributes, MetaData metaData, ValidationContext context, BookingState to, String originalInttraReferenceNumber) {

        Booking booking = context.getBooking();
        // need to set this value before testing equivalence, since
        // the prior message will already have been modified
        String inttraReferenceNumber = booking.getInttraReferenceNumber();
        contract.setInttraReference(inttraReferenceNumber);
    	if (booking.isEquivalent(contract)) {
    		log.info("Ignoring action {} on booking {}, previous message is equivalent, current state is {} for workflowId {}", contract.getBookingStateValue(),
	                booking.getInttraReferenceNumber(), booking.calcState(),Booking.getWorkflowId(metaData));
    		return ignore(to, booking,metaData);
    	}
    	else {
	        Audit a = new Audit(context.getActor());
	        BookingDetail detail = newBookingDetail(contract, attributes, metaData, context, to, booking.getBookingId(),
	                inttraReferenceNumber, booking.getExpiresOn(), a, originalInttraReferenceNumber, booking.isNonInttraBooking());
	        booking.addDetail(detail);
	        relay.bookingWasUpdated(booking, context);
	        log.info("Applied action {} to booking {}, current state is {} for workflowId {}", contract.getBookingStateValue(),
	                booking.getInttraReferenceNumber(), booking.calcState(),Booking.getWorkflowId(metaData));
	
	        return new BookingResult(booking, booking.getDetails());
    	}
    }

    BookingResult ignore(BookingState state, Booking booking,MetaData metaData) {
        if (booking != null) {
            log.info("Ignoring action {} on booking {} in state {} for workflowId {}", state, booking.getInttraReferenceNumber(),
                    booking.calcState(),Booking.getWorkflowId(metaData));
            return new BookingResult();
        } else {
            log.info("Ignoring action {} on non-existent booking for workflowId {}", state,Booking.getWorkflowId(metaData));
            return new BookingResult();
        }
    }

    BookingResult doSplit(InttraPrincipal actor, Contract contract, MetaData metaData, ValidationContext context) {

        // metaData will be null from API call
        final MetaData aMetaData = (metaData == null) ? eventLogger.logStartRootWorkflowEvent(true) : metaData;
        Event splitEvent = eventLogger.logStartRunEvent(aMetaData,"-service-doSplit");
        
    	EnrichedAttributes attributes = getEnrichedAttributes(context, contract,metaData);

    	if (context.hasValidationError()) {
    		throw new BookingValidationException("Validation errors in split.", context.getValidationErrors(),
    				contract, attributes);
    	}
    	Booking original = context.getBooking();
    	if (original != null) {
            if (!isCarrierSplitAllowed(contract.isSplit(), original.calcState(), contract.getBookingStateValue())) {
                throw new StateTransitionException(ERROR_213001,
                        messages.resolveMessage(ERROR_213001,
                                MessageSupport.newELContext("fromState", original.calcState().getDisplayCode(),
                                        "toState", contract.getBookingStateValue().getDisplayCode())),
                        contract,
                        attributes);
            }

            String fromState = original.calcState()!=null?original.calcState().getDisplayCode():null;
    		String originalInttraReferenceNumber = original.getInttraReferenceNumber();
    		
    		String inttraReferenceNumber = idGenerator.getUniqueId(context.getCarrier() == null ? null : context.getCarrier().getPartyId());
    		Audit a = new Audit(actor);
    		contract.setInttraReference(inttraReferenceNumber);

    		String splitBookingId = calcBookingId();
    		List<BookingDetail> details = original.getDetails()
    				.stream()
    				.filter(x -> x.getState().isActive())
    				.map(x -> newBookingDetail(x.getPayload(), x.getEnrichedAttributes(), metaData, context, x.getState(), splitBookingId,
    						inttraReferenceNumber, calcExpiresOn(a.getCreatedDateUtc()), x.getAudit(),
    						x.getOriginalInttraReferenceNumber(), original.isNonInttraBooking()))
    				.peek(x -> x.setCarrierReferenceNumber(contract.getCarrierReferenceNumber()))
    				.peek(x -> x.setInttraReferenceNumber(inttraReferenceNumber))
    				.collect(Collectors.toList());

    		Booking split = new Booking(details);

    		context.setBooking(split);

    		BookingResult bookingResult = update(contract, attributes, metaData, context, contract.getBookingStateValue(), originalInttraReferenceNumber);

    		if (bookingResult.getDisposition() == BookingDisposition.APPLIED
    				|| bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
    			outboundService.processOutbound(split, metaData, context.getValidationErrors(),fromState);
    		}
            Map<String, String> tokenAccumalator = calcTokens(bookingResult);
            eventLogger.logCloseRunEvent(splitEvent, metaData, true, tokenAccumalator);
    		return bookingResult;

    	} else {
            Map<String, String> tokenAccumalator = calcTokens(new BookingResult());
            eventLogger.logCloseRunEvent(splitEvent, metaData, true, tokenAccumalator);
    		//Ignore non-inttra bookings for now. 
    		return ignore(BookingState.CONFIRM, original,metaData);
    	}
    }

    private boolean isCarrierSplitAllowed(boolean isSplit, BookingState originalBookingState, BookingState splitBookingState) {
        return isSplit && ( (originalBookingState == BookingState.REPLACE
                || originalBookingState == BookingState.CONFIRM
                || originalBookingState == BookingState.PENDING
                || originalBookingState == BookingState.REQUEST
                || originalBookingState == BookingState.AMEND) // TODO split decline behaviour to be investigated
                &&
                (splitBookingState == BookingState.CONFIRM
                        || splitBookingState == BookingState.PENDING
                        || splitBookingState == BookingState.DECLINE));
    }
    
    public BookingResult confirm(InttraPrincipal actor, ConfirmPendingMessage contract, MetaData metaData) {

        final ValidationContext context = validationService.validate(actor, contract,metaData);

        if (contract.isSplit()) {
        	return doSplit(actor, contract, metaData, context);
        }
        else if(context.getBooking() != null || (context.getBooking() == null && hasMigratedParties(context))) {
            return doConfirm(actor, contract, metaData, context);
        }
        else {            
                log.info("This is a non-inttra transaction with all non-migrated parties - workflowId {}",Booking.getWorkflowId(metaData));
                return doConfirm(actor, contract, metaData, context);
            }
    }
    
    BookingResult doConfirm(InttraPrincipal actor, Contract contract, MetaData metaData, ValidationContext context) {
        // metaData will be null from API call
        final MetaData aMetaData = (metaData == null) ? eventLogger.logStartRootWorkflowEvent(true) : metaData;
        Event confirmEvent = eventLogger.logStartRunEvent(aMetaData,"-service-doConfirm");
        
        EnrichedAttributes attributes = getEnrichedAttributes(context, contract,metaData);

        if (context.hasValidationError()) {
            throw new BookingValidationException("Validation errors in confirm.", context.getValidationErrors(),
                    contract, attributes);
        }

        BookingServiceUtil.supplementNatureOfCargo(contract);
        BookingServiceUtil.trimPackageDescription(contract);
        
        String fromState = null;
        Booking booking = context.getBooking();
        BookingResult bookingResult;
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), 
                            PartyRole.Carrier, 
                            contract.getBookingStateValue(),
                            contract,
                            attributes);
            //ION-9016 - Maintain OCBN / SHIPMENT ID UNIQUENESS
            bookingReinstatementService.validateReinstatement(metaData,contract,context,attributes);
            fromState = booking.calcState()!=null?booking.calcState().getDisplayCode():null;
            bookingResult =  update(contract, attributes, metaData, context, to.get());
        } else {
            bookingResult =  create(contract, attributes, metaData, context, BookingState.CONFIRM);
        }
        if (bookingResult.getDisposition() == BookingDisposition.APPLIED
                || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
                outboundService.processOutbound(bookingResult.getBooking(), metaData, context.getValidationErrors(),fromState);
        }
        
        Map<String, String> tokenAccumalator = calcTokens(bookingResult);
        eventLogger.logCloseRunEvent(confirmEvent, metaData, true, tokenAccumalator);
        
        return bookingResult;
    }
    
    public BookingResult pending(InttraPrincipal actor, ConfirmPendingMessage contract, MetaData metaData) {

        final ValidationContext context = validationService.validate(actor, contract,metaData);
        
        if (contract.isSplit()) {
        	return doSplit(actor, contract, metaData, context);
        }
        else if(context.getBooking() != null || (context.getBooking() == null && hasMigratedParties(context))) {
        	return doPending(actor, contract, metaData, context);
        }
        else {
            log.info("This is a non-inttra transaction with all non-migrated parties - workflowId {}",Booking.getWorkflowId(metaData));
            return doPending(actor, contract, metaData, context);
        }
        
    }
    
    public BookingResult doPending(InttraPrincipal actor, Contract contract, MetaData metaData, ValidationContext context) {
    	
        EnrichedAttributes attributes = getEnrichedAttributes(context, contract,metaData);

        if (context.hasValidationError()) {
            throw new BookingValidationException("Validation errors in pending.", context.getValidationErrors(),
                    contract, attributes);
        }

        BookingServiceUtil.supplementNatureOfCargo(contract);
        BookingServiceUtil.trimPackageDescription(contract);
        
        String fromState = null;
        Booking booking = context.getBooking();
        BookingResult bookingResult;
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), 
                            PartyRole.Carrier, 
                            contract.getBookingStateValue(),
                            contract,
                            attributes);
            //ION-9016 - Maintain OCBN / SHIPMENT ID UNIQUENESS
            bookingReinstatementService.validateReinstatement(metaData, contract,context,attributes);
            fromState = booking.calcState()!=null?booking.calcState().getDisplayCode():null;
            bookingResult = update(contract, attributes, metaData, context, to.get());
        } else {
            bookingResult = create(contract, attributes, metaData, context, BookingState.PENDING);
        }
	if (bookingResult.getDisposition() == BookingDisposition.APPLIED
	    || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
	    outboundService.processOutbound(bookingResult.getBooking(), metaData, context.getValidationErrors(),fromState);
	}
	return bookingResult;
    }
            
    public BookingResult decline(InttraPrincipal actor, DeclineReplaceMessage declineReplaceMessage, MetaData metaData) {
        Booking booking = bookingLocator.getBooking( String.valueOf(actor.getCompanyId()), null, declineReplaceMessage);
        if (booking != null) {
            declineReplaceMessage.setParties(filterBookerAndCarrier(booking, declineReplaceMessage));
        }
        final ValidationContext context = validationService.validate(actor, declineReplaceMessage,metaData);
        
        if (declineReplaceMessage.isSplit()) {
        	return doSplit(actor, declineReplaceMessage, metaData, context);
        }
        else if(context.getBooking() != null || (context.getBooking() == null && hasMigratedParties(context))) {
        	return doDecline(actor, declineReplaceMessage, metaData, context);
        }
        else {
            log.info("This is a non-inttra transaction with all non-migrated parties - workflowId {}",Booking.getWorkflowId(metaData));
            return doDecline(actor, declineReplaceMessage, metaData, context);
        }
    }
    
    BookingResult doDecline(InttraPrincipal actor, Contract contract, MetaData metaData, ValidationContext context) {
    	
        EnrichedAttributes attributes = getEnrichedAttributes(context, contract,metaData);

        if (context.hasValidationError()) {
            throw new BookingValidationException("Validation errors in decline.", context.getValidationErrors(),
                    contract, attributes);
        }
        String fromState = null;
        Booking booking = context.getBooking();
	    BookingResult bookingResult;
        if (booking != null) {
            BookingState state = booking.calcState();
            if (state == BookingState.DECLINE
                    || state == BookingState.CANCEL) {
                return ignore(BookingState.DECLINE, booking,metaData);
            } else {
                Optional<BookingState> to =
                        BookingState.calcTransition(
                        		state, 
                        		PartyRole.Carrier, 
                        		contract.getBookingStateValue(),
                        		contract,
                        		attributes);
                fromState = booking.calcState()!=null?booking.calcState().getDisplayCode():null;
                bookingResult = update(contract, attributes, metaData, context, to.get());
            }
        } else {
            bookingResult =  create(contract, attributes, metaData, context, BookingState.DECLINE);
        }
	if (bookingResult.getDisposition() == BookingDisposition.APPLIED
	    || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
	    outboundService.processOutbound(bookingResult.getBooking(), metaData, context.getValidationErrors(),fromState);
	}
	return bookingResult;
    }

    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract, MetaData metaData) {
        ValidationContext context = validationService.validate(actor, contract,metaData);

        EnrichedAttributes attributes = getEnrichedAttributes(context, contract,metaData);

        if (context.hasValidationError()) {
            throw new BookingValidationException("Validation errors in amend.", context.getValidationErrors(),
                    contract, attributes);
        }
        Booking booking = context.getBooking();
        Optional<BookingState> to =
                BookingState.calcTransition(
                        booking.calcState(), 
                        PartyRole.Carrier_CounterParty, 
                        contract.getBookingStateValue(),
                        contract,
                        attributes);
        BookingServiceUtil.supplementNatureOfCargo(contract);
        BookingServiceUtil.trimPackageDescription(contract);
        String fromState = booking.calcState()!=null?booking.calcState().getDisplayCode():null;
        BookingResult bookingResult = update(contract, attributes, metaData, context, to.get());

        if (bookingResult.getDisposition() == BookingDisposition.APPLIED || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
            outboundService.processOutbound(bookingResult.getBooking(), metaData, context.getValidationErrors(),fromState);
        }
        return bookingResult;
    }

    public BookingResult cancel(InttraPrincipal actor, CancelMessage cancelMessage, MetaData metaData) {
        Booking booking = bookingLocator.getBooking(null, String.valueOf(actor.getCompanyId()), cancelMessage);
        if (booking != null) {
            cancelMessage.setParties(filterBookerAndCarrier(booking, cancelMessage));
        }
        
        ValidationContext context = validationService.validate(actor, cancelMessage,metaData);
        booking = context.getBooking();
        EnrichedAttributes attributes = getEnrichedAttributes(context, cancelMessage,metaData);

        if (context.hasValidationError()) {
            throw new BookingValidationException("Validation errors in cancel.", context.getValidationErrors(),
                    cancelMessage, attributes);
        }

        BookingState state = booking.calcState();
        Optional<BookingState> to =
                BookingState.calcTransition(
                        state,
                        PartyRole.Carrier_CounterParty,
                        cancelMessage.getBookingStateValue(),
                        cancelMessage,
                        attributes);

        if (state == BookingState.CANCEL
                || state == BookingState.DECLINE
                || state == BookingState.REPLACE) {
            return ignore(BookingState.CANCEL, booking,metaData);
        } else {
            BookingResult bookingResult = update(cancelMessage, attributes, metaData, context, to.get());

            if (bookingResult.getDisposition() == BookingDisposition.APPLIED || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
                outboundService.processOutbound(bookingResult.getBooking(), metaData, context.getValidationErrors(),state!=null?state.getDisplayCode():null);
            }

            return bookingResult;
        }
    }

    public BookingResult replace(InttraPrincipal actor, DeclineReplaceMessage contract, MetaData metaData) {

        final ValidationContext context = validationService.validate(actor, contract,metaData);
        EnrichedAttributes attributes = getEnrichedAttributes(context, contract,metaData);

        if (context.hasValidationError()) {
            throw new BookingValidationException("Validation errors in replace.", context.getValidationErrors(),
                    contract, attributes);
        }
        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), 
                            PartyRole.Carrier, 
                            contract.getBookingStateValue(),
                            contract,
                            attributes);
            //ION-9016 - Maintain OCBN / SHIPMENT ID UNIQUENESS
            bookingReinstatementService.validateReinstatement(metaData, contract,context,attributes);
            String fromState = booking.calcState()!=null?booking.calcState().getDisplayCode():null;
            BookingResult bookingResult = update(contract, attributes, metaData, context, to.get());
            if (bookingResult.getDisposition() == BookingDisposition.APPLIED
                || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
                outboundService.processOutbound(bookingResult.getBooking(), metaData, context.getValidationErrors(),fromState);
            }
            return bookingResult;
        } else {
            return ignore(BookingState.REPLACE, booking,metaData);
        }
    }
    
    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract, MetaData metaData) {
        final ValidationContext context = validationService.validate(actor, contract,metaData);

        EnrichedAttributes attributes = getEnrichedAttributes(context, contract,metaData);

        if (context.hasValidationError()) {
            throw new BookingValidationException("Validation errors in request.", context.getValidationErrors(),
                    contract, attributes);
        }

        Optional<BRReference> carrierBookingNumberReference = contract.getReferences().stream()
            .filter(Objects::nonNull).filter(reference -> BRReferenceType.BookingNumber.equals(reference.getReferenceType())).findFirst();

        if(!carrierBookingNumberReference.isPresent()) {
            contract = assignRapidReservedCarrierBookingNumber(contract, attributes,metaData);
        }

        BookingServiceUtil.supplementNatureOfCargo(contract);
        BookingServiceUtil.trimPackageDescription(contract);

        BookingResult bookingResult = create(contract, attributes, metaData, context, BookingState.REQUEST);
        valueAddedServicesLog(contract, bookingResult);

        if (bookingResult.getDisposition() == BookingDisposition.APPLIED || bookingResult.getDisposition() == BookingDisposition.APPLIED_WITH_WARNINGS) {
            outboundService.processOutbound(bookingResult.getBooking(), metaData, context.getValidationErrors(),null);
            saveContractNumberIfSpotRateBooking(bookingResult);
        }
        return bookingResult;
    }

    private void valueAddedServicesLog(BookingRequestContract contract, BookingResult bookingResult) {

        try {

            List<ValueAddedServiceOffer> offers = contract.getValueAddedServiceOffers();
            if (offers != null && offers.size() > 0) {

                Booking booking = bookingResult.getBooking();
                List<String> offerSelected = new ArrayList<>();
                StringBuilder currencyCode = new StringBuilder();
                StringBuilder containerType = new StringBuilder();
                Double quantity = 0.0;
                Double amount = 0.0;

                ValueAddedServiceOfferLog valueAddedServiceOfferLog = ValueAddedServiceOfferLog.builder()
                        .logName("SubmittedBookingWithVas")
                        .inttraRef(booking.getInttraReferenceNumber())
                        .bookerId(booking.getBookerId())
                        .bookerName(booking.getBookerName())
                        .carrierId(booking.getCarrierId())
                        .carrierName(booking.getCarrierName())
                        .vessel(booking.calcMainCarriageVesselName())
                        .voyage(booking.calcMainCarriageConveyanceNumber())
                        .uniqueId(offers.get(0).getCarrierUniqueResponseId())
                        .build();

                valueAddedServiceOfferLog.setPlaceOfReceiptLocationName(booking.calcPlaceOfReceipt() != null ? booking.calcPlaceOfReceipt().getCity() : "");
                valueAddedServiceOfferLog.setPlaceOfReceiptCountryName(booking.calcPlaceOfReceipt() != null ? (booking.calcPlaceOfReceipt().getCountry() != null ? booking.calcPlaceOfReceipt().getCountry().getCountryName() : "") : "");
                valueAddedServiceOfferLog.setPlaceOfDeliveryLocationName(booking.calcPlaceOfDelivery() != null ? booking.calcPlaceOfDelivery().getCity() : "");
                ;
                valueAddedServiceOfferLog.setPlaceOfDeliveryCountryname(booking.calcPlaceOfDelivery() != null ? (booking.calcPlaceOfDelivery().getCountry() != null ? booking.calcPlaceOfDelivery().getCountry().getCountryName() : "") : "");

                if (booking.calcPlaceOfReceiptEarliestDepartureDate() != null) {
                    valueAddedServiceOfferLog.setEarliestDepartureDate(booking.calcPlaceOfReceiptEarliestDepartureDate().getDateValue());
                }

                if (booking.calcPortOfDischargeEstimatedArrivalDate() != null) {
                    valueAddedServiceOfferLog.setLatestArrivalDate(booking.calcPortOfDischargeEstimatedArrivalDate().getDateValue());
                }

                for (ValueAddedServiceOffer offer : offers) {
                    offerSelected.add(offer.getProductName());
                    currencyCode.append(offer.getCurrencyCode()).append(",");
                    containerType.append(offer.getContainerIsoCode()).append(",");
                    amount += offer.getTotalAmount();
                    quantity += offer.getQuantity();
                }

                valueAddedServiceOfferLog.setVasSubmitted(offerSelected);
                valueAddedServiceOfferLog.setCurrencyCode(currencyCode.toString());
                valueAddedServiceOfferLog.setContainerType(containerType.toString());
                valueAddedServiceOfferLog.setAmount(amount.toString());
                valueAddedServiceOfferLog.setQuantity(quantity.toString());

                log.info(Json.toJsonString(valueAddedServiceOfferLog));
            }
        } catch (Exception ex) {
            log.error("Error While Logging VAS to Sumo", ex);
        }
    }

    public BookingRequestContract assignRapidReservedCarrierBookingNumber(BookingRequestContract bookingRequestContract, EnrichedAttributes enrichedAttributes,MetaData metaData) {
        String carrierId = Optional.ofNullable(enrichedAttributes.getResolvedParty(PartyRole.Carrier)).map(TransactionParty::getPartyId).orElse("");
        String bookerId = Optional.ofNullable(enrichedAttributes.getResolvedParty(PartyRole.Booker)).map(TransactionParty::getPartyId).orElse("");

        try{
            String rrCarrierReferenceNumber = "";
            boolean rrNumberAlreadyExists;
            int attempt = 0;
            do{
                attempt++;
                rrNumberAlreadyExists = false; // initiate to false;

                Optional<RapidReservation> evaluatedRapidReservationSeries = rapidReservationService.getEligibleRapidReservationSeries(enrichedAttributes);
                if(evaluatedRapidReservationSeries.isPresent()) {
                    rrCarrierReferenceNumber = rapidReservationService.getRapidReservationNumber(evaluatedRapidReservationSeries.get());

                    // check if this carrierReferenceNumber is been used before.
                    if(!Strings.isNullOrEmpty(rrCarrierReferenceNumber)) {
                        List<Booking> bookingList = bookingLocator.findActiveBookingsByCarrierIdAndCarrierReferenceNumber(carrierId, rrCarrierReferenceNumber);
                        rrNumberAlreadyExists = bookingList != null && !bookingList.isEmpty();
                        log.info(String.format("Is there any active booking with carrierId: %s & carrierreferencenumber: %s for workflowId: %s , -> %s ", carrierId, rrCarrierReferenceNumber,Booking.getWorkflowId(metaData), rrNumberAlreadyExists));
                    }
                }
            }
            while (rrNumberAlreadyExists && attempt < MAX_RR_ATTEMPTS); // attempt max of 3 times.

            if(!Strings.isNullOrEmpty(rrCarrierReferenceNumber) && !rrNumberAlreadyExists) {
                bookingRequestContract.addReference(new BRReference(BRReferenceType.BookingNumber, rrCarrierReferenceNumber));
                bookingRequestContract.setCarrierReferenceNumber(rrCarrierReferenceNumber);
                log.info(String.format("Rapid reserved carrier booking number for CarrierId: %s, BookerId %s, assigned: %s for workflowId %s", carrierId, bookerId, rrCarrierReferenceNumber,Booking.getWorkflowId(metaData)));
            }
        }
        catch (Exception ex) {
            log.error(String.format("Error occurred during rapid reservation process for CarrierId: %s, BookerId: %s for workflowId %s", carrierId, bookerId,Booking.getWorkflowId(metaData)), ex);
        }
        return bookingRequestContract;
    }

    public List<BookingDetail> findLatestCarrierAndCustomerVersions(String inttraReferenceNumber) {
        return bookingLocator.findLatestCarrierAndCustomerVersions(inttraReferenceNumber);
    }
    
    private EnrichedAttributes getEnrichedAttributes(ValidationContext context, Contract contract,MetaData metaData) {
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.setTransactionLocationInfoList(context.getTransactionLocationAddInfoList().stream().collect(Collectors.toList()));
        enrichedAttributes.setTransactionPartyList(context.getResolvedParties().entrySet().stream().map(entry -> entry.getValue()).collect(Collectors.toList()));
        enrichedAttributes.setPackageTypeList(context.getPackageTypeSet().stream().collect(Collectors.toList()));
        enrichedAttributes.setContainerTypeList(context.getContainerTypeSet().stream().collect(Collectors.toList()));
        enrichedAttributes.setBookingWithMigratedParties(hasMigratedParties(context));
        enrichedAttributes.setMultiVersionAttributes(enrichResolvedAndCodedPartyAttribute(context, contract,metaData));
        return enrichedAttributes;
    }
    
    private MultiVersionAttributes getResolvedAndNonCodedParties(ValidationContext context, Contract contract,MetaData metaData) {

        log.info("Recording Parties and Push Notifications in MVA for workflowId {}. Booking state = {}",Booking.getWorkflowId(metaData),contract.getBookingStateValue());
        MultiVersionAttributes multiVersionAttributes = new MultiVersionAttributes();
        addNewEntriesToMVA(context, contract, multiVersionAttributes);
        return multiVersionAttributes;
    }
    
    private MultiVersionAttributes enrichResolvedAndCodedPartyAttribute(ValidationContext context, Contract contract,MetaData metaData) {

        if(context.getBooking() != null) {
            return checkAndComputeResolvedAndNonCodedParties(context, contract,metaData);            
        } else {
            // BookingState.REQUEST or SA booking first confirm
            return getResolvedAndNonCodedParties(context, contract,metaData);
        }
    }
    
    private MultiVersionAttributes checkAndComputeResolvedAndNonCodedParties(ValidationContext context, Contract contract,MetaData metaData) {

        final MultiVersionAttributes newMultiVersionAttributes = new MultiVersionAttributes();

        Booking booking = context.getBooking();
        BookingDetail lastVersion = booking.getDetails().get(booking.getDetails().size() -1 );
        
        try {
            MultiVersionAttributes multiVersionAttributes = lastVersion.getEnrichedAttributes().getMultiVersionAttributes();
    
            if (multiVersionAttributes != null && multiVersionAttributes.hasCodedParties()) {
        
                log.info("Previous version has MVA set. Booking id {}, Sequence number of last version {}, current version booking state {} for workflowId {}",
                    lastVersion.getBookingId(), lastVersion.getSequenceNumber(), contract.getBookingStateValue(), Booking.getWorkflowId(metaData));
        
                newMultiVersionAttributes.setPartyMap(new HashMap<String, List<TransactionParty>>(multiVersionAttributes.getPartyMap()));
                newMultiVersionAttributes.setNotificationMap(new HashMap<String, List<NotificationCollector>>(multiVersionAttributes.getNotificationMap()));
        
                // add the new entries from context  
                addNewEntriesToMVA(context, contract, newMultiVersionAttributes);
        
            } else {
        
                log.info("Previous version does not have MVA set. Booking id {}, Sequence number of last version {}, current version booking state {} for workflowId {}",
                    lastVersion.getBookingId(), lastVersion.getSequenceNumber(), contract.getBookingStateValue(), Booking.getWorkflowId(metaData));
                
                // Aggregate all CODED parties from previous versions            
                addPrevVersionCodedPartiesToMVA(booking, newMultiVersionAttributes);
        
                // Aggregate all NON-CODED parties from previous versions            
                addPrevVersionNonCodedPartiesToMVA(booking, newMultiVersionAttributes);
        
                // add the new entries from context 
                addNewEntriesToMVA(context, contract, newMultiVersionAttributes);
            }
        }catch (Exception ex) {
            log.error("Exception when processing MVA in Booking Service for booking state {}. Prev version details are : booking id {}, sequence number {}, Inttra Reference {}, exception msg {}",
                contract.getBookingStateValue(), lastVersion.getBookingId(), lastVersion.getSequenceNumber(), lastVersion.getInttraReferenceNumber(), ex.getMessage());
            throw ex;
        }
        return newMultiVersionAttributes;
    }
    
    private void addNewEntriesToMVA(ValidationContext context, Contract contract, MultiVersionAttributes newMultiVersionAttributes) {    
        try {
            context.getResolvedParties().entrySet().forEach(entry -> {
                newMultiVersionAttributes.addCodedParty(entry.getKey(), entry.getValue());
                newMultiVersionAttributes.recordPushNotificationDetails(entry.getKey(), entry.getValue(), contract.getBookingStateValue());
            });
    
            context.getNonCodedParties().entrySet().forEach(entry -> {
                newMultiVersionAttributes.addNonCodedParty(entry.getKey(), entry.getValue());
                newMultiVersionAttributes.recordPushNotificationDetails(entry.getKey(), entry.getValue(), contract.getBookingStateValue());
            });
        }catch (Exception ex) {
            log.error("Exception when adding new entries to MVA in Booking Service for booking state {}, exception message {}",
                contract.getBookingStateValue(), ex.getMessage());
            throw ex;
        }
    }
    
    private void addPrevVersionCodedPartiesToMVA(Booking booking, MultiVersionAttributes multiVersionAttributes) {
        if(booking != null) {
            
            final Set<BookingState> multiVersionStates = CollectionSupport.set(
                BookingState.REQUEST, BookingState.AMEND, BookingState.CONFIRM, BookingState.PENDING, BookingState.DECLINE);
            
            booking.getDetails().stream()
                .filter(detail -> multiVersionStates.contains(detail.getState()))
                .forEach(detail -> {
                    final BookingState state = detail.getState();
                    EnrichedAttributes enrichedAttributes = detail.getEnrichedAttributes();
                    if(enrichedAttributes != null) {
                        List<TransactionParty> transactionParties = enrichedAttributes.getTransactionPartyList();
                        if(transactionParties != null && !transactionParties.isEmpty()) {
                            transactionParties.stream()
                                .forEach(party -> {
                                    if(party != null && party.getPartyRole() != null) {
                                        multiVersionAttributes.addCodedParty(PartyRole.valueOf(party.getPartyRole()), party);
                                        multiVersionAttributes.recordPushNotificationDetails(PartyRole.valueOf(party.getPartyRole()), party, state);
                                    }
                            });
                        }
                    }
                });
        }       
    }
    
    private void addPrevVersionNonCodedPartiesToMVA(Booking booking, MultiVersionAttributes multiVersionAttributes) {
        if (booking != null) {
    
            final Set<BookingState> multiVersionStates = CollectionSupport.set(
                BookingState.REQUEST, BookingState.AMEND, BookingState.CONFIRM, BookingState.PENDING, BookingState.DECLINE);
    
            booking.getDetails().stream()
                .filter(detail -> multiVersionStates.contains(detail.getState()))
                .forEach(detail -> {
                    
                    final BookingState state = detail.getState();
                    Contract contract = detail.getPayload();
                    EnrichedAttributes attributes = detail.getEnrichedAttributes();
                    
                    if (contract != null && attributes != null) {
                        List<TransactionParty> transactionParties = contract.getTransactionParties();
                        
                        if (transactionParties != null && !transactionParties.isEmpty()) {
                            transactionParties.stream()
                                .forEach(contractParty -> {
                                    if (contractParty != null && contractParty.getPartyRole() != null) {
                                        
                                        TransactionParty transactionParty = attributes.getResolvedParty(contractParty.calcPartyRole());
                                        if (transactionParty == null ) {
                                            // non-coded party in previous version 
                                            transactionParty = TransactionParty.builder().partyRole(contractParty.getPartyRole()).build();
                                            
                                            // set the contacts from the transaction party in contract 
                                            transactionParty.setContacts(contractParty.getContacts());
                                            
                                            multiVersionAttributes.addCodedParty(PartyRole.valueOf(transactionParty.getPartyRole()), transactionParty);
                                            multiVersionAttributes.recordPushNotificationDetails(PartyRole.valueOf(transactionParty.getPartyRole()), transactionParty, state);
                                        }
                                    }
                                });
                        }
                    }
                });
        }        
    }

    BookingDetailDao getBookingDetailDao() {
        return bookingDetailDao;
    }

    BookingLocator getBookingLocator() {
        return bookingLocator;
    }

    IdGenerator getIdGenerator() {
        return idGenerator;
    }
    
    public List<String> s3Archive(InttraPrincipal actor, String inttraReferenceNumber) {
    	Booking booking = bookingLocator.findByInttraReferenceNumber(inttraReferenceNumber);
    	return s3ArchiveHandler.writeToS3(booking.getDetails());
    }

    private List<TransactionParty> filterBookerAndCarrier(Booking booking, CancelMessage cancelMessage) {
    	TransactionParty booker = booking.calcBooker() != null ? booking.calcBooker() : cancelMessage.getSingleParty(PartyRole.Booker);
    	TransactionParty carrier = booking.calcCarrier();
        return getTransactionParties(booker, carrier);
    }

    private List<TransactionParty> getTransactionParties(TransactionParty booker, TransactionParty carrier) {
        carrier.setContacts(Collections.emptyList());
        Arrays.asList(booker, carrier).forEach(this::truncateStringValuesForTransactionParty);
        return CollectionSupport.list(booker, carrier);
    }

    private List<TransactionParty> filterBookerAndCarrier(Booking booking, DeclineReplaceMessage declineReplaceMessage) {
        TransactionParty booker = booking.calcBooker() != null ? booking.calcBooker() : declineReplaceMessage.getSingleParty(PartyRole.Booker);
        TransactionParty carrier = booking.calcCarrier() !=null ? booking.calcCarrier() : declineReplaceMessage.getSingleParty(PartyRole.Carrier);
        return getTransactionParties(booker, carrier);
    }

    private boolean hasMigratedParties(ValidationContext context) {
        List<TransactionParty> resolvedCustomerParties = context.getResolvedParties().entrySet()
                .stream()
                .filter(entry -> !entry.getKey().equals(PartyRole.Carrier))// filter out carrier party
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
        return resolvedCustomerParties.stream().anyMatch(party -> migrationLogic.isParticipantMigrated(party, context.getChannel()));
    }

    public BookingResult delete(String inttraRef) throws DBRecordNotFoundException {
        Booking booking = getBooking(inttraRef);
        for (BookingDetail bookingDetail : booking.getDetails()) {
            final DynamoHashAndSortKey<String, String> id = BookingDetail.builder()
                    .bookingId(bookingDetail.getBookingId())
                    .sequenceNumber(bookingDetail.getSequenceNumber())
                    .build();
            bookingDetailDao.deleteById(id);
            log.info(String.format("Deleted booking with bookingID: %s, sequenceNumber: %s, sequenceNumber: %s",
                    bookingDetail.getBookingId(), bookingDetail.getInttraReferenceNumber(), bookingDetail.getSequenceNumber()));
        }
        return new BookingResult(booking, Collections.emptyList(), BookingDisposition.DELETED);
    }

    private void saveContractNumberIfSpotRateBooking(BookingResult bookingResult) {
        BookingDetail bookingDetail = bookingResult.getBookingDetails().get(0);
        try {
            Optional<TransactionReference> contractNumber = bookingDetail.getPayload().calcTransactionReferences().stream()
                    .filter(Objects::nonNull)
                    .filter(reference -> BRReferenceType.ContractNumber.toString().equals(reference.calcReferenceType())
                            && StringUtils.isNotBlank(reference.getReferenceValue()))
                    .findFirst();

            String spotRateId = bookingDetail.getPayload().getSpotRateId();
            if (contractNumber.isPresent() && StringUtils.isNotBlank(spotRateId)) {
                SaveSpotRateRef saveSpotRateRef = SaveSpotRateRef
                        .builder()
                        .inttraReference(bookingDetail.getInttraReferenceNumber())
                        .priceId(contractNumber.get().getReferenceValue())
                        .spotRateId(spotRateId)
                        .carrierId(bookingDetail.getCarrierId())
                        .build();
                this.spotRatesService.saveSpotRateLinkToInttraReference(bookingDetail.getAudit(), saveSpotRateRef);
            }
        } catch (Exception ex) {
            log.error("Error Saving Spot rate to Inttra ref : " + bookingDetail.getInttraReferenceNumber(), ex);
        }
    }

    private Set<String> getChildren(String inttraCompanyId){
        Optional<List<ParticipantHierarchy>> participantHierarchies = networkParticipantService.getAllChildren(inttraCompanyId);

        return participantHierarchies.map(hierarchies -> hierarchies.stream()
                .filter(Objects::nonNull)
                .map(ParticipantHierarchy::getChildInttraCompanyId)
                .map(String::valueOf)
                .collect(Collectors.toSet()))
                .orElse(new HashSet<>());

    }

    private boolean hasAccess(Integer actorInttraCompanyId, Booking booking){
        String actorCompanyId = String.valueOf(actorInttraCompanyId);
        Set<String> companiesWithAccess = booking.calcAllCompanyIdsWithAccess();

        if (companiesWithAccess.contains(actorCompanyId)) {
            return true;
        } else  {
            Set<String> childrenCompanies = getChildren(actorCompanyId);
            companiesWithAccess.retainAll(childrenCompanies);
            return companiesWithAccess.size() > 0;
        }
    }

    private String truncateString(String inputString, int length) {
        return StringUtils.left(inputString, length);
    }

    private void truncateStringValuesForTransactionParty(TransactionParty transactionParty) {
        // Booker Party can be absent/null for Decline messages
        if (transactionParty != null) {
            //Get all fields which have the Size annotation defined for TransactionParty
            List<Field> fieldList = Arrays.stream(TransactionParty.class.getDeclaredFields()).filter(f -> f.getAnnotation(Size.class) != null).collect(Collectors.toList());
            setMaxLengthForFields(transactionParty, fieldList, null);

            if (transactionParty.getAddress() != null) {
                List<Field> addressFields = Arrays.stream(Address.class.getDeclaredFields()).filter(f -> f.getAnnotation(Size.class) != null).collect(Collectors.toList());
                setMaxLengthForFields(transactionParty, addressFields, transactionParty.getAddress());
            }

            //Get all fields which have the Size annotation defined for Contact (name)
            List<Contact> contacts = transactionParty.getContacts();
            if (contacts != null && !contacts.isEmpty()) {
                contacts.forEach(contact -> {
                    String name = contact.getName();
                    if (name != null && !StringUtils.isEmpty(name)) {
                        try {
                            contact.setName(truncateString(name, Contact.class.getDeclaredField("name").getAnnotation(Size.class).max()));
                        } catch (NoSuchFieldException e) {
                            log.warn("Could not truncate value for Contact name ");
                        }
                    }
                });
            }
        }
    }

    private void setMaxLengthForFields(TransactionParty transactionParty, List<Field> fieldList, Address address) {
        fieldList.forEach(field -> {
            try {
                field.setAccessible(true);
                if (address != null) {
                    String s = (String) field.get(transactionParty.getAddress());
                    int maxLen = getMaxLimitSize(field);
                    field.set(transactionParty.getAddress(), truncateString(s, maxLen));
                } else {
                    String s = (String) field.get(transactionParty);
                    int maxLen = getMaxLimitSize(field);
                    field.set(transactionParty, truncateString(s, maxLen));
                }
            } catch (IllegalAccessException e) {
                log.warn("Could not truncate value for field " + field.getName());
            }
        });
    }

    private int getMaxLimitSize(Field field) {
        field.setAccessible(true);
        Size annotation = field.getAnnotation(Size.class);
        if (annotation == null) {
            return 0;
        }
        return annotation.max();
    }
    
    private Map<String, String> calcTokens(BookingResult result) {
        Map<String, String> tokenAccumulator = new HashMap<>();
        if(result.getBooking() != null && !result.getBookingDetails().isEmpty()) {            
            BookingDetail detail = result.getBookingDetails().get(result.getBookingDetails().size() -1);
            if(detail != null) {
                tokenAccumulator.put(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER, detail.getInttraReferenceNumber());
                tokenAccumulator.put(EventGenerator.TOKEN_BOOKING_ID, detail.getBookingId());
                tokenAccumulator.put(EventGenerator.TOKEN_BOOKING_SEQUNCE_NR, detail.getSequenceNumber());
                tokenAccumulator.put(EventGenerator.TOKEN_SPLIT, String.valueOf(detail.getPayload().isSplit()));  
                tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_ID, StringUtils.isNotBlank(detail.getCarrierId()) ? detail.getCarrierId() : "");                
                tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_NAME, StringUtils.isNotBlank(detail.getCarrierName()) ? detail.getCarrierName() : "");
                tokenAccumulator.put(EventGenerator.TOKEN_CARRIER_REF, detail.getCarrierReferenceNumber());
                tokenAccumulator.put(EventGenerator.TOKEN_CHANNEL, detail.getChannel().getDescription());
                tokenAccumulator.put(EventGenerator.TOKEN_STATE, detail.getState().getDisplayCode());
                tokenAccumulator.put(EventGenerator.TOKEN_NON_INTTRA_BOOKING, String.valueOf(detail.isNonInttraBooking()));
            }
        }else {
            tokenAccumulator.put(EventGenerator.TOKEN_IGNORED, "true");
        }
        return tokenAccumulator;
    }

}
