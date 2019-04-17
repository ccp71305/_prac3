package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Class to populate details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCustomerDetailsBuilder extends CBKCustomerDetailsBuilder {

    /**
     * Function to populate the properties element. The elements common to SO
     * and Booking are populated here.
     */

    protected void populateDetails(PIBRDetailsType piBRDetailsType,
                                   DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
        populateReferences(piBRDetailsType, bkHarmDetailsType, bookingVO);
        populateParties(piBRDetailsType, bkHarmDetailsType, bookingVO);
        populateCargo(piBRDetailsType, bkHarmDetailsType, bookingVO);
        new CBKCustomerTransportBuilder().populateTransport(piBRDetailsType,
                bkHarmDetailsType, bookingVO);
        populateEquipments(piBRDetailsType, bkHarmDetailsType, bookingVO);

    }

    /**
     * Function to populate Parties
     *
     * @param piBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateParties(PIBRDetailsType piBRDetailsType,
                                   DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
        new CBookingCustomerPartyBuilder().populateParties(piBRDetailsType,
                bkHarmDetailsType, bookingVO);
    }

    /**
     * Function to populate Equipments
     *
     * @param piBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateEquipments(PIBRDetailsType piBRDetailsType,
                                      DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
        new CBookingCustomerEquipmentBuilder().populateEquipments(
                piBRDetailsType, bkHarmDetailsType, bookingVO);
    }

    /**
     * Function to populate cargo
     */
    protected void populateCargo(PIBRDetailsType piBRDetailsType,
                                 DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
        new CBookingCustomerCargoBuilder().populateCargo(piBRDetailsType,
                bkHarmDetailsType, bookingVO);
    }

    /**
     * Function to populate Reference
     */
    protected List<PIBRHdrReferenceType> getDetailsReferenceTypes(
            ReferencesType bkHarmReferencesType) {

        log.debug("[Method Entry][CBookingCustomerDetailsBuilder:populateReference]");

        List<ReferenceType> bkHarmReferenceList = bkHarmReferencesType
                .getReference();
        List<PIBRHdrReferenceType> piBRHdrReferenceTypeList = null;
        if (null != bkHarmReferenceList && !bkHarmReferenceList.isEmpty()) {
            for (ReferenceType bkHarmReference : bkHarmReferenceList) {
                PIBRHdrReferenceType piBRHdrReferenceType = new PIBRHdrReferenceType();
                String bkHarmReferenceType = bkHarmReference.getType();
                if (null != bkHarmReferenceType
                        && null != bkHarmReference.getValue()) {
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_EXPORT_LICENSE_NUMBER
                            .equals(bkHarmReference.getType())) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER);
                        if (!CBKFeedUtil.isEmpty(bkHarmReference
                                .getExpiryDate())) {
                            piBRHdrReferenceType.setExpiryDate(bkHarmReference
                                    .getExpiryDate());
                        }
                        if (!CBKFeedUtil
                                .isEmpty(bkHarmReference.getIssueDate())) {
                            piBRHdrReferenceType.setIssueDate(bkHarmReference
                                    .getIssueDate());
                        }
                        if (null != piBRHdrReferenceType.getExpiryDate()
                                || null != piBRHdrReferenceType.getIssueDate()) {
                            piBRHdrReferenceType
                                    .setDateFormat(PIDateFormatValues.CCYYMMDD);

                        }
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_BILL_OF_LADING_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.BILL_OF_LADING_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_BOOKING_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CONSIGNEE_REFERENCE_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.CONSIGNEE_REFERENCE_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CONTRACT_LINE_ITEM_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.CONTRACT_LINE_ITEM_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CONTRACT_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.CONTRACT_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CONTRACT_PARTY_REFERNCE_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.CONTRACT_PARTY_REFERENCE_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_FREIGHT_FORWARDER_REF_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_FREIGHT_TARIFF_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.FREIGHT_TARIFF_NUMBER);
                        /*
                         * Inttra refernce is always populated from DB } else if
						 * (bkHarmReferenceType .equals(IBookingFeedConstants.
						 * EXPORT_BR_BK_HARM_REFERENCES_INTTRA_REFERENCE_NUMBER
						 * )) { piBRHdrReferenceType
						 * .setType(PIBRHdrReferenceTypeValues
						 * .INTTRA_REFERENCE_NUMBER);
						 */
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_BOOKING_AGENT_REF_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.OUTBOUND_BOOKING_AGENT_REF_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.PURCHASE_ORDER_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_SHIPPER_REFERENCE_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.SHIPPER_REFERENCE_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CONSGINEE_ORDER_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.CONSIGNEE_ORDER_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_EXPORTERS_REFERENCE_NUMBER
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.EXPORTERS_REFERENCE_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_SHIPMENT_ID
                            .equals(bkHarmReferenceType)) {
                        piBRHdrReferenceType
                                .setType(PIBRHdrReferenceTypeValues.SHIPMENT_ID);
                    } else { // other types need not be mapped
                        continue;
                    }

                    if (null == piBRHdrReferenceTypeList) {
                        piBRHdrReferenceTypeList = new ArrayList<PIBRHdrReferenceType>();
                    }
                    piBRHdrReferenceType.setValue(bkHarmReference.getValue());
                    piBRHdrReferenceTypeList.add(piBRHdrReferenceType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerDetailsBuilder:populateReference]");
        return piBRHdrReferenceTypeList;
    }

}
