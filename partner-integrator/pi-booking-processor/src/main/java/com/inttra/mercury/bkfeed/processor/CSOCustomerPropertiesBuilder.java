package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ChargeType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ControlTotalsType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.DocumentType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.validate.v1.PropertiesType;
import com.inttra.mercury.common.schema.shared.v1.LocationTypeValues;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingStatusTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PaymentTermValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType.Charges;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlTotalsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDocumentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISOServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Class to populate property details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CSOCustomerPropertiesBuilder extends CBKCustomerPropertiesBuilder {

    /**
     * Function to populate the properties element The elements for Booking are
     * populated here.
     */
    protected void populateProperties(PIBRPropertiesType piBRPropertiesType,
                                      PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateProperties]");
        super.populateProperties(piBRPropertiesType, bkHarmPropertiesType,
                bookingVO);
        piBRPropertiesType.setBRType(PIBRTypeValues.SHIPPING_ORDER_REQUEST);
        populatePropertiesComments(piBRPropertiesType, bkHarmPropertiesType);
        populateControlTotals(piBRPropertiesType, bkHarmPropertiesType);
        populateServiceType(piBRPropertiesType, bkHarmPropertiesType);
        populateRequestedDocuments(bkHarmPropertiesType, bookingVO);
        populateNatureOfCargo(piBRPropertiesType, bkHarmPropertiesType);
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populateProperties]");
    }

    /**
     * Function to populate transaction state In case of SO, Map
     * 'BookingRequest' to 'BookingRequest' Map 'BookingAmendment' to
     * 'BookingAmendment' Map 'BookingCancellation' to 'BookingCancellation'
     * from SO HARM payload
     */
    protected void populateTransactionState(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateTransactionState]");
        if (null != bkHarmPropertiesType.getMessageState()) {
            String bkHarmMessageStatus = bkHarmPropertiesType.getMessageState();

            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SO_STATUS_REQUEST
                    .equals(bkHarmMessageStatus) || "Request".equals(bkHarmMessageStatus)) {
                piBRPropertiesType
                        .setBRTransactionState(PIBRMessageStateTypeValues.BOOKING_REQUEST);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SO_STATUS_AMEND
                    .equals(bkHarmMessageStatus) || "Amendment".equals(bkHarmMessageStatus)) {
                piBRPropertiesType
                        .setBRTransactionState(PIBRMessageStateTypeValues.BOOKING_AMENDMENT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SO_STATUS_CANCEL
                    .equals(bkHarmMessageStatus) || "Cancellation".equals(bkHarmMessageStatus)) {
                piBRPropertiesType
                        .setBRTransactionState(PIBRMessageStateTypeValues.BOOKING_CANCELLATION);
            }
        }

        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populateTransactionState]");
    }

    /**
     * Function to populate TransactionContact Information contact is not used
     * in SO.Hence this value is fetched from DB for SO requests 1. When
     * Requestor contact or notification information are provided, then get
     * Header CONTACT data from BK_PARTY_COMMUNICATION. Send Requestor party
     * Information Contact (IC) if available. If Information Contact is not
     * available, send Requestor party Notification Contact (NT). When multiple
     * IC's are provided send only the first IC. When multiple NT�s are
     * provided, send only the first NT as IC. 2. When Requestor contact
     * information is NOT provided, then get Header CONTACT data from ES_
     * CONTACT table and send only the first 35 characters of FIRST_NAME
     * concatenated with SURNAME, along with Email, Phone and Fax from
     * ES_CONTACT table.
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     */

    protected void populateTransactionContact(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {
        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateTransactionContact]");
        if (null != bookingVO.getTransactionContact()) {
            PIContactType piContactType = null;
            if (!CBKFeedUtil.isEmpty(bookingVO.getTransactionContact())) {
                piContactType = new PIContactType();
                piContactType.setType(PIContactTypeValues.INFORMATION_CONTACT);
                populateContactName(piContactType, bookingVO);
                populateContactCommunicationDetails(piContactType, bookingVO);
                piBRPropertiesType.setBRTransactionContact(piContactType);
            }
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populateTransactionContact]");
    }

    /**
     * Function to populate the properties comment. In case of SO,map
     * GeneralComments in HARM payload to GeneralComments and
     * RoutingInstructions to RoutingInstructions in KewillPayload
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     */
    protected void populatePropertiesComments(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populatePropertiesComments]");
        StringBuilder generalComments = null;
        StringBuilder routingInstructions = null;
        PIBRHdrCommentType piBRHdrCommentType = null;
        final String DELIMITER = " ";
        final int MAX_LENGTH = 3072; // Max length can be 3*1024 i.e. 3 lines of comments each of 1024
        if (null != bkHarmPropertiesType.getComments()) {

            CommentsType bkHarmCommentsType = bkHarmPropertiesType
                    .getComments();
            List<StringAttributeTypeType> bkHarmCommentList = bkHarmCommentsType
                    .getComment();
            if (null != bkHarmCommentList && !bkHarmCommentList.isEmpty()) {
                PIBRPropertiesType.Comments piBRComments = new PIBRPropertiesType.Comments();
                for (StringAttributeTypeType bkHarmComment : bkHarmCommentList) {
                    if (null != bkHarmComment.getType()
                            && null != bkHarmComment.getValue()) {

                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_COMMENTS_GENERAL_COMMENTS
                                .equals(bkHarmComment.getType())) {
                            if (null == generalComments) {
                                generalComments = new StringBuilder();
                            } else {
                                generalComments.append(DELIMITER);
                            }
                            generalComments.append(bkHarmComment.getValue());

                        }
                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_COMMENTS_ROUTING_INSTRUCTION
                                .equals(bkHarmComment.getType())) {
                            if (null == routingInstructions) {
                                routingInstructions = new StringBuilder();
                            } else {
                                routingInstructions.append(DELIMITER);
                            }
                            routingInstructions
                                    .append(bkHarmComment.getValue());

                        }
                    }

                }
                if (null != generalComments) {
                    piBRHdrCommentType = new PIBRHdrCommentType();
                    piBRHdrCommentType
                            .setType(PIBRHdrCommentTypeValues.GENERAL_COMMENTS);
                    String generalCommentsString = CBKFeedUtil.subString(
                            generalComments.toString(), MAX_LENGTH);
                    piBRHdrCommentType.setValue(generalCommentsString);
                    piBRComments.getComment().add(piBRHdrCommentType);
                }
                if (null != routingInstructions) {
                    piBRHdrCommentType = new PIBRHdrCommentType();
                    piBRHdrCommentType
                            .setType(PIBRHdrCommentTypeValues.ROUTING_INSTRUCTIONS);
                    String routingInstructionsString = CBKFeedUtil.subString(
                            routingInstructions.toString(), MAX_LENGTH);
                    piBRHdrCommentType.setValue(routingInstructionsString);
                    piBRComments.getComment().add(piBRHdrCommentType);
                }
                if (!piBRComments.getComment().isEmpty()) {
                    piBRPropertiesType.setComments(piBRComments);
                }
            }
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populatePropertiesComments]");
    }

    /**
     * Function to populate location details Bill of Lading Issue Date only
     * applies to SO. This date will be mapped as �BLReleaseDate'
     */
    protected void populatePropertiesLocationDate(
            PIBRHdrLocationType piBRHdrLocationType,
            LocationDetailsType bkHarmLocationDetailsType) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populatePropertiesLocationDate]");
        List<DateType> bkHarmLocationDates = bkHarmLocationDetailsType
                .getDate();

        if (null != bkHarmLocationDates) {
            PIBRHdrLocDateDetailsType piBRHdrLocDateDetailsType = null;

            for (DateType dateType : bkHarmLocationDates) {
                if (null != dateType.getType() && null != dateType.getValue()
                        && null != dateType.getFormat()) {
                    if (IBookingFeedConstants.EXPORT_BR_LOCATION_DATE_BL_RELEASE_DATE
                            .equals(dateType.getType())) {
                        piBRHdrLocDateDetailsType = getObject(
                                PIBRHdrLocDateDetailsType.class,
                                piBRHdrLocDateDetailsType);
                        piBRHdrLocDateDetailsType
                                .setType(PIBRHdrLocDateTypeValues.BL_RELEASE_DATE);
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
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populatePropertiesLocationDate]");
    }

    /**
     * Function to populate charge party contacts name
     *
     * @param piContactType
     * @param bookingVO
     */
    private void populateContactName(PIContactType piContactType,
                                     CBookingVO bookingVO) {
        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateContactName]");
        if (null != bookingVO.getTransactionContact()
                && !CBKFeedUtil.isEmpty(bookingVO.getTransactionContact()
                .getContactName())) {
            piContactType.setName(CBKFeedUtil.subString(bookingVO
                    .getTransactionContact().getContactName(), 35));
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populateContactName]");
    }

    /**
     * Function to populate charge party contacts name
     *
     * @param piContactsType
     * @param bookingVO
     */

    private void populateContactCommunicationDetails(
            PIContactType piContactsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateChargePartyContactCommunicationDetails]");
        if (null != bookingVO.getTransactionContact()) {
            PICommunicationDetailsType piCommunicationDetailsType = null;
            /* Populate Email */
            if (null != bookingVO.getTransactionContact().getEmail()
                    && !bookingVO.getTransactionContact().getEmail().isEmpty()) {
                piCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        piCommunicationDetailsType);
                piCommunicationDetailsType.getEmail().addAll(
                        bookingVO.getTransactionContact().getEmail());
            }
            /* Populate Phone */
            if (null != bookingVO.getTransactionContact().getPhone()
                    && !bookingVO.getTransactionContact().getPhone().isEmpty()) {
                piCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        piCommunicationDetailsType);
                piCommunicationDetailsType.getPhone().addAll(
                        bookingVO.getTransactionContact().getPhone());
            }
            /* Populate Fax */
            if (null != bookingVO.getTransactionContact().getFax()
                    && !bookingVO.getTransactionContact().getFax().isEmpty()) {
                piCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        piCommunicationDetailsType);
                piCommunicationDetailsType.getFax().addAll(
                        bookingVO.getTransactionContact().getFax());
            }
            if (null != piCommunicationDetailsType) {
                piContactsType
                        .setCommunicationDetails(piCommunicationDetailsType);
            }

        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populateChargePartyContactCommunicationDetails]");
    }

    /**
     * Function to populate properties charge In case of SO data feed ,only the
     * payment term and charge type needs to be mapped.
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     */
    protected void populatePropertiesCharges(
            PIBRPropertiesType piBRPropertiesType,
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populatePropertiesCharges]");
        if (null != bkHarmPropertiesType.getCharges()
                && null != bkHarmPropertiesType.getCharges().getCharge()
                && !bkHarmPropertiesType.getCharges().getCharge().isEmpty()) {
            List<ChargeType> bkHarmChargeTypeList = bkHarmPropertiesType
                    .getCharges().getCharge();
            Charges piCharges = new Charges();
            for (ChargeType bkHarmChargeType : bkHarmChargeTypeList) {
                PIBRChargeType pibrChargeType = new PIBRChargeType();
                populatePaymentTerm(pibrChargeType, bkHarmChargeType);
                populateChargeType(pibrChargeType, bkHarmChargeType);
                populateChargeParty(pibrChargeType, bkHarmChargeType);
                //ion-2067 start
                populateChargeParty(pibrChargeType, bkHarmChargeType);
                populateChargeLocation(pibrChargeType,bkHarmChargeType,bookingVO);
                //ion-2067 end
                piCharges.getCharge().add(pibrChargeType);
            }
            piBRPropertiesType.setCharges(piCharges);
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populatePropertiesCharges]");
    }

    /**
     * Function to populate payment term SO has an additionl payment term
     * 'ThirdPartyToPay'
     *
     * @param pibrChargeType
     * @param bkHarmChargeType
     */
    @Override
    protected void populatePaymentTerm(PIBRChargeType pibrChargeType,
                                       ChargeType bkHarmChargeType) {
        super.populatePaymentTerm(pibrChargeType, bkHarmChargeType);
        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PAYMENT_TERM_THIRD_PARTY_TO_PAY
                .equals(bkHarmChargeType.getFreightTerm())) {
            pibrChargeType.setPaymentTerm(PaymentTermValues.THIRD_PARTY_TO_PAY);
        }

    }

    /**
     * Function to populate charge type SO has an adiitional charge type
     * 'ALLCharges'
     *
     * @param pibrChargeType
     * @param bkHarmChargeType
     */
    @Override
    protected void populateChargeType(PIBRChargeType pibrChargeType,
                                      ChargeType bkHarmChargeType) {
        super.populateChargeType(pibrChargeType, bkHarmChargeType);
        if (null != bkHarmChargeType.getChargeType()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CHARGE_TYPE_ALL_CHARGES
                    .equals(bkHarmChargeType.getChargeType())) {
                pibrChargeType.setChargeType(PIChargeTypeValues.ALL_CHARGES);
            }
        }
    }

    /**
     * Function to populate location details The following locations are
     * applicable only to SO. BLReleaseOffice,GoodsOrigin,PlaceOfPayment
     *
     * @param piBRHdrLocationType
     * @param bkHarmLocationType
     */
    @Override
    protected void populatePropertiesLocationType(
            PIBRHdrLocationType piBRHdrLocationType,
            LocationType bkHarmLocationType) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populatePropertiesLocationType]");

        if (null != bkHarmLocationType) {
            super.populatePropertiesLocationType(piBRHdrLocationType,
                    bkHarmLocationType);
            if (LocationTypeValues.BL_RELEASE_OFFICE.value().equals(
                    bkHarmLocationType.getType())) {
                piBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.BL_RELEASE_OFFICE);
            } else if (LocationTypeValues.GOODS_ORIGIN.value().equals(
                    bkHarmLocationType.getType())) {
                piBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.GOODS_ORIGIN);
            } else if (LocationTypeValues.PLACE_OF_PAYMENT.value().equals(
                    bkHarmLocationType.getType())) {
                piBRHdrLocationType
                        .setLocationType(PIBRHdrLocationTypeValues.PLACE_OF_PAYMENT);
            }
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populatePropertiesLocationType");
    }

    /**
     * Function to populate control totals.
     *
     * @param piBRPropertiesType
     * @param bkHarmPropertiesType
     */
    private void populateControlTotals(PIBRPropertiesType piBRPropertiesType,
                                       PropertiesType bkHarmPropertiesType) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateControlTotals]");

        if (null != bkHarmPropertiesType.getControlTotals()) {
            ControlTotalsType bkHarmControlTotalsType = bkHarmPropertiesType
                    .getControlTotals();
            PIControlTotalsType piControlTotalsType = null;
            try {
                Long totalEquipmentCount = getTotalEquipmentCount(bkHarmControlTotalsType);
                if (null != totalEquipmentCount) {
                    piControlTotalsType = getObject(PIControlTotalsType.class,
                            piControlTotalsType);
                    piControlTotalsType
                            .setTotalEquipmentCount(totalEquipmentCount);
                }
                Long totalPackageCount = getTotalPackageCount(bkHarmControlTotalsType);
                if (null != totalPackageCount) {
                    piControlTotalsType = getObject(PIControlTotalsType.class,
                            piControlTotalsType);
                    piControlTotalsType.setTotalPackageCount(totalPackageCount);
                }

                PIVolumeType piVolumeType = getTotalGrossVolume(bkHarmControlTotalsType);
                if (null != piVolumeType) {
                    piControlTotalsType = getObject(PIControlTotalsType.class,
                            piControlTotalsType);
                    piControlTotalsType.setTotalGrossVolume(piVolumeType);
                }
                PIWeightType piWeightType = getTotalGrossWeight(bkHarmControlTotalsType);
                if (null != piWeightType) {
                    piControlTotalsType = getObject(PIControlTotalsType.class,
                            piControlTotalsType);
                    piControlTotalsType.setTotalGrossWeight(piWeightType);
                }
                if (null != piControlTotalsType) {
                    piBRPropertiesType.setControlTotals(piControlTotalsType);
                }
            } catch (NumberFormatException e) {
                log.error("Error while populating control totals" + e);
            }
            piBRPropertiesType.setControlTotals(piControlTotalsType);
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populatePropertiesControlTotals]");
    }

    /**
     * Function to populate service type
     */
    private void populateServiceType(PIBRPropertiesType piBRPropertiesType,
                                     PropertiesType bkHarmPropertiesType) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateServiceType]");
        if (null != bkHarmPropertiesType.getServiceType()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SERVICE_TYPE_FCLFCL
                    .equals(bkHarmPropertiesType.getServiceType())) {
                piBRPropertiesType.setServiceType(PISOServiceTypeValues.FCLFCL);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SERVICE_TYPE_LCLLCL
                    .equals(bkHarmPropertiesType.getServiceType())) {
                piBRPropertiesType.setServiceType(PISOServiceTypeValues.LCLLCL);
            }
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populateServiceType]");
    }

    /**
     * Function to populate requested documents
     */
    private void populateRequestedDocuments(
            PropertiesType bkHarmPropertiesType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:populateRequestedDocuments]");
        if (null != bkHarmPropertiesType.getBLDetails()
                && null != bkHarmPropertiesType.getBLDetails()
                .getRequestedDocuments()
                && null != bkHarmPropertiesType.getBLDetails()
                .getRequestedDocuments().getDocument()
                && !bkHarmPropertiesType.getBLDetails().getRequestedDocuments()
                .getDocument().isEmpty()) {
            List<DocumentType> bkHarmRequestedDocumentList = bkHarmPropertiesType
                    .getBLDetails().getRequestedDocuments().getDocument();
            Map<String, List<PIDocumentType>> partyRequestedDocument = new HashMap<String, List<PIDocumentType>>();
            for (DocumentType bkHarmDocumentType : bkHarmRequestedDocumentList) {

                if (null != bkHarmDocumentType.getRequestorCompany()
                        && !bkHarmDocumentType.getRequestorCompany().isEmpty()) {

                    PIDocumentType piDocumentType = new PIDocumentType();

                    /* Populate BL Status */
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BL_STATUS_FREIGHTED
                            .equals(bkHarmDocumentType.getBLStatus())) {
                        piDocumentType
                                .setBLStatus(BillOfLadingStatusTypeValues.FREIGHTED);
                    }
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BL_STATUS_NOT_FREIGHTED
                            .equals(bkHarmDocumentType.getBLStatus())) {
                        piDocumentType
                                .setBLStatus(BillOfLadingStatusTypeValues.NOT_FREIGHTED);
                    }

                    /* Populate BL Type */
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BL_TYPE_BILL_OF_LADING_COPY
                            .equals(bkHarmDocumentType.getBLType())) {
                        piDocumentType
                                .setBLType(BillOfLadingTypeValues.BILL_OF_LADING_COPY);
                    }
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BL_TYPE_BILL_OF_LADING_ORIGINAL
                            .equals(bkHarmDocumentType.getBLType())) {
                        piDocumentType
                                .setBLType(BillOfLadingTypeValues.BILL_OF_LADING_ORIGINAL);
                    }
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_BL_TYPE_SEA_WAY_BILL
                            .equals(bkHarmDocumentType.getBLType())) {
                        piDocumentType
                                .setBLType(BillOfLadingTypeValues.SEA_WAY_BILL);
                    }

                    /* Populate house bill number */
                    if (!CBKFeedUtil.isEmpty((bkHarmDocumentType
                            .getHouseBillNumber()))) {
                        piDocumentType.setHouseBillNumber(bkHarmDocumentType
                                .getHouseBillNumber());
                    }

                    /* Populate quantity */
                    try {
                        if (!CBKFeedUtil.isEmpty((bkHarmDocumentType
                                .getQuantity()))) {
                            piDocumentType
                                    .setQuantity(Integer
                                            .parseInt(bkHarmDocumentType
                                                    .getQuantity()));
                        }
                    } catch (NumberFormatException e) {
                        log.error("Exception while setting BL details quantity"
                                + CUtil.getStackTrace(e));
                    }

                    for (PartyType bkHarmPartyType : bkHarmDocumentType
                            .getRequestorCompany()) {
                        if (!CBKFeedUtil.isEmpty(bkHarmPartyType.getRole())) {
                            List<PIDocumentType> piDocumentList = null;
                            if (null == partyRequestedDocument
                                    .get(bkHarmPartyType.getRole())) {
                                piDocumentList = new ArrayList<PIDocumentType>();
                                piDocumentList.add(piDocumentType);
                                partyRequestedDocument.put(
                                        bkHarmPartyType.getRole(),
                                        piDocumentList);
                            } else {
                                piDocumentList = partyRequestedDocument
                                        .get(bkHarmPartyType.getRole());
                                piDocumentList.add(piDocumentType);
                                partyRequestedDocument.put(
                                        bkHarmPartyType.getRole(),
                                        piDocumentList);
                            }
                        }
                    }

                }
            }
            bookingVO.setPartyRequestedDocument(partyRequestedDocument);
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:populateRequestedDocuments]");
    }

    /**
     * Function to get control totals.
     *
     * @param bkHarmControlTotalsType
     * @return
     * @throws NumberFormatException
     */
    private Long getTotalEquipmentCount(
            ControlTotalsType bkHarmControlTotalsType)
            throws NumberFormatException {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:getTotalEquipmentCount]");
        Long totalEquipmentCount = null;
        if (null != bkHarmControlTotalsType.getTotalEquipmentCount()) {
            totalEquipmentCount = Long.parseLong(bkHarmControlTotalsType
                    .getTotalEquipmentCount());
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:getTotalEquipmentCount]");
        return totalEquipmentCount;
    }

    /**
     * Function to get total package count
     *
     * @param bkHarmControlTotalsType
     * @return
     * @throws NumberFormatException
     */
    private Long getTotalPackageCount(ControlTotalsType bkHarmControlTotalsType)
            throws NumberFormatException {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:getTotalPackageCount]");
        Long totalPackageCount = null;
        if (null != bkHarmControlTotalsType.getTotalPackageCount()) {
            totalPackageCount = Long.parseLong(bkHarmControlTotalsType
                    .getTotalPackageCount());
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:getTotalPackageCount]");
        return totalPackageCount;
    }

    /**
     * Function to get total gross volume
     *
     * @param bkHarmControlTotalsType
     * @return
     * @throws NumberFormatException
     */
    private PIVolumeType getTotalGrossVolume(
            ControlTotalsType bkHarmControlTotalsType)
            throws NumberFormatException {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:getTotalGrossVolume]");
        PIVolumeType piVolumeType = null;
        if (null != bkHarmControlTotalsType.getTotalGrossVolume()) {
            MeasurementType bkHarmMeasurementType = bkHarmControlTotalsType
                    .getTotalGrossVolume();
            piVolumeType = new CSOCustomerMeasurementTypeBuilder()
                    .getVolume(bkHarmMeasurementType);
        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:getTotalGrossVolume]");
        return piVolumeType;
    }

    /**
     * Function to get total gross weight
     *
     * @param bkHarmControlTotalsType
     * @return
     * @throws NumberFormatException
     */
    private PIWeightType getTotalGrossWeight(
            ControlTotalsType bkHarmControlTotalsType)
            throws NumberFormatException {

        log.debug("[Method Entry][CSOCustomerPropertiesBuilder:getTotalGrossWeight]");
        PIWeightType piWeightType = null;
        if (null != bkHarmControlTotalsType.getTotalGrossWeight()) {
            MeasurementType bkHarmMeasurementType = bkHarmControlTotalsType
                    .getTotalGrossWeight();
            piWeightType = new CSOCustomerMeasurementTypeBuilder()
                    .getWeight(bkHarmMeasurementType);

        }
        log.debug("[Method Exit][CSOCustomerPropertiesBuilder:getTotalGrossWeight]");
        return piWeightType;
    }

}
