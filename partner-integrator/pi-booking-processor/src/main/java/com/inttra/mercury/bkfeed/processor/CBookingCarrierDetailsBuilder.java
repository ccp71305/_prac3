package com.inttra.mercury.bkfeed.processor;


import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * This builder class is responsible for
 * populating the ExportBCKewill object (Details element)with
 * values from harmonization payload and missing
 * details fetched from database
 *
 * @author sni002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCarrierDetailsBuilder {

    /**
     * Function to populate Details in exportbCKewill
     *
     * @param keBCDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */

    public static void populateDetails(PIBCDetailsType keBCDetailsType,
                                       DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
        log.debug("[Method Entry][CBookingCarrierProcessor:populateDetails]");

        populateReferences(keBCDetailsType, bkHarmDetailsType, bookingVO);
        CBookingCarrierPartyBuilder.populateParties(keBCDetailsType, bkHarmDetailsType, bookingVO);
        CBookingCarrierTransportBuilder.populateTransport(keBCDetailsType, bkHarmDetailsType, bookingVO);
        CBookingCarrierCargoBuilder.populateCargo(keBCDetailsType, bkHarmDetailsType, bookingVO);
        CBookingCarrierEquipmentBuilder.populateEquipments(keBCDetailsType, bkHarmDetailsType, bookingVO);
        log.debug("[Method Exit][CBookingCarrierProcessor:populateDetails]");

    }


    /**
     * Function to populate References
     *
     * @param keBCDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */

    private static void populateReferences(PIBCDetailsType keBCDetailsType,
                                           DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateReferences]");
        PIBCHdrReferencesType keBCHdrReferencesType = null;
        if (null != bkHarmDetailsType.getReferences()) {
            ReferencesType bkHarmReferencesType = bkHarmDetailsType
                    .getReferences();
            if (null != bkHarmReferencesType.getReference() && !bkHarmReferencesType.getReference().isEmpty()) {

                List<PIBCHdrReferenceType> keBCHdrReferenceTypeList = getReference(bkHarmReferencesType.getReference());

                if (null != keBCHdrReferenceTypeList && !keBCHdrReferenceTypeList.isEmpty()) {
                    keBCHdrReferencesType = new PIBCHdrReferencesType();
                    keBCHdrReferencesType.getReference().addAll(keBCHdrReferenceTypeList);

                }
            }
        }

        // Inttra refernce is always populated from DB
        if (!CBKFeedUtil.isEmpty(bookingVO.getInttraReference())) {
            PIBCHdrReferenceType keBCHdrReferenceType = new PIBCHdrReferenceType();
            keBCHdrReferenceType.setType(PIBCHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER);
            keBCHdrReferenceType.setValue(bookingVO.getInttraReference());

            keBCHdrReferencesType = getObject(PIBCHdrReferencesType.class, keBCHdrReferencesType);
            keBCHdrReferencesType.getReference().add(keBCHdrReferenceType);
        }

        if (keBCHdrReferencesType != null) {
            keBCDetailsType.setReferences(keBCHdrReferencesType);
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateReferences]");
    }

    /**
     * Function to get Reference
     *
     * @param reference
     * @return
     */
    private static List<PIBCHdrReferenceType> getReference(List<ReferenceType> reference) {
        log.debug("[Method Entry][CBookingCarrierProcessor:getReference]");
        List<PIBCHdrReferenceType> keBCReferenceTypeList = null;
        PIBCHdrReferenceType keBCHdrReferenceType = null;
        for (ReferenceType bkHarmReference : reference) {
            keBCHdrReferenceType = new PIBCHdrReferenceType();
            if (!CBKFeedUtil.isEmpty(bkHarmReference.getType())
                    && !CBKFeedUtil.isEmpty(bkHarmReference.getValue())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_EXPORT_LICENSE_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.EXPORT_LICENSE_NUMBER);
                    if (!CBKFeedUtil.isEmpty(bkHarmReference.getExpiryDate())) {
                        keBCHdrReferenceType.setExpiryDate(bkHarmReference
                                .getExpiryDate());
                    }
                    if (!CBKFeedUtil.isEmpty(bkHarmReference.getIssueDate())) {
                        keBCHdrReferenceType.setIssueDate(bkHarmReference
                                .getIssueDate());
                    }
                    if (null != keBCHdrReferenceType.getExpiryDate() || null != keBCHdrReferenceType.getIssueDate()) {
                        keBCHdrReferenceType
                                .setDateFormat(PIDateFormatValues.CCYYMMDD);
                    }
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_BILL_OF_LADING_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.BILL_OF_LADING_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_BOOKING_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CARRIER_SOURCE_BOOKING_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.CARRIER_SOURCE_BOOKING_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CONSIGNEE_REFERENCE_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.CONSIGNEE_REFERENCE_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CONTAINER_RELEASE_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.CONTAINER_RELEASE_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CONTRACT_LINE_ITEM_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.CONTRACT_LINE_ITEM_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CONTRACT_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.CONTRACT_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CONTRACT_PARTY_REFERENCE_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.CONTRACT_PARTY_REFERENCE_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_FREIGHT_FORWARDER_REF_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_FREIGHT_TARIFF_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.FREIGHT_TARIFF_NUMBER);
                /* Inttra refernce is always populated from DB
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_INTTRA_REFERENCE_NUMBER
						.equals(bkHarmReference.getType())) {
					keBCHdrReferenceType
							.setType(PIBCHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER);*/
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_LOCAL_BOOKING_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.LOCAL_BOOKING_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_OUTBOUND_BOOKING_AGENT_REF_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.OUTBOUND_BOOKING_AGENT_REF_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.PURCHASE_ORDER_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_SHIPPER_REFERENCE_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.SHIPPER_REFERENCE_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCHdrReferenceType
                            .setType(PIBCHdrReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER);
                } else {
                    continue;
                }
                if (null == keBCReferenceTypeList) {
                    keBCReferenceTypeList = new ArrayList<PIBCHdrReferenceType>();
                }
                keBCHdrReferenceType.setValue(bkHarmReference.getValue());
                keBCReferenceTypeList.add(keBCHdrReferenceType);

            }

        }
        log.debug("[Method Exit][CBookingCarrierProcessor:getReference]");
        return keBCReferenceTypeList;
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

}
