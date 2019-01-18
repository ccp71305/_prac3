package com.inttra.mercury.booking.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.exceptions.BookingNotFoundException;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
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
  private final ReferenceDataService referenceDataService;

    @Inject
    public ValidationService(
        final BookingLocator bookingLocator,
        final LocationEnrichment locationEnrichment,
        final PartyLocator partyLocator,
        final BookingAuthorizer bookingAuthorizer,
        final ValidationPlanFactory validationPlanFactory,
        final PartyValidations partyValidations,
        ReferenceDataService referenceDataService) {
        this.bookingLocator = bookingLocator;
        this.locationEnrichment = locationEnrichment;
        this.partyLocator = partyLocator;
        this.bookingAuthorizer = bookingAuthorizer;
        this.validationPlanFactory = validationPlanFactory;
        this.partyValidations = partyValidations;
        this.referenceDataService = referenceDataService;
    }

    public ValidationContext buildValidationContext(final InttraPrincipal actor,
                                                    final Contract contract, final Channel channel) {
        // Party P would like to take action A on booking B with input I
        final BookingState state = contract.getBookingStateValue();
        if (state == null) {
            throw new IllegalArgumentException(
                    String.format("Can't determine action for contract %s", contract));
        }

        TransactionParty bookerParty;
        TransactionParty carrierParty;
        TransactionParty ownerResolvedParty;

        if (state.isCarrierStatus()) {
            // Carrier Validation
            carrierParty = partyLocator.resolveParty(contract.getCarrier(), INTTRA_ALIAS_OWNER);
            partyValidations.verifyCarrier(contract.getCarrier(), carrierParty, state);
            ownerResolvedParty = carrierParty;
        } else {
            // Booker & Carrier Validation with Booker as Owner
            bookerParty = partyLocator.resolveParty(contract.getBooker(), INTTRA_ALIAS_OWNER);
            partyValidations.verifyBooker(contract.getBooker(), bookerParty, state);
            carrierParty = partyLocator.resolveParty(contract.getCarrier(), bookerParty.getPartyId());
            partyValidations.verifyCarrier(contract.getCarrier(), carrierParty, state);
            ownerResolvedParty = bookerParty;
        }

        final Set<TransactionParty> resolvedParties = this.collectParties(contract, ownerResolvedParty);
        final List<LocationAdditionalInfo> locationAdditionalInfos = this.locationEnrichment
                .enrichTransactionLocation(contract, ownerResolvedParty.getPartyId());

        final Set<PackageType> packageTypeSet = this.collectPackageTypes(contract);
        final Set<ContainerType> containerTypeSet =  this.collectContainerTypes(contract);

        String carrierPartyId = resolvedParties.stream()
                .filter(p -> p.calcPartyRole() == Carrier)
                .map(Party::getPartyId).findFirst().orElse(null);
        String bookerPartyId = resolvedParties.stream()
                .filter(p -> p.calcPartyRole() == Booker)
                .map(Party::getPartyId).findFirst().orElse(null);

        try {
            final Booking booking = bookingLocator.getBooking(carrierPartyId, bookerPartyId, contract);
            return new ValidationContext(actor, booking, resolvedParties, new HashSet<>(locationAdditionalInfos)
                , channel, packageTypeSet, containerTypeSet);
        } catch (ResolutionException e) {
            throw new ResolutionException(e.getCode(),
                    e.getMessage(),
                    contract,
                    buildEnrichedAttributes(resolvedParties, locationAdditionalInfos));
        } catch (BookingNotFoundException e) {
            throw new BookingNotFoundException(e.getCode(),
                    e.getMessage(),
                    contract,
                    buildEnrichedAttributes(resolvedParties, locationAdditionalInfos));
        }
    }

    private Set<TransactionParty> collectParties(Contract contract, TransactionParty resolvedOwnerParty) {
        // Get parties in parallel
        Set<TransactionParty> resolvedParties = contract.getParties().stream()
                .filter(p -> p != null && p.calcPartyRole() != null && p.calcPartyRole() != resolvedOwnerParty.calcPartyRole())
                .map(p -> partyLocator.resolveParty(p, resolvedOwnerParty.getPartyId()))
                .filter(p -> p != null && p.getPartyId() != null)
                .collect(Collectors.toSet());
        resolvedParties.add(resolvedOwnerParty);

        //Get HaulageParty
        contract.calcEquipment().stream().filter(Objects::nonNull)
                .forEach(equipment -> {
                    if (equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
                        equipment.getHaulage().getPoints().stream().filter(Objects::nonNull)
                                .forEach(haulagePoint -> {
                                    TransactionParty resolvedParty = partyLocator.resolveParty(haulagePoint.getHaulageParty(), resolvedOwnerParty.getPartyId());
                                    if (resolvedParty != null && !Strings.isNullOrEmpty(resolvedParty.getPartyId())) {
                                        resolvedParties.add(resolvedParty);
                                    }
                                });
                    }
                });
        return resolvedParties;
    }

    private Set<PackageType> collectPackageTypes(Contract contract) {
       return contract.calcPackageDetails().stream().filter(Objects::nonNull)
                .map(packageDetail -> referenceDataService.getPackageType(packageDetail.calcPackageTypeCodeType(), packageDetail.getTypeValue()))
                .filter(pkDet -> pkDet.isPresent())
                .map(pkDet -> pkDet.get())
                .collect(Collectors.toSet());
    }

    private Set<ContainerType> collectContainerTypes(Contract contract) {
        return contract.calcEquipment().stream().filter(Objects::nonNull)
            .map(Equipment::getEquipmentSizeCode).filter(Objects::nonNull)
            .filter(equipmentSizeCode -> EquipmentSizeCodeType.ISO.equals(equipmentSizeCode.getSizeCodeType()))
            .map(equipmentSizeCode -> referenceDataService.getContainerGroupType(equipmentSizeCode.getSizeCodeValue()))
            .filter(containerType -> containerType.isPresent())
            .map(containerType -> containerType.get())
            .collect(Collectors.toSet());
    }


    public ValidationContext validate(InttraPrincipal actor, BookingRequestContract bookingRequestContract, Channel channel) {
        log.debug("Validating the booking Request contract from companyId {}", actor.getCompanyId());

        ValidationContext context = buildValidationContext(actor, bookingRequestContract, channel);
        ValidationPlan<BookingRequestContract> plan = validationPlanFactory.newValidationPlan(bookingRequestContract, context);
        plan.execute(bookingRequestContract, context);

        if(context.getBooker() != null && context.getCarrier() != null) {
            bookingAuthorizer.checkAccess(context, bookingRequestContract);
        }

        return context;
    }

    // Pending Confirm Validate and Build context
    public ValidationContext validate(InttraPrincipal actor, ConfirmPendingMessage confirmPendingMessage, Channel channel) {
        log.debug("Validating the booking pending or confirm from companyId {}", actor.getCompanyId());
        ValidationContext context = buildValidationContext(actor, confirmPendingMessage, channel);

        ValidationPlan<ConfirmPendingMessage> plan = validationPlanFactory.newValidationPlan(confirmPendingMessage, context);
        plan.execute(confirmPendingMessage, context);
        
        //TODO What is the authorization for NON-INTTRA? There is no prior booking so current checkAccess isn't useful. 
        if (context.getBooking() != null) {
            bookingAuthorizer.checkAccess(context, confirmPendingMessage);
        }

        return context;
    }


    public ValidationContext validate(InttraPrincipal actor, CancelMessage cancelMessage, Channel channel) {
        log.debug("Validating the booking CancelMessage contract from companyId {}", actor.getCompanyId());

        ValidationContext context = buildValidationContext(actor, cancelMessage, channel);
        ValidationPlan<CancelMessage> plan = validationPlanFactory.newValidationPlan(cancelMessage, context);
        plan.execute(cancelMessage, context);

        if(context.getBooker() != null && context.getCarrier() != null) {
            bookingAuthorizer.checkAccess(context, cancelMessage);
        }

        return context;
    }

    //separated validate method for decline/pending
    public ValidationContext validate(InttraPrincipal actor, DeclineReplaceMessage declineReplaceMessage, Channel channel) {
        log.debug("Validating the booking Decline or Replace message contract from companyId {}", actor.getCompanyId());

        ValidationContext context = buildValidationContext(actor, declineReplaceMessage, channel);
        ValidationPlan<DeclineReplaceMessage> plan = validationPlanFactory.newValidationPlan(declineReplaceMessage, context);
        plan.execute(declineReplaceMessage, context);

        //TODO What is the authorization for NON-INTTRA? There is no prior booking so current checkAccess isn't useful.
        if (context.getBooking() != null) {
            bookingAuthorizer.checkAccess(context, declineReplaceMessage);
        }
        return context;
    }


    private EnrichedAttributes buildEnrichedAttributes(Set<TransactionParty> resolvedParties, List<LocationAdditionalInfo> locationAdditionalInfos){
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.setTransactionLocationInfoList(locationAdditionalInfos);
        enrichedAttributes.setTransactionPartyList(new ArrayList<>(resolvedParties));
        return enrichedAttributes;
    }
}
