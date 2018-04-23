package com.inttra.mercury.booking.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.inbound.cancel.SimpleCancelMessage;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.*;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import io.searchbox.core.Validate;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;

@Slf4j
@Singleton
public class ValidationService {

  private final BookingLocator bookingLocator;
  private final LocationEnrichment locationEnrichment;
  private final PartyLocator partyLocator;
  private final BookingAuthorizer bookingAuthorizer;
  private final ValidationPlanFactory validationPlanFactory;
  private final PartyValidations partyValidations;
  private static final String INTTRA_ALIAS_OWNER = "1000";

  @Inject
  public ValidationService(
      final BookingLocator bookingLocator,
      final LocationEnrichment locationEnrichment,
      final PartyLocator partyLocator,
      final BookingAuthorizer bookingAuthorizer,
      final ValidationPlanFactory validationPlanFactory,
      final PartyValidations partyValidations) {
    this.bookingLocator = bookingLocator;
    this.locationEnrichment = locationEnrichment;
    this.partyLocator = partyLocator;
    this.bookingAuthorizer = bookingAuthorizer;
    this.validationPlanFactory = validationPlanFactory;
    this.partyValidations = partyValidations;
  }

  public ValidationContext validate(InttraPrincipal actor, SimpleCancelMessage simpleCancelMessage, Booking booking, Channel channel) {

    //Convert  previous booking into cancel payload
    return validate(actor,requestToCancelPojo(simpleCancelMessage,booking),channel);
  }

  public ValidationContext validate(InttraPrincipal actor, CancelMessage cancelMessage, Channel channel) {
    log.debug("Validating the booking CancelMessage contract from companyId {}", actor.getCompanyId());

    ValidationContext context = buildValidationContext(actor, cancelMessage, channel);
    ValidationPlan<CancelMessage> plan = validationPlanFactory.newValidationPlan(cancelMessage, context);
    plan.execute(cancelMessage, context);

    if (!context.hasValidationError()) {
      bookingAuthorizer.checkAccess(context, cancelMessage);
    }
    return context;
  }

    public ValidationContext validate(InttraPrincipal actor, BookingRequestContract bookingRequestContract, Channel channel) {
        log.debug("Validating the booking Request contract from companyId {}", actor.getCompanyId());

        ValidationContext context = buildValidationContext(actor, bookingRequestContract, channel);
        ValidationPlan<BookingRequestContract> plan = validationPlanFactory.newValidationPlan(bookingRequestContract, context);
        plan.execute(bookingRequestContract, context);

        if (!context.hasValidationError()) {
            bookingAuthorizer.checkAccess(context, bookingRequestContract);
        }
        return context;
    }

