package com.inttra.mercury.booking.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;

@Slf4j
@Singleton
public class ValidationService {
  private static final String INTTRA_ALIAS_OWNER = "1000";
  private static final MessageSupport messages = new MessageSupport("PartyValidations");
  private static final String ERROR_221030_MESSAGE =
      messages.resolveMessage(PartyValidations.ERROR_221030, MessageSupport.newELContext());
  private static final String ERROR_215053_MESSAGE =
      messages.resolveMessage(PartyValidations.ERROR_215053, MessageSupport.newELContext());
  private static final String ERROR_221033_MESSAGE =
      messages.resolveMessage(PartyValidations.ERROR_221033, MessageSupport.newELContext());
  private static final String ERROR_221032_MESSAGE =
      messages.resolveMessage(PartyValidations.ERROR_221032, MessageSupport.newELContext());

  private final BookingLocator bookingLocator;
  private final LocationEnrichment locationEnrichment;
  private final PartyLocator partyLocator;
  private final BookingAuthorizer bookingAuthorizer;
  private final ValidationPlanFactory validationPlanFactory;

  @Inject
  public ValidationService(
      final BookingLocator bookingLocator,
      final LocationEnrichment locationEnrichment,
      final PartyLocator partyLocator,
      final BookingAuthorizer bookingAuthorizer,
      final ValidationPlanFactory validationPlanFactory) {
    this.bookingLocator = bookingLocator;
    this.locationEnrichment = locationEnrichment;
    this.partyLocator = partyLocator;
    this.bookingAuthorizer = bookingAuthorizer;
    this.validationPlanFactory = validationPlanFactory;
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

    final Set<Party> resolvedParties = this.collectParties(contract);
    final List<LocationAdditionalInfo> locationAdditionalInfos =
        this.locationEnrichment.enrichTransactionLocation(
            contract, contract.getBooker().getPartyId());
    final Booking booking =
        bookingLocator.getBooking(contract.getCarrier().getPartyId(), contract.getBooker().getPartyId(), contract);

    return new ValidationContext(actor, booking, resolvedParties, new HashSet<>(locationAdditionalInfos), channel);
  }

  //separated validate method for decline
  public ValidationContext validate(
      InttraPrincipal actor, DeclineMessage declineMessage, Channel channel) {
      log.debug("Validating the booking Decline message contract from companyId {}", actor.getCompanyId());

    ValidationContext context = buildDeclineValidationContext(actor, declineMessage, channel);
    ValidationPlan<DeclineMessage> plan = validationPlanFactory.newValidationPlan(declineMessage, context);
    plan.execute(declineMessage, context);

    if (!context.hasValidationError()) {
      bookingAuthorizer.checkAccess(context, declineMessage);
    }
    return context;
  }

  public ValidationContext buildDeclineValidationContext(final InttraPrincipal actor,
                                                         final DeclineMessage declineMessage, final Channel channel) {
    // Party P would like to take action A on booking B with input I
    final BookingState action = declineMessage.getBookingStateValue();
    if (action == null) {
      throw new IllegalArgumentException(
          String.format("Can't determine action for contract %s", declineMessage));
    }

    if (declineMessage.getCarrier() == null) {
      throw new ResolutionException(PartyValidations.ERROR_215053, ERROR_215053_MESSAGE);
    }

    // TODO Remove this once Raghul adds CompanyName to InttraPrincipal.
    Party actorParty =
        partyLocator.resolveParty(
            SimpleParty.builder()
            .partyRole(PartyRole.Requestor)
            .partyId(String.valueOf(actor.getCompanyId()))
            .build(), null);
    actor.setCompanyName(actorParty.getPartyName());

    Party resolvedCarrier =
        resolvePartyAndVerify(
            new PartyRequestParams(declineMessage.getCarrier(), INTTRA_ALIAS_OWNER));

    if (resolvedCarrier == null || StringUtils.isBlank(resolvedCarrier.getPartyId())) {
      throw new ResolutionException(PartyValidations.ERROR_221032, ERROR_221032_MESSAGE);
    }
    final Set<Party> resolvedParties = new HashSet<>();
    resolvedParties.add(resolvedCarrier);

    final Booking booking =
        bookingLocator.getBooking(declineMessage.getCarrier().getPartyId(), null, declineMessage);

    return new ValidationContext(actor, booking, resolvedParties, null, channel);
  }

