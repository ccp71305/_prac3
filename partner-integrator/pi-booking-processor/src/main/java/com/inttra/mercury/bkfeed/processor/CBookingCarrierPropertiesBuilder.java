package com.inttra.mercury.bkfeed.processor;


import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.util.NLocationType;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargeType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ComplianceDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ManifestFilingStatusType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.validate.v1.BookingPendingDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.BookingSplitDetailsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.CargoNatureType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DatesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ManifestFilerTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPendingDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPendingReasonTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType.AcknowledgedCharges;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCResponseTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCSplitDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCSplitReasonTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKCargoNatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKManifestFilingStatusType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * This processor class is responsible for
 * populating the ExportBCKewill object(Properties element) with
 * values from harmonization payload and missing
 * details fetched from database
 *
 * @author sni002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCarrierPropertiesBuilder {
    /**
     * The log.
     */
    final static String DELIMITER = " ";
    final static int MAX_LENGTH = 3072; // Max length can be 3*1024 i.e. 3 lines of comments each of 1024

    /**
     * Function to populate Properties element in exportBCKewill.
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     * @param bookingVO
     */
    public static void populateProperties(PIBCPropertiesType piBCPropertiesType,
                                          PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateProperties]");

        populateBCTransactionIdentifier(piBCPropertiesType,
                bkHarmPropertiesType, bookingVO);
        populateBKTransactionSequence(piBCPropertiesType, bookingVO);
        populateBCTransactionState(piBCPropertiesType, bkHarmPropertiesType);
        populateBCResponseType(piBCPropertiesType, bkHarmPropertiesType);
        populateBCTransactionDate(piBCPropertiesType, bkHarmPropertiesType,
                bookingVO);
        populateBCTransactionContact(piBCPropertiesType, bkHarmPropertiesType);
        populateComments(piBCPropertiesType, bkHarmPropertiesType);
        populateNatureOfCargo(piBCPropertiesType, bkHarmPropertiesType);
        populateMoveType(piBCPropertiesType, bkHarmPropertiesType);
        populateLocations(piBCPropertiesType, bkHarmPropertiesType, bookingVO);
        populateAcknowledgedCharges(piBCPropertiesType, bkHarmPropertiesType);
        populateBCSplitDetails(piBCPropertiesType, bkHarmPropertiesType,
                bookingVO);
        populateBCPendingDetails(piBCPropertiesType, bkHarmPropertiesType);
        populateComplianceDetails(piBCPropertiesType, bkHarmPropertiesType);

        log.debug("[Method Exit][CBookingCarrierProcessor:populateProperties]");

    }

    /**
     * Function to populate BCTransaction Identifier
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     * @param bookingVO
     */
    private static void populateBCTransactionIdentifier(
            PIBCPropertiesType piBCPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateBCTransactionIdentifier]");

        if (bookingVO.getVersionId() != null) {
            PITransactionIdentifiersType piTransactionIdentifierCurrentVersion = new PITransactionIdentifiersType();
            piTransactionIdentifierCurrentVersion
                    .setType(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER);
            piTransactionIdentifierCurrentVersion.setValue(bookingVO
                    .getVersionId().toString());
            piBCPropertiesType.getBCTransactionIdentifiers().add(
                    piTransactionIdentifierCurrentVersion);
        }

			/*
             * Populate transaction identifiers with values from DB - inttra
			 * reference
			 */
        if (!CBKFeedUtil.isEmpty(bookingVO.getBookingId())) {
            PITransactionIdentifiersType piTransactionIdentifierInttraReference = new PITransactionIdentifiersType();
            piTransactionIdentifierInttraReference
                    .setType(PITransactionIdentifierTypeValues.INTTRA_REFERENCE);
            piTransactionIdentifierInttraReference.setValue(bookingVO
                    .getBookingId().toString());
            piBCPropertiesType.getBCTransactionIdentifiers().add(
                    piTransactionIdentifierInttraReference);
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBCTransactionIdentifier]");

    }

    /**
     * Function to populate BK transaction Sequence
     *
     * @param piBCPropertiesType
     * @param bookingVO
     */

    private static void populateBKTransactionSequence(
            PIBCPropertiesType piBCPropertiesType, CBookingVO bookingVO) {
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBKTransactionSequence]");

        if (bookingVO.getVersionSeq() != null) {
            piBCPropertiesType.setBKTransactionSequence(bookingVO
                    .getVersionSeq());
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBKTransactionSequence]");

    }

    /**
     * Function to populate BCTransaction State
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */
    private static void populateBCTransactionState(
            PIBCPropertiesType piBCPropertiesType,
            PropertiesType bkHarmPropertiesType) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateBCTransactionState]");
        if (!CBKFeedUtil.isEmpty(bkHarmPropertiesType.getMessageState())) {
            String bkHarmMessageState = bkHarmPropertiesType.getMessageState();
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_BOOKING_CONFIRMATION
                    .equals(bkHarmMessageState)) {
                piBCPropertiesType
                        .setBCTransactionState(PIBCMessageStateTypeValues.BOOKING_CONFIRMATION);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_BOOKING_DECLINATION
                    .equals(bkHarmMessageState)) {
                piBCPropertiesType
                        .setBCTransactionState(PIBCMessageStateTypeValues.BOOKING_DECLINATION);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_BOOKING_PENDING
                    .equals(bkHarmMessageState)) {
                piBCPropertiesType
                        .setBCTransactionState(PIBCMessageStateTypeValues.BOOKING_PENDING);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_BOOKING_REPLACE
                    .equals(bkHarmMessageState)) {
                piBCPropertiesType
                        .setBCTransactionState(PIBCMessageStateTypeValues.BOOKING_REPLACE);
            }
            log
                    .debug("[Method Exit][CBookingCarrierProcessor:populateBCTransactionState]");
        }
    }

    /**
     * Function to populate ResponseType
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */
    private static void populateBCResponseType(PIBCPropertiesType piBCPropertiesType,
                                               PropertiesType bkHarmPropertiesType) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateBCResponseType]");
        if (!CBKFeedUtil.isEmpty(bkHarmPropertiesType.getResponseType())) {
            String bkHarmResponseType = bkHarmPropertiesType.getResponseType();
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_RESPONSE_TYPE_ACCEPTED
                    .equals(bkHarmResponseType)) {
                piBCPropertiesType
                        .setBCResponseType(PIBCResponseTypeValues.ACCEPTED);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_RESPONSE_TYPE_CONDITIONALLY_ACCEPTED
                    .equals(bkHarmResponseType)) {
                piBCPropertiesType
                        .setBCResponseType(PIBCResponseTypeValues.CONDITIONALLY_ACCEPTED);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBCResponseType]");
    }

    /**
     * Function to populate BCTransactionDate
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateBCTransactionDate(
            PIBCPropertiesType piBCPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateBCTransactionDate]");
        if (null != bkHarmPropertiesType.getDates()) {
            DatesType bkHarmDatesType = bkHarmPropertiesType.getDates();
            List<DateType> bkHarmDateType = bkHarmDatesType.getDate();
            if (null != bkHarmDateType && !bkHarmDateType.isEmpty()) {

                for (DateType date : bkHarmDateType) {
                    if (!CBKFeedUtil.isEmpty(date.getFormat())
                            && !CBKFeedUtil.isEmpty(date.getType())
                            && !CBKFeedUtil.isEmpty(date.getValue())
                            && IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSACTION_TYPE_SI_DUE_DATE
                            .equals(date.getType())) {
                        PIBCHdrDateDetailsType piBCHdrDateDetailsType = new PIBCHdrDateDetailsType();
                        piBCHdrDateDetailsType.setType(PIBCHdrDateTypeValues.SI_DUE_DATE);
                        if (null != piBCHdrDateDetailsType.getType()) {
                            piBCHdrDateDetailsType.setValue(date.getValue());
                            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDD
                                    .equals(date.getFormat())) {
                                piBCHdrDateDetailsType.setFormat(PIDateFormatValues.CCYYMMDD);
                            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMM
                                    .equals(date.getFormat())) {
                                piBCHdrDateDetailsType.setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                            }
                            piBCPropertiesType.getBCTransactionDate().add(
                                    piBCHdrDateDetailsType);
                        }
                    }
                }
            }
        }

		/*
         * Populate creation date and Message date with values from
		 * db
		 */
        if (bookingVO.getCreationDate() != null) {
            PIBCHdrDateDetailsType piBCHdrDateDetailsType = new PIBCHdrDateDetailsType();
            piBCHdrDateDetailsType.setType(PIBCHdrDateTypeValues.CREATION_DATE);
            piBCHdrDateDetailsType.setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
            //piBCHdrDateDetailsType.setValue(bookingVO.getCreationDate().format(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS));
            piBCHdrDateDetailsType.setValue((new SimpleDateFormat(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS)).format(bookingVO.getCreationDate()));
            piBCPropertiesType.getBCTransactionDate().add(piBCHdrDateDetailsType);
        }
        if (bookingVO.getMessageDate() != null) {
            PIBCHdrDateDetailsType piBCHdrDateDetailsType = new PIBCHdrDateDetailsType();
            piBCHdrDateDetailsType.setType(PIBCHdrDateTypeValues.MESSAGE_DATE);
            piBCHdrDateDetailsType.setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
            //piBCHdrDateDetailsType.setValue(bookingVO.getMessageDate().format(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS));
            piBCHdrDateDetailsType.setValue((new SimpleDateFormat(CBKFeedUtil.FORMAT_CCYYMMDDHHMMSS)).format(bookingVO.getMessageDate()));
            piBCPropertiesType.getBCTransactionDate().add(piBCHdrDateDetailsType);
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBCTransactionState]");
    }

    /**
     * Function to populate BCTransactionContact
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateBCTransactionContact(
            PIBCPropertiesType piBCPropertiesType,
            PropertiesType bkHarmPropertiesType) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateBCTransactionContact]");
        if (null != bkHarmPropertiesType.getMessageContact()) {
            PIContactType piContactType = null;
            if (!CBKFeedUtil.isEmpty(bkHarmPropertiesType.getMessageContact()
                    .getType())) {
                piContactType = getObject(PIContactType.class, piContactType);
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_CONTACT_INFORMATION_CONTACT
                        .equals(bkHarmPropertiesType.getMessageContact()
                                .getType())) {
                    piContactType
                            .setType(PIContactTypeValues.INFORMATION_CONTACT);
                }
            }
            if (null != piContactType) {
                piContactType = getObject(PIContactType.class, piContactType);

                if (null != bkHarmPropertiesType.getMessageContact().getName() && !bkHarmPropertiesType
                        .getMessageContact().getName().isEmpty()) {
                    for (String bkHarmContactName : bkHarmPropertiesType.getMessageContact().getName()) {
                        piContactType.setName(CBKFeedUtil.subString(bkHarmContactName, 35));
                    }
                }

                if (null != bkHarmPropertiesType.getMessageContact().getCommunicationDetails()) {
                    CommunicationDetailsType bkHarmCommunicationDetailsType = bkHarmPropertiesType
                            .getMessageContact().getCommunicationDetails();
                    if ((null != bkHarmCommunicationDetailsType.getEmail() && !bkHarmCommunicationDetailsType.getEmail().isEmpty())
                            || (null != bkHarmCommunicationDetailsType.getPhone() && !bkHarmCommunicationDetailsType.getPhone().isEmpty())
                            || (null != bkHarmCommunicationDetailsType.getFax() && !bkHarmCommunicationDetailsType.getFax().isEmpty())) {
                        PICommunicationDetailsType piCommunicationDetailsType = new PICommunicationDetailsType();
                        populateCommunicationDetails(piCommunicationDetailsType,
                                bkHarmCommunicationDetailsType);
                        if (null != piCommunicationDetailsType) {
                            piContactType
                                    .setCommunicationDetails(piCommunicationDetailsType);
                        }
                    }

                    piBCPropertiesType.setBCTransactionContact(piContactType);
                }

            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBCTransactionContact]");
    }

    /**
     * Function to populate Comments
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateComments(PIBCPropertiesType piBCPropertiesType,
                                         PropertiesType bkHarmPropertiesType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateComments]");
        if (null != bkHarmPropertiesType.getComments()) {

            if (null != bkHarmPropertiesType.getComments().getComment()
                    && !bkHarmPropertiesType.getComments().getComment().isEmpty()) {

                List<StringAttributeTypeType> bkHarmCommentList = bkHarmPropertiesType
                        .getComments().getComment();
                PIBCPropertiesType.Comments comments = new PIBCPropertiesType.Comments();
                PIBCHdrCommentType piBCHdrCommentType = null;
                StringBuilder generalComments = null;
                StringBuilder vesselRateOfExchange = null;
                StringBuilder carrierCommoditySummary = null;
                StringBuilder carrierHazardousSummary = null;
                StringBuilder carrierReasonForChange = null;
                StringBuilder carrierTermsAndConditions = null;
                for (StringAttributeTypeType bkHarmComment : bkHarmCommentList) {

                    if (!CBKFeedUtil.isEmpty(bkHarmComment.getType())
                            && (!CBKFeedUtil.isEmpty(bkHarmComment.getValue()))) {
                        String commentValue = bkHarmComment.getValue();
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_COMMENTS_GENERAL_COMMENTS
                                .equals(bkHarmComment.getType())) {
                            if (null == generalComments) {
                                generalComments = new StringBuilder();
                            } else {
                                generalComments.append(DELIMITER);
                            }
                            generalComments.append(commentValue);

                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_COMMENTS_VESSEL_RATE_OF_EXCHANGE
                                .equals(bkHarmComment.getType())) {
                            if (null == vesselRateOfExchange) {
                                vesselRateOfExchange = new StringBuilder();
                            } else {
                                vesselRateOfExchange.append(DELIMITER);
                            }
                            vesselRateOfExchange.append(commentValue);

                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_COMMENTS_CARRIER_COMMODITY_SUMMARY
                                .equals(bkHarmComment.getType())) {
                            if (null == carrierCommoditySummary) {
                                carrierCommoditySummary = new StringBuilder();
                            } else {
                                carrierCommoditySummary.append(DELIMITER);
                            }
                            carrierCommoditySummary.append(commentValue);
                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_COMMENTS_CARRIER_HAZARDOUS_SUMMARY
                                .equals(bkHarmComment.getType())) {
                            if (null == carrierHazardousSummary) {
                                carrierHazardousSummary = new StringBuilder();
                            } else {
                                carrierHazardousSummary.append(DELIMITER);
                            }
                            carrierHazardousSummary.append(commentValue);
                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_COMMENTS_CARRIER_TERMS_AND_CONDITIONS
                                .equals(bkHarmComment.getType())) {
                            if (null == carrierTermsAndConditions) {
                                carrierTermsAndConditions = new StringBuilder();
                            } else {
                                carrierTermsAndConditions.append(DELIMITER);
                            }
                            carrierTermsAndConditions.append(commentValue);
                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_COMMENTS_CARRIER_REASON_FOR_CHANGE
                                .equals(bkHarmComment.getType())) {
                            if (null == carrierReasonForChange) {
                                carrierReasonForChange = new StringBuilder();
                            } else {
                                carrierReasonForChange.append(DELIMITER);
                            }
                            carrierReasonForChange.append(commentValue);
                        }
                    }
                }
                if (null != generalComments) {
                    piBCHdrCommentType = new PIBCHdrCommentType();
                    piBCHdrCommentType
                            .setType(PIBCHdrCommentTypeValues.GENERAL_COMMENTS);
                    String generalCommentsString = CBKFeedUtil.subString(generalComments.toString(), MAX_LENGTH);
                    piBCHdrCommentType.setValue(generalCommentsString);
                    comments.getComment().add(piBCHdrCommentType);
                }
                if (null != vesselRateOfExchange) {
                    piBCHdrCommentType = new PIBCHdrCommentType();
                    piBCHdrCommentType
                            .setType(PIBCHdrCommentTypeValues.VESSEL_RATE_OF_EXCHANGE);
                    String vesselRateOfExchangeString = CBKFeedUtil.subString(vesselRateOfExchange.toString(), MAX_LENGTH);
                    piBCHdrCommentType.setValue(vesselRateOfExchangeString);
                    comments.getComment().add(piBCHdrCommentType);
                }
                if (null != carrierCommoditySummary) {
                    piBCHdrCommentType = new PIBCHdrCommentType();
                    piBCHdrCommentType
                            .setType(PIBCHdrCommentTypeValues.CARRIER_COMMODITY_SUMMARY);
                    String carrierCommoditySummaryString = CBKFeedUtil.subString(carrierCommoditySummary.toString(), MAX_LENGTH);
                    piBCHdrCommentType.setValue(carrierCommoditySummaryString);
                    comments.getComment().add(piBCHdrCommentType);
                }
                if (null != carrierHazardousSummary) {
                    piBCHdrCommentType = new PIBCHdrCommentType();
                    piBCHdrCommentType
                            .setType(PIBCHdrCommentTypeValues.CARRIER_HAZARDOUS_SUMMARY);
                    String carrierHazardousSummaryString = CBKFeedUtil.subString(carrierHazardousSummary.toString(), MAX_LENGTH);
                    piBCHdrCommentType.setValue(carrierHazardousSummaryString);
                    comments.getComment().add(piBCHdrCommentType);
                }
                if (null != carrierReasonForChange) {
                    piBCHdrCommentType = new PIBCHdrCommentType();
                    piBCHdrCommentType
                            .setType(PIBCHdrCommentTypeValues.CARRIER_REASON_FOR_CHANGE);
                    String carrierReasonForChangeString = CBKFeedUtil.subString(carrierReasonForChange.toString(), MAX_LENGTH);
                    piBCHdrCommentType.setValue(carrierReasonForChangeString);
                    comments.getComment().add(piBCHdrCommentType);
                }
                if (null != carrierTermsAndConditions) {
                    piBCHdrCommentType = new PIBCHdrCommentType();
                    piBCHdrCommentType
                            .setType(PIBCHdrCommentTypeValues.CARRIER_TERMS_AND_CONDITIONS);
                    String carrierTermsAndConditionsString = CBKFeedUtil.subString(carrierTermsAndConditions.toString(), MAX_LENGTH);
                    piBCHdrCommentType.setValue(carrierTermsAndConditionsString);
                    comments.getComment().add(piBCHdrCommentType);
                }
                if (!comments.getComment().isEmpty()) {
                    piBCPropertiesType.setComments(comments);
                }

            }
        }
        log.debug("[Method Exit][CBookingCarrierProcessor:populateComments]");
    }


    /**
     * Function to populate NatureOfCargo
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateNatureOfCargo(PIBCPropertiesType piBCPropertiesType,
                                              PropertiesType bkHarmPropertiesType) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateNatureOfCargo]");
        if (null != bkHarmPropertiesType.getCargoNature()) {
            PIBKCargoNatureType piBKCargoNatureType = null;
            CargoNatureType bkHarmCargoNatureType = bkHarmPropertiesType
                    .getCargoNature();
            if (!CBKFeedUtil.isEmpty(bkHarmCargoNatureType
                    .getHazardousIndicator())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                        .equals(bkHarmCargoNatureType.getHazardousIndicator())) {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setHazardousIndicator(IndicatorTypeValues.TRUE);
                } else {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setHazardousIndicator(IndicatorTypeValues.FALSE);
                }
            }
            if (!CBKFeedUtil.isEmpty(bkHarmCargoNatureType
                    .getEnvironmentalPollutantIndicator())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                        .equals(bkHarmCargoNatureType.getEnvironmentalPollutantIndicator())) {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setEnvironmentalPollutantIndicator(IndicatorTypeValues.TRUE);
                } else {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setEnvironmentalPollutantIndicator(IndicatorTypeValues.FALSE);
                }
            }
            if (!CBKFeedUtil.isEmpty(bkHarmCargoNatureType
                    .getControlledEnvironmentIndicator())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                        .equals(bkHarmCargoNatureType.getControlledEnvironmentIndicator())) {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setControlledEnvironmentIndicator(IndicatorTypeValues.TRUE);
                } else {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setControlledEnvironmentIndicator(IndicatorTypeValues.FALSE);
                }
            }
            if (!CBKFeedUtil.isEmpty(bkHarmCargoNatureType
                    .getOutofGaugeIndicator())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                        .equals(bkHarmCargoNatureType.getOutofGaugeIndicator())) {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setOutofGaugeIndicator(IndicatorTypeValues.TRUE);
                } else {
                    piBKCargoNatureType = getObject(PIBKCargoNatureType.class, piBKCargoNatureType);
                    piBKCargoNatureType
                            .setOutofGaugeIndicator(IndicatorTypeValues.FALSE);
                }
            }
            piBCPropertiesType.setNatureOfCargo(piBKCargoNatureType);
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateNatureOfCargo]");
    }

    /**
     * Function to populate MoveType
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateMoveType(PIBCPropertiesType piBCPropertiesType,
                                         PropertiesType bkHarmPropertiesType) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateMoveType]");
        if (!CBKFeedUtil.isEmpty(bkHarmPropertiesType.getMoveType())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DOOR_TO_DOOR
                    .equals(bkHarmPropertiesType.getMoveType())) {
                piBCPropertiesType.setMoveType(MoveTypeValues.DOOR_TO_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DOOR_TO_PORT
                    .equals(bkHarmPropertiesType.getMoveType())) {
                piBCPropertiesType.setMoveType(MoveTypeValues.DOOR_TO_PORT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PORT_TO_DOOR
                    .equals(bkHarmPropertiesType.getMoveType())) {
                piBCPropertiesType.setMoveType(MoveTypeValues.PORT_TO_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PORT_TO_PORT
                    .equals(bkHarmPropertiesType.getMoveType())) {
                piBCPropertiesType.setMoveType(MoveTypeValues.PORT_TO_PORT);
            }
        }
        log.debug("[Method Exit][CBookingCarrierProcessor:populateMoveType]");
    }

    /**
     * Function to populate Locations
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */
    private static void populateLocations(PIBCPropertiesType piBCPropertiesType,
                                          PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateLocations]");
        if (null != bkHarmPropertiesType.getLocations()) {
            LocationsType bkHarmLocationsType = bkHarmPropertiesType.getLocations();
            if (null != bkHarmLocationsType.getLocationDetails() && !bkHarmLocationsType.getLocationDetails().isEmpty()) {
                PIBCHdrLocationsType piBCHdrLocationsType = getLocationDetails(bkHarmLocationsType, bookingVO);
                if (null != piBCHdrLocationsType) {
                    piBCPropertiesType.setLocations(piBCHdrLocationsType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateLocations]");
    }

    /**
     * Function to get Location Details
     *
     * @param bkHarmLocationsType
     * @param bookingVO
     * @return
     */
    private static PIBCHdrLocationsType getLocationDetails(
            LocationsType bkHarmLocationsType, CBookingVO bookingVO) {
        log.debug("[Method Entry][CBookingCarrierProcessor:getLocationDetails]");
        PIBCHdrLocationsType piBCHdrLocationsType = null;
        if (null != bkHarmLocationsType.getLocationDetails()
                && !bkHarmLocationsType.getLocationDetails().isEmpty()) {
            List<LocationDetailsType> bkHarmLocationDetailsTypeList = bkHarmLocationsType
                    .getLocationDetails();
            for (LocationDetailsType bkHarmLocationDetailsType : bkHarmLocationDetailsTypeList) {
                PIBCHdrLocationType temppiBCHdrLocationType = new PIBCHdrLocationType();

                if (null != bkHarmLocationDetailsType.getLocation()) {
                    LocationType bkHarmLocationType = bkHarmLocationDetailsType
                            .getLocation();
                    populateLocationType(temppiBCHdrLocationType,
                            bkHarmLocationType);
                    if (null != temppiBCHdrLocationType.getLocationType()) {
                        populateLocation(temppiBCHdrLocationType,
                                bkHarmLocationDetailsType.getLocation(),
                                bookingVO);
                        populateLocationDate(temppiBCHdrLocationType,
                                bkHarmLocationDetailsType);

                        if (null == piBCHdrLocationsType) {
                            piBCHdrLocationsType = new PIBCHdrLocationsType();
                        }
                        piBCHdrLocationsType.getLocationDetails().add(
                                temppiBCHdrLocationType);
                    }
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierProcessor:getLocationDetails]");
        return piBCHdrLocationsType;
    }

    /**
     * Function to populate locationType
     *
     * @param piBCHdrLocationType
     * @param bkHarmLocationType
     */
    private static void populateLocationType(PIBCHdrLocationType piBCHdrLocationType,
                                             LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateLocationType]");

        if (null != bkHarmLocationType) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_LAST_NON_US_PORT
                    .equals(bkHarmLocationType.getType())) {
                piBCHdrLocationType
                        .setLocationType(PIBCHdrLocationTypeValues.LAST_NON_US_PORT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_FIRST_US_PORT
                    .equals(bkHarmLocationType.getType())) {
                piBCHdrLocationType
                        .setLocationType(PIBCHdrLocationTypeValues.FIRST_US_PORT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_FIRST_FOREIGN_PORT_OF_ACCEPTANCE
                    .equals(bkHarmLocationType.getType())) {
                piBCHdrLocationType
                        .setLocationType(PIBCHdrLocationTypeValues.FIRST_FOREIGN_PORT_OF_ACCEPTANCE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_FINAL_PORT_FOR_AMSDOCUMENTATION
                    .equals(bkHarmLocationType.getType())) {
                piBCHdrLocationType
                        .setLocationType(PIBCHdrLocationTypeValues.FINAL_PORT_FOR_AMS_DOCUMENTATION);
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateLocationType]");
    }

    /**
     * Function to populate locationDate
     *
     * @param piBCHdrLocationType
     * @param bkHarmLocationDetailsType
     */
    private static void populateLocationDate(PIBCHdrLocationType piBCHdrLocationType,
                                             LocationDetailsType bkHarmLocationDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateLocationDate]");
        if (null != bkHarmLocationDetailsType.getDate()
                && !bkHarmLocationDetailsType.getDate().isEmpty()) {
            List<DateType> bkHarmDateTypeList = bkHarmLocationDetailsType
                    .getDate();
            for (DateType bkHarmDateType : bkHarmDateTypeList) {
                if (null != bkHarmDateType.getFormat() && null != bkHarmDateType.getType() && null != bkHarmDateType.getValue()) {
                    PIBCHdrLocDateDetailsType piBCHdrLocDateDetailsType = new PIBCHdrLocDateDetailsType();
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ESTIMATED_ARRIVAL_DATE
                            .equals(bkHarmDateType.getType())) {
                        piBCHdrLocDateDetailsType
                                .setType(PIBCHdrLocDateTypeValues.ESTIMATED_ARRIVAL_DATE);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_AMS_FILING_DUE_DATE
                            .equals(bkHarmDateType.getType())) {
                        piBCHdrLocDateDetailsType
                                .setType(PIBCHdrLocDateTypeValues.AMS_FILING_DUE_DATE);
                    } else {
                        continue;
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDD
                            .equals(bkHarmDateType.getFormat())) {
                        piBCHdrLocDateDetailsType
                                .setFormat(PIDateFormatValues.CCYYMMDD);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMM
                            .equals(bkHarmDateType.getFormat())) {
                        piBCHdrLocDateDetailsType
                                .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMMSS
                            .equals(bkHarmDateType.getFormat())) {
                        piBCHdrLocDateDetailsType
                                .setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
                    } else {
                        continue;
                    }
                    piBCHdrLocDateDetailsType.setValue(bkHarmDateType.getValue());
                    if (null != piBCHdrLocDateDetailsType) {
                        piBCHdrLocationType.setLocationDate(piBCHdrLocDateDetailsType);
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateLocationDate]");
    }

    /**
     * Function to populate location
     *
     * @param piBCHdrLocationType
     * @param bkHarmLocationType
     * @param bookingVO
     */
    private static void populateLocation(PIBCHdrLocationType piBCHdrLocationType,
                                         LocationType bkHarmLocationType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateLocation]");
        if (null != bkHarmLocationType) {

            PIBKLocationType piBKLocationType = null;

            PILocationIdentifierType piLocationIdentifierType = getLocationIdentifier(bkHarmLocationType);
            if (null != piLocationIdentifierType) {
                piBKLocationType = getObject(PIBKLocationType.class, piBKLocationType);
                piBKLocationType.setLocationIdentifier(piLocationIdentifierType);
            }
            String locationCity = getLocationCity(bkHarmLocationType);
            if (null != locationCity) {
                piBKLocationType = getObject(PIBKLocationType.class, piBKLocationType);
                piBKLocationType.setCity(locationCity);
            }
            String locationSubDivision = getLocationSubDivision(bkHarmLocationType);
            if (null != locationCity) {
                piBKLocationType = getObject(PIBKLocationType.class, piBKLocationType);
                piBKLocationType.setSubDivision(locationSubDivision);
            }

            PICountryType piCountryType = getLocationCountry(bkHarmLocationType);
            if (null != piCountryType) {
                piBKLocationType = getObject(PIBKLocationType.class, piBKLocationType);
                piBKLocationType.setCountry(piCountryType);
            }
            if (bookingVO.getHeaderLocationLiteralMap() != null
                    && !bookingVO.getHeaderLocationLiteralMap().isEmpty()
                    && null != piBCHdrLocationType.getLocationType()) {
                NLocationType locType = CBKFeedUtil.HEADER_LOCATION_TYPE_MAP.get(piBCHdrLocationType.getLocationType().value());
                if (!CBKFeedUtil.isEmpty(bookingVO.getHeaderLocationLiteralMap().get(locType))) {
                    piBKLocationType = getObject(PIBKLocationType.class, piBKLocationType);
                    piBKLocationType.setLocationSystemLiteral(bookingVO
                            .getHeaderLocationLiteralMap().get(locType));
                }
            }
            if (null != piBKLocationType) {
                piBCHdrLocationType.setLocation(piBKLocationType);
            }

        }
        log.debug("[Method Exit][CBookingCarrierProcessor:populateLocation]");
    }

    /**
     * Function to get location identifier
     * <p>
     * bkHarmLocationType
     *
     * @return
     */
    private static PILocationIdentifierType getLocationIdentifier(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:getLocationIdentifier]");
        PILocationIdentifierType piLocationIdentifierType = null;
        if (null != bkHarmLocationType.getLocationIdentifier() && !bkHarmLocationType.getLocationIdentifier().isEmpty()) {
            piLocationIdentifierType = new PILocationIdentifierType();
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_UNLOC
                    .equals(bkHarmLocationType.getLocationIdentifier().get(0).getType())) {
                piLocationIdentifierType
                        .setType(PILocationIdentifierTypeValues.UNLOC);
                piLocationIdentifierType.setValue(bkHarmLocationType.getLocationIdentifier().get(
                        0).getValue());
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierProcessor:getLocationIdentifier]");
        return piLocationIdentifierType;
    }

    /**
     * Function to get location city
     *
     * @param bkHarmLocationType
     * @return
     */
    private static String getLocationCity(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:getLocationCity]");
        String locationCity = null;
        if (!CBKFeedUtil.isEmpty(bkHarmLocationType.getCity())) {
            locationCity = bkHarmLocationType.getCity();
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:getLocationCity]");
        return locationCity;
    }

    /**
     * Function to get location subdivision
     *
     * @param bkHarmLocationType
     * @return
     */
    private static String getLocationSubDivision(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:getLocationSubdivision]");
        String locationSubDivision = null;
        if (!CBKFeedUtil.isEmpty(bkHarmLocationType.getState())) {
            locationSubDivision = bkHarmLocationType.getState();
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:getLocationSubdivision]");
        return locationSubDivision;
    }

    /**
     * Function to get location country
     * <p>
     * bkHarmLocationType
     *
     * @return
     */
    private static PICountryType getLocationCountry(LocationType bkHarmLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:getLocationCountry]");
        PICountryType piCountryType = null;
        if (null != bkHarmLocationType.getCountry()) {
            CountryType bkHarmCountryType = bkHarmLocationType.getCountry();


            if (null != bkHarmCountryType.getCode()
                    && bkHarmCountryType.getCode().size() > 0
                    && null != bkHarmCountryType.getCode().get(0)
                    && IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE
                    .equals(bkHarmCountryType.getCode().get(0)
                            .getType())) {
                piCountryType = new PICountryType();
                PICountryCodeType piCountryCodeType = new PICountryCodeType();
                piCountryCodeType.setType(PICountryCodeTypeValues.ISO);

                if (null != bkHarmCountryType.getCode().get(0).getValue()) {
                    piCountryCodeType.setValue(bkHarmCountryType.getCode().get(
                            0).getValue());
                }
                piCountryType.setCode(piCountryCodeType);
                if (!CBKFeedUtil.isEmpty(bkHarmCountryType.getName())) {
                    piCountryType.setName(bkHarmCountryType.getName());
                }

            }

        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:getLocationCountry]");
        return piCountryType;
    }

    /**
     * Function to populate AcknowledgeCharges
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateAcknowledgedCharges(
            PIBCPropertiesType piBCPropertiesType,
            PropertiesType bkHarmPropertiesType) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateAcknowledgedCharges]");
        if (null != bkHarmPropertiesType.getCharges()) {
            PIBCChargeType piBCChargeType = null;
            if (null != bkHarmPropertiesType.getCharges().getCharge()
                    && !bkHarmPropertiesType.getCharges().getCharge().isEmpty()) {
                PIBCPropertiesType.AcknowledgedCharges acknowledgedCharges = null;
                List<ChargeType> bkHarmChargeList = bkHarmPropertiesType
                        .getCharges().getCharge();
                for (ChargeType charge : bkHarmChargeList) {

                    if (!CBKFeedUtil.isEmpty(charge.getChargeType())) {

                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_ADDITIONAL
                                .equals(charge.getChargeType())) {
                            piBCChargeType = new PIBCChargeType();
                            piBCChargeType
                                    .setChargeType(PIChargeTypeValues.ADDITIONAL);

                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_ALL_CHARGES
                                .equals(charge.getChargeType())) {
                            piBCChargeType = new PIBCChargeType();
                            piBCChargeType
                                    .setChargeType(PIChargeTypeValues.ALL_CHARGES);
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_DESTINATION_HAULAGE
                                .equals(charge.getChargeType())) {
                            piBCChargeType = new PIBCChargeType();
                            piBCChargeType
                                    .setChargeType(PIChargeTypeValues.DESTINATION_HAULAGE);
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_DESTINATION_TERMINAL_HANDLING
                                .equals(charge.getChargeType())) {
                            piBCChargeType = new PIBCChargeType();
                            piBCChargeType
                                    .setChargeType(PIChargeTypeValues.DESTINATION_TERMINAL_HANDLING);
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_OCEAN_FREIGHT
                                .equals(charge.getChargeType())) {
                            piBCChargeType = new PIBCChargeType();
                            piBCChargeType
                                    .setChargeType(PIChargeTypeValues.OCEAN_FREIGHT);
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_ORIGIN_TERMINAL_HANDLING
                                .equals(charge.getChargeType())) {
                            piBCChargeType = new PIBCChargeType();
                            piBCChargeType
                                    .setChargeType(PIChargeTypeValues.ORIGIN_TERMINAL_HANDLING);
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_ORIGIN_HAULAGE
                                .equals(charge.getChargeType())) {
                            piBCChargeType = new PIBCChargeType();
                            piBCChargeType
                                    .setChargeType(PIChargeTypeValues.ORIGIN_HAULAGE);

                        }
                        if (null != piBCChargeType && null != piBCChargeType.getChargeType()) {
                            if (null != charge.getReferences()) {
                                if (null != charge.getReferences().getReference() && !charge.getReferences().getReference().isEmpty()) {
                                    List<ReferenceType> chargeReferenceList = charge.getReferences().getReference();
                                    for (ReferenceType chargeReference : chargeReferenceList) {
                                        if (null != chargeReference.getType() && null != chargeReference.getValue()) {
                                            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGES_REFERENCE_CHARGE_NOTE
                                                    .equals(chargeReference.getType())) {
                                                piBCChargeType.setChargeNote(chargeReference.getValue());
                                            }

                                        }

                                    }
                                }
                            }
                        }
                        if (null != piBCChargeType) {
                            if (null == acknowledgedCharges) {
                                acknowledgedCharges = new AcknowledgedCharges();
                            }
                            acknowledgedCharges.getCharge().add(piBCChargeType);
                            piBCPropertiesType.setAcknowledgedCharges(acknowledgedCharges);
                        }

                    }

                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateAcknowledgedCharges]");
    }

    /**
     * Function to populate BCSplitDetails
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateBCSplitDetails(PIBCPropertiesType piBCPropertiesType,
                                               PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateBCSplitDetails]");
        if (null != bkHarmPropertiesType.getBookingSplitDetails()) {

            PIBCSplitDetailsType piBCSplitDetailsType = null;
            BookingSplitDetailsType bkHarmSplitDetails = bkHarmPropertiesType
                    .getBookingSplitDetails();

            IndicatorTypeValues splitIndicator = getSplitIndicator(bkHarmSplitDetails);
            if (null != splitIndicator) {
                piBCSplitDetailsType = getObject(PIBCSplitDetailsType.class, piBCSplitDetailsType);
                piBCSplitDetailsType.setSplitIndicator(splitIndicator);
            }
            List<PIBCSplitReasonTypeValues> piBCSplitReasonTypeValues = getSplitReason(bkHarmSplitDetails);
            if (null != piBCSplitReasonTypeValues) {
                piBCSplitDetailsType = getObject(PIBCSplitDetailsType.class, piBCSplitDetailsType);
                piBCSplitDetailsType.getSplitReason().addAll(piBCSplitReasonTypeValues);
            }
            String splitSpecifics = getSplitSpecifics(bkHarmSplitDetails);
            if (null != splitSpecifics) {
                piBCSplitDetailsType = getObject(PIBCSplitDetailsType.class, piBCSplitDetailsType);
                piBCSplitDetailsType.setSplitSpecifics(splitSpecifics);
            }
            String splitDescription = getSplitDescription(bkHarmSplitDetails);
            if (null != splitDescription) {
                piBCSplitDetailsType = getObject(PIBCSplitDetailsType.class, piBCSplitDetailsType);
                piBCSplitDetailsType.setSplitDescription(splitDescription);
            }
            /*if (null != bookingVO.getParentBookingId()) {
                piBCSplitDetailsType = getObject(PIBCSplitDetailsType.class, piBCSplitDetailsType);
                piBCSplitDetailsType.setParentInttraReference(bookingVO
                        .getParentBookingId().toString());
            }*/
            String parentInttraRef = bkHarmSplitDetails.getParentInttraReference();
            if(StringUtils.isNotBlank(parentInttraRef)){
                piBCSplitDetailsType.setParentInttraReference(parentInttraRef);
            }

            if (null != piBCSplitDetailsType) {
                piBCPropertiesType.setBCSplitDetails(piBCSplitDetailsType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBCSplitDetails]");
    }

    /**
     * Function to get SplitIndicator
     *
     * @param bkHarmSplitDetails
     * @return
     */
    private static IndicatorTypeValues getSplitIndicator(BookingSplitDetailsType bkHarmSplitDetails) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:getSplitIndicator]");
        IndicatorTypeValues splitIndicator = null;
        if (null != bkHarmSplitDetails.getSplitIndicator()) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSplitDetails.getSplitIndicator())) {
                splitIndicator = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSplitDetails.getSplitIndicator())) {
                splitIndicator = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:getSplitIndicator]");
        return splitIndicator;
    }

    /**
     * Function to get SplitReason
     *
     * @param bkHarmSplitDetails
     * @return
     */
    private static List<PIBCSplitReasonTypeValues> getSplitReason(BookingSplitDetailsType bkHarmSplitDetails) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:getSplitReason]");
        List<PIBCSplitReasonTypeValues> piBCSplitReasonTypeValues = null;

        if (null != bkHarmSplitDetails.getSplitReason()
                && !bkHarmSplitDetails.getSplitReason().isEmpty()) {
            List<StringAttributeCodeType> bkHarmSplitReasonList = bkHarmSplitDetails
                    .getSplitReason();

            for (StringAttributeCodeType bkHarmSplitReason : bkHarmSplitReasonList) {
                if (!CBKFeedUtil.isEmpty(bkHarmSplitReason.getValue())
                        && !CBKFeedUtil.isEmpty(bkHarmSplitReason.getCode())) {
                    piBCSplitReasonTypeValues = new ArrayList<PIBCSplitReasonTypeValues>();
                    PIBCSplitReasonTypeValues splitReasonTypeValues = null;
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DOCUMENTATION
                            .equals(bkHarmSplitReason.getCode())) {
                        splitReasonTypeValues = PIBCSplitReasonTypeValues.DOCUMENTATION;
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CONTAINERS_ROLLED
                            .equals(bkHarmSplitReason.getCode())) {
                        splitReasonTypeValues = PIBCSplitReasonTypeValues.CONTAINERS_ROLLED;

                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PER_CONTAINER_RELEASE
                            .equals(bkHarmSplitReason.getCode())) {
                        splitReasonTypeValues = PIBCSplitReasonTypeValues.PER_CONTAINER_RELEASE;
                    }
                    piBCSplitReasonTypeValues.add(splitReasonTypeValues);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:getSplitReason]");
        return piBCSplitReasonTypeValues;

    }

    /**
     * Function to get Specifics
     *
     * @param bkHarmSplitDetails
     * @return
     */
    private static String getSplitSpecifics(BookingSplitDetailsType bkHarmSplitDetails) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:getSplitSpecifics]");
        String splitSpecifics = null;
        if (null != bkHarmSplitDetails.getSplitSpecifics()
                && !bkHarmSplitDetails.getSplitSpecifics().isEmpty()) {
            List<String> splitSpecificsList = bkHarmSplitDetails
                    .getSplitSpecifics();
            splitSpecifics = CBKFeedUtil
                    .concatWithSpace(splitSpecificsList);
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:getSplitSpecifics]");
        return splitSpecifics;

    }

    /**
     * Function to get SplitDescription
     *
     * @param bkHarmSplitDetails
     * @return
     */
    private static String getSplitDescription(BookingSplitDetailsType bkHarmSplitDetails) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:getSplitDescription]");
        String splitDescription = null;
        if (null != bkHarmSplitDetails.getSplitDescription()
                && !bkHarmSplitDetails.getSplitDescription().isEmpty()) {
            List<String> splitDescriptionList = bkHarmSplitDetails
                    .getSplitDescription();
            splitDescription = CBKFeedUtil
                    .concatWithSpace(splitDescriptionList);
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:getSplitDescription]");
        return splitDescription;

    }

    /**
     * Function to populate BCPendingDetails
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */
    private static void populateBCPendingDetails(
            PIBCPropertiesType piBCPropertiesType,
            PropertiesType bkHarmPropertiesType) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateBCPendingDetails]");
        if (null != bkHarmPropertiesType
                .getBookingPendingDetails()) {
            PIBCPendingDetailsType piBCPendingDetailsType = null;
            BookingPendingDetailsType bkHarmBookingPendingDetailsType = bkHarmPropertiesType
                    .getBookingPendingDetails();

            if (null != bkHarmBookingPendingDetailsType.getPendingDescription()
                    && !bkHarmBookingPendingDetailsType.getPendingDescription()
                    .isEmpty()) {
                piBCPendingDetailsType = getObject(PIBCPendingDetailsType.class, piBCPendingDetailsType);
                List<String> pendingDescriptionList = bkHarmBookingPendingDetailsType
                        .getPendingDescription();
                piBCPendingDetailsType.setPendingDescription(CBKFeedUtil
                        .concatWithSpace(pendingDescriptionList));

            }

            if (null != bkHarmBookingPendingDetailsType.getPendingReason()
                    && !bkHarmBookingPendingDetailsType.getPendingReason()
                    .isEmpty()) {
                List<StringAttributeCodeType> bkHarmpendingReasonList = bkHarmBookingPendingDetailsType
                        .getPendingReason();
                if (bkHarmpendingReasonList != null && !bkHarmpendingReasonList.isEmpty() && piBCPendingDetailsType == null) {
                    piBCPendingDetailsType = new PIBCPendingDetailsType();
                }
                for (StringAttributeCodeType pendingReason : bkHarmpendingReasonList) {
                    if (!CBKFeedUtil.isEmpty(pendingReason.getCode())) {
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_AVAILABILITY_VERIFICATION
                                .equals(pendingReason.getCode())) {
                            piBCPendingDetailsType.getPendingReason().add(PIBCPendingReasonTypeValues.EQUIPMENT_AVAILABILITY_VERIFICATION);
                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_HAZARDOUS_COMMODITY_VERIFICATION
                                .equals(pendingReason.getCode())) {
                            piBCPendingDetailsType.getPendingReason().
                                    add(PIBCPendingReasonTypeValues.HAZARDOUS_COMMODITY_VERIFICATION);
                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CHARGE_VERIFICATION
                                .equals(pendingReason.getCode())) {
                            piBCPendingDetailsType.getPendingReason().add(PIBCPendingReasonTypeValues.CHARGE_VERIFICATION);
                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_SLOTS_AVAILABILITY_VERIFICATION
                                .equals(pendingReason.getCode())) {
                            piBCPendingDetailsType.getPendingReason().add(PIBCPendingReasonTypeValues.SLOTS_AVAILABILITY_VERIFICATION);
                        }
                    }
                }
                if (null != piBCPendingDetailsType) {
                    piBCPropertiesType.setBCPendingDetails(piBCPendingDetailsType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateBCPendingDetails]");
    }

    /**
     * Function to populate Compliance details
     *
     * @param piBCPropertiesType
     * @param bkHarmPropertiesType
     */

    private static void populateComplianceDetails(
            PIBCPropertiesType piBCPropertiesType,
            PropertiesType bkHarmPropertiesType) {
        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateComplianceDetails]");

        if (null != bkHarmPropertiesType.getComplianceDetails()) {
            ComplianceDetailsType bkHarmComplianceDetailsType = bkHarmPropertiesType
                    .getComplianceDetails();

            if (null != bkHarmComplianceDetailsType.getManifestFilingStatus()
                    && !bkHarmComplianceDetailsType.getManifestFilingStatus()
                    .isEmpty()) {
                PIBKManifestFilingStatusType manifestFilingStatus = null;
                List<ManifestFilingStatusType> bkHarmManifestFilingStatusTypeList = bkHarmComplianceDetailsType
                        .getManifestFilingStatus();
                PIBKComplianceDetailsType piBKCcomplianceDetails = null;
                // unit test whether list have only one mainfest since piwil
                // have no list of manifest
                for (ManifestFilingStatusType manifestFilingStatusType : bkHarmManifestFilingStatusTypeList) {

                    if (!CBKFeedUtil.isEmpty(manifestFilingStatusType.getFiler())
                            && !CBKFeedUtil.isEmpty(manifestFilingStatusType.getFilerID())) {
                        manifestFilingStatus = getObject(PIBKManifestFilingStatusType.class, manifestFilingStatus);
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MANIFEST_CARRIER
                                .equals(manifestFilingStatusType.getFiler())) {
                            manifestFilingStatus
                                    .setFiler(ManifestFilerTypeValues.CARRIER);
                            manifestFilingStatus
                                    .setFilerID(manifestFilingStatusType
                                            .getFilerID());
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MANIFEST_NOT_CARRIER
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
                        piBKCcomplianceDetails = getObject(PIBKComplianceDetailsType.class, piBKCcomplianceDetails);
                        piBKCcomplianceDetails
                                .setManifestFilingStatus(manifestFilingStatus);
                        piBCPropertiesType.setComplianceDetails(piBKCcomplianceDetails);
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateComplianceDetails]");
    }

    /**
     * return instance of class passed
     *
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public static <T> T getObject(Class<T> clazz, T obj) {

        if (obj == null) {
            try {
                return clazz.newInstance();
            } catch (Exception e) {
                log.debug(e.getMessage());
            }
        }
        return obj;
    }

    /**
     * Function to populate CommunicationDetails
     *
     * @param piCommunicationDetailsType
     * @param bkHarmCommunicationDetailsType
     */
    private static PICommunicationDetailsType populateCommunicationDetails(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmCommunicationDetailsType) {
        log.debug("[Method Entry][CBookingCarrierProcessor:populateCommunicationDetails]");

        if (null != bkHarmCommunicationDetailsType.getEmail() && !bkHarmCommunicationDetailsType.getEmail().isEmpty()) {
            for (String bkHarmEmail : bkHarmCommunicationDetailsType.getEmail()) {
                piCommunicationDetailsType.getEmail().add(bkHarmEmail);
            }
        }
        if (null != bkHarmCommunicationDetailsType.getFax() && !bkHarmCommunicationDetailsType.getFax().isEmpty()) {
            for (String bkHarmFax : bkHarmCommunicationDetailsType.getFax()) {
                piCommunicationDetailsType.getFax().add(bkHarmFax);
            }
        }
        if (null != bkHarmCommunicationDetailsType.getPhone() && !bkHarmCommunicationDetailsType.getPhone().isEmpty()) {
            for (String bkHarmPhone : bkHarmCommunicationDetailsType.getPhone()) {
                piCommunicationDetailsType.getPhone().add(bkHarmPhone);
            }
        }
        log.debug("[Method Exit][CBookingCarrierProcessor:populateCommunicationDetails]");
        return piCommunicationDetailsType;

    }
}