  public ValidationContext buildValidationContext (final InttraPrincipal actor,
                                                   final Contract contract, final Channel channel) {
    // Party P would like to take action A on booking B with input I
    final BookingState action = contract.getBookingStateValue();
    if (action == null) {
      throw new IllegalArgumentException(
          String.format("Can't determine action for contract %s", contract));
    }

    // TODO Remove this once Raghul adds CompanyName to InttraPrincipal.
    Party actorParty =
        partyLocator.resolveParty(
            SimpleParty.builder()
            .partyRole(PartyRole.Requestor)
            .partyId(String.valueOf(actor.getCompanyId()))
            .build(), null);
    actor.setCompanyName(actorParty.getPartyName());

    Party bookerParty;
    Party carrierParty;
    Party ownerResolvedParty;

      if (contract.getBookingStateValue().isCarrierStatus()) {
          // Carrier Validation
          carrierParty = partyLocator.resolveParty(contract.getCarrier(), INTTRA_ALIAS_OWNER);
          partyValidations.verifyCarrier(contract.getCarrier(), carrierParty, contract.getBookingStateValue());
          ownerResolvedParty = carrierParty;
      } else {
          // Booker & Carrier Validation with Booker as Owner
          bookerParty = partyLocator.resolveParty(contract.getBooker(), INTTRA_ALIAS_OWNER);
          partyValidations.verifyBooker(contract.getBooker(), bookerParty, contract.getBookingStateValue());
          carrierParty = partyLocator.resolveParty(contract.getCarrier(), bookerParty.getPartyId());
          partyValidations.verifyCarrier(contract.getCarrier(), carrierParty, contract.getBookingStateValue());
          ownerResolvedParty = bookerParty;
      }

    final Set<Party> resolvedParties = this.collectParties(contract,ownerResolvedParty);
    final List<LocationAdditionalInfo> locationAdditionalInfos = this.locationEnrichment
        .enrichTransactionLocation(contract, ownerResolvedParty.getPartyId());

      String carrierPartyId = resolvedParties.stream()
              .filter(p -> p.calcPartyRole() == Carrier)
              .map(Party::getPartyId).findFirst().orElse(null);
      String bookerPartyId = resolvedParties.stream()
              .filter(p -> p.calcPartyRole() == Booker)
              .map(Party::getPartyId).findFirst().orElse(null);
      ;

    final Booking booking = bookingLocator.getBooking(carrierPartyId, bookerPartyId, contract);
    return new ValidationContext(actor, booking, resolvedParties, new HashSet<>(locationAdditionalInfos), channel);
  }

  //separated validate method for decline
  public ValidationContext validate(
      InttraPrincipal actor, DeclineMessage declineMessage, Channel channel) {
      log.debug("Validating the booking Decline message contract from companyId {}", actor.getCompanyId());

    ValidationContext context = buildValidationContext(actor, declineMessage, channel);
    ValidationPlan<DeclineMessage> plan = validationPlanFactory.newValidationPlan(declineMessage, context);
    plan.execute(declineMessage, context);

    if (!context.hasValidationError()) {
      bookingAuthorizer.checkAccess(context, declineMessage);
    }
    return context;
  }

  private Set<Party> collectParties(Contract contract,Party resolvedOwnerParty) {
    // Get parties in parallel
    Set<Party> resolvedParties = contract.getParties().stream()
        .filter(p -> p != null && p.calcPartyRole() != resolvedOwnerParty.calcPartyRole())
        .map(p -> partyLocator.resolveParty(p,resolvedOwnerParty.getPartyId()))
        .filter(p -> p != null && p.getPartyId() != null)
        .collect(Collectors.toSet());
    resolvedParties.add(resolvedOwnerParty);
    return resolvedParties;
  }

  // Pending Confirm Validate and Build context
  public ValidationContext validate(InttraPrincipal actor, ConfirmPendingMessage confirmPendingMessage, Channel channel) {
    log.debug("Validating the booking pending or confirm from companyId {}", actor.getCompanyId());
    ValidationContext context = buildValidationContext(actor, confirmPendingMessage, channel);

    ValidationPlan<ConfirmPendingMessage> plan = validationPlanFactory.newValidationPlan(confirmPendingMessage, context);
    plan.execute(confirmPendingMessage, context);

    if (!context.hasValidationError()) {
      bookingAuthorizer.checkAccess(context, confirmPendingMessage);
    }
    return context;
  }

  private CancelMessage requestToCancelPojo(SimpleCancelMessage simpleCancelMessage, Booking booking)
  {
    BookingDetail detail = booking.getDetails().stream().findFirst().get();
    CancelMessage  cancelMessage = new CancelMessage();
    cancelMessage.setBookingState(BookingState.CANCEL.name());
    cancelMessage.setMessageDate(simpleCancelMessage.getMessageDate());
    cancelMessage.setCreationDate(booking.calcCreatedDateUtc());
    cancelMessage.setInttraReference(simpleCancelMessage.getInttraReferenceNumber());
    cancelMessage.setGeneralComments(simpleCancelMessage.getComments());
    cancelMessage.setParties(detail.getPayload().getTransactionParties());
    return  cancelMessage;
  }
}
