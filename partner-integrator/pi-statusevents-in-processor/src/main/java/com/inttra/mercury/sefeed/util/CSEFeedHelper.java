package com.inttra.mercury.sefeed.util;

import com.inttra.mercury.common.exception.EDataSupplementationException;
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
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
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
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocVesselType;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Helper class to create SE Feed payload.
 *
 * @author sja002
 */
public class CSEFeedHelper {

    /**
     * The Constant _self.
     */
    private static final CSEFeedHelper _SELF = new CSEFeedHelper();

    /**
     * Gets the single instance of CSEFeedHelper.
     *
     * @return single instance of CSEFeedHelper
     */
    public static CSEFeedHelper getInstance() {
        return _SELF;
    }

    /**
     * Method to get parties with access.
     *
     * @param parties the parties
     * @return PIPartiesWithAccessType
     * @throws EDataSupplementationException the e data supplementation exception
     * @author sja002
     */
    private PIPartiesWithAccessType getPartiesWithAccess(final List<CPartiesWithAccessVO> parties) throws EDataSupplementationException {
        PIPartiesWithAccessType partiesWithAccess = null;

        if (null != parties && !parties.isEmpty()) {
            partiesWithAccess = new PIPartiesWithAccessType();

            for (CPartiesWithAccessVO partyVO : parties) {
                final PIPartyIdentifierType party = new PIPartyIdentifierType();
                party.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                final String companyId = partyVO.getPartyIdentifierValue();

                // PartyIdentifierValue Maximum Occur=1 check
                if (null != companyId && !companyId.isEmpty()) {
                    party.setValue(companyId);
                } else {
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.PARTY_IDENTIFIER_VALUE_NULL_CHK);
                }
                partiesWithAccess.getPartyIdentifier().add(party);
            }

            if (partiesWithAccess.getPartyIdentifier().isEmpty()) {
                throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                        + CVisibilityExceptionConstants.PARTY_WITH_ACCESS_EMPTY_CHK);
            }

        }

        return partiesWithAccess;
    }

    /**
     * Method to get parties with access.
     *
     * @param resultSetMap
     * @return List<CPartiesWithAccessVO>
     * @author sja002
     */
    private List<CPartiesWithAccessVO> getPartiesWithAccess(final HashMap<Integer, ResultSet> resultSetMap) throws Exception {
        final ResultSet parties = resultSetMap.get(StatusEventFeedDao.STR_PARTY_MATCH_DATA);
        List<CPartiesWithAccessVO> partiesWithAccess = null;

        if (null != parties) {
            try {
                partiesWithAccess = new ArrayList<CPartiesWithAccessVO>();
                while (parties.next()) {
                    final CPartiesWithAccessVO party = new CPartiesWithAccessVO();
                    party.setPartyIdentifierType(CVisibilityConstants.INTTRA_COMPANY_ID);

                    final BigDecimal companyId = parties.getBigDecimal(CVisibilityConstants.STR_COMPANY_ID);
                    if (null != companyId) {
                        party.setPartyIdentifierValue(companyId.toString());
                    }
                    partiesWithAccess.add(party);
                }
            } finally {
                parties.close();
            }
        }
        return partiesWithAccess;
    }

    /**
     * Method to get SI matching data.
     *
     * @param siTransactions the si transactions
     * @return List<PIMatchedCoreTransactionType>
     * @throws EDataSupplementationException the e data supplementation exception
     * @author sja002
     */
    private List<PIMatchedCoreTransactionType> getSIMatchData(final List<CTransactionVO> siTransactions)
            throws EDataSupplementationException {
        List<PIMatchedCoreTransactionType> siMatchData = null;
        if (null != siTransactions) {
            siMatchData = new ArrayList<PIMatchedCoreTransactionType>();
            for (CTransactionVO siTransaction : siTransactions) {
                final PIMatchedCoreTransactionType transactionType = new PIMatchedCoreTransactionType();
                final PIMatchedTransactionIdentifiersType identifierType = new PIMatchedTransactionIdentifiersType();

                transactionType.setType(PIMatchedTransactionTypeValues.SHIPPING_INSTRUCTION);
                identifierType.setType(PIMatchedTransactionIdentifierTypeValues.INTTRA_REFERENCE);

                final String referenceNumber = siTransaction.getIdentifierValue();
                if (null != referenceNumber) {
                    identifierType.setValue(referenceNumber);
                } else {
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.SI_TRANSACTION_IDENT_VALUE_EMPTY_CHK);
                }

                transactionType.setIdentifiers(identifierType);
                siMatchData.add(transactionType);
            }
        }

        return siMatchData;
    }

    /**
     * Method to get BK matching data.
     *
     * @param bkTransactions the bk transactions
     * @return List<PIMatchedCoreTransactionType>
     * @throws EDataSupplementationException the e data supplementation exception
     * @author sja002
     */
    private List<PIMatchedCoreTransactionType> getBKMatchData(final List<CTransactionVO> bkTransactions)
            throws EDataSupplementationException {
        List<PIMatchedCoreTransactionType> bkMatchData = null;
        if (null != bkTransactions && !bkTransactions.isEmpty()) {
            bkMatchData = new ArrayList<PIMatchedCoreTransactionType>();
            for (CTransactionVO bkTransaction : bkTransactions) {
                final PIMatchedCoreTransactionType transactionType = new PIMatchedCoreTransactionType();
                final PIMatchedTransactionIdentifiersType identifierType = new PIMatchedTransactionIdentifiersType();

                transactionType.setType(PIMatchedTransactionTypeValues.BOOKING);
                identifierType.setType(PIMatchedTransactionIdentifierTypeValues.INTTRA_REFERENCE);
                final String reference = bkTransaction.getIdentifierValue();
                if (null != reference) {
                    identifierType.setValue(reference);
                } else {
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.BK_TRANSACTION_IDENT_VALUE_EMPTY_CHK);
                }

                transactionType.setIdentifiers(identifierType);
                bkMatchData.add(transactionType);
            }
        }

        return bkMatchData;
    }


    /**
     * Method to get Carriage Data.
     *
     * @param carriageData the carriage data
     * @return TransLocCarriageType
     * @throws EDataSupplementationException the e data supplementation exception
     * @author sja002
     */
    private TransLocCarriageType getCarriage(final CCarriageVO carriageData) throws EDataSupplementationException {
        TransLocCarriageType carriage = null;
        if (null != carriageData) {
            carriage = new TransLocCarriageType();
            String carrierId = carriageData.getCarrierSCAC();

            if (carrierId != null) {
                carriage.setCarrierSCAC(carrierId);
                // CarrierSCAC Maximum length check
                /*
                 * if (carrierId.length() == 4) {
				 * carriage.setCarrierSCAC(carrierId); } else { throw new
				 * EDataSupplementationException
				 * (CVisibilityExceptionConstants.SCAC_ERROR +
				 * CVisibilityExceptionConstants.CARRIER_SCAC_LENGTH_CHK); }
				 */
            }

            TransLocVesselType vesselType = new TransLocVesselType();

            String conveyanceNumber = carriageData.getConveyanceNumber();
            if (CVisibilityConstants.CONVEYENCE_REF_DEFAULT_VALUE.equals(conveyanceNumber)) {
                conveyanceNumber = null;// Default values should be substituted
                // to null
            }

            if (null != conveyanceNumber && !conveyanceNumber.isEmpty()) {
                carriage.setConveyanceNumber(conveyanceNumber);
            }

            // CarrierMode not null check
            if (null != carriageData.getCarriageMode()) {
                carriage.setMode(TransLocModeTypeValues.MARITIME_TRANSPORT);
            }

            // Valid Carriage Transport Stage check
            String transportStage = carriageData.getTransportStage();

            if (CVisibilityConstants.MAIN_CARRIAGE.equals(transportStage)) {
                carriage.setTransportStage(TransLocStageTypeValues.MAIN_CARRIAGE);
            } else if (null != transportStage) {
                throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                        + CVisibilityExceptionConstants.CARRIAGE_TRANS_STAGE_VALID_CHK);
            }

            String vesselCountryCode = carriageData.getVesselFlagCountryCodeValue();
            // Vessel flag country code Maximum length check
            if (null != vesselCountryCode && vesselCountryCode.length() == 2) {
                PICountryCodeType countryCode = new PICountryCodeType();
                countryCode.setType(PICountryCodeTypeValues.ISO);
                countryCode.setValue(vesselCountryCode);
                vesselType.setVesselFlagCountryCode(countryCode);
            } else if (null != vesselCountryCode) {
                throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                        + CVisibilityExceptionConstants.COUNTRY_CODE_LENGTH_CHK);
            }

            String lloydsCode = carriageData.getLloydsCode();
            if (CVisibilityConstants.LLOYDS_DEFAULT_VALUE.equals(lloydsCode)) {
                lloydsCode = null;// Default values should be substituted to
                // null
            }

            vesselType.setLloydsCode(lloydsCode);
            String vesselName = carriageData.getVesselName();
            vesselType.setVesselName(vesselName);

            // Vessel Name is mandatory so vessel type should be set only if
            // vessel name is available.
            if (vesselName != null && !vesselName.isEmpty()) {
                carriage.setVessel(vesselType);
            }
        }

        return carriage;
    }

    /**
     * Method to get Locations Data.
     *
     * @param locationsList the locations list
     * @return PISETransLocLocationsType
     * @throws EDataSupplementationException the e data supplementation exception
     * @author sja002
     */
    private PISETransLocLocationsType getLocations(final List<CLocationDetailsVO> locationsList) throws EDataSupplementationException {
        PISETransLocLocationsType location = null;

        if (null != locationsList && !locationsList.isEmpty()) {
            List<PISETransLocLocationType> locations = getTransLocations(locationsList);

            if (null != locations && !locations.isEmpty()) {
                location = new PISETransLocLocationsType();
                location.getLocationDetails().addAll(locations);
            }

        }

        return location;
    }

    /**
     * Gets the location.
     */
    private List<PISETransLocLocationType> getTransLocations(final List<CLocationDetailsVO> locationVOs)
            throws EDataSupplementationException {
        List<PISETransLocLocationType> locations = null;
        if (null != locationVOs && !locationVOs.isEmpty()) {
            locations = new ArrayList<PISETransLocLocationType>();
            for (CLocationDetailsVO location : locationVOs) {
                PISETransLocLocationType transLocation = new PISETransLocLocationType();
                try {
                    transLocation.setLocationType(SETransLocLocationTypeValues.fromValue(LocationTypeValues.fromValue(location
                            .getLocationType())));
                } catch (Exception e) {
                    // Throw data validation exception if location type cannot
                    // be resolved
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.LOCATION_TYPE_NOT_RESOLVED);
                }

                transLocation.setLocation(getLocationValue(location));

                PISETransLocLocationType.LocationDates locationDates = getLocationDates(location);
                if (null != locationDates && !locationDates.getDate().isEmpty()) {
                    transLocation.setLocationDates(locationDates);
                } else {
                    transLocation.setLocationDates(null);
                }

                locations.add(transLocation);
            }
        }

        if (null != locations && locations.size() > 5) {
            throw new EDataSupplementationException(CVisibilityExceptionConstants.LOCATION_DETAILS_MAX_OCCUR);
        }

        return locations;
    }

    /**
     * Gets the location dates.
     *
     * @param locationVO the location vo
     * @return the location dates
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PISETransLocLocationType.LocationDates getLocationDates(final CLocationDetailsVO locationVO)
            throws EDataSupplementationException {
        PISETransLocLocationType.LocationDates locationDates = null;

        Map<String, CLocationDateVO> locationDatesValue = locationVO.getLocationDates();

        if (null != locationDatesValue && !locationDatesValue.isEmpty()) {
            locationDates = new PISETransLocLocationType.LocationDates();
            for (CLocationDateVO locationDate : locationDatesValue.values()) {
                SETransLocDateDetailsType dateDetails = null;
                try {
                    if (locationDate.getLocationDateValue() != null) {
                        dateDetails = new SETransLocDateDetailsType();
                        dateDetails.setValue(locationDate.getLocationDateValue());
                        dateDetails.setFormat(PIDateFormatValues.fromValue(locationDate.getLocationDateFormat()));
                        dateDetails.setType(SETransLocDateTypeValues.fromValue(locationDate.getLocationDateType()));
                        locationDates.getDate().add(dateDetails);
                    }
                } catch (Exception e) {
                    // Throw data supplementation exception if date format and
                    // date type cannot be resolved
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.LOCATION_DATES_NOT_RESOLVED);
                }
            }

        }
        return locationDates;
    }

    /**
     * Gets the location value.
     *
     * @param locationVO the location vo
     * @return the location value
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PIShortLocationType getLocationValue(final CLocationDetailsVO locationVO) throws EDataSupplementationException {
        PIShortLocationType locationValue = null;

        final String city = locationVO.getCity();
        final String country = locationVO.getCountry();
        final String locationVal = locationVO.getLocationIdentifierValue();
        final String locationSysLiteral = locationVO.getLocationSystemLiteral();
        if (city != null || country != null || locationVal != null || (locationSysLiteral != null && !",,".equals(locationSysLiteral))) {
            locationValue = new PIShortLocationType();
            // If city name is JEDI default value default all values to location
            // SysLiteral
            if (CVisibilityConstants.CITY_JEDI_DEFAULT_VALUE.equalsIgnoreCase(city)) {
                locationValue.setCity(locationSysLiteral);
                locationValue.setCountry(locationSysLiteral);
                locationValue.setLocationIdentifier(getLocationIdentifier(locationVO));
                locationValue.setLocationSystemLiteral(locationSysLiteral);
            } else {
                locationValue.setCity(city);
                locationValue.setCountry(country);
                locationValue.setLocationIdentifier(getLocationIdentifier(locationVO));
                locationValue.setLocationSystemLiteral(locationSysLiteral);
            }
        }
        return locationValue;
    }

    /**
     * Gets the location identifier.
     *
     * @param locationVO the location vo
     * @return the location identifier
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PILocationIdentifierType getLocationIdentifier(final CLocationDetailsVO locationVO) throws EDataSupplementationException {
        PILocationIdentifierType locationId = null;
        String locationIdValue = locationVO.getLocationIdentifierValue();

        // Valid LocationIdentifierValue check
        if (locationIdValue != null && locationIdValue.length() == 5) {
            locationId = new PILocationIdentifierType();
            locationId.setType(PILocationIdentifierTypeValues.UNLOC);
            locationId.setValue(locationIdValue);
        } else if (locationIdValue != null) {
            throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                    + CVisibilityExceptionConstants.LOCATION_IDENT_VALUE_CHK);
        }

        return locationId;
    }


    /**
     * Gets the event type.
     *
     * @param eventDetails the event details
     * @return the event type
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PIEventType getEventType(final CEventDetailsVO eventDetails) throws EDataSupplementationException {
        PIEventType eventType = null;
        if (null != eventDetails) {
            eventType = new PIEventType();
            PIEventCodeType eventCode = new PIEventCodeType();
            eventCode.setType(PIEventCodeTypeValues.INTTRA);

            String eventCodeValue = eventDetails.getEventCodeValue();

            // Event code value maximum length check
            if (null != eventCodeValue) {
                if (eventCodeValue.length() <= 2) {
                    eventCode.setValue(eventCodeValue);
                } else {
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.EVENT_CODE_VALUE_LENGTH_CHK);
                }
            }

            eventType.setDescription(eventDetails.getEventDescription());
            eventType.setEventCode(eventCode);
        }

        return eventType;
    }

    /**
     * Gets the event location.
     *
     * @param eventDetails the event details
     * @return the event location
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PIEventLocationType getEventLocation(final CEventDetailsVO eventDetails) throws EDataSupplementationException {
        PIEventLocationType eventLocation = new PIEventLocationType();

        if (null != eventDetails) {
            PILocationIdentifierType locationId = new PILocationIdentifierType();

            String locationIdValue = eventDetails.getEventLocationIdentifierValue();
            // Event location Identifier value not null check
            if (locationIdValue != null && locationIdValue.length() == 5) {
                locationId.setType(PILocationIdentifierTypeValues.UNLOC);
                locationId.setValue(eventDetails.getEventLocationIdentifierValue());
                eventLocation.setLocationIdentifier(locationId);
            } else {
                throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                        + CVisibilityExceptionConstants.EVENT_LOC_IDENT_INVALID);
            }

            String locationName = eventDetails.getEventLocationName();
            if (locationName != null && locationName.length() <= 70) {
                eventLocation.setLocationName(eventDetails.getEventLocationName());
            }

            String locationSystemLiteral = eventDetails.getEventLocationLiteral();
            if (null != locationSystemLiteral) {
                eventLocation.setLocationSystemLiteral(locationSystemLiteral);
            }

            String eventLocationType = eventDetails.getEventLocationType();
            if (CVisibilityConstants.CONTAINER_EVENT_LOCATION.equals(eventLocationType)) {
                eventLocation.setLocationType(PIEventLocIdentifierTypeValues.CONTAINER_EVENT_LOCATION);
            } else {
                throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                        + CVisibilityExceptionConstants.EVENT_LOCATION_TYPE_INVALID);
            }
        }

        return eventLocation;
    }

    /**
     * Gets the event date.
     *
     * @param eventDetails the event details
     * @return the event dates
     */
    private List<PIEventDateType> getEventDates(final CEventDetailsVO eventDetails) throws EDataSupplementationException {
        List<PIEventDateType> eventDates = new ArrayList<PIEventDateType>();
        if (null != eventDetails && eventDetails.getEventDates() != null && !eventDetails.getEventDates().isEmpty()) {

            for (CEventDateVO date : eventDetails.getEventDates()) {
                PIEventDateType eventDateType = new PIEventDateType();

                try {
                    eventDateType.setFormat(PIDateFormatValues.fromValue(date.getEventDateFormat()));
                } catch (Exception e) {
                    // throw data supplementation exception if date format
                    // cannot be resolved
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.EVENT_DATE_FORMAT_INVALID);
                }

                if (date.getEventDateValue() != null) {
                    eventDateType.setValue(date.getEventDateValue());
                } else {
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.EVENT_DATE_INVALID);
                }

                String eventEventDatetype = date.getEventDateType();
                if (CVisibilityConstants.EVENT_DATE_TYPE.equals(eventEventDatetype)
                        || CVisibilityConstants.EVENT_MESSAGE_DATE_TYPE.equals(eventEventDatetype)) {
                    eventDateType.setType(PIEventDateTypeValues.fromValue(eventEventDatetype));
                } else {
                    throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                            + CVisibilityExceptionConstants.EVENT_DATE_TYPE_INVALID);
                }

                eventDates.add(eventDateType);
            }
        }

        return eventDates;
    }

    /**
     * Gets the event references.
     *
     * @param eventDetails the event details
     * @return the event references
     */
    private PIEventDetailsType.EventReferences getEventReferences(final CEventDetailsVO eventDetails) {
        PIEventDetailsType.EventReferences eventReferences = null;

        List<CEventReferenceVO> references = eventDetails.getEventReferences();
        if (null != references && !references.isEmpty()) {
            eventReferences = new PIEventDetailsType.EventReferences();
            for (CEventReferenceVO reference : references) {
                PIEventReferenceType eventRefType = null;

                String referenceType = reference.getEventReferenceType();
                if (CVisibilityConstants.BOOKING_NUMBER.equals(referenceType)
                        || CVisibilityConstants.BILL_OF_LADING_NUBER.equals(referenceType)) {
                    try {
                        eventRefType = new PIEventReferenceType();
                        eventRefType.setType(PIEventReferenceTypeValues.fromValue(ReferenceTypeValues.fromValue(referenceType)));
                        eventRefType.setValue(reference.getEventReferenceValue());
                        eventReferences.getReference().add(eventRefType);
                    } catch (Exception e) {
                        // Nothing to do if type resolution fails, go to next
                        // record.
                    }
                }
            }

        }

        return eventReferences;
    }

    /**
     * Gets the equipment type.
     *
     * @param details the details
     * @return the equipment type
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PIEquipmentTypeType getEquipmentType(final CDetailsVO details) throws EDataSupplementationException {
        PIEquipmentTypeType equipmentType = new PIEquipmentTypeType();
        if (null != details) {
            PIEquipmentCodeType equipCodeType = new PIEquipmentCodeType();

            equipCodeType.setType(PIEquipmentCodeTypeValues.ISO);
            equipCodeType.setValue(details.getEquipmentSizeCodeValue());
            equipmentType.setCode(equipCodeType);
            equipmentType.setDescription(details.getEquipmentSizeDescription());
        }

        return equipmentType;
    }

    /**
     * Gets the event details.
     *
     * @param eventDetailsVO the event details vo
     * @return the event details
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PIEventDetailsType getEventDetails(final CDetailsVO eventDetailsVO) throws EDataSupplementationException {
        PIEventDetailsType eventDetails = new PIEventDetailsType();
        CEventDetailsVO eventDetailVO = eventDetailsVO.getEventDetails();
        PIEventLocationType eventLocDetails = getEventLocation(eventDetailVO);

        eventDetails.setEventCategory(EventCategoryValues.CONTAINER_STATUS_EVENT);
        eventDetails.setEventSource(EventSourceValues.PROVIDED_BY_CARRIER);

        // Event location type not null check
        if (eventLocDetails.getLocationType() != null) {
            eventDetails.setEventLocation(eventLocDetails);
        } else {
            throw new EDataSupplementationException(CVisibilityExceptionConstants.INVALID_QUALIFIER_ERROR
                    + CVisibilityExceptionConstants.EVENT_LOC_TYPE_NULL_CHK);
        }

        eventDetails.setEventReferences(getEventReferences(eventDetailVO));

        eventDetails.setEventType(getEventType(eventDetailVO));
        String reportingEntity = eventDetailVO.getReportingEntity();
        if (null != reportingEntity && !reportingEntity.isEmpty()) {
            eventDetails.setReportingEntity(reportingEntity);
        } else {
            throw new EDataSupplementationException(CVisibilityExceptionConstants.ALIAS_RESOLUTION_ERROR
                    + CVisibilityExceptionConstants.INVALID_REPORTING_ENTITY);
        }

        eventDetails.getEventDate().addAll(getEventDates(eventDetailVO));

        return eventDetails;
    }


    /**
     * Gets the details.
     *
     * @param detailsVO the details vo
     * @param parties   the parties
     * @return the details
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PISETransactionDetailsType getDetails(final CDetailsVO detailsVO, final List<CPartiesWithAccessVO> parties)
            throws EDataSupplementationException {
        PISETransactionDetailsType details = new PISETransactionDetailsType();

        details.setEquipmentSizeType(getEquipmentType(detailsVO));
        try {
            details.setFullIndicator(IndicatorTypeValues.fromValue(detailsVO.getFullIndicator()));
        } catch (Exception e) {
            details.setFullIndicator(null);
        }

        details.setEquipmentIdentifier(detailsVO.getEquipmentIdentifier());
        details.setEventDetails(getEventDetails(detailsVO));

        return details;
    }

    /**
     * Gets the transport.
     *
     * @param properties the properties
     * @return the transport
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PISETransLocType getTransport(final CPropertiesVO properties) throws EDataSupplementationException {
        PISETransLocType transport = null;
        TransLocCarriageType carriage = getCarriage(properties.getCarriage());
        PISETransLocLocationsType locations = getLocations(properties.getLocationDetails());

        if (carriage != null || locations != null) {
            transport = new PISETransLocType();
            transport.setCarriage(carriage);
            transport.setLocations(locations);
        }

        return transport;
    }

    /**
     * Gets the transactions.
     *
     * @param properties the properties
     * @return the transactions
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PIMatchedCoreTransactionsType getTransactions(final CPropertiesVO properties) throws EDataSupplementationException {
        PIMatchedCoreTransactionsType transactions = null;
        List<PIMatchedCoreTransactionType> bkTransaction = getBKMatchData(properties.getBkTransactions());
        List<PIMatchedCoreTransactionType> siTransaction = getSIMatchData(properties.getSiTransactions());

        if ((bkTransaction != null && !bkTransaction.isEmpty()) || (siTransaction != null && !siTransaction.isEmpty())) {
            transactions = new PIMatchedCoreTransactionsType();
        }

        if (bkTransaction != null && !bkTransaction.isEmpty()) {
            transactions.getTransaction().addAll(bkTransaction);
        }

        if (siTransaction != null && !siTransaction.isEmpty()) {
            transactions.getTransaction().addAll(siTransaction);
        }

        return transactions;
    }

    /**
     * Gets the properties.
     *
     * @param propertiesVO the properties vo
     * @return the properties
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PISETransactionPropertiesType getProperties(final CPropertiesVO propertiesVO) throws EDataSupplementationException {
        PISETransactionPropertiesType properties = new PISETransactionPropertiesType();
        properties.setMatchedCoreTransactions(getTransactions(propertiesVO));
        properties.setPartiesWithAccess(getPartiesWithAccess(propertiesVO.getParties()));
        properties.setTransport(getTransport(propertiesVO));

        return properties;
    }

    /**
     * Gets the content.
     *
     * @param contentVO the content vo
     * @return the content
     * @throws EDataSupplementationException the e data supplementation exception
     */
    private PISETransactionContentType getContent(final CContentVO contentVO) throws EDataSupplementationException {
        PISETransactionContentType content = new PISETransactionContentType();

        CPropertiesVO properties = contentVO.getProperties();
        content.setDetails(getDetails(contentVO.getDetails(), properties.getParties()));
        content.setProperties(getProperties(properties));

        return content;
    }

    /**
     * Gets the kewill transactions.
     *
     * @param contentVO the content vo
     * @return the kewill transactions
     * @throws EDataSupplementationException the e data supplementation exception
     */
    public ExportSEPartInt.Transactions getKewillTransactions(CContentVO contentVO) throws EDataSupplementationException {
        ExportSEPartInt.Transactions transactions = new ExportSEPartInt.Transactions();
        ExportPISETransactionType transaction = new ExportPISETransactionType();

        transaction.setContent(getContent(contentVO));
        transaction.setContentSchemaVersion(CVisibilityConstants.STR_VISIBILITY_SCHEMA_VERSION);

        transactions.setTransaction(transaction);

        return transactions;

    }

    /**
     * Gets the export se payload.
     *
     * @param hearder      the hearder
     * @param transactions the transactions
     * @return the export se payload
     */
    public ExportSEPartInt getExportSEPayload(ExportCoreHeaderType hearder, ExportSEPartInt.Transactions transactions) {
        ExportSEPartInt exportSePayload = new ExportSEPartInt();

        exportSePayload.setHeader(hearder);
        exportSePayload.setTransactions(transactions);

        return exportSePayload;
    }
}