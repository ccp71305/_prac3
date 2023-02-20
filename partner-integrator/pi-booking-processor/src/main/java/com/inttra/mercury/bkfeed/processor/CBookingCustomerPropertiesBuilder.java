package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargeType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipHaulageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePointType;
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
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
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


    protected void populateEquipmentHaulage(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentHaulage]");

        PIBREquipHaulageType piBREquipHaulageType = new PIBREquipHaulageType();
        EquipmentHaulageType bkHarmEquipmentHaulageType = bkHarmEquipmentType
                .getEquipmentHaulage();
        if (null != bkHarmEquipmentHaulageType) {
            populateHaulageArrangement(piBREquipHaulageType,
                    bkHarmEquipmentHaulageType);
            populateHaulagePoint(piBREquipHaulageType,
                    bkHarmEquipmentHaulageType);
            piBREquipmentType.setEquipmentHaulage(piBREquipHaulageType);
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentHaulage]");
    }


    /**
     * Function to populate Haulage Arrangement
     *
     * @param piBREquipHaulageType
     * @param bkHarmEquipmentHaulageType
     */

    private void populateHaulageArrangement(
            PIBREquipHaulageType piBREquipHaulageType,
            EquipmentHaulageType bkHarmEquipmentHaulageType) {
        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageArrangement]");
        if (null != bkHarmEquipmentHaulageType.getHaulageArrangement()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_CARRIER
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.CARRIER_CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_MERCHANT
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.CARRIER_MERCHANT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_CARRIER
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.MERCHANT_CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_MERCHANT
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageArrangement]");
    }

    /**
     * Function to populate HaulagePoint
     *
     * @param piBREquipHaulageType
     * @param bkHarmEquipmentHaulageType
     */

    private void populateHaulagePoint(
            PIBREquipHaulageType piBREquipHaulageType,
            EquipmentHaulageType bkHarmEquipmentHaulageType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulagePoint]");
        List<HaulagePointType> bkHarmHaulagePointTypeList = bkHarmEquipmentHaulageType
                .getHaulagePoint();
        if (null != bkHarmHaulagePointTypeList
                && bkHarmHaulagePointTypeList.size() > 0) {
            for (HaulagePointType bkHarmHaulagePointType : bkHarmHaulagePointTypeList) {
                PIBRHaulagePointType piBRHaulagePointType = null;
                if (null != bkHarmHaulagePointType.getHaulageAddress()) {
                    piBRHaulagePointType = getHaulageAddress(bkHarmHaulagePointType
                            .getHaulageAddress());
                    if (null != piBRHaulagePointType
                            && null != piBRHaulagePointType.getHaulageAddress()) {
                        piBREquipHaulageType.getHaulagePoint().add(
                                piBRHaulagePointType);
                        if (null != bkHarmHaulagePointType.getDate()
                                && bkHarmHaulagePointType.getDate().size() > 0
                                && null != piBRHaulagePointType
                                .getHaulageAddress().getRole()) {

                            for (DateType bkHarmHaulageDateType : bkHarmHaulagePointType
                                    .getDate()) {
                                populateHaulageDate(piBRHaulagePointType,
                                        bkHarmHaulageDateType,
                                        piBRHaulagePointType
                                                .getHaulageAddress());

                            }

                        }
                    }
                }
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulagePoint]");

    }


    /**
     * Function to populate HaulageDate
     */
    private void populateHaulageDate(PIBRHaulagePointType piBRHaulagePointType,
                                     DateType bkHarmHaulageDateType,
                                     PIBRHaulagePartyType piBRHaulagePartyType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageDate]");

        if (!CBKFeedUtil.isEmpty(bkHarmHaulageDateType.getFormat())
                && !CBKFeedUtil.isEmpty(bkHarmHaulageDateType.getType())
                && !CBKFeedUtil.isEmpty(bkHarmHaulageDateType.getValue())) {
            PIBRHaulageDateType piBRHaulageDateType = new PIBRHaulageDateType();
            String bkHarmHaulageDate = bkHarmHaulageDateType.getType();
            if (PIBRHaulagePartyTypeValues.SHIP_TO_DOOR
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_DOOR_DELIVERY_DATE
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.REQUESTED_DOOR_DELIVERY_DATE);
            } else if (PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_POSITIONING_DATE
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.EMPTY_POSITIONING_DATE);
            } else if (PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_FULL_PICK_UP_DATE_TIME
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
            } else if (PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_FULL_PICK_UP_DATE_TIME
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
            } else if (PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_POSITION_DATE_AT_STOP_OFF
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.REQUESTED_POSITION_DATE_AT_STOP_OFF);
            }
            if (PIBRHaulagePartyTypeValues.EMPTY_PICK_UP
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_EMPTY_PICK_UP_DATE
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.REQUESTED_EMPTY_PICK_UP_DATE);
            }

            if (null != piBRHaulageDateType.getType()) {
                if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMMSS
                        .equals(bkHarmHaulageDateType.getFormat())) {
                    piBRHaulageDateType
                            .setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
                } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMM
                        .equals(bkHarmHaulageDateType.getFormat())) {
                    piBRHaulageDateType
                            .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDD
                        .equals(bkHarmHaulageDateType.getFormat())) {
                    piBRHaulageDateType.setFormat(PIDateFormatValues.CCYYMMDD);
                }
                piBRHaulageDateType.setValue(bkHarmHaulageDateType.getValue());
                piBRHaulagePointType.getDate().add(piBRHaulageDateType);
            }
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageDate]");

    }

    /**
     * Function to populate HaulageAddress
     */
    protected PIBRHaulagePointType getHaulageAddress(
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getHaulageAddress]");
        PIBRHaulagePointType piBRHaulagePointType = null;
        PIBRHaulagePartyType piBRHaulagePartyType = null;
        if (null != bkHarmHaulageAddress.getRole()) {
            PIBRHaulagePartyTypeValues piBRHaulagePartyTypeValues = getHaulageAddressRole(bkHarmHaulageAddress);
            if (null != piBRHaulagePartyTypeValues) { // populate other details
                // only if address role
                // is populated
                piBRHaulagePartyType = getObject(PIBRHaulagePartyType.class,
                        piBRHaulagePartyType);
                piBRHaulagePartyType.setRole(piBRHaulagePartyTypeValues);
                PIPartyIdentifierType piPartyIdentifierType = getHaulageAddressPartyIdentifier(bkHarmHaulageAddress);
                if (null != piPartyIdentifierType) {
                    piBRHaulagePartyType
                            .setPartyIdentifier(piPartyIdentifierType);
                }
                populateHaulageAddressDUNSNumberAndPassThroughCode(
                        piBRHaulagePartyType, bkHarmHaulageAddress);
                populateHaulageAddressAddress(piBRHaulagePartyType,
                        bkHarmHaulageAddress);

                populateHaulageAddressPartyName(piBRHaulagePartyType,
                        bkHarmHaulageAddress);
                populateHaulageAddressContacts(piBRHaulagePartyType,
                        bkHarmHaulageAddress);
                piBRHaulagePointType = getObject(PIBRHaulagePointType.class,
                        piBRHaulagePointType);
                piBRHaulagePointType.setHaulageAddress(piBRHaulagePartyType);

            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getHaulageAddress]");
        return piBRHaulagePointType;

    }

    /**
     * Function to populate HaulageAddress Role
     */
    private PIBRHaulagePartyTypeValues getHaulageAddressRole(
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getHaulageAddressRole]");
        PIBRHaulagePartyTypeValues piBRHaulagePartyTypeValues = null;
        if (null != bkHarmHaulageAddress.getRole()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_SHIP_FROM_DOOR
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_SHIP_TO_DOOR
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.SHIP_TO_DOOR;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_INTERMEDIATE_STOP_OFF
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_PICK_UP
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.EMPTY_PICK_UP;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_FULL_DROP_OFF
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.FULL_DROP_OFF;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getHaulageAddressRole]");
        return piBRHaulagePartyTypeValues;
    }


    /**
     * Function to populate HaulageAddress PartyName
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressPartyName(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyName]");
        if (null != bkHarmHaulageAddress.getPartyName()
                && !bkHarmHaulageAddress.getPartyName().isEmpty()) {
            for (String partyName : bkHarmHaulageAddress.getPartyName()) {
                if (!CBKFeedUtil.isEmpty(partyName)) {
                    piBRHaulagePartyType.getPartyName().add(partyName);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyName]");
    }

    /**
     * Function to populate HaulageAddress Contacts Element
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressContacts(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressContacts]");
        ContactsType bkHarmHaulageAddressContacts = bkHarmHaulageAddress
                .getContacts();
        if (null != bkHarmHaulageAddressContacts) {
            PIEquipmentContactType piEquipmentContactType = getEquipmentContact(bkHarmHaulageAddressContacts);
            if (null != piEquipmentContactType) {
                PIEquipmentContactsType piEquipmentContactsType = new PIEquipmentContactsType();
                piEquipmentContactsType.setContact(piEquipmentContactType);
                piBRHaulagePartyType.setContacts(piEquipmentContactsType);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContacts]");

    }


    /**
     * Function to populate Equipment Contact Element
     */
    protected PIEquipmentContactType getEquipmentContact(
            ContactsType bkHarmEquipmentContacts) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContact]");
        PIEquipmentContactType piEquipmentContactType = null;
        List<ContactType> bkHarmEquipmentContactList = bkHarmEquipmentContacts
                .getContact();

        if (null != bkHarmEquipmentContactList
                && bkHarmEquipmentContactList.size() > 0) {
            for (ContactType bkHarmEquipmentContact : bkHarmEquipmentContactList) {
                piEquipmentContactType = new PIEquipmentContactType();
                populateEquipmentContactType(piEquipmentContactType,
                        bkHarmEquipmentContact);
                if (null != piEquipmentContactType.getType()) {
                    populateEquipmentContactName(piEquipmentContactType,
                            bkHarmEquipmentContact);
                    populateEquipmentContactCommunicationDetails(
                            piEquipmentContactType, bkHarmEquipmentContact);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContact]");
        return piEquipmentContactType;

    }

    /**
     * Function to populate Equipment Contact Type
     *
     * @param piEquipmentContactType
     * @param bkHarmEquipmentContact
     */
    private void populateEquipmentContactType(
            PIEquipmentContactType piEquipmentContactType,
            ContactType bkHarmEquipmentContact) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactType]");
        String bkHarmEquipmentContactType = bkHarmEquipmentContact.getType();
        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentContactType)) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EQUIPMENT_CONTACT
                    .equals(bkHarmEquipmentContactType)) {
                piEquipmentContactType
                        .setType(PIEquipmentContactTypeValues.EQUIPMENT_CONTACT);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactType]");

    }

    /**
     * Function to populate Equipment Contact Name
     *
     * @param piEquipmentContactType
     * @param bkHarmEquipmentContact
     */
    private void populateEquipmentContactName(
            PIEquipmentContactType piEquipmentContactType,
            ContactType bkHarmEquipmentContact) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactName]");
        List<String> bkHarmEquipmentContactNameList = bkHarmEquipmentContact
                .getName();
        if (null != bkHarmEquipmentContactNameList
                && !bkHarmEquipmentContactNameList.isEmpty()) {

            for (String bkHarmEquipmentContactName : bkHarmEquipmentContactNameList) {
                if (!CBKFeedUtil.isEmpty(bkHarmEquipmentContactName)) {
                    piEquipmentContactType.setName(bkHarmEquipmentContactName);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactName]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails
     *
     * @param piEquipmentContactType
     * @param bkHarmEquipmentContact
     */
    private void populateEquipmentContactCommunicationDetails(
            PIEquipmentContactType piEquipmentContactType,
            ContactType bkHarmEquipmentContact) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetails]");
        CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails = bkHarmEquipmentContact
                .getCommunicationDetails();
        if (null != bkHarmEquipmentContactCommunicationDetails) {
            PICommunicationDetailsType piCommunicationDetailsType = new PICommunicationDetailsType();
            populateEquipmentContactCommunicationPhone(
                    piCommunicationDetailsType,
                    bkHarmEquipmentContactCommunicationDetails);
            populateEquipmentContactCommunicationFax(
                    piCommunicationDetailsType,
                    bkHarmEquipmentContactCommunicationDetails);
            populateEquipmentContactCommunicationEmail(
                    piCommunicationDetailsType,
                    bkHarmEquipmentContactCommunicationDetails);
            piEquipmentContactType
                    .setCommunicationDetails(piCommunicationDetailsType);
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetails]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails - Phone
     *
     * @param piCommunicationDetailsType
     * @param bkHarmEquipmentContactCommunicationDetails
     */
    private void populateEquipmentContactCommunicationPhone(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsPhone]");
        List<String> bkHarmEquipmentContactCommunicationPhoneList = bkHarmEquipmentContactCommunicationDetails
                .getPhone();
        if (null != bkHarmEquipmentContactCommunicationPhoneList
                && bkHarmEquipmentContactCommunicationPhoneList.size() > 0) {
            for (String bkHarmEquipmentContactCommunicationPhone : bkHarmEquipmentContactCommunicationPhoneList) {
                if (!CBKFeedUtil
                        .isEmpty(bkHarmEquipmentContactCommunicationPhone)) {
                    piCommunicationDetailsType.getPhone().add(
                            bkHarmEquipmentContactCommunicationPhone);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsPhone]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails - Fax
     *
     * @param piCommunicationDetailsType
     * @param bkHarmEquipmentContactCommunicationDetails
     */
    private void populateEquipmentContactCommunicationFax(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsFax]");
        List<String> bkHarmEquipmentContactCommunicationFaxList = bkHarmEquipmentContactCommunicationDetails
                .getFax();
        if (null != bkHarmEquipmentContactCommunicationFaxList
                && bkHarmEquipmentContactCommunicationFaxList.size() > 0) {
            for (String bkHarmEquipmentContactCommunicationFax : bkHarmEquipmentContactCommunicationFaxList) {
                if (!CBKFeedUtil
                        .isEmpty(bkHarmEquipmentContactCommunicationFax)) {
                    piCommunicationDetailsType.getFax().add(
                            bkHarmEquipmentContactCommunicationFax);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsFax]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails - Email
     *
     * @param piCommunicationDetailsType
     * @param bkHarmEquipmentContactCommunicationDetails
     */
    private void populateEquipmentContactCommunicationEmail(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsEmail]");

        List<String> bkHarmEquipmentContactCommunicationEmailList = bkHarmEquipmentContactCommunicationDetails
                .getEmail();
        if (null != bkHarmEquipmentContactCommunicationEmailList
                && bkHarmEquipmentContactCommunicationEmailList.size() > 0) {
            for (String bkHarmEquipmentContactCommunicationEmail : bkHarmEquipmentContactCommunicationEmailList) {
                if (!CBKFeedUtil
                        .isEmpty(bkHarmEquipmentContactCommunicationEmail)) {
                    piCommunicationDetailsType.getEmail().add(
                            bkHarmEquipmentContactCommunicationEmail);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsEmail]");

    }

    /**
     * Function to populate HaulageAddress PartyIdentifier
     */
    private PIPartyIdentifierType getHaulageAddressPartyIdentifier(
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyIdentifier]");
        PIPartyIdentifierType piPartyIdentifierType = null;
        if (null != bkHarmHaulageAddress.getPartyIdentifier()
                && !bkHarmHaulageAddress.getPartyIdentifier().isEmpty()) {
            List<StringAttributeTypeType> bkHarmPartyIdentifierList = bkHarmHaulageAddress
                    .getPartyIdentifier();
            for (StringAttributeTypeType bkHarmPartyIdentifier : bkHarmPartyIdentifierList) {
                String partyIdentifierType = bkHarmPartyIdentifier.getType();
                String partyIdentifierValue = bkHarmPartyIdentifier.getValue();
                if (!CBKFeedUtil.isEmpty(partyIdentifierType)
                        && !CBKFeedUtil.isEmpty(partyIdentifierValue)) {
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID
                            .equals(partyIdentifierType)) {
                        piPartyIdentifierType = new PIPartyIdentifierType();
                        piPartyIdentifierType
                                .setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                        piPartyIdentifierType.setValue(partyIdentifierValue);
                    }
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyIdentifier]");
        return piPartyIdentifierType;
    }

    /**
     * Function to populate HaulageAddress DUNSNumber And PassThroughCode
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressDUNSNumberAndPassThroughCode(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {
        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressDUNSNumberAndPassThroughCode]");
        if (null != bkHarmHaulageAddress.getPartyIdentifier()
                && bkHarmHaulageAddress.getPartyIdentifier().size() > 0
                && null != bkHarmHaulageAddress.getPartyIdentifier().get(0)
                && null != bkHarmHaulageAddress.getPartyIdentifier().get(0).getValue()) {

            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTFIER_DUNS_NUMBER
                    .equals(bkHarmHaulageAddress.getPartyIdentifier().get(0)
                            .getType())) {
                piBRHaulagePartyType.setDUNSNumber(bkHarmHaulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE
                    .equals(bkHarmHaulageAddress.getPartyIdentifier().get(0)
                            .getType())) {
                piBRHaulagePartyType.setPassThroughCode(bkHarmHaulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddressDUNSNumberAndPassThroughCode]");
    }

    /**
     * Function to populate HaulageAddress Address Element
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressAddress(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddress]");
        if (!CBKFeedUtil.isEmpty(bkHarmHaulageAddress.getAddress())) {
            CBKCustomerHelper cBKCustomerHelper = new CBKCustomerHelper();
            PIAddressType piAddressType = null;
            UnstructuredAddressType bkHarmUnstructuredAddressType = null;
            if (null != bkHarmHaulageAddress.getAddress()
                    .getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getUnstructuredAddress();
            }

            if (!CBKFeedUtil.isEmpty(bkHarmHaulageAddress.getAddress()
                    .getStructuredAddress())) {
                StructuredAddressType bkHarmStructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getStructuredAddress();

                PISIStructuredAddressType piStructuredAddressType = cBKCustomerHelper
                        .getStructuredAddress(bkHarmStructuredAddressType,
                                bkHarmUnstructuredAddressType);
                if (null != piStructuredAddressType) {
                    piAddressType = getObject(PIAddressType.class,
                            piAddressType);
                    piAddressType.setStructuredAddress(piStructuredAddressType);
                }
            }
            if (null != bkHarmUnstructuredAddressType) {
                bkHarmUnstructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getUnstructuredAddress();

                PISIUnstructuredAddressType piUnstructuredAddressType = cBKCustomerHelper
                        .getUnstructuredAddress(bkHarmUnstructuredAddressType);
                if (null != piUnstructuredAddressType) {
                    piAddressType = getObject(PIAddressType.class,
                            piAddressType);
                    piAddressType
                            .setUnstructuredAddress(piUnstructuredAddressType);
                }
            }
            if (null != piAddressType) {
                piBRHaulagePartyType.setAddress(piAddressType);
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddress]");
    }




}
