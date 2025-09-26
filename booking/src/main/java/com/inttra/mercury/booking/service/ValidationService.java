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
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.glassfish.hk2.api.Metadata;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE;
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
    public static final String INTTRA_ALIAS_OWNER = "1000";
    private final ReferenceDataService referenceDataService;
    private final NetworkParticipantService networkParticipantService;
    public static final String MARKS_AND_NUMBER_TOKEN_REGEX = "#\\$%";

    public static final MessageSupport messages = new MessageSupport("BookingState");
    public static final String ERROR_000304 = "000304";

    @Inject
    public ValidationService(
            final BookingLocator bookingLocator,
            final LocationEnrichment locationEnrichment,
            final PartyLocator partyLocator,
            final BookingAuthorizer bookingAuthorizer,
            final ValidationPlanFactory validationPlanFactory,
            final PartyValidations partyValidations,
            ReferenceDataService referenceDataService,
            final NetworkParticipantService networkParticipantService) {
        this.bookingLocator = bookingLocator;
        this.locationEnrichment = locationEnrichment;
        this.partyLocator = partyLocator;
        this.bookingAuthorizer = bookingAuthorizer;
        this.validationPlanFactory = validationPlanFactory;
        this.partyValidations = partyValidations;
        this.referenceDataService = referenceDataService;
        this.networkParticipantService = networkParticipantService;
    }

    public ValidationContext buildValidationContext(final InttraPrincipal actor,
                                                    final Contract contract,MetaData metaData) {
        // Party P would like to take action A on booking B with input I
        final BookingState state = contract.getBookingStateValue();
        if (state == null) {
            String message = ValidationError.builder(messages, ERROR_000304).build().calcDefaultMessage();
            throw new ResolutionException(ValidationService.ERROR_000304, message);
        }

        TransactionParty bookerParty;
        TransactionParty carrierParty;
        TransactionParty ownerResolvedParty;
        Booking booking;
        Set<TransactionParty> resolvedParties = new HashSet<>();
        Set<TransactionParty> nonCodedParties = new HashSet<>();

        if (state.isCarrierStatus()) {
            /*
            Carrier resolution sequence
            1. if InttraId is present, validate inttra company id
            2. if Alias is present,
               a. resolve the Alias by inttra as owner
               b. if step a doesn't resolve to a valid ID, then resolve carrier by scac
            */
            carrierParty = partyLocator.resolveCarrier(contract.getCarrier());
            partyValidations.verifyCarrier(contract.getCarrier(), carrierParty, state);
            enrichPartyContactInfoFromContract(carrierParty, contract);
            resolvedParties.add(carrierParty);
            ownerResolvedParty = carrierParty;
        } else {
            // Booker & Carrier Validation with Booker as Owner
            bookerParty = partyLocator.resolveParty(contract.getBooker(), INTTRA_ALIAS_OWNER);
            enrichBookerCountry(bookerParty);

            partyValidations.verifyBooker(contract.getBooker(), bookerParty, state);

            enrichPartyContactInfoFromContract(bookerParty, contract); // calling enrich after verifyBooker in partyValidations
            /*
            Carrier resolution sequence
            1. if InttraId is present, validate inttra company id
            2. if Alias is present,
               a. resolve the Alias by Booker as owner
               b. if step a doesn't resolve to a valid ID, then resolve the Alias by Inttra as as owner
               c. if step b doesn't resolve to a valid ID, then resolve carrier by scac
            */
            carrierParty = partyLocator.resolveCarrier(contract.getCarrier(), bookerParty.getPartyId());
            partyValidations.verifyCarrier(contract.getCarrier(), carrierParty, state);
            enrichPartyContactInfoFromContract(carrierParty, contract); // to update contacts for carrier party during Req Amend


            resolvedParties.add(bookerParty);
            resolvedParties.add(carrierParty);
            ownerResolvedParty = bookerParty;
        }

        String carrierPartyId = resolvedParties.stream()
                .filter(p -> p.calcPartyRole() == Carrier)
                .map(Party::getPartyId).findFirst().orElse(null);
        String bookerPartyId = resolvedParties.stream()
                .filter(p -> p.calcPartyRole() == Booker)
                .map(Party::getPartyId).findFirst().orElse(null);
        log.info("Booker Party resolved is {} and Carrier Party resolved is {} for wokflowId {}", bookerPartyId, carrierPartyId,Booking.getWorkflowId(metaData));

        // Format Marks And Numbers
        formatMarksAndNumbers(contract,metaData);
        //convert TNE UOM for Non RoRo/BB txns
        convertFromTNE(contract);

        try {
            booking  = bookingLocator.getBooking(carrierPartyId, bookerPartyId, contract);
        } catch (ResolutionException e) {
            throw new ResolutionException(e.getCode(),
                    e.getMessage(),
                    contract,
                    buildEnrichedAttributes(resolvedParties, Collections.emptyList()));
        } catch (BookingNotFoundException e) {
            throw new BookingNotFoundException(e.getCode(),
                    e.getMessage(),
                    contract,
                    buildEnrichedAttributes(resolvedParties, Collections.emptyList()));
        }

        resolvedParties.addAll(this.collectParties(contract, ownerResolvedParty, booking));
        nonCodedParties.addAll(this.collectNonCodedParties(contract, resolvedParties));

        if(Strings.isNullOrEmpty(bookerPartyId)) {
            bookerPartyId = resolvedParties.stream()
                    .filter(p -> p.calcPartyRole() == Booker)
                    .map(TransactionParty::getPartyId)
                    .findFirst()
                    .orElse(null);
        }
        final List<LocationAdditionalInfo> locationAdditionalInfos = this.locationEnrichment
                .enrichTransactionLocation(contract, ownerResolvedParty.getPartyId(), carrierPartyId, bookerPartyId);
        final Set<PackageType> packageTypeSet = this.collectPackageTypes(contract);
        final Set<ContainerType> containerTypeSet =  this.collectContainerTypes(contract);

        return new ValidationContext(actor, booking, resolvedParties, nonCodedParties, new HashSet<>(locationAdditionalInfos)
                , contract.getChannel(), packageTypeSet, containerTypeSet, networkParticipantService);
    }

    private void enrichBookerCountry(TransactionParty bookerParty) {
        if (bookerParty != null && bookerParty.getAddress() != null && bookerParty.getAddress().getCountry() != null
                && bookerParty.getAddress().getCountry().getCountryName() != null && bookerParty.getAddress().getCountry().getCountryCodeValue() == null) {
            Optional<Country> bookerCountry =
                    locationEnrichment.getCountryByName(bookerParty.getAddress().getCountry().getCountryName());
            if (bookerCountry.isPresent() && null != bookerCountry.get().getIdentifiers()) {
                Optional<CountryIdentifier> isoAlpha2Identifier =
                        bookerCountry.get().getIdentifiers().stream().filter(countryIdentifier -> CountryIdentifierType.ISOAlpha2 == countryIdentifier.getType()).findFirst();
                if (isoAlpha2Identifier.isPresent()) {
                    bookerParty.getAddress().getCountry().setCountryCodeValue(isoAlpha2Identifier.get().getValue());
                }
            }
        }
    }

    private void enrichPartyContactInfoFromContract(TransactionParty party, Contract contract) {
        if (contract instanceof BookingRequestContract) {
            BookingRequestContract requestContract  = (BookingRequestContract) contract;
            TransactionParty transactionParty = requestContract.getParty(party.calcPartyRole());
            if (null != transactionParty && null != transactionParty.getContacts()) {
                fixEmptyStringsInContactArrays(transactionParty.getContacts());
                party.setContacts(transactionParty.getContacts());
            }
        } else if (contract instanceof  ConfirmPendingMessage) {
            ConfirmPendingMessage confirmPendingMessage  = (ConfirmPendingMessage) contract;

            Optional<TransactionParty> transactionParty = confirmPendingMessage.getSinglePartyOfType(party.calcPartyRole());
            if (transactionParty.isPresent() ) { // update the carrier all the time
                fixEmptyStringsInContactArrays(transactionParty.get().getContacts());
                party.setContacts(transactionParty.get().getContacts());
            }
        }
    }

    /**
     * For API requests, some customer sending empty strings in these arrays.
     * Due to AWS SDK bug (current version 1.11.325) this converts to a null value.
     * Contacts now updated in transaction parties in Enriched Attribute
     * Latter is a root level object in DDB BookingDetail and this results in a AWS DDB exception
     * Customer was advised to not send empty string for such arrays. but they were sending API requests like this from start.
     * Can be removed once we upgrade AWS SDK
     */
    private void fixEmptyStringsInContactArrays(List<Contact> contacts) {
        if(contacts != null && !contacts.isEmpty()) {
            contacts.stream()
                    .forEach(contact -> {
                        if(contact.getPhones() != null && contact.getPhones().size() == 1 && contact.getPhones().get(0) != null && contact.getPhones().get(0).equalsIgnoreCase("")) {
                            contact.setPhones(Collections.emptyList());
                        }
                        if(contact.getFaxes() != null && contact.getFaxes().size() == 1 && contact.getFaxes().get(0) != null && contact.getFaxes().get(0).equalsIgnoreCase("")) {
                            contact.setFaxes(Collections.emptyList());
                        }
                        if(contact.getEmails() != null && contact.getEmails().size() == 1 && contact.getEmails().get(0) != null && contact.getEmails().get(0).equalsIgnoreCase("")) {
                            contact.setEmails(Collections.emptyList());
                        }
                    });
        }
    }

    private Set<TransactionParty> collectNonCodedParties(Contract contract, Set<TransactionParty> resolvedParties) {
        if(contract != null) {
            fixNonCodedPartyContacts(contract, resolvedParties);
            Set<TransactionParty> nonCodedParties = contract.getTransactionParties()
                    .stream()
                    .filter(p -> p != null
                            && p.calcPartyRole() != null
                            && resolvedParties != null && !resolvedParties.isEmpty()
                            && (p.getPartyINTTRACompanyId() == null || resolvedParties.stream()
                            .filter(rp -> rp.getPartyINTTRACompanyId() !=null)
                            .noneMatch(rp -> rp.getPartyINTTRACompanyId().equals(p.getPartyINTTRACompanyId())))
                    )
                    .map(p -> TransactionParty.builder()
                            .partyName1(p.getPartyName1())
                            .partyRole(p.getPartyRole())
                            .partyINTTRACompanyId(p.getPartyINTTRACompanyId())
                            .contacts(p.getContacts())
                            .build())
                    .collect(Collectors.toSet());
            return nonCodedParties;
        }else {
            return Collections.emptySet();
        }
    }

    private void fixNonCodedPartyContacts(Contract contract, Set<TransactionParty> resolvedParties) {
        Set<TransactionParty> nonCodedParties = contract.getTransactionParties()
                .stream()
                .filter(p -> p != null
                        && p.calcPartyRole() != null
                        && p.getPartyId() == null
                        && resolvedParties != null && !resolvedParties.isEmpty()
                        && !resolvedParties.contains(p)).collect(Collectors.toSet());

        nonCodedParties.stream().forEach(party -> {
            fixEmptyStringsInContactArrays(party.getContacts());
        });
    }

    private Set<TransactionParty> collectParties(Contract contract, TransactionParty resolvedOwnerParty, Booking booking) {
        Set<TransactionParty> resolvedParties = contract.getParties()
                .stream()
                .filter(p -> p != null
                        && p.calcPartyRole() != null
                        && p.calcPartyRole() != Carrier
                        && p.calcPartyRole() != resolvedOwnerParty.calcPartyRole())
                .map(x -> partyLocator.resolveParty(x, resolvedOwnerParty.getPartyId(), getLatestCustomerResolvedParties(booking)))
                .filter(p -> p != null && p.getPartyId() != null)
                .collect(Collectors.toSet());

        resolvedParties.stream().forEach(item -> {
            if (!Booker.name().equalsIgnoreCase(item.getPartyRole())) {
                enrichPartyContactInfoFromContract(item, contract);
            }
        });

        //Get HaulageParty
        contract.calcEquipment().stream().filter(Objects::nonNull)
                .forEach(equipment -> {
                    if (equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
                        equipment.getHaulage().getPoints().stream()
                                .filter(Objects::nonNull)
                                .forEach(haulagePoint -> {
                                    if (haulagePoint.getHaulageParty() != null && haulagePoint.getHaulageParty().calcPartyRole() != null) {
                                        TransactionParty resolvedParty = partyLocator.resolveParty(haulagePoint.getHaulageParty(), resolvedOwnerParty.getPartyId(), getLatestCustomerResolvedParties(booking));
                                        if (resolvedParty != null && !Strings.isNullOrEmpty(resolvedParty.getPartyId())) {
                                            resolvedParties.add(resolvedParty);
                                        }
                                    }
                                });
                    }
                });
        return resolvedParties;
    }

    private Set<PackageType> collectPackageTypes(Contract contract) {
        reArrangePackagesInLineItemOrder(contract);
        Set<PackageType> packageTypes = new HashSet<>();
        contract.calcPackageDetails().forEach(
                packageDetail -> {
                    //Outer
                    collectPackageType(packageTypes, packageDetail.calcPackageTypeCodeType(), packageDetail.getTypeValue());

                    //Inner
                    collectPackageType(packageTypes, packageDetail.calcPackageTypeCodeType(packageDetail.getInTypeCode()), packageDetail.getInTypeValue());

                    //Inner Inner
                    collectPackageType(packageTypes, packageDetail.calcPackageTypeCodeType(packageDetail.getInInTypeCode()), packageDetail.getInInTypeValue());
                }
        );
        return packageTypes;
    }

    private void collectPackageType(Set<PackageType> packageTypes, PackageTypeCodeType code, String value){
        if (code != null && StringUtils.isNotBlank(value) && PackageTypeCodeType.IMO != code) {
            Optional<PackageType> packageType = referenceDataService.getPackageType(code, value);
            packageType.ifPresent(packageTypes::add);
        } else if (code != null && StringUtils.isNotBlank(value) && PackageTypeCodeType.IMO == code) {
            Optional<PackageType> packageType = referenceDataService.getDangerousPackageType(code, value);
            packageType.ifPresent(packageTypes::add);
        }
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


    public ValidationContext validate(InttraPrincipal actor, BookingRequestContract bookingRequestContract, MetaData metaData) {
        log.info("Validating the booking Request /Amend contract from companyId {} for workflowId {}", actor.getCompanyId(),Booking.getWorkflowId(metaData));

        ValidationContext context = buildValidationContext(actor, bookingRequestContract,metaData);
        ValidationPlan<BookingRequestContract> plan = validationPlanFactory.newValidationPlan(bookingRequestContract, context);
        plan.execute(bookingRequestContract, context);

        if(context.getBooker() != null && context.getCarrier() != null) {
            bookingAuthorizer.checkAccess(context, bookingRequestContract);
        }

        return context;
    }

    // Pending Confirm Validate and Build context
    public ValidationContext validate(InttraPrincipal actor, ConfirmPendingMessage confirmPendingMessage,MetaData metaData) {
        log.info("Validating the booking pending or confirm from companyId {} for workflowId {}", actor.getCompanyId(),Booking.getWorkflowId(metaData));
        ValidationContext context = buildValidationContext(actor, confirmPendingMessage,metaData);

        ValidationPlan<ConfirmPendingMessage> plan = validationPlanFactory.newValidationPlan(confirmPendingMessage, context);
        plan.execute(confirmPendingMessage, context);

        //TODO What is the authorization for NON-INTTRA? There is no prior booking so current checkAccess isn't useful.
        if (context.getBooking() != null) {
            bookingAuthorizer.checkAccess(context, confirmPendingMessage);
        }

        return context;
    }


    public ValidationContext validate(InttraPrincipal actor, CancelMessage cancelMessage,MetaData metaData) {
        log.info("Validating the booking CancelMessage contract from companyId {} for workflowId {}", actor.getCompanyId(),Booking.getWorkflowId(metaData));

        ValidationContext context = buildValidationContext(actor, cancelMessage,metaData);
        ValidationPlan<CancelMessage> plan = validationPlanFactory.newValidationPlan(cancelMessage, context);
        plan.execute(cancelMessage, context);

        if(context.getBooker() != null && context.getCarrier() != null) {
            bookingAuthorizer.checkAccess(context, cancelMessage);
        }

        return context;
    }

    //separated validate method for decline/pending
    public ValidationContext validate(InttraPrincipal actor, DeclineReplaceMessage declineReplaceMessage,MetaData metaData) {
        log.info("Validating the booking Decline or Replace message contract from companyId {} for workflowId {}", actor.getCompanyId(),Booking.getWorkflowId(metaData));

        ValidationContext context = buildValidationContext(actor, declineReplaceMessage,metaData);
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

    public List<String> calcCarrierRules(InttraPrincipal actor, String carrierId, String bookerId, String placeOfReceiptLocationCode, String placeOfDeliveryLocationCode, Channel channel) {

        TransactionParty bookerParty = TransactionParty.builder().partyINTTRACompanyId(String.valueOf(bookerId)).partyRole(String.valueOf(PartyRole.Booker)).build();
        TransactionParty carrierParty = TransactionParty.builder().partyINTTRACompanyId(String.valueOf(carrierId)).partyRole(String.valueOf(PartyRole.Carrier)).build();

        BookingRequestContract request = new BookingRequestContract();
        request.setParties(CollectionSupport.list(
                carrierParty,
                bookerParty));
        request.setTransactionLocations(CollectionSupport.list(
                Location.builder().identifierValue(placeOfReceiptLocationCode).locationType(LocationType.PlaceOfReceipt).build(),
                Location.builder().identifierValue(placeOfDeliveryLocationCode).locationType(LocationType.PlaceOfDelivery).build()));
        request.setChannel(channel);

        Set<TransactionParty> resolvedParties = this.collectParties(request, bookerParty, null);
        resolvedParties.add(bookerParty);
        resolvedParties.add(carrierParty);

        final List<LocationAdditionalInfo> locationAdditionalInfos = locationEnrichment.enrichTransactionLocation(request, bookerId, carrierId, bookerId);

        // forces me to add null for the booking state. the context here being used to validate the OV from the API call
        // TODO if this API from CustomerBookingResource /ov/{carrierId} not being used then deprecate / remove this method
        ValidationContext context = new ValidationContext(actor, null, resolvedParties, null, new HashSet<>(locationAdditionalInfos), channel, Collections.emptySet(), Collections.emptySet(), networkParticipantService);

        return validationPlanFactory.calcCarrierRules(context).stream().map(x -> x.getRuleName()).collect(Collectors.toList());
    }

    private List<TransactionParty> getLatestCustomerResolvedParties(Booking booking) {
        if(booking != null) {
            BookingDetail latestCustomerBookingDetail = booking.getLatestCustomerBookingDetail();

            if (latestCustomerBookingDetail != null) {
                return latestCustomerBookingDetail.getEnrichedAttributes().getTransactionPartyList();
            }
        }
        return  null;
    }

    /*
    1. Added re arranging logic to ansi processing. Couldn't map in required order in ANSI IB Map due to conitvo limitations.
    2. Re arranging only if Inner and Inner Packages are present
    Ex:
     Package details Json from ANSI IB Map
       [
           { "pacckageType" : "OUTER", "lineNumber" : 1}
           { "pacckageType" : "OUTER", "lineNumber" : 2}
           { "pacckageType" : "INNER", "lineNumber" : 1}
           { "pacckageType" : "INNERINNER", "lineNumber" : 1}
           { "pacckageType" : "INNER", "lineNumber" : 2}
       ]

       after re arranging
       [
           { "pacckageType" : "OUTER", "lineNumber" : 1}
           { "pacckageType" : "INNER", "lineNumber" : 1}
           { "pacckageType" : "INNERINNER", "lineNumber" : 1}
           { "pacckageType" : "OUTER", "lineNumber" : 2}
           { "pacckageType" : "INNER", "lineNumber" : 2}
       ]
    */
    private void reArrangePackagesInLineItemOrder(Contract contract) {
        if (!contract.getBookingStateValue().isCarrierStatus() 
                && contract.calcPackageDetails().stream().allMatch(packageDetails -> packageDetails.getLineNumber() != null)
                && contract.calcPackageDetails().stream().anyMatch(packageDetails -> INNER.equals(packageDetails.getPackageType())
                        || INNERINNER.equals(packageDetails.getPackageType()))) {


            List<PackageDetails> reArrangedPackageDetails = new ArrayList<>();
            for (PackageDetails packageDetails : contract.calcPackageDetails()) {
                if (packageDetails.getPackageType() == null || SINGLELINE.equals(packageDetails.getPackageType())) {
                    reArrangedPackageDetails.add(packageDetails);
                }

                if (OUTER.equals(packageDetails.getPackageType())) {
                    reArrangedPackageDetails.add(packageDetails);
                    reArrangedPackageDetails.addAll(contract.calcPackageDetails().stream()
                            .filter(p -> !OUTER.equals(p.getPackageType()))
                            .filter(p -> packageDetails.getLineNumber().equals(p.getLineNumber()))
                            .collect(Collectors.toList()));
                }
            }
            contract.setPackageDetails(reArrangedPackageDetails);
        }
    }

    private void formatMarksAndNumbers(Contract contract,MetaData metaData) {
        if (contract instanceof BookingRequestContract) {
            List<PackageDetails> packageDetails = ((BookingRequestContract) contract).getPackageDetails();
            if (packageDetails != null && !packageDetails.isEmpty()) {
                packageDetails.forEach(packageDetail -> {
                    if (packageDetail.getMarksAndNumbers() != null && !packageDetail.getMarksAndNumbers().isEmpty()) {
                        packageDetail.getMarksAndNumbers().forEach(marksAndNumber -> {
                            log.info("MarksAndNumber received for parsing in ValidationService {} for workflowId {}",marksAndNumber,Booking.getWorkflowId(metaData));
                            if (marksAndNumber.getMarks() != null && !marksAndNumber.getMarks().isEmpty()) {
                                AtomicReference<List<String>> updatedMarks = new AtomicReference<>(new ArrayList<>());
                                marksAndNumber.getMarks().forEach(mark -> {
                                    if (mark != null) {
                                        updatedMarks.get().addAll(Stream.of(mark.split(MARKS_AND_NUMBER_TOKEN_REGEX))
                                                .map(st -> st.trim())
                                                .collect(Collectors.toList()));
                                    }
                                });
                                marksAndNumber.setMarks(updatedMarks.get());
                            }
                        });
                    }
                });
            }
        }
    }

    private void convertFromTNE(Contract contract) {
        if (!contract.isCargoBreakBulkIndicator() && !contract.isCargoRoRoIndicator()) {
            List<PackageDetails> packageDetails = null;
            List<Equipment> equipmentList = null;
            if (contract instanceof BookingRequestContract) {
                packageDetails = ((BookingRequestContract) contract).getPackageDetails();
                equipmentList = ((BookingRequestContract) contract).getEquipments();
            } else if (contract instanceof ConfirmPendingMessage) {
                packageDetails = ((ConfirmPendingMessage) contract).getPackageDetails();
                equipmentList = ((ConfirmPendingMessage) contract).getEquipments();
            }

            if (packageDetails != null && !packageDetails.isEmpty()) {
                for (PackageDetails packageDetail : packageDetails) {
                    if (packageDetail.getGoodsGrossWeight() != null) {
                        packageDetail.setGoodsGrossWeight(getConvertedWeight(packageDetail.getGoodsGrossWeight()));
                    }
                    if (packageDetail.getGoodsNetWeight() != null) {
                        packageDetail.setGoodsNetWeight(getConvertedWeight(packageDetail.getGoodsNetWeight()));
                    }
                    if (packageDetail.getSplitGoodsDetailsList() != null && packageDetail.getSplitGoodsDetailsList().size() > 0) {
                        for (SplitGoodsDetails splitGoodsDetail : packageDetail.getSplitGoodsDetailsList()) {
                            if (splitGoodsDetail.getGrossWeight() != null) {
                                splitGoodsDetail.setGrossWeight(getConvertedWeight(splitGoodsDetail.getGrossWeight()));
                            }
                        }
                    }
                    if (packageDetail.getDangerousGoods() != null && packageDetail.getDangerousGoods().size() > 0) {
                        for (DangerousGoods dangerousGoods : packageDetail.getDangerousGoods()) {
                            if (dangerousGoods.getNetNetWeight() != null) {
                                dangerousGoods.setNetNetWeight(getConvertedWeight(dangerousGoods.getNetNetWeight()));
                            }
                            if(dangerousGoods.getSplitGoodsDetails() != null && dangerousGoods.getSplitGoodsDetails().size() > 0){
                                for(SplitGoodsDetails splitGoodsDetail : dangerousGoods.getSplitGoodsDetails()){
                                    splitGoodsDetail.setGrossWeight(getConvertedWeight(splitGoodsDetail.getGrossWeight()));
                                }
                            }
                        }
                    }
                }
            }
            
            if(equipmentList != null && !equipmentList.isEmpty()) {
                for (Equipment equipment : equipmentList) {
                    if (equipment.getNetWeight() != null) {
                        equipment.setNetWeight(getConvertedWeight(equipment.getNetWeight()));
                    }
                }
            }
        }
    }
    
    public Weight getConvertedWeight(Weight weight){
        Weight convertedWeight = weight;
        try {
            if (weight != null && weight.getWeightType() != null && weight.getWeightType() == WeightType.TNE) {
                convertedWeight.setWeightType(WeightType.KGM);
                if (StringUtils.isNotBlank(weight.getWeightValue())) {
                    convertedWeight.setWeightValue(String.valueOf(new BigDecimal(weight.getWeightValue()).multiply(new BigDecimal(1000))));
                }
            }
        }catch (NumberFormatException e){
            log.error("NumberFormatException occurred while converting from TNE. Not propagating the error", e);
        }
        
        return convertedWeight;
    } 
    
}