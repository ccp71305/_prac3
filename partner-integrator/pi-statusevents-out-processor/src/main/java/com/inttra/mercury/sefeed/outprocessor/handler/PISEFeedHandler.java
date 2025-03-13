package com.inttra.mercury.sefeed.outprocessor.handler;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.schema.visibility.core.v1.EventCategoryValues;
import com.inttra.mercury.common.schema.visibility.core.v1.EventSourceValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.LocationTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPISETransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventLocIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartiesWithAccessType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierRoleValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTransactionTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIReportingEntityIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIShortLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.SETransLocDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.SETransLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.SETransLocLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocModeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocVesselType;
import com.inttra.mercury.common.util.CJAXBContextFactory;
import com.inttra.mercury.common.util.CVisibilityConstants;
import com.inttra.mercury.sefeed.outprocessor.dao.BookingDao;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDateType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselDetail;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import jakarta.inject.Singleton;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class PISEFeedHandler {

    public static final String INTTRA_COMPANY_ID = "1000";
    private static final Set<String> ALLOWED_PARTIES = Arrays.stream(PIPartyIdentifierRoleValues.values()).map(Enum::name).collect(Collectors.toSet());
    private static final Set<String> ALLOWED_REFERENCES = new HashSet<>(Arrays.asList(ReferenceType.CarrierBookingReference.name(), ReferenceType.BillOfLadingNumber.name()/*, ReferenceType.FreightForwarderRefNumber.name(), ReferenceType.ShipmentID.name()*/));

    private final BookingDao bookingDao;

    @Inject
    public PISEFeedHandler(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    private static String getLocationSystemLiteral(Geography geography) {
        StringBuilder locationSystemLiteral = new StringBuilder();
        if (StringUtils.isNotBlank(geography.getLocationName())) {
            locationSystemLiteral.append(geography.getLocationName());
        }

        if (StringUtils.isNotBlank(geography.getSubdivisionName())) {
            if (!locationSystemLiteral.isEmpty() && locationSystemLiteral.lastIndexOf(",") != locationSystemLiteral.length() - 1) {
                locationSystemLiteral.append(", ");
            }
            locationSystemLiteral.append(geography.getSubdivisionName());
        }

        if (StringUtils.isNotBlank(geography.getCountryName())) {
            if (!locationSystemLiteral.isEmpty() && locationSystemLiteral.lastIndexOf(",") != locationSystemLiteral.length() - 1) {
                locationSystemLiteral.append(", ");
            }
            locationSystemLiteral.append(geography.getCountryName());
        }
        return locationSystemLiteral.toString();
    }

    private static void get4FParties(PIPartiesWithAccessType partiesWithAccess, ContainerEventEnrichedProperties enrichedProperties) {
        if (enrichedProperties.getRequestedRecipients() != null) {
            enrichedProperties.getRequestedRecipients().forEach(fourFParty -> {
                Optional<PIPartyIdentifierType> existingParty =
                        partiesWithAccess.getPartyIdentifier().stream().filter(item -> item.getValue().equals(fourFParty.getInttraCompanyId())).findFirst();
                if (existingParty.isEmpty()) {
                    final PIPartyIdentifierType party = new PIPartyIdentifierType();
                    party.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                    //party.setTransactionType(PIPartyIdentifierTransactionTypeValues.FF);
                    party.setValue(fourFParty.getInttraCompanyId());
                    partiesWithAccess.getPartyIdentifier().add(party);
                }
            });
        }
    }

    private static void getNonBookingMatchedParties(PIPartiesWithAccessType partiesWithAccess, Set<String> bkMatchedParties, ContainerEventEnrichedProperties enrichedProperties) {
        if (enrichedProperties.getRecipientCompanyIds() != null) {
            enrichedProperties.getRecipientCompanyIds().stream().filter(partyId -> !bkMatchedParties.contains(partyId) && !INTTRA_COMPANY_ID.equals(partyId)).forEach(partyId -> {
                Optional<PIPartyIdentifierType> existingParty = partiesWithAccess.getPartyIdentifier().stream().filter(item -> item.getValue().equals(partyId)).findFirst();
                if (existingParty.isEmpty()) {
                    final PIPartyIdentifierType party = new PIPartyIdentifierType();
                    party.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                    party.setValue(partyId);
                    partiesWithAccess.getPartyIdentifier().add(party);
                }
            });
        }
    }

    private static void getBookingParties(Booking booking, PIPartiesWithAccessType partiesWithAccess,
                                          Set<String> bkMatchedParties, ContainerEventEnrichedProperties enrichedProperties) {
        final Set<String> addedRoles = new HashSet<>();
        final Set<String> bkCompaniesWithoutRole = new HashSet<>();
        if (booking != null) {
            List<TransactionParty> bkParties;
            if (booking.isCoreBooking()) {
                bkParties = booking.calcAllHeaderParties();
            } else {
                bkParties = booking.calcAllHeaderPartiesFromEnrichedAttributes();
            }
            bkParties.stream().filter(party -> ALLOWED_PARTIES.contains(party.getPartyRole())
                    && party.getPartyINTTRACompanyId() != null).forEach(party -> {
                final PIPartyIdentifierType identifierType = new PIPartyIdentifierType();
                identifierType.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                if (!addedRoles.contains(party.getPartyRole())) {
                    identifierType.setTransactionType(PIPartyIdentifierTransactionTypeValues.Booking);
                    identifierType.setRole(PIPartyIdentifierRoleValues.fromValue(party.getPartyRole()));
                }
                if (identifierType.getRole() == null) {
                    if (bkCompaniesWithoutRole.contains(party.getPartyINTTRACompanyId())) {
                        return;
                    }
                    bkCompaniesWithoutRole.add(party.getPartyINTTRACompanyId());
                }

                identifierType.setValue(party.getPartyINTTRACompanyId());
                partiesWithAccess.getPartyIdentifier().add(identifierType);
                bkMatchedParties.add(party.getPartyINTTRACompanyId());
                addedRoles.add(party.getPartyRole());
            });
        } else if (enrichedProperties.getMatchedBookings() != null) {
            enrichedProperties.getMatchedBookings().stream().findFirst().ifPresent(matchedBooking -> {
                        if (matchedBooking.getBookingParties() != null) {
                            for (com.inttra.mercury.visibility.common.model.containerEvent.TransactionParty party : matchedBooking.getBookingParties()) {
                                if (ALLOWED_PARTIES.contains(party.getPartyRole())
                                        && party.getPartyINTTRACompanyId() != null) {
                                    final PIPartyIdentifierType identifierType = new PIPartyIdentifierType();
                                    identifierType.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                                    if (!addedRoles.contains(party.getPartyRole())) {
                                        identifierType.setTransactionType(PIPartyIdentifierTransactionTypeValues.Booking);
                                        identifierType.setRole(PIPartyIdentifierRoleValues.fromValue(party.getPartyRole()));
                                    }
                                    if (identifierType.getRole() == null) {
                                        if (bkCompaniesWithoutRole.contains(party.getPartyINTTRACompanyId())) {
                                            continue;
                                        }
                                        bkCompaniesWithoutRole.add(party.getPartyINTTRACompanyId());
                                    }

                                    identifierType.setValue(party.getPartyINTTRACompanyId());
                                    partiesWithAccess.getPartyIdentifier().add(identifierType);
                                    bkMatchedParties.add(party.getPartyINTTRACompanyId());
                                    addedRoles.add(party.getPartyRole());
                                }
                            }
                        }
                    });
        }
    }

    private static void setForwardersReferenceNumber(List<PIEventReferenceType> referenceList, String freightForwarderReferenceNumber) {
        if (StringUtils.isNotBlank(freightForwarderReferenceNumber) && referenceList != null) {
            PIEventReferenceType frieghtForwarderReference = referenceList.stream().filter(Objects::nonNull).filter(ref -> PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER.equals(ref.getType())).findFirst().orElse(null);

            if (frieghtForwarderReference != null) {
                frieghtForwarderReference.setValue(freightForwarderReferenceNumber);
            } else {
                frieghtForwarderReference = new PIEventReferenceType();
                frieghtForwarderReference.setType(PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER);
                frieghtForwarderReference.setValue(freightForwarderReferenceNumber);
                referenceList.add(frieghtForwarderReference);
            }
        }
    }

    /**
     * Method to get parties with access.
     *
     * @param containerEvent Container Event
     * @param booking        Booking
     * @return PIPartiesWithAccessType
     */
    private PIPartiesWithAccessType getPartiesWithAccess(final ContainerEvent containerEvent,
                                                         final Booking booking) {
        final PIPartiesWithAccessType partiesWithAccess = new PIPartiesWithAccessType();
        final Set<String> bkMatchedParties = new HashSet<>();

        ContainerEventEnrichedProperties enrichedProperties = containerEvent.getEnrichedProperties();
        getBookingParties(booking, partiesWithAccess, bkMatchedParties, enrichedProperties);
        getNonBookingMatchedParties(partiesWithAccess, bkMatchedParties, enrichedProperties);
        get4FParties(partiesWithAccess, enrichedProperties);

        return partiesWithAccess;
    }

    /**
     * Method to get SI matching data.
     *
     * @param containerEvent the ContainerEvent
     * @return List<PIMatchedCoreTransactionType>
     */
    private List<PIMatchedCoreTransactionType> getSIMatchData(final ContainerEvent containerEvent) {
        List<PIMatchedCoreTransactionType> siMatchData = new ArrayList<>();
        Set<String> matchedSIs = containerEvent.getEnrichedProperties().getMatchedShippingInstructions();
        if (null != matchedSIs && !matchedSIs.isEmpty()) {
            for (String matchedSIID : matchedSIs) {
                final PIMatchedCoreTransactionType transactionType = new PIMatchedCoreTransactionType();
                final PIMatchedTransactionIdentifiersType identifierType = new PIMatchedTransactionIdentifiersType();
                transactionType.setType(PIMatchedTransactionTypeValues.SHIPPING_INSTRUCTION);
                identifierType.setType(PIMatchedTransactionIdentifierTypeValues.INTTRA_REFERENCE);
                identifierType.setValue(matchedSIID);
                transactionType.setIdentifiers(identifierType);
                siMatchData.add(transactionType);
            }
        }

        return siMatchData;
    }

    /**
     * Method to get BK matching data.
     *
     * @param containerEvent the ContainerEvent
     * @param booking        the booking
     * @return List<PIMatchedCoreTransactionType>
     */
    private List<PIMatchedCoreTransactionType> getBKMatchData(final ContainerEvent containerEvent, final Booking booking) {
        final List<PIMatchedCoreTransactionType> bkMatchData = new ArrayList<>();
        Set<MatchedBooking> matchedBookings = containerEvent.getEnrichedProperties().getMatchedBookings();
        String inttraReferenceNumber = null;
        if (matchedBookings != null && !matchedBookings.isEmpty()) {
            inttraReferenceNumber = matchedBookings.stream().findFirst().get().getBookingNumber();
        } else if (booking != null){
            inttraReferenceNumber = booking.getInttraReferenceNumber();
        }
        if (null != inttraReferenceNumber) {
            final PIMatchedCoreTransactionType transactionType = new PIMatchedCoreTransactionType();
            final PIMatchedTransactionIdentifiersType identifierType = new PIMatchedTransactionIdentifiersType();

            transactionType.setType(PIMatchedTransactionTypeValues.BOOKING);
            identifierType.setType(PIMatchedTransactionIdentifierTypeValues.INTTRA_REFERENCE);
            identifierType.setValue(inttraReferenceNumber);
            transactionType.setIdentifiers(identifierType);
            bkMatchData.add(transactionType);
        }

        return bkMatchData;
    }

    /**
     * Method to get Carriage Data.
     *
     * @param containerEvent the ContainerEvent
     * @return TransLocCarriageType
     */
    private TransLocCarriageType getCarriage(final ContainerEvent containerEvent) {
        TransLocCarriageType carriage = new TransLocCarriageType();
        ContainerEventSubmission submittedEvent = containerEvent.getContainerEventSubmission();
        //carriage.setCarrierSCAC(submittedEvent.getCarrierScac());
        carriage.setMode(TransLocModeTypeValues.MARITIME_TRANSPORT);
        TransLocVesselType vesselType = new TransLocVesselType();
        if (null != submittedEvent.getTransportationDetails()) {
            carriage.setConveyanceNumber(submittedEvent.getTransportationDetails().getVoyageNumber());

            VesselDetail vesselDetails = submittedEvent.getTransportationDetails().getVesselDetails();
            if (null != vesselDetails) {
                vesselType.setLloydsCode(vesselDetails.getImoNumber());
                if (vesselDetails.getVesselCountryFlag() != null) {
                    PICountryCodeType countryCode = new PICountryCodeType();
                    countryCode.setType(PICountryCodeTypeValues.ISO);
                    countryCode.setValue(vesselDetails.getVesselCountryFlag());
                    vesselType.setVesselFlagCountryCode(countryCode);
                }
            }

            if (null != vesselDetails && vesselDetails.getVesselName() != null && !vesselDetails.getVesselName().isEmpty()) {
                vesselType.setVesselName(vesselDetails.getVesselName());
                carriage.setVessel(vesselType);
            }
        }

        return carriage;
    }

    /**
     * Method to get Locations Data.
     *
     * @param containerEvent the ContainerEvent
     * @return PISETransLocLocationsType
     */
    private PISETransLocLocationsType getLocations(final ContainerEvent containerEvent) {
        PISETransLocLocationsType location = null;
        Map<String, Geography> enrichedLocations = containerEvent.getEnrichedProperties().getTransportationLocationGeography();
        if (null != enrichedLocations && !enrichedLocations.isEmpty()) {
            List<PISETransLocLocationType> locations = getTransLocations(containerEvent);
            if (!locations.isEmpty()) {
                location = new PISETransLocLocationsType();
                location.getLocationDetails().addAll(locations);
            }
        }
        return location;
    }

    /**
     * Gets the location.
     */
    private List<PISETransLocLocationType> getTransLocations(final ContainerEvent containerEvent) {
        Map<String, Geography> locationMap = containerEvent.getEnrichedProperties().getTransportationLocationGeography();
        final List<PISETransLocLocationType> locations = new ArrayList<>();
        if (containerEvent.getContainerEventSubmission().getTransportationDetails() != null) {
            Map<LocationType, List<TransportationLocation>> transportationLocations = containerEvent.getContainerEventSubmission().getTransportationDetails().getTransportationLocations().stream().collect(Collectors.groupingBy(TransportationLocation::getLocationType));
            if (!transportationLocations.isEmpty()) {
                transportationLocations.keySet().forEach(key -> {
                    Optional<TransportationLocation> item = transportationLocations.get(key).stream().skip((long) transportationLocations.get(key).size() - 1).findFirst();
                    if (item.isPresent()) {
                        TransportationLocation transportationLocation = item.get();
                        Optional<Geography> geography = getGeographyFromLocationType(locationMap, transportationLocation);
                        if (geography.isPresent()) {
                            PISETransLocLocationType transLocation = new PISETransLocLocationType();
                            transLocation.setLocationType(SETransLocLocationTypeValues.fromValue(LocationTypeValues.fromValue(transportationLocation.getLocationType().name())));
                            transLocation.setLocation(getLocationValue(geography.get()));

                            PISETransLocLocationType.LocationDates locationDates = getLocationDates(transportationLocation);
                            if (!locationDates.getDate().isEmpty()) {
                                transLocation.setLocationDates(locationDates);
                            } else {
                                transLocation.setLocationDates(null);
                            }
                            locations.add(transLocation);
                        }
                    }
                });
            }
        }
        return locations;
    }

    private Optional<Geography> getGeographyFromLocationType(final Map<String, Geography> locationMap, final TransportationLocation location) {
        if (locationMap != null && !locationMap.isEmpty() && location != null) {
            String locationKey = location.getLocationType().name() + " : " + location.getIdentifierType() + " : " + location.getIdentifierValue();
            Optional<String> entryKey = locationMap.keySet().stream().filter(key -> key.equals(locationKey)).findFirst();
            if (entryKey.isPresent()) {
                return Optional.ofNullable(locationMap.get(entryKey.get()));
            }
        }
        return Optional.empty();
    }

    /**
     * Gets the location dates.
     *
     * @param transportationLocation the TransportationLocation
     * @return the location dates
     */
    private PISETransLocLocationType.LocationDates getLocationDates(final TransportationLocation transportationLocation) {
        final PISETransLocLocationType.LocationDates locationDates = new PISETransLocLocationType.LocationDates();
        if (transportationLocation.getTransportationDates() != null) {
            transportationLocation.getTransportationDates().forEach(locationDate -> {
                SETransLocDateDetailsType dateDetails = new SETransLocDateDetailsType();
                dateDetails.setValue(locationDate.getDateTime().getDateValue());
                dateDetails.setFormat(PIDateFormatValues.fromValue(locationDate.getDateTime().getDateFormat().toString()));
                if (TransportationDateType.EstimatedDepartureDate == locationDate.getDateType()) {
                    dateDetails.setType(SETransLocDateTypeValues.ESTIMATED_DEPARTUREL_DATE);
                } else {
                    dateDetails.setType(SETransLocDateTypeValues.fromValue(locationDate.getDateType().name()));
                }
                locationDates.getDate().add(dateDetails);
            });
        }
        return locationDates;
    }

    /**
     * Gets the location value.
     *
     * @param geography the Geography
     * @return the location value
     */
    private PIShortLocationType getLocationValue(final Geography geography) {
        PIShortLocationType locationValue = new PIShortLocationType();
        //locationValue.setCity(geography.getLocationName());
        //locationValue.setCountry(geography.getCountryName());
        locationValue.setLocationIdentifier(getLocationIdentifier(geography));
        locationValue.setLocationSystemLiteral(getLocationSystemLiteral(geography));
        return locationValue;
    }

    /**
     * Gets the location identifier.
     *
     * @param geography the Geography
     * @return the location identifier
     */
    private PILocationIdentifierType getLocationIdentifier(final Geography geography) {
        PILocationIdentifierType locationId = null;
        String locationIdValue = geography.getUnLocode();

        // Valid LocationIdentifierValue check
        if (locationIdValue != null && locationIdValue.length() == 5) {
            locationId = new PILocationIdentifierType();
            locationId.setType(PILocationIdentifierTypeValues.UNLOC);
            locationId.setValue(locationIdValue);
        }

        return locationId;
    }

    /**
     * Gets the event type.
     *
     * @param containerEvent the event details
     * @return the event type
     */
    private PIEventType getEventType(final ContainerEvent containerEvent) {
        PIEventType eventType = null;
        if (null != containerEvent) {
            eventType = new PIEventType();
            PIEventCodeType eventCode = new PIEventCodeType();
            eventCode.setType(PIEventCodeTypeValues.INTTRA);

            String eventCodeValue = containerEvent.getEnrichedProperties().getStatusEventCode().getEventCode();

            // Event code value maximum length check
            if (null != eventCodeValue && eventCodeValue.length() <= 2) {
                eventCode.setValue(eventCodeValue);
            }

            eventType.setDescription(containerEvent.getEnrichedProperties().getStatusEventCode().getDescription());
            eventType.setEventCode(eventCode);
        }

        return eventType;
    }

    /**
     * Gets the event location.
     *
     * @param containerEvent the event details
     * @return the event location
     */
    private PIEventLocationType getEventLocation(final ContainerEvent containerEvent) {
        PIEventLocationType eventLocation = new PIEventLocationType();
        if (null != containerEvent) {
            ContainerEventEnrichedProperties enrichedProperties = containerEvent.getEnrichedProperties();
            Geography geography = enrichedProperties.getEventLocationGeography();
            PILocationIdentifierType locationId = new PILocationIdentifierType();

            String locationUNCodeValue = geography.getUnLocode();
            // Event location Identifier value not null check
            if (locationUNCodeValue != null && locationUNCodeValue.length() == 5) {
                locationId.setType(PILocationIdentifierTypeValues.UNLOC);
                locationId.setValue(locationUNCodeValue);
                eventLocation.setLocationIdentifier(locationId);
            }

            eventLocation.setLocationName(geography.getLocationName());
            eventLocation.setLocationSystemLiteral(getLocationSystemLiteral(geography));
            eventLocation.setLocationType(PIEventLocIdentifierTypeValues.CONTAINER_EVENT_LOCATION);
        }

        return eventLocation;
    }

    /**
     * Gets the event date.
     *
     * @param containerEvent the event details
     * @return the event dates
     */
    private List<PIEventDateType> getEventDates(final ContainerEvent containerEvent) {
        ContainerEventSubmission inboundEvent = containerEvent.getContainerEventSubmission();
        List<PIEventDateType> eventDates = new ArrayList<>();
        if (inboundEvent.getEventDateTime() != null) {
            PIEventDateType eventDateType = new PIEventDateType();
            eventDateType.setType(PIEventDateTypeValues.EVENT_DATE);
            eventDateType.setFormat(PIDateFormatValues.fromValue(inboundEvent.getEventDateTime().getDateFormat().toString()));
            eventDateType.setValue(inboundEvent.getEventDateTime().getDateValue());
            eventDates.add(eventDateType);
        }

        if (inboundEvent.getTransactionCreateDate() != null) {
            PIEventDateType eventDateType = new PIEventDateType();
            eventDateType.setType(PIEventDateTypeValues.MESSAGE_DATE);
            if (DateFormat.YYMMDDHHMM == inboundEvent.getTransactionCreateDate().getDateFormat()) {
                LocalDateTime localtime = inboundEvent.getTransactionCreateDate().getDateFormat().toLocalDateTime(inboundEvent.getTransactionCreateDate().getDateValue());
                DateFormat.CCYYMMDDHHMM.toString(localtime);
                eventDateType.setFormat(PIDateFormatValues.fromValue(DateFormat.CCYYMMDDHHMM.name()));
                eventDateType.setValue(DateFormat.CCYYMMDDHHMM.toString(localtime));
            } else {
                eventDateType.setFormat(PIDateFormatValues.fromValue(inboundEvent.getTransactionCreateDate().getDateFormat().toString()));
                eventDateType.setValue(inboundEvent.getTransactionCreateDate().getDateValue());
            }
            eventDates.add(eventDateType);
        }
        return eventDates;
    }

    /**
     * Gets the event references.
     *
     * @param containerEvent the event details
     * @param booking        first matched booking
     * @return the event references
     */
    private PIEventDetailsType.EventReferences getEventReferences(final ContainerEvent containerEvent,
                                                                  final Booking booking) {
        PIEventDetailsType.EventReferences eventReferences = new PIEventDetailsType.EventReferences();
        //containerEvent.getEnrichedProperties().getMatchedReferences().stream()
        // .filter(reference -> ALLOWED_REFERENCES.contains(reference.getReferenceType().name())).collect(Collectors.toSet());
        Set<Reference> references = containerEvent.getContainerEventSubmission().getReferences().stream().filter(reference -> ALLOWED_REFERENCES.contains(reference.getReferenceType().name())).limit(10).collect(Collectors.toSet());
        if (!references.isEmpty()) {
            for (Reference reference : references) {
                PIEventReferenceType eventRefType = new PIEventReferenceType();

                ReferenceType referenceType = reference.getReferenceType();
                String refTypeValue = ReferenceType.CarrierBookingReference == referenceType ? "BookingNumber" : referenceType.name();
                eventRefType.setType(PIEventReferenceTypeValues.fromValue(ReferenceTypeValues.fromValue(refTypeValue)));
                eventRefType.setValue(reference.getReferenceValue());
                eventReferences.getReference().add(eventRefType);
            }
        }

        //Set Shipment ID and Forwards Ref from first matched booking
        if (booking != null) {
            setFreightForwarderReferenceNumber(eventReferences.getReference(), booking.getLatestCustomerContract());
            setShipmentID(eventReferences.getReference(), booking.getShipmentId());
        } else if (containerEvent.getEnrichedProperties().getMatchedBookings() != null) {
            Optional<MatchedBooking> firstMatchedBooking = containerEvent.getEnrichedProperties().getMatchedBookings().stream().findFirst();
            if (firstMatchedBooking.isPresent()) {
                setForwardersReferenceNumber(eventReferences.getReference(), firstMatchedBooking.get().getFreightForwarderReferenceNumber());
                setShipmentID(eventReferences.getReference(), firstMatchedBooking.get().getShipmentId());
            }
        }

        return eventReferences;
    }

    /**
     * Gets the equipment type.
     *
     * @param containerEvent the details
     * @return the equipment type
     */
    private PIEquipmentTypeType getEquipmentType(final ContainerEvent containerEvent) {
        PIEquipmentTypeType equipmentType = new PIEquipmentTypeType();
        if (null != containerEvent && null != containerEvent.getEnrichedProperties()) {
            ContainerEventEnrichedProperties enrichedProperties = containerEvent.getEnrichedProperties();
            PIEquipmentCodeType equipCodeType = new PIEquipmentCodeType();
            equipCodeType.setType(PIEquipmentCodeTypeValues.ISO);
            equipCodeType.setValue(enrichedProperties.getIsoContainerType() != null ?
                    enrichedProperties.getIsoContainerType().getTypeCode() :
                    containerEvent.getContainerEventSubmission().getEquipmentDetails().getEquipmentSizeTypeCode());
            equipmentType.setCode(equipCodeType);
            //equipmentType.setDescription(enrichedProperties.getIsoContainerType().getDescription());
        }

        return equipmentType;
    }

    /**
     * Gets the event details.
     *
     * @param containerEvent the event details vo
     * @param booking        matched booking
     * @return the event details
     */
    private PIEventDetailsType getEventDetails(final ContainerEvent containerEvent, final Booking booking) {
        ContainerEventEnrichedProperties enrichedProperties = containerEvent.getEnrichedProperties();
        PIEventDetailsType eventDetails = new PIEventDetailsType();
        PIEventLocationType eventLocDetails = getEventLocation(containerEvent);

        eventDetails.setEventCategory(EventCategoryValues.CONTAINER_STATUS_EVENT);
        eventDetails.setEventSource(EventSourceValues.PROVIDED_BY_CARRIER);
        eventDetails.setEventLocation(eventLocDetails);

        eventDetails.setEventReferences(getEventReferences(containerEvent, booking));

        eventDetails.setEventType(getEventType(containerEvent));
        String reportingEntity = enrichedProperties.getCarrierNetworkParticipant().getName();
        if (null != reportingEntity && !reportingEntity.isEmpty()) {
            eventDetails.setReportingEntity(reportingEntity);
        }

        PIReportingEntityIdentifierType reportingEntityIdentifierType = new PIReportingEntityIdentifierType();
        reportingEntityIdentifierType.setType("SCAC");
        reportingEntityIdentifierType.setValue(enrichedProperties.getCarrierNetworkParticipant().getScacCode());
        eventDetails.setReportingEntityIdentifier(reportingEntityIdentifierType);

        eventDetails.getEventDate().addAll(getEventDates(containerEvent));

        return eventDetails;
    }

    /**
     * Gets the details.
     *
     * @param containerEvent the details vo
     * @param booking        matched booking if available
     * @return the details
     */
    private PISETransactionDetailsType getDetails(final ContainerEvent containerEvent,
                                                  final Booking booking) {
        PISETransactionDetailsType details = new PISETransactionDetailsType();
        details.setEquipmentSizeType(getEquipmentType(containerEvent));
        EmptyIndicatorCode emptyIndicatorCode = containerEvent.getContainerEventSubmission().getEquipmentDetails().getEmptyIndicatorCode();
        String emptyIndicator = !EmptyIndicatorCode.Empty.name().equals(emptyIndicatorCode.name()) ? "True" : "False";
        details.setFullIndicator(IndicatorTypeValues.fromValue(emptyIndicator));
        details.setEquipmentIdentifier(containerEvent.getEquipmentIdentifier());
        details.setEventDetails(getEventDetails(containerEvent, booking));

        return details;
    }

    /**
     * Gets the transport.
     *
     * @param containerEvent the ContainerEvent
     * @return the transport
     */
    private PISETransLocType getTransport(final ContainerEvent containerEvent) {
        PISETransLocType transport;
        TransLocCarriageType carriage = getCarriage(containerEvent);
        PISETransLocLocationsType locations = getLocations(containerEvent);
        transport = new PISETransLocType();
        transport.setCarriage(carriage);
        transport.setLocations(locations);
        return transport;
    }

    /**
     * Gets the transactions.
     *
     * @param containerEvent the ContainerEvent
     * @param booking        the Booking
     * @return the transactions
     */
    private PIMatchedCoreTransactionsType getTransactions(final ContainerEvent containerEvent, final Booking booking) {
        PIMatchedCoreTransactionsType transactions = null;
        List<PIMatchedCoreTransactionType> bkTransaction = getBKMatchData(containerEvent, booking);
        List<PIMatchedCoreTransactionType> siTransaction = getSIMatchData(containerEvent);

        if (!bkTransaction.isEmpty() || !siTransaction.isEmpty()) {
            transactions = new PIMatchedCoreTransactionsType();
            if (!bkTransaction.isEmpty()) {
                transactions.getTransaction().addAll(bkTransaction);
            }

            if (!siTransaction.isEmpty()) {
                transactions.getTransaction().addAll(siTransaction);
            }
        }


        return transactions;
    }

    /**
     * Get XML properties section populated
     *
     * @param containerEvent Container Event
     * @param booking        Booking
     * @return PISETransactionPropertiesType
     */
    private PISETransactionPropertiesType getProperties(final ContainerEvent containerEvent,
                                                        final Booking booking) {
        PISETransactionPropertiesType properties = new PISETransactionPropertiesType();
        properties.setMatchedCoreTransactions(getTransactions(containerEvent, booking));
        properties.setPartiesWithAccess(getPartiesWithAccess(containerEvent, booking));
        properties.setTransport(getTransport(containerEvent));
        return properties;
    }

    /**
     * Gets the content.
     *
     * @param containerEvent the ContainerEvent
     * @return the content
     */
    private PISETransactionContentType getContent(final ContainerEvent containerEvent) {
        PISETransactionContentType content = new PISETransactionContentType();
        Optional<Booking> booking = getFirstMatchedBooking(containerEvent);
        content.setDetails(getDetails(containerEvent, booking.orElse(null)));
        content.setProperties(getProperties(containerEvent, booking.orElse(null)));

        return content;
    }

    private Optional<Booking> getFirstMatchedBooking(final ContainerEvent containerEvent) {
        Optional<Booking> booking = Optional.empty();
        if (containerEvent.getEnrichedProperties().getMatchedBookings() != null
                && !containerEvent.getEnrichedProperties().getMatchedBookings().isEmpty()) {
            MatchedBooking firstMatchedBooking =
                    containerEvent.getEnrichedProperties().getMatchedBookings().stream().findFirst().orElse(null);
            if (firstMatchedBooking != null && (firstMatchedBooking.getBookingParties() == null || firstMatchedBooking.getBookingParties().isEmpty())) {
                booking = bookingDao.findBookingByInttraReference(firstMatchedBooking.getBookingNumber());
            }
        }
        return booking;
    }

    /**
     * Gets the kewill transactions.
     *
     * @param containerEvent the ContainerEvent
     * @return the kewill transactions
     */
    private ExportSEPartInt.Transactions getKewillTransactions(final ContainerEvent containerEvent) {
        ExportSEPartInt.Transactions transactions = new ExportSEPartInt.Transactions();
        ExportPISETransactionType transaction = new ExportPISETransactionType();

        transaction.setContent(getContent(containerEvent));
        transaction.setContentSchemaVersion(CVisibilityConstants.STR_VISIBILITY_SCHEMA_VERSION);

        transactions.setTransaction(transaction);

        return transactions;

    }

    /**
     * Gets the export se payload.
     *
     * @param containerEvent the ContainerEvent
     * @return the export se payload
     */
    private ExportSEPartInt getExportSEPayload(final ContainerEvent containerEvent) {
        ExportSEPartInt exportSePayload = new ExportSEPartInt();

        exportSePayload.setHeader(getHeader());
        exportSePayload.setTransactions(getKewillTransactions(containerEvent));

        return exportSePayload;
    }

    /**
     * Generate Header for Payload.
     *
     * @return ExportCoreHeaderType
     */
    private ExportCoreHeaderType getHeader() {
        ExportCoreHeaderType header = new ExportCoreHeaderType();
        header.setPayloadId(UUID.randomUUID().toString());
        header.setSenderId(CVisibilityConstants.INTTRA);
        header.setDateTimeStamp(populateDateTimeStamp());

        return header;
    }

    /**
     * Method to populate current date time stamp.
     *
     * @return XMLGregorianCalendar
     */
    private XMLGregorianCalendar populateDateTimeStamp() {
        GregorianCalendar date = new GregorianCalendar();
        XMLGregorianCalendar xmlGregorianCalendar = null;
        try {
            xmlGregorianCalendar = DatatypeFactory.newInstance().newXMLGregorianCalendar(date);
        } catch (DatatypeConfigurationException e) {
            log.info(e.getMessage());
        }
        return xmlGregorianCalendar;
    }

    /**
     * Marshal annotated object.
     *
     * @return the string
     */
    public String exportContainerEventAsXML(final ContainerEvent containerEvent) {
        Object annotatedObject = getExportSEPayload(containerEvent);
        StringWriter payloadWriter = new StringWriter();
        String payload = null;
        JAXBContext context;
        Marshaller marshaller;

        try {
            context = CJAXBContextFactory.getPartnerIntJAXBContext();

            marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, false);
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

            //QC - Encoding declaration is specified explicitly
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "ISO-8859-1");

            marshaller.marshal(annotatedObject, payloadWriter);
            payload = payloadWriter.toString();
        } catch (JAXBException e) {
            log.error("XML Creation failed {}", e.getMessage());
        }

        return payload;
    }

    private void setFreightForwarderReferenceNumber(List<PIEventReferenceType> referenceList, Contract latestCustomerContract) {
        if (latestCustomerContract != null) {
            String freightForwarderReferenceNumber = getReferenceValue(latestCustomerContract.calcTransactionReferences());
            if (StringUtils.isNotBlank(freightForwarderReferenceNumber) && referenceList != null) {
                PIEventReferenceType frieghtForwarderReference = referenceList.stream().filter(Objects::nonNull).filter(ref -> PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER.equals(ref.getType())).findFirst().orElse(null);

                if (frieghtForwarderReference != null) {
                    frieghtForwarderReference.setValue(freightForwarderReferenceNumber);
                } else {
                    frieghtForwarderReference = new PIEventReferenceType();
                    frieghtForwarderReference.setType(PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER);
                    frieghtForwarderReference.setValue(freightForwarderReferenceNumber);
                    referenceList.add(frieghtForwarderReference);
                }
            }
        }
    }

    private String getReferenceValue(List<TransactionReference> referenceList) {
        if (referenceList != null && !referenceList.isEmpty()) {
            return referenceList.stream().filter(Objects::nonNull).filter(ref -> ref.calcReferenceType().equals(com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType.FreightForwarderRefNumber.name())).map(TransactionReference::getReferenceValue).findFirst().orElse(null);
        }
        return null;
    }

    private void setShipmentID(List<PIEventReferenceType> referenceList, String shipmentId) {
        if (StringUtils.isNotBlank(shipmentId)) {
            PIEventReferenceType shipmentIdReference = new PIEventReferenceType();
            shipmentIdReference.setType(PIEventReferenceTypeValues.SHIPMENT_ID);
            shipmentIdReference.setValue(shipmentId);
            referenceList.add(shipmentIdReference);
        }
    }
}