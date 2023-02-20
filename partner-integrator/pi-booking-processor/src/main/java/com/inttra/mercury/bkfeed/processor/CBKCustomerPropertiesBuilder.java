package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.util.NLocationType;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargeType;
import com.inttra.mercury.common.schema.bkws.core.v1.ComplianceDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ManifestFilingStatusType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v1.LocationTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ManifestFilerTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PaymentTermValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKManifestFilingStatusType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Class to populate property section common to
 * Booking and SO requests
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public abstract class CBKCustomerPropertiesBuilder {

    protected final int MAX_LENGTH = 3072; // Max length can be 3*1024 i.e. 3 lines of comments each of 1024

    protected abstract void populateTransactionState(PIBRPropertiesType keBRPropertiesType,
                                                     PropertiesType bkHarmPropertiesType);

    protected abstract void populateTransactionContact(
            PIBRPropertiesType keBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO);

    protected abstract void populatePropertiesComments(
            PIBRPropertiesType keBRPropertiesType,
            PropertiesType bkHarmPropertiesType);

    protected abstract void populatePropertiesLocationDate(
            PIBRHdrLocationType keBRHdrLocationType,
            LocationDetailsType bkHarmLocationDetailsType);

    protected abstract void populatePropertiesCharges(
            PIBRPropertiesType keBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO);

    /**
     * Function to populate the properties element. The elements common to SO
     * and Booking are populated here.
     *
     * @param keBRPropertiesType
     * @param bkHarmPropertiesType
     * @param bookingVO
     */
    protected void populateProperties(PIBRPropertiesType keBRPropertiesType,
                                      PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerPropertiesBuilder:populateProperties]");
        populateTransactionIdentifier(keBRPropertiesType, bookingVO);
        populateTransactionSequence(keBRPropertiesType, bookingVO);
        populateTransactionDate(keBRPropertiesType, bkHarmPropertiesType,
                bookingVO);
        populateTransactionContact(keBRPropertiesType, bkHarmPropertiesType, bookingVO);
        populateTransactionState(keBRPropertiesType, bkHarmPropertiesType);
        populateMoveType(keBRPropertiesType, bkHarmPropertiesType);
        populatePropertiesLocations(keBRPropertiesType, bkHarmPropertiesType,
                bookingVO);
        populatePropertiesCharges(keBRPropertiesType, bkHarmPropertiesType,
                bookingVO);
        populateComplianceDetails(keBRPropertiesType, bkHarmPropertiesType);
        log.debug("[Method Exit][CBKCustomerProcessor:populateProperties]");
    }

    /**
     * Function to populate transaction identifiers
     */
    protected void populateTransactionIdentifier(
            PIBRPropertiesType keBRPropertiesType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:populateTransactionIdentifier]");
        /*
         * Populate transaction identifiers with values from DB - current
		 * version identifier
		 */

        if (bookingVO.getVersionId() != null) {
            PITransactionIdentifiersType keTransactionIdentifierCurrentVersion = new PITransactionIdentifiersType();
            keTransactionIdentifierCurrentVersion
                    .setType(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER);
            keTransactionIdentifierCurrentVersion.setValue(bookingVO
                    .getVersionId().toString());
            keBRPropertiesType.getBRTransactionIdentifiers().add(
                    keTransactionIdentifierCurrentVersion);
        }

		/*
         * Populate transaction identifiers with values from DB - inttra
		 * reference
		 */

        if (!CBKFeedUtil.isEmpty(bookingVO.getBookingId())) {
            PITransactionIdentifiersType keTransactionIdentifierInttraReference = new PITransactionIdentifiersType();
            keTransactionIdentifierInttraReference
                    .setType(PITransactionIdentifierTypeValues.INTTRA_REFERENCE);
            keTransactionIdentifierInttraReference.setValue(bookingVO
                    .getBookingId().toString());
            keBRPropertiesType.getBRTransactionIdentifiers().add(
                    keTransactionIdentifierInttraReference);
        }

        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:populateTransactionIdentifier]");

    }

    /**
     * Function to populate transaction sequence
     *
     * @param keBRPropertiesType
     * @param bookingVO
     */
    protected void populateTransactionSequence(
            PIBRPropertiesType keBRPropertiesType, CBookingVO bookingVO) {

        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:populateTransactionSequence]");
        if (bookingVO.getVersionSeq() != null) {
            keBRPropertiesType.setBKTransactionSequence(bookingVO
                    .getVersionSeq());
        }
        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:populateTransactionSequence]");
    }


    /**
     * Function to populate move type
     */
    protected void populateMoveType(PIBRPropertiesType keBRPropertiesType,
                                    PropertiesType bkHarmPropertiesType) {

        log.debug("[Method Entry][CBKCustomerPropertiesBuilder:populateMoveType]");
        if (null != bkHarmPropertiesType.getMoveType()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MOVE_TYPE_DOORTODOOR
                    .equals(bkHarmPropertiesType.getMoveType())) {
                keBRPropertiesType.setMoveType(MoveTypeValues.DOOR_TO_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MOVE_TYPE_DOORTOPORT
                    .equals(bkHarmPropertiesType.getMoveType())) {
                keBRPropertiesType.setMoveType(MoveTypeValues.DOOR_TO_PORT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MOVE_TYPE_PORTTODOOR
                    .equals(bkHarmPropertiesType.getMoveType())) {
                keBRPropertiesType.setMoveType(MoveTypeValues.PORT_TO_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MOVE_TYPE_PORTTOPORT
                    .equals(bkHarmPropertiesType.getMoveType())) {
                keBRPropertiesType.setMoveType(MoveTypeValues.PORT_TO_PORT);
            }
        }
        log.debug("[Method Exit][CBKCustomerPropertiesBuilder:populateMoveType]");
    }


    /**
     * Function to populate location details
     */
    protected void populatePropertiesLocation(
            PIBRHdrLocationType keBRHdrLocationType,
            LocationType bkHarmLocationType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:populatePropertiesLocation]");
        if (null != bkHarmLocationType) {
            PIBKLocationType keBKLocationType = null;
            PILocationIdentifierType keLocationIdentifierType = getLocationIdentifier(bkHarmLocationType);
            if (null != keLocationIdentifierType) {
                keBKLocationType = getObject(PIBKLocationType.class, keBKLocationType);
                keBKLocationType.setLocationIdentifier(keLocationIdentifierType);
            }
            String locationCity = getLocationCity(bkHarmLocationType);
            if (null != locationCity) {
                keBKLocationType = getObject(PIBKLocationType.class, keBKLocationType);
                keBKLocationType.setCity(locationCity);
            }
            String locationSubDivision = getLocationSubDivision(bkHarmLocationType);
            if (null != locationCity) {
                keBKLocationType = getObject(PIBKLocationType.class, keBKLocationType);
                keBKLocationType.setSubDivision(locationSubDivision);
            }

            PICountryType keCountryType = getLocationCountry(bkHarmLocationType);
            if (null != keCountryType) {
                keBKLocationType = getObject(PIBKLocationType.class, keBKLocationType);
                keBKLocationType.setCountry(keCountryType);
            }
            if (bookingVO.getHeaderLocationLiteralMap() != null &&
                    !bookingVO.getHeaderLocationLiteralMap().isEmpty()
                    && null != keBRHdrLocationType.getLocationType()) {
                NLocationType locType = CBKFeedUtil.HEADER_LOCATION_TYPE_MAP.get(keBRHdrLocationType.getLocationType().value());
                if (!CBKFeedUtil.isEmpty(bookingVO.getHeaderLocationLiteralMap().get(locType))) {
                    keBKLocationType = getObject(PIBKLocationType.class, keBKLocationType);
                    keBKLocationType.setLocationSystemLiteral(bookingVO
                            .getHeaderLocationLiteralMap().get(locType));
                }
            }
            if (null != keBKLocationType) {
                keBRHdrLocationType.setLocation(keBKLocationType);
            }
        }
        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:populatePropertiesLocation]");
    }


    /**
     * Function to populate transaction date
     */
    protected void populateTransactionDate(PIBRPropertiesType keBRPropertiesType,
                                           PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:populateTransactionDate]");

		/*
         * Populate creation date with values from db
		 */
        if (bookingVO.getCreationDate() != null) {
            PIHdrDateDetailsType keHdrCreationDate = new PIHdrDateDetailsType();
            keHdrCreationDate.setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
            keHdrCreationDate.setType(PISIHdrDateTypeValues.CREATION_DATE);
            //keHdrCreationDate.setValue(bookingVO.getCreationDate().format(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS));
            keHdrCreationDate.setValue((new SimpleDateFormat(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS)).format(bookingVO.getCreationDate()));
            keBRPropertiesType.getBRTransactionDate().add(keHdrCreationDate);
        }

		/*
         * Populate message date with values from db
		 */
        if (bookingVO.getMessageDate() != null) {
            PIHdrDateDetailsType keHdrMessageDate = new PIHdrDateDetailsType();
            keHdrMessageDate.setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
            keHdrMessageDate.setType(PISIHdrDateTypeValues.MESSAGE_DATE);
            //keHdrMessageDate.setValue(bookingVO.getMessageDate().format(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS));
            keHdrMessageDate.setValue((new SimpleDateFormat(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS)).format(bookingVO.getMessageDate()));
            keBRPropertiesType.getBRTransactionDate().add(keHdrMessageDate);
        }
        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:populateTransactionDate]");
    }

    /**
     * Function to populate locations
     */
    protected void populatePropertiesLocations(
            PIBRPropertiesType keBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerPropertiesBuilder:populateLocations]");
        if (null != bkHarmPropertiesType.getLocations()) {
            LocationsType bkHarmLocationsType = bkHarmPropertiesType.getLocations();
            if (null != bkHarmLocationsType.getLocationDetails() && !bkHarmLocationsType.getLocationDetails().isEmpty()) {
                PIBRHdrLocationsType keBRHdrLocationsType = getLocationDetails(bkHarmLocationsType, bookingVO);
                if (null != keBRHdrLocationsType) {
                    keBRPropertiesType.setLocations(keBRHdrLocationsType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerPropertiesBuilder:populateLocations]");
    }

    private PIBRHdrLocationsType getLocationDetails(
            LocationsType bkHarmLocationsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerPropertiesBuilder:getLocationDetails]");
        PIBRHdrLocationsType keBRHdrLocationsType = null;
        if (null != bkHarmLocationsType.getLocationDetails()
                && !bkHarmLocationsType.getLocationDetails().isEmpty()) {
            List<LocationDetailsType> bkHarmLocationDetailsTypeList = bkHarmLocationsType
                    .getLocationDetails();
            for (LocationDetailsType bkHarmLocationDetailsType : bkHarmLocationDetailsTypeList) {
                PIBRHdrLocationType tempkeBRHdrLocationType = new PIBRHdrLocationType();

                if (null != bkHarmLocationDetailsType.getLocation()) {
                    LocationType bkHarmLocationType = bkHarmLocationDetailsType
                            .getLocation();
                    populatePropertiesLocationType(tempkeBRHdrLocationType,
                            bkHarmLocationType);
                    if (null != tempkeBRHdrLocationType.getLocationType()) {
                        populatePropertiesLocation(tempkeBRHdrLocationType,
                                bkHarmLocationDetailsType.getLocation(),
                                bookingVO);
                        populatePropertiesLocationDate(tempkeBRHdrLocationType,
                                bkHarmLocationDetailsType);
                        if (null == keBRHdrLocationsType) {
                            keBRHdrLocationsType = new PIBRHdrLocationsType();
                        }
                        keBRHdrLocationsType.getLocationDetails().add(
                                tempkeBRHdrLocationType);
                    }

                }
            }
        }
        log.debug("[Method Exit][CBKCustomerPropertiesBuilder:getLocationDetails]");
        return keBRHdrLocationsType;

    }

    /**
     * Function to populate complaince details
     *
     * @param keBRPropertiesType
     * @param keBRPropertiesType
     */
    protected void populateComplianceDetails(
            PIBRPropertiesType keBRPropertiesType,
            PropertiesType bkHarmPropertiesType) {

        log
                .debug("[Method Entry][CBKCustomerProcessor:populateComplianceDetails]");

        if (null != bkHarmPropertiesType.getComplianceDetails()) {
            ComplianceDetailsType bkHarmComplianceDetailsType = bkHarmPropertiesType
                    .getComplianceDetails();

            if (null != bkHarmComplianceDetailsType.getManifestFilingStatus()
                    && !bkHarmComplianceDetailsType.getManifestFilingStatus()
                    .isEmpty()) {
                PIBKManifestFilingStatusType manifestFilingStatus = null;
                List<ManifestFilingStatusType> bkHarmManifestFilingStatusTypeList = bkHarmComplianceDetailsType
                        .getManifestFilingStatus();
                PIBKComplianceDetailsType keBKCcomplianceDetails = null;
                // unit test whether list have only one mainfest since kewil
                // have no list of manifest
                for (ManifestFilingStatusType manifestFilingStatusType : bkHarmManifestFilingStatusTypeList) {

                    if (!CBKFeedUtil.isEmpty(manifestFilingStatusType.getFiler())
                            && !CBKFeedUtil.isEmpty(manifestFilingStatusType.getFilerID())) {
                        manifestFilingStatus = getObject(PIBKManifestFilingStatusType.class, manifestFilingStatus);
                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MANIFEST_FILING_STATUS_CARRIER
                                .equals(manifestFilingStatusType.getFiler())) {
                            manifestFilingStatus
                                    .setFiler(ManifestFilerTypeValues.CARRIER);
                            manifestFilingStatus
                                    .setFilerID(manifestFilingStatusType
                                            .getFilerID());
                        } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MANIFEST_FILING_STATUS_NOT_CARRIER
                                .equals(manifestFilingStatusType.getFiler())) {
                            manifestFilingStatus = getObject(PIBKManifestFilingStatusType.class, manifestFilingStatus);
                            manifestFilingStatus
                                    .setFiler(ManifestFilerTypeValues.NOT_CARRIER);
                            manifestFilingStatus
                                    .setFilerID(manifestFilingStatusType
                                            .getFilerID());
                        }
                    }
                    if (null != manifestFilingStatus) {
                        keBKCcomplianceDetails = getObject(PIBKComplianceDetailsType.class, keBKCcomplianceDetails);
                        keBKCcomplianceDetails
                                .setManifestFilingStatus(manifestFilingStatus);
                        keBRPropertiesType.setComplianceDetails(keBKCcomplianceDetails);
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBKCustomerProcessor:populateComplianceDetails]");
    }

    /**
     * Function to populate payment term
     *
     * @param kebrChargeType
     * @param bkHarmChargeType
     */
    protected void populatePaymentTerm(PIBRChargeType kebrChargeType,
                                       ChargeType bkHarmChargeType) {

        log
                .debug("[Method Entry][CBKCustomerProcessor:populatePaymentTerm]");
        if (null != bkHarmChargeType.getFreightTerm()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PAYMENT_TERM_COLLECT
                    .equals(bkHarmChargeType.getFreightTerm())) {
                kebrChargeType.setPaymentTerm(PaymentTermValues.COLLECT);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PAYMENT_TERM_PAYABLE_ELSEWHERE
                    .equals(bkHarmChargeType.getFreightTerm())) {
                kebrChargeType.setPaymentTerm(PaymentTermValues.PAYABLE_ELSEWHERE);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PAYMENT_TERM_PREPAID
                    .equals(bkHarmChargeType.getFreightTerm())) {
                kebrChargeType.setPaymentTerm(PaymentTermValues.PREPAID);
            }
        }

        log.debug("[Method Exit][CBKCustomerProcessor:populatePaymentTerm]");
    }

    /**
     * Function to populate charge type
     *
     * @param kebrChargeType
     * @param bkHarmChargeType
     */
    protected void populateChargeType(PIBRChargeType kebrChargeType,
                                      ChargeType bkHarmChargeType) {

        log.debug("[Method Entry][CBKCustomerProcessor:populatePaymentTerm]");
        if (null != bkHarmChargeType.getChargeType()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_TYPE_ADDITIONAL
                    .equals(bkHarmChargeType.getChargeType())) {
                kebrChargeType.setChargeType(PIChargeTypeValues.ADDITIONAL);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_TYPE_DESTINATION_HAULAGE
                    .equals(bkHarmChargeType.getChargeType())) {
                kebrChargeType
                        .setChargeType(PIChargeTypeValues.DESTINATION_HAULAGE);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_TYPE_DESTINATION_TERMINAL_HANDLING
                    .equals(bkHarmChargeType.getChargeType())) {
                kebrChargeType
                        .setChargeType(PIChargeTypeValues.DESTINATION_TERMINAL_HANDLING);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_TYPE_OCEAN_FREIGHT
                    .equals(bkHarmChargeType.getChargeType())) {
                kebrChargeType.setChargeType(PIChargeTypeValues.OCEAN_FREIGHT);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_TYPE_ORIGIN_HAULAGE
                    .equals(bkHarmChargeType.getChargeType())) {
                kebrChargeType.setChargeType(PIChargeTypeValues.ORIGIN_HAULAGE);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_TYPE_ORIGIN_TERMINAL_HANDLING
                    .equals(bkHarmChargeType.getChargeType())) {
                kebrChargeType
                        .setChargeType(PIChargeTypeValues.ORIGIN_TERMINAL_HANDLING);
            }
        }

        log.debug("[Method Exit][CBKCustomerProcessor:populatePaymentTerm]");
    }

    /**
     * Function to populate location details
     *
     * @param keBRHdrLocationType
     * @param bkHarmLocationType
     */
    protected void populatePropertiesLocationType(
            PIBRHdrLocationType keBRHdrLocationType,
            LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:populatePropertiesLocationType]");

        if (null != bkHarmLocationType.getType()) {

            if (LocationTypeValues.BOOKING_OFFICE.value().equals(bkHarmLocationType
                    .getType())) {
                keBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.BOOKING_OFFICE);
            } else if (LocationTypeValues.PLACE_OF_DELIVERY.value().equals(bkHarmLocationType
                    .getType())) {
                keBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.PLACE_OF_DELIVERY);
            } else if (LocationTypeValues.PLACE_OF_RECEIPT.value().equals(bkHarmLocationType
                    .getType())) {
                keBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.PLACE_OF_RECEIPT);
            } else if (LocationTypeValues.PROHIBITED_TRANSSHIPMENT_LOCATION.value()
                    .equals(bkHarmLocationType.getType())) {
                keBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.PROHIBITED_TRANSSHIPMENT_LOCATION);
            } else if (LocationTypeValues.REQUESTED_TRANSSHIPMENT_LOCATION.value()
                    .equals(bkHarmLocationType.getType())) {
                keBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.REQUESTED_TRANSSHIPMENT_LOCATION);
            }
        }
        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:populatePropertiesLocationType");
    }


    /**
     * Function to get location identifier
     * <p>
     * bkHarmLocationType
     *
     * @return
     */
    private PILocationIdentifierType getLocationIdentifier(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:getLocationIdentifier]");
        PILocationIdentifierType keLocationIdentifierType = null;
        if (null != bkHarmLocationType.getLocationIdentifier() && !bkHarmLocationType.getLocationIdentifier().isEmpty()) {
            keLocationIdentifierType = new PILocationIdentifierType();
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_UNLOC
                    .equals(bkHarmLocationType.getLocationIdentifier().get(0).getType())) {
                keLocationIdentifierType
                        .setType(PILocationIdentifierTypeValues.UNLOC);
                keLocationIdentifierType.setValue(bkHarmLocationType.getLocationIdentifier().get(
                        0).getValue());
            }
        }

        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:getLocationIdentifier]");
        return keLocationIdentifierType;
    }

    /**
     * Function to get location city
     *
     * @param bkHarmLocationType
     * @return
     */
    private String getLocationCity(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:getLocationCity]");
        String locationCity = null;
        if (!CBKFeedUtil.isEmpty(bkHarmLocationType.getCity())) {
            locationCity = bkHarmLocationType.getCity();
        }
        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:getLocationCity]");
        return locationCity;
    }

    /**
     * Function to get location subdivision
     *
     * @param bkHarmLocationType
     * @return
     */
    private String getLocationSubDivision(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:getLocationSubdivision]");
        String locationSubDivision = null;
        if (!CBKFeedUtil.isEmpty(bkHarmLocationType.getState())) {
            locationSubDivision = bkHarmLocationType.getState();
        }
        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:getLocationSubdivision]");
        return locationSubDivision;
    }

    /**
     * Function to get location country
     * <p>
     * bkHarmLocationType
     *
     * @return
     */
    private PICountryType getLocationCountry(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBKCustomerPropertiesBuilder:getLocationCountry]");
        PICountryType keCountryType = null;
        if (null != bkHarmLocationType.getCountry()) {
            CountryType bkHarmCountryType = bkHarmLocationType.getCountry();

            if (null != bkHarmCountryType.getCode()
                    && bkHarmCountryType.getCode().size() > 0
                    && null != bkHarmCountryType.getCode().get(0)
                    && IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE
                    .equals(bkHarmCountryType.getCode().get(0)
                            .getType())) {
                keCountryType = new PICountryType();
                PICountryCodeType keCountryCodeType = new PICountryCodeType();
                keCountryCodeType.setType(PICountryCodeTypeValues.ISO);

                if (null != bkHarmCountryType.getCode().get(0).getValue()) {
                    keCountryCodeType.setValue(bkHarmCountryType.getCode().get(
                            0).getValue());
                }
                keCountryType.setCode(keCountryCodeType);
                if (!CBKFeedUtil.isEmpty(bkHarmCountryType.getName())) {
                    keCountryType.setName(bkHarmCountryType.getName());
                }
            }
        }
        log
                .debug("[Method Exit][CBKCustomerPropertiesBuilder:getLocationCountry]");
        return keCountryType;
    }


    /**
     * return instance of class passed
     *
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public <T> T getObject(Class<T> clazz, T obj) {

        if (obj == null) {
            try {
                return clazz.newInstance();
            } catch (Exception e) {
                log.debug(e.getMessage());
            }
        }
        return obj;
    }

}
