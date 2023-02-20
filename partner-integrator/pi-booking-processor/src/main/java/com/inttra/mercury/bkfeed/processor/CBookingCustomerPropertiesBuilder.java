package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.util.NChargeType;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargeType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType.Charges;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Class to populate properties specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCustomerPropertiesBuilder extends
        CBKCustomerPropertiesBuilder {


    /**
     * Function to populate the properties element The elements for Booking are
     * populated here.
     */
    protected void populateProperties(PIBRPropertiesType piBRPropertiesType,
                                      PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populateProperties]");
        super.populateProperties(piBRPropertiesType, bkHarmPropertiesType,
                bookingVO);
        piBRPropertiesType.setBRType(PIBRTypeValues.BOOKING_REQUEST);
        populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);
        populateNatureOfCargo(piBRPropertiesType, bkHarmPropertiesType);
        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populateProperties]");
    }

    /**
     * Function to populate transaction state.In case of Booking Map 'Request'
     * to 'BookingRequest' Map 'Amend' to 'BookingAmendment' Map 'Cancel' to
     * 'BookingCancellation' from BK HARM payload
     */
    protected void populateTransactionState(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType) {

        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populateTransactionState]");
        if (null != bkHarmPropertiesType.getMessageState()) {
            String bkHarmMessageStatus = bkHarmPropertiesType.getMessageState();

            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BOOKING_STATUS_REQUEST
                    .equals(bkHarmMessageStatus)) {
                piBRPropertiesType
                        .setBRTransactionState(PIBRMessageStateTypeValues.BOOKING_REQUEST);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BOOKING_STATUS_AMEND
                    .equals(bkHarmMessageStatus)) {
                piBRPropertiesType
                        .setBRTransactionState(PIBRMessageStateTypeValues.BOOKING_AMENDMENT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BOOKING_STATUS_CANCEL
                    .equals(bkHarmMessageStatus)) {
                piBRPropertiesType
                        .setBRTransactionState(PIBRMessageStateTypeValues.BOOKING_CANCELLATION);
            }
        }

        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populateTransactionState]");
    }

    /**
     * Function to populate TransactionContact In case of Booking Information
     * contact is mandatory .So always map 'InformationContact' from BK HARM
     * payload.
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     */
    protected void populateTransactionContact(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {
        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populateTransactionContact]");
        if (null != bkHarmPropertiesType.getMessageContact()) {
            PIContactType piContactType = null;
            if (!CBKFeedUtil.isEmpty(bkHarmPropertiesType.getMessageContact()
                    .getType())) {
                piContactType = getObject(PIContactType.class, piContactType);
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_CONTACT_INFORMATION_CONTACT
                        .equals(bkHarmPropertiesType.getMessageContact()
                                .getType())) {
                    piContactType
                            .setType(PIContactTypeValues.INFORMATION_CONTACT);
                }
                if (null != piContactType) {
                    piContactType = getObject(PIContactType.class,
                            piContactType);

                    if (null != bkHarmPropertiesType.getMessageContact()
                            .getName()
                            && !bkHarmPropertiesType.getMessageContact()
                            .getName().isEmpty()) {
                        for (String bkHarmContactName : bkHarmPropertiesType
                                .getMessageContact().getName()) {
                            piContactType.setName(CBKFeedUtil.subString(
                                    bkHarmContactName, 35));
                        }
                    }
                    if (null != bkHarmPropertiesType.getMessageContact()
                            .getCommunicationDetails()) {
                        CommunicationDetailsType bkHarmCommunicationDetailsType = bkHarmPropertiesType
                                .getMessageContact().getCommunicationDetails();
                        if ((null != bkHarmCommunicationDetailsType.getEmail()
                                && !bkHarmCommunicationDetailsType.getEmail()
                                .isEmpty())
                                || (null != bkHarmCommunicationDetailsType
                                .getPhone()
                                && !bkHarmCommunicationDetailsType.getPhone()
                                .isEmpty())
                                || (null != bkHarmCommunicationDetailsType
                                .getFax()
                                && !bkHarmCommunicationDetailsType.getFax()
                                .isEmpty())) {
                            PICommunicationDetailsType piCommunicationDetailsType = new PICommunicationDetailsType();
                            populateCommunicationDetails(
                                    piCommunicationDetailsType,
                                    bkHarmCommunicationDetailsType);
                            if (null != piCommunicationDetailsType) {
                                piContactType
                                        .setCommunicationDetails(piCommunicationDetailsType);
                            }
                        }
                        piBRPropertiesType
                                .setBRTransactionContact(piContactType);
                    }
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populateTransactionContact]");

    }

    /**
     * Function to populate the properties comment. In case of booking map
     * 'CustomerCOmments' in harm payload to 'GeneralComments'.Do not map
     * CustomerChangeSummary in Kewill Payload.
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     */
    protected void populatePropertiesComments(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType) {

        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populatePropertiesComments]");
        PIBRHdrCommentType piBRHdrCommentType = null;
        PIBRPropertiesType.Comments piBRComments = null;
        StringBuilder generalComments = null;
        StringBuilder customerChangeSummary = null;
        final String DELIMITER = " ";
        if (null != bkHarmPropertiesType.getComments()) {

            CommentsType bkHarmCommentsType = bkHarmPropertiesType
                    .getComments();
            List<StringAttributeTypeType> bkHarmCommentList = bkHarmCommentsType
                    .getComment();
            if (null != bkHarmCommentList && !bkHarmCommentList.isEmpty()) {

                piBRComments = new PIBRPropertiesType.Comments();
                for (StringAttributeTypeType bkHarmComment : bkHarmCommentList) {

                    if (null != bkHarmComment.getType()
                            && null != bkHarmComment.getValue()) {
                        piBRHdrCommentType = new PIBRHdrCommentType();
                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_COMMENTS_CUSTOMER_COMMENTS
                                .equals(bkHarmComment.getType())) {
                            if (null == generalComments) {
                                generalComments = new StringBuilder();
                            } else {
                                generalComments.append(DELIMITER);
                            }
                            generalComments.append(bkHarmComment.getValue());
                        }
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_COMMENTS_CUSTOMER_CHANGE_SUMMARY
                                .equals(bkHarmComment.getType())) {
                            if (null == customerChangeSummary) {
                                customerChangeSummary = new StringBuilder();
                            } else {
                                customerChangeSummary.append(DELIMITER);
                            }
                            customerChangeSummary.append(bkHarmComment.getValue());
                        }
                    }
                }
            }
        }
        if (null != generalComments) {
            piBRHdrCommentType
                    .setType(PIBRHdrCommentTypeValues.GENERAL_COMMENTS);
            String generalCommentsString = CBKFeedUtil.subString(
                    generalComments.toString(), MAX_LENGTH);
            piBRHdrCommentType.setValue(generalCommentsString);
            piBRComments.getComment().add(piBRHdrCommentType);
            piBRPropertiesType.setComments(piBRComments);
        }

        if (null != customerChangeSummary) {
            PIBRHdrCommentType changeSummaryCommentType = new PIBRHdrCommentType();
            changeSummaryCommentType.setType(PIBRHdrCommentTypeValues.CUSTOMER_CHANGE_SUMMARY);
            String customerChangeSummaryString = CBKFeedUtil.subString(
                    customerChangeSummary.toString(), MAX_LENGTH);
            changeSummaryCommentType.setValue(customerChangeSummaryString);
            if (piBRPropertiesType.getComments() != null) {
                piBRPropertiesType.getComments().getComment().add(changeSummaryCommentType);
            } else {
                piBRComments.getComment().add(changeSummaryCommentType);
                piBRPropertiesType.setComments(piBRComments);
            }
        }

        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populatePropertiesComments]");
    }

    /**
     * Function to populate location details In case of booking, Map
     * �EstimatedDepartureDate' as �EarliestDepartureDate�. Map
     * 'EstimatedArrivalDate' to 'LatestDeliveryDate'.
     */
    protected void populatePropertiesLocationDate(
            PIBRHdrLocationType piBRHdrLocationType,
            LocationDetailsType bkHarmLocationDetailsType) {

        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populatePropertiesLocationDate]");
        List<DateType> bkHarmLocationDates = bkHarmLocationDetailsType
                .getDate();

        if (null != bkHarmLocationDetailsType.getDate()
                && !bkHarmLocationDetailsType.getDate().isEmpty()) {

            for (DateType dateType : bkHarmLocationDates) {
                if (null != dateType.getType() && null != dateType.getFormat()
                        && null != dateType.getValue()) {
                    PIBRHdrLocDateDetailsType piBRHdrLocDateDetailsType = null;
                    if (IBookingFeedConstants.EXPORT_BR_LOCATION_DATE_ESTIMATED_DEPARTURE_DATE
                            .equals(dateType.getType())) {
                        piBRHdrLocDateDetailsType = getObject(
                                PIBRHdrLocDateDetailsType.class,
                                piBRHdrLocDateDetailsType);
                        piBRHdrLocDateDetailsType
                                .setType(PIBRHdrLocDateTypeValues.EARLIEST_DEPARTURE_DATE);
                    } else if (IBookingFeedConstants.EXPORT_BR_LOCATION_DATE_ESTIMATED_ARRIVAL_DATE
                            .equals(dateType.getType())) {
                        piBRHdrLocDateDetailsType = getObject(
                                PIBRHdrLocDateDetailsType.class,
                                piBRHdrLocDateDetailsType);
                        piBRHdrLocDateDetailsType
                                .setType(PIBRHdrLocDateTypeValues.LATEST_DELIVERY_DATE);
                    } else { // other types in harm payload is not required in
                        // partner payload.
                        continue;
                    }
                    if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDD
                            .equals(dateType.getFormat())) {
                        piBRHdrLocDateDetailsType
                                .setFormat(PIDateFormatValues.CCYYMMDD);
                    } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMM
                            .equals(dateType.getFormat())) {
                        piBRHdrLocDateDetailsType
                                .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                    } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMMSS
                            .equals(dateType.getFormat())) {
                        piBRHdrLocDateDetailsType
                                .setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
                    } else { // other types in harm payload is not required in
                        // partner payload.
                        continue;
                    }
                    piBRHdrLocDateDetailsType.setValue(dateType.getValue());
                    piBRHdrLocationType
                            .setLocationDate(piBRHdrLocDateDetailsType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populatePropertiesLocationDate]");
    }

    /**
     * Function to populate properties charge Inaddition charge type and payment
     * term, booking data feed must also map details such as charge party ans
     * charge location.These details are not there for SO
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     */
    protected void populatePropertiesCharges(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populatePropertiesCharges]");
        if (null != bkHarmPropertiesType.getCharges()
                && !bkHarmPropertiesType.getCharges().getCharge().isEmpty()) {

            List<ChargeType> bkHarmChargeTypeList = bkHarmPropertiesType
                    .getCharges().getCharge();
            Charges piCharges = new Charges();
            for (ChargeType bkHarmChargeType : bkHarmChargeTypeList) {
                PIBRChargeType pibrChargeType = new PIBRChargeType();
                populatePaymentTerm(pibrChargeType, bkHarmChargeType);
                populateChargeParty(pibrChargeType, bkHarmChargeType);
                populateChargeType(pibrChargeType, bkHarmChargeType);
                populateChargeLocation(pibrChargeType, bkHarmChargeType,
                        bookingVO);
                piCharges.getCharge().add(pibrChargeType);
            }

            piBRPropertiesType.setCharges(piCharges);
        }
        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populatePropertiesCharges]");
    }

    /**
     * Function to populate charge location
     *
     * @param pibrChargeType
     * @param bkHarmChargeType
     */
    protected void populateChargeLocation(PIBRChargeType pibrChargeType,
                                          ChargeType bkHarmChargeType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populateChargeLocation]");
        if (null != bkHarmChargeType.getLocation()
                && bkHarmChargeType.getLocation().size() > 0) {
            List<LocationType> bkHarmLocationList = bkHarmChargeType
                    .getLocation();
            PIBRChargeLocationType piBRChargeLocationType = new PIBRChargeLocationType();
            for (LocationType bkHarmLocationType : bkHarmLocationList) {

				/* Populate City */
                if (!CBKFeedUtil.isEmpty(bkHarmLocationType.getCity())) {
                    piBRChargeLocationType
                            .setCity(bkHarmLocationType.getCity());
                }
                /* Populate State */
                if (!CBKFeedUtil.isEmpty(bkHarmLocationType.getState())) {
                    piBRChargeLocationType.setSubDivision(bkHarmLocationType
                            .getState());
                }

				/* Populate Location type */
                if (!CBKFeedUtil.isEmpty(bkHarmLocationType.getType())) {
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_PARTY_LOCATION_PLACE_OF_PAYMENT
                            .equals(bkHarmLocationType.getType())) {
                        piBRChargeLocationType
                                .setLocationType(PIBRChargeLocationTypeValues.PLACE_OF_PAYMENT);
                    }

                    if (bookingVO.getChargeLocationLiteralMap() != null
                            && !bookingVO.getChargeLocationLiteralMap().isEmpty()) {
                        NChargeType chargeType = CBKFeedUtil.CHARGE_TYPE_MAP
                                .get(pibrChargeType.getChargeType().value());
                        if (null != bookingVO.getChargeLocationLiteralMap()
                                .get(chargeType)) {
                            piBRChargeLocationType
                                    .setLocationSystemLiteral(bookingVO
                                            .getChargeLocationLiteralMap().get(
                                                    chargeType));
                        }
                    }
                }

				/* Populate location identifier */
                if (null != bkHarmLocationType.getLocationIdentifier()
                        && bkHarmLocationType.getLocationIdentifier().size() > 0
                        && null != bkHarmLocationType.getLocationIdentifier()
                        .get(0)) {
                    PILocationIdentifierType piLocationIdentifierType = new PILocationIdentifierType();
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_LOCATION_IDENTIFIER_CODE
                            .equals(bkHarmLocationType.getLocationIdentifier()
                                    .get(0).getType())) {
                        piLocationIdentifierType
                                .setType(PILocationIdentifierTypeValues.UNLOC);

                        if (!CBKFeedUtil.isEmpty(bkHarmLocationType
                                .getLocationIdentifier().get(0).getValue())) {
                            piLocationIdentifierType
                                    .setValue(bkHarmLocationType
                                            .getLocationIdentifier().get(0)
                                            .getValue());
                        }
                    }
                    piBRChargeLocationType
                            .setLocationIdentifier(piLocationIdentifierType);
                }

				/* Populate country */
                if (null != bkHarmLocationType.getCountry()) {
                    PICountryType piCountryType = new PICountryType();
                    PICountryCodeType piCountryCodeType = new PICountryCodeType();
                    CountryType bkHarmCountryType = bkHarmLocationType
                            .getCountry();
                    if (null != bkHarmCountryType.getCode()
                            && !bkHarmCountryType.getCode().isEmpty()
                            && IBookingFeedConstants.EXPORT_BR_BK_HARM_COUNTRY_CODE_ISO
                            .equals(bkHarmCountryType.getCode().get(0)
                                    .getType())
                            && !CBKFeedUtil.isEmpty(bkHarmCountryType.getCode()
                            .get(0).getValue())) {
                        piCountryCodeType.setType(PICountryCodeTypeValues.ISO);
                        piCountryCodeType.setValue(bkHarmCountryType.getCode()
                                .get(0).getValue());
                        piCountryType.setCode(piCountryCodeType);
                        if (!CBKFeedUtil.isEmpty(bkHarmCountryType.getName())) {
                            piCountryType.setName(bkHarmCountryType.getName());
                        }
                        piBRChargeLocationType.setCountry(piCountryType);
                    }
                }
            }
            pibrChargeType.setChargeLocation(piBRChargeLocationType);
        }

        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populateChargeLocation]");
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

    /**
     * Function to populate CommunicationDetails
     *
     * @param piCommunicationDetailsType
     * @param bkHarmCommunicationDetailsType
     */
    private PICommunicationDetailsType populateCommunicationDetails(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmCommunicationDetailsType) {
        log.debug("[Method Entry][CBookingCustomerPropertiesBuilder:populateCommunicationDetails]");

        if (null != bkHarmCommunicationDetailsType.getEmail()
                && !bkHarmCommunicationDetailsType.getEmail().isEmpty()) {
            for (String bkHarmEmail : bkHarmCommunicationDetailsType.getEmail()) {
                piCommunicationDetailsType.getEmail().add(bkHarmEmail);
            }
        }
        if (null != bkHarmCommunicationDetailsType.getFax()
                && !bkHarmCommunicationDetailsType.getFax().isEmpty()) {
            for (String bkHarmFax : bkHarmCommunicationDetailsType.getFax()) {
                piCommunicationDetailsType.getFax().add(bkHarmFax);
            }
        }
        if (null != bkHarmCommunicationDetailsType.getPhone()
                && !bkHarmCommunicationDetailsType.getPhone().isEmpty()) {
            for (String bkHarmPhone : bkHarmCommunicationDetailsType.getPhone()) {
                piCommunicationDetailsType.getPhone().add(bkHarmPhone);
            }
        }
        log.debug("[Method Exit][CBookingCustomerPropertiesBuilder:populateCommunicationDetails]");
        return piCommunicationDetailsType;

    }

}
