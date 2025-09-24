package com.inttra.mercury.booking.service;

import java.util.Set;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.util.MetaData;
import jakarta.inject.Inject;

import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.SubmitterPartyValidator;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;

import org.apache.commons.lang3.StringUtils;

public class BookingAuthorizer {

    private static final MessageSupport messages = new MessageSupport("BookingAuthorizer");

    static final String CODE_285 = "285";

    static final String CODE_221009 = "221009";

    static final String CODE_221010 = "221010";

    static final String CODE_224016 = "224016";
    
    static final String CODE_200816 = "200816";

    private ConnectionsService connectionsService;
    private NetworkParticipantService networkParticipantService;
    private SubmitterPartyValidator submitterPartyValidator;

    @Inject
    public BookingAuthorizer(NetworkParticipantService networkParticipantService, ConnectionsService connectionsService,
                             SubmitterPartyValidator submitterPartyValidator) {
        this.connectionsService = connectionsService;
        this.networkParticipantService = networkParticipantService;
        this.submitterPartyValidator = submitterPartyValidator;
    }

    /**
     * Raise an AuthorizationException if the actor is not authorized for perform the work specified for the
     * supplied ValidationContext and Contract.
     */
    public void checkAccess(ValidationContext context, Contract contract) throws AuthorizationException {
        BookingState action = contract.getBookingStateValue();
        if (action.isCarrierStatus()) {
            checkCarrierAccess(context, contract);
        } else {
            checkCounterpartyAccess(context, contract);
        }
    }

    void checkCarrierAccess(ValidationContext context, Contract contract) throws AuthorizationException {

        // Allow brand swap: first carrier response do not have to validate
        boolean confirmDeclineExists = context.getBooking().getDetails().stream()
            .filter(d -> d.getState() == BookingState.CONFIRM || d.getState() == BookingState.DECLINE)
            .findFirst()
            .isPresent();
        if (!confirmDeclineExists) {
            // Skip validation
            return;
        }

        String existingCarrierId = context.getBooking().getCarrierId();
        String inboundCarrierId = context.getResolvedParties().get(PartyRole.Carrier).getPartyId();

        if (!existingCarrierId.equalsIgnoreCase(inboundCarrierId)) {
            throw new AuthorizationException(
                CODE_224016,
                messages.resolveMessage(
                CODE_224016,
                MessageSupport.newELContext(
                  "InttraReference",
                  contract.getInttraReference(),
                  "shipmentId",
                  contract.getCarrierReferenceNumber(),
                  "carrierId",
                  context.getCarrier().getPartyId())),
                contract,
                getEnrichedAttributes(context));
        }
    }

    boolean isActorAssociatedWithCounterParty(ValidationContext context) {

    	Set<String> actorOrgIds = networkParticipantService.getOrganizations(context.getActor().getCompanyId().toString())
    			.stream()
    			.map(x -> x.getInttraCompanyId())
    			.collect(Collectors.toSet());

    	//Do not use resolved parties as a check for same
    	Set<String> counterPartyOrgIds = context.getBooking()
                .calcValidRequestParties()
                .stream()
                .map(Party::getPartyId)
                .collect(Collectors.toSet());

    	actorOrgIds.retainAll(counterPartyOrgIds);

    	return !actorOrgIds.isEmpty();
    }

    void checkCounterpartyAccess(ValidationContext context, Contract contract)
        throws AuthorizationException {

        switch (contract.getBookingStateValue()) {

            case REQUEST:

                // #285: booker needs to be activated to submit bookings to the carrier
                if (!connectionsService.verify(context.getBooker().getPartyId(),
                        ConnectionType.CARRIER,
                        context.getCarrier().getPartyId())) {
                	throw new AuthorizationException(
                			CODE_285,
                			messages.resolveMessage(
                					CODE_285, MessageSupport.newELContext("context", context, "input", contract)),
                            contract,
                            getEnrichedAttributes(context));
                }
                if(!submitterPartyValidator.submitterPartyInHierarchy(context) 
                    && !submitterPartyValidator.submitterPartyInPartnershipRelation(context)){
                    if(StringUtils.isBlank (context.getActor().getCompanyName()) && context.getActor().getCompanyId() != null){
                        resolveActorCompanyName(context);
                    }
                    throw new AuthorizationException(
                        CODE_200816,
                        messages.resolveMessage(
                            CODE_200816, MessageSupport.newELContext("context", context, "input", contract)),
                        contract, 
                        getEnrichedAttributes(context));
                }
                break;

            case AMEND:

                // #221009: An amendment may only be submitted by one of the Booker Party, The Shipper Party or
                // the Forwarder Party as established in the Booking Request.   
                // Also allow if the API submitter party is in a parent-child relationship or has a partnership relationship 
                // with any of the Booker party, shipper party or forwarder party as established in the booking request.
                if (!isActorAssociatedWithCounterParty(context) 
                    && !submitterPartyValidator.submitterPartyInHierarchy(context) 
                    && !submitterPartyValidator.submitterPartyInPartnershipRelation(context)) {
                    if(StringUtils.isBlank (context.getActor().getCompanyName()) && context.getActor().getCompanyId() != null){
                        resolveActorCompanyName(context);
                    }
                	throw new AuthorizationException(
                			CODE_221009,
                			messages.resolveMessage(
                					CODE_221009, MessageSupport.newELContext("context", context, "input", contract)),
                            contract,
                            getEnrichedAttributes(context));
                }
                break;

            case CANCEL:

                // #221010: A cancellation may only be submitted by one of the Booker Party, The Shipper Party
                // or the Forwarder Party as established in the Booking Request
                // Also allow if the API submitter party is in a parent-child relationship or partnership replationship 
                // with any of the Booker party, shipper party or forwarder party as established in
                // the booking request.
                if (!isActorAssociatedWithCounterParty(context) 
                    && !submitterPartyValidator.submitterPartyInHierarchy(context)
                    && !submitterPartyValidator.submitterPartyInPartnershipRelation(context)) {
                    if(StringUtils.isBlank (context.getActor().getCompanyName()) && context.getActor().getCompanyId() != null){
                        resolveActorCompanyName(context);
                    }
                    throw new AuthorizationException(
                    		CODE_221010,
                    		messages.resolveMessage(
                    				CODE_221010, MessageSupport.newELContext("context", context, "input", contract)),
                            contract,
                            getEnrichedAttributes(context));
                }
                break;

            default:
                break;
        }
    }
    
    private EnrichedAttributes getEnrichedAttributes(ValidationContext context){
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.setTransactionLocationInfoList(context.getTransactionLocationAddInfoList().stream().collect(Collectors.toList()));
        enrichedAttributes.setTransactionPartyList(context.getResolvedParties().entrySet().stream().map(entry -> entry.getValue()).collect(Collectors.toList()));
        return enrichedAttributes;
    }
    
    private void resolveActorCompanyName(ValidationContext context){
        context.getActor()
            .setCompanyName(networkParticipantService.getByInttraCompanyId(context.getActor().getCompanyId().toString())
                                .map(participant -> participant.getName()).orElse("NoCompanyName"));
    }
}