  private Set<Party> collectParties(Contract contract) {
    if (contract.getBooker() == null) {
      throw new ResolutionException(PartyValidations.ERROR_221030, ERROR_221030_MESSAGE);
    }
    if (contract.getCarrier() == null) {
      throw new ResolutionException(PartyValidations.ERROR_215053, ERROR_215053_MESSAGE);
    }

    final Set<PartyRequestParams> partyRequestParams = new HashSet<>();
    Party resolvedBooker =
        resolvePartyAndVerify(new PartyRequestParams(contract.getBooker(), INTTRA_ALIAS_OWNER));
    Set<PartyRequestParams> otherPartyRequestParams =
        contract
            .getParties()
            .stream()
            .filter(p -> p != null && p.calcPartyRole() != Booker)
            .map(p -> new PartyRequestParams(p, resolvedBooker.getPartyId()))
            .collect(Collectors.toSet());
    partyRequestParams.addAll(otherPartyRequestParams);

    // Get parties in parallel
    Set<Party> resolvedParties =
        partyRequestParams
            .stream()
            .map(this::resolvePartyAndVerify)
            .filter(p -> p != null)
            .collect(Collectors.toSet());
    resolvedParties.add(resolvedBooker);
    return resolvedParties;
  }

  private Party resolvePartyAndVerify(PartyRequestParams partyRequestParams) {
    final PartyRole partyRole = partyRequestParams.getParty().calcPartyRole();
    final Party resolvedParty =
        partyLocator.resolveParty(partyRequestParams.getParty(), partyRequestParams.getOwnerInttraCompanyId());

    if (partyRole == Booker) {
      if (resolvedParty == null) {
        throw new ResolutionException(PartyValidations.ERROR_221033, ERROR_221033_MESSAGE);
      } else if (resolvedParty.getPartyId() == null) {
        if (StringUtils.isNotBlank(partyRequestParams.getParty().getPartyId())) {
          throw new ResolutionException(
        		  PartyValidations.ERROR_215067,
              messages.resolveMessage(
                  PartyValidations.ERROR_215067,
                  MessageSupport.newELContext(
                      "partyId",
                      partyRequestParams.getParty().getPartyId(),
                      "partyRole",
                      Booker)));
        } else if (StringUtils.isNotBlank(partyRequestParams.getParty().getPartyAlias())) {
          throw new ResolutionException(
        		  PartyValidations.ERROR_221037,
              messages.resolveMessage(
                  PartyValidations.ERROR_221037,
                  MessageSupport.newELContext(
                      "partyAlias",
                      partyRequestParams.getParty().getPartyAlias(),
                      "partyRole",
                      Booker)));
        }
      }
    } else if (partyRole == Carrier && resolvedParty == null) {
      throw new ResolutionException(PartyValidations.ERROR_221032, ERROR_221032_MESSAGE);
    }
    return resolvedParty;
  }

  @AllArgsConstructor
  @Data
  private static class PartyRequestParams {
    private Party party;
    private String ownerInttraCompanyId;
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

  public ValidationContext buildValidationContext(final InttraPrincipal actor, final ConfirmPendingMessage confirmPendingMessage, final Channel channel) {
    // Party P would like to take action A on booking B with input I
    final BookingState action = confirmPendingMessage.getBookingStateValue();
    if (action == null) {
      throw new IllegalArgumentException(
              String.format("Can't determine action for contract %s", confirmPendingMessage));
    }

    Party actorParty =
            partyLocator.resolveParty(
                    SimpleParty.builder()
                    .partyRole(PartyRole.Requestor)
                    .partyId(String.valueOf(actor.getCompanyId()))
                    .build(), null);
    actor.setCompanyName(actorParty.getPartyName());
    final Set<Party> resolvedParties = this.collectParties(confirmPendingMessage);
    String carrierPartyId = null;
    String bookerPartyId = null;
    Optional<Party> resolvedCarrierParty = resolvedParties.stream().filter(p -> p.calcPartyRole() == Carrier).findFirst();
    Optional<Party> resolvedBookerParty = resolvedParties.stream().filter(p -> p.calcPartyRole() == Booker).findFirst();

    if (resolvedCarrierParty.isPresent()) {
      carrierPartyId = resolvedCarrierParty.get().getPartyId();
    }
    if (resolvedBookerParty.isPresent()) {
      bookerPartyId = resolvedBookerParty.get().getPartyId();
    }
    final List<LocationAdditionalInfo> locationAdditionalInfos =
            this.locationEnrichment.enrichTransactionLocation(confirmPendingMessage,carrierPartyId);
    final Booking booking =
            bookingLocator.getBooking(carrierPartyId, bookerPartyId, confirmPendingMessage);

    return new ValidationContext(
            actor, booking, resolvedParties, new HashSet<>(locationAdditionalInfos), channel);
  }
}
