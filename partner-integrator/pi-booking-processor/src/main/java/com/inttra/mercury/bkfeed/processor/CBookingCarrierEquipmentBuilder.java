package com.inttra.mercury.bkfeed.processor;


import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ControlledAtmosphereSettingsType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.core.v1.SpecialServicesType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.StowageValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAirFlowType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipHaulageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType.EquipmentReferences;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulageDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulagePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHaulagePointType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCReeferPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKControlledAtmosphereType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKEquipCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKEquipmentCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKReeferPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKSpecialServicesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIOutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * This builder class is responsible for
 * populating the ExportBCKewill object (Equipment details )with
 * values from harmonization payload and missing
 * details fetched from database
 *
 * @author sni002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCarrierEquipmentBuilder {
    /**
     * The log.
     */
    final static String DELIMITER = " ";
    final static int MAX_LENGTH = 1024;


    /**
     * Function to populate Equipments
     *
     * @param keBCDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    public static void populateEquipments(PIBCDetailsType keBCDetailsType,
                                          DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipments]");

        if (null != bkHarmDetailsType.getEquipments()) {
            EquipmentsType bkHarmEquipmentsType = bkHarmDetailsType
                    .getEquipments();
            if (null != bkHarmEquipmentsType.getEquipment()
                    && !bkHarmEquipmentsType.getEquipment().isEmpty()) {
                List<EquipmentType> bkHarmEquipmentTypeList = bkHarmEquipmentsType
                        .getEquipment();
                PIBCEquipmentsType keBCEquipmentsType = getEquipment(bkHarmEquipmentTypeList);
                if (null != keBCEquipmentsType)
                    keBCDetailsType.setEquipments(keBCEquipmentsType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipments]");
    }


    /**
     * Function to get Equipment
     *
     * @param bkHarmEquipmentTypeList
     * @return
     */
    private static PIBCEquipmentsType getEquipment(List<EquipmentType> bkHarmEquipmentTypeList) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getEquipment]");

        PIBCEquipmentsType keBCEquipmentsType = null;
        for (EquipmentType bkHarmEquipmentType : bkHarmEquipmentTypeList) {
            if (null != bkHarmEquipmentType.getEquipmentCount()) {
                PIBCEquipmentType keBCEquipmentType = new PIBCEquipmentType();
                populateEquipmentCount(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentIdentifier(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentSizeType(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentSupplier(keBCEquipmentType, bkHarmEquipmentType);
                populateServiceType(keBCEquipmentType, bkHarmEquipmentType);
                populateFullIndicator(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentNetWeight(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentNetVolume(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentReferences(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentComments(keBCEquipmentType, bkHarmEquipmentType);
                populateReeferDetails(keBCEquipmentType, bkHarmEquipmentType);
                populateSpecialServices(keBCEquipmentType, bkHarmEquipmentType);
                populateEquipmentOutOfGaugeDetails(keBCEquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentHaulage(keBCEquipmentType, bkHarmEquipmentType);
                if (null == keBCEquipmentsType) {
                    keBCEquipmentsType = new PIBCEquipmentsType();
                }
                keBCEquipmentsType.getEquipment().add(keBCEquipmentType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getEquipment]");
        return keBCEquipmentsType;
    }

    /**
     * Function to populate Equipment Count
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateEquipmentCount(PIBCEquipmentType keBCEquipmentType,
                                               EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentCount]");
        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType.getEquipmentCount())) {
            try {
                keBCEquipmentType.setEquipmentCount(Integer.parseInt(bkHarmEquipmentType
                        .getEquipmentCount()));
            } catch (NumberFormatException e) {
                log.error("Exception in populateEquipmentCount :" + CIntegratorUtil.getStackTrace(e));
            }
            /*keBCEquipmentType.setEquipmentCount(new Integer(bkHarmEquipmentType
                    .getEquipmentCount()));*/
        }
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentCount]");
    }

    /**
     * Function to populate EquipmentIdentifier
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateEquipmentIdentifier(
            PIBCEquipmentType keBCEquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentIdentifier]");

        if (null != bkHarmEquipmentType.getEquipmentIdentifier()) {
            if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType
                    .getEquipmentIdentifier().getActual())
                    && !CBKFeedUtil.isEmpty(bkHarmEquipmentType
                    .getEquipmentIdentifier().getValue())) {
                com.inttra.mercury.common.schema.visibility.core.v1.EquipmentIdentifierType keEquipmentIdentifierType = new com.inttra.mercury.common.schema.visibility.core.v1.EquipmentIdentifierType();
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                        .equals(bkHarmEquipmentType.getEquipmentIdentifier()
                                .getActual())) {
                    keEquipmentIdentifierType
                            .setActual(IndicatorTypeValues.TRUE);
                } else
                    keEquipmentIdentifierType
                            .setActual(IndicatorTypeValues.FALSE);

                if (null != keEquipmentIdentifierType.getActual()) {
                    keEquipmentIdentifierType.setValue(bkHarmEquipmentType
                            .getEquipmentIdentifier().getValue());
                    keBCEquipmentType.getEquipmentIdentifier().add(
                            keEquipmentIdentifierType);
                }

            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentIdentifier]");

    }

    /**
     * Function to populate EquipmentSizeType
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateEquipmentSizeType(PIBCEquipmentType keBCEquipmentType,
                                                  EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentSizeType]");
        if (null != bkHarmEquipmentType.getEquipmentSizeType()) {
            if (null != bkHarmEquipmentType.getEquipmentSizeType().getCode()
                    && !bkHarmEquipmentType.getEquipmentSizeType().getCode()
                    .isEmpty()
                    && null != bkHarmEquipmentType.getEquipmentSizeType()
                    .getDescription()) {
                List<StringAttributeTypeType> bkHarmEquipmentSizeTypeCodeList = bkHarmEquipmentType
                        .getEquipmentSizeType().getCode();
                PIEquipmentTypeType keEquipmentTypeType = new PIEquipmentTypeType();
                for (StringAttributeTypeType bkHarmEquipmentSizeTypeCode : bkHarmEquipmentSizeTypeCodeList) {

                    if (!CBKFeedUtil.isEmpty(bkHarmEquipmentSizeTypeCode
                            .getType())
                            && !CBKFeedUtil.isEmpty(bkHarmEquipmentSizeTypeCode
                            .getValue())) {
                        PIEquipmentCodeType keEquipmentCodeType = new PIEquipmentCodeType();
                        keEquipmentCodeType
                                .setValue(bkHarmEquipmentSizeTypeCode
                                        .getValue());
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_CODE_ISO
                                .equals(bkHarmEquipmentSizeTypeCode.getType())) {
                            keEquipmentCodeType
                                    .setType(PIEquipmentCodeTypeValues.ISO);
                        }
                        if (null != keEquipmentCodeType.getType()) {
                            keEquipmentTypeType.setCode(keEquipmentCodeType);
                            keEquipmentTypeType.setDescription(bkHarmEquipmentType
                                    .getEquipmentSizeType().getDescription());
                        }
                    }
                }
                keBCEquipmentType.setEquipmentSizeType(keEquipmentTypeType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentSizeType]");
    }

    /**
     * Function to populate EquipmentSupplier
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateEquipmentSupplier(PIBCEquipmentType keBCEquipmentType,
                                                  EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentSupplier]");

        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType.getEquipmentSupplier())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_SHIPPER_SUPPLIED
                    .equals(bkHarmEquipmentType.getEquipmentSupplier())) {
                keBCEquipmentType
                        .setEquipmentSupplier(EquipmentSupplierTypeValues.SHIPPER_SUPPLIED);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CARRIER_SUPPLIED
                    .equals(bkHarmEquipmentType.getEquipmentSupplier())) {
                keBCEquipmentType
                        .setEquipmentSupplier(EquipmentSupplierTypeValues.CARRIER_SUPPLIED);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentSupplier]");
    }

    /**
     * Function to populate ServiceType
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */

    private static void populateServiceType(PIBCEquipmentType keBCEquipmentType,
                                            EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateServiceType]");

        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType.getServiceType())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FCLFCL
                    .equals(bkHarmEquipmentType.getServiceType())) {
                keBCEquipmentType.setServiceType(PIBKServiceTypeValues.FCLFCL);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FCLLCL
                    .equals(bkHarmEquipmentType.getServiceType())) {
                keBCEquipmentType.setServiceType(PIBKServiceTypeValues.FCLLCL);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateServiceType]");
    }

    /**
     * Function to populate FullIndicator
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateFullIndicator(PIBCEquipmentType keBCEquipmentType,
                                              EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateFullIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType.getFullIndicator())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmEquipmentType.getFullIndicator())) {
                keBCEquipmentType.setFullIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmEquipmentType.getFullIndicator()))
                keBCEquipmentType.setFullIndicator(IndicatorTypeValues.FALSE);
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateFullIndicator]");
    }

    /**
     * Function to populate EquipmentNetWeight
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateEquipmentNetWeight(
            PIBCEquipmentType keBCEquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentNetWeight]");
        PIWeightType keWeightType = null;
        if (null != bkHarmEquipmentType.getEquipmentNetWeight()) {
            if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType
                    .getEquipmentNetWeight().getUOM())
                    && !CBKFeedUtil.isEmpty(bkHarmEquipmentType
                    .getEquipmentNetWeight().getValue())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM
                        .equals(bkHarmEquipmentType.getEquipmentNetWeight()
                                .getUOM())) {
                    keWeightType = getObject(PIWeightType.class, keWeightType);
                    keWeightType.setUOM(WeightUOMTypeValues.KGM);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_LBR
                        .equals(bkHarmEquipmentType.getEquipmentNetWeight()
                                .getUOM())) {
                    keWeightType = getObject(PIWeightType.class, keWeightType);
                    keWeightType.setUOM(WeightUOMTypeValues.LBR);
                }
                if (null != keWeightType && null != keWeightType.getUOM()) {
                    try {
                        keWeightType.setValue(new BigDecimal(bkHarmEquipmentType
                                .getEquipmentNetWeight().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in populateEquipmentNetWeight:" + CIntegratorUtil.getStackTrace(e));
                    }
                    keBCEquipmentType.setEquipmentNetWeight(keWeightType);
                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentNetWeight]");
    }

    /**
     * Function to populate EquipmentNetVolume
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateEquipmentNetVolume(
            PIBCEquipmentType keBCEquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentNetVolume]");

        if (null != bkHarmEquipmentType.getEquipmentNetVolume()) {
            PIVolumeType keVolumeType = null;
            if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType
                    .getEquipmentNetVolume().getValue())
                    && !CBKFeedUtil.isEmpty(bkHarmEquipmentType
                    .getEquipmentNetVolume().getUOM())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MTQ
                        .equals(bkHarmEquipmentType.getEquipmentNetVolume()
                                .getUOM())) {
                    keVolumeType = getObject(PIVolumeType.class, keVolumeType);
                    keVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FTQ
                        .equals(bkHarmEquipmentType.getEquipmentNetVolume()
                                .getUOM())) {
                    keVolumeType = getObject(PIVolumeType.class, keVolumeType);
                    keVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
                }
                if (null != keVolumeType && null != keVolumeType.getUOM()) {
                    try {
                        keVolumeType.setValue(new BigDecimal(bkHarmEquipmentType
                                .getEquipmentNetVolume().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in populateEquipmentNetVolume :" + CIntegratorUtil.getStackTrace(e));
                    }
                    keBCEquipmentType.setEquipmentNetVolume(keVolumeType);
                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentNetVolume]");
    }

    /**
     * Function to populate EquipmentReferences
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */

    private static void populateEquipmentReferences(
            PIBCEquipmentType keBCEquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentReferences]");

        if (null != bkHarmEquipmentType.getEquipmentReferences()) {
            ReferencesType bkHarmReferencesType = bkHarmEquipmentType
                    .getEquipmentReferences();
            if (null != bkHarmReferencesType.getReference()
                    && !bkHarmReferencesType.getReference().isEmpty()) {
                PIBCEquipmentType.EquipmentReferences equipmentReferences = populateEquipmentReference(bkHarmReferencesType.getReference());
                if (null != equipmentReferences) {
                    keBCEquipmentType.setEquipmentReferences(equipmentReferences);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentReferences]");
    }

    /**
     * Function to populate EquipmentReference
     *
     * @param reference
     * @return
     */

    private static EquipmentReferences populateEquipmentReference(
            List<ReferenceType> reference) {
        log.debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentReference]");
        PIBCEquipReferenceType keBCEquipReferenceType = null;
        PIBCEquipmentType.EquipmentReferences equipmentReferences = null;
        for (ReferenceType bkHarmReference : reference) {
            keBCEquipReferenceType = new PIBCEquipReferenceType();
            if (!CBKFeedUtil.isEmpty(bkHarmReference.getType())
                    && !CBKFeedUtil.isEmpty(bkHarmReference.getValue())) {

                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCE_CUSTOMER_LOAD_REFERENCE
                        .equals(bkHarmReference.getType())) {
                    keBCEquipReferenceType
                            .setType(PIBCEquipReferenceTypeValues.CUSTOMER_LOAD_REFERENCE);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CONTAINER_RELEASE_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCEquipReferenceType
                            .setType(PIBCEquipReferenceTypeValues.CONTAINER_RELEASE_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCEquipReferenceType
                            .setType(PIBCEquipReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCEquipReferenceType
                            .setType(PIBCEquipReferenceTypeValues.PURCHASE_ORDER_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCEquipReferenceType
                            .setType(PIBCEquipReferenceTypeValues.CUSTOMER_LOAD_REFERENCE);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER
                        .equals(bkHarmReference.getType())) {
                    keBCEquipReferenceType
                            .setType(PIBCEquipReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER);
                } else {
                    continue;
                }

                keBCEquipReferenceType.setValue(bkHarmReference.getValue());
                if (null != keBCEquipReferenceType) {
                    equipmentReferences = getObject(EquipmentReferences.class, equipmentReferences);
                    equipmentReferences.getReference().add(keBCEquipReferenceType);
                }


            }
        }
        log.debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentReference]");
        return equipmentReferences;
    }

    /**
     * Function to populate EquipmentComments
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */

    private static void populateEquipmentComments(PIBCEquipmentType keBCEquipmentType,
                                                  EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentComments]");

        if (null != bkHarmEquipmentType.getComments()) {
            if (null != bkHarmEquipmentType.getComments().getComment()
                    && !bkHarmEquipmentType.getComments().getComment().isEmpty()) {
                List<StringAttributeTypeType> bkHarmEquipmentCommentList = bkHarmEquipmentType
                        .getComments().getComment();
                PIBKEquipmentCommentType keBKEquipmentCommentType = getEquipmentComment(bkHarmEquipmentCommentList);
                if (null != keBKEquipmentCommentType) {
                    keBCEquipmentType.setComments(keBKEquipmentCommentType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentComments]");
    }

    /**
     * Function to get Equipment Comment
     *
     * @param bkHarmEquipmentCommentList
     * @return
     */
    private static PIBKEquipmentCommentType getEquipmentComment(List<StringAttributeTypeType> bkHarmEquipmentCommentList) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentComment]");
        PIBKEquipmentCommentType keBKEquipmentCommentType = null;
        StringBuilder equipmentComments = null;
        for (StringAttributeTypeType bkHarmEquipmentComment : bkHarmEquipmentCommentList) {
            if (!CBKFeedUtil.isEmpty(bkHarmEquipmentComment.getValue())
                    && !CBKFeedUtil.isEmpty(bkHarmEquipmentComment.getType())) {

                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_COMMENTS
                        .equals(bkHarmEquipmentComment.getType())) {
                    if (null == equipmentComments) {
                        equipmentComments = new StringBuilder();
                    } else {
                        equipmentComments.append(DELIMITER);
                    }
                    equipmentComments.append(bkHarmEquipmentComment.getValue());
                }

            }
        }
        if (null != equipmentComments) {
            keBKEquipmentCommentType = new PIBKEquipmentCommentType();
            keBKEquipmentCommentType.setType(PIBKEquipCommentTypeValues.EQUIPMENT_COMMENTS);
            String equipmentCommentsString = CBKFeedUtil.subString(equipmentComments.toString(), MAX_LENGTH);
            keBKEquipmentCommentType.setValue(equipmentCommentsString);
        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentComment]");
        return keBKEquipmentCommentType;
    }


    /**
     * Function to populate ReeferDetails
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */

    private static void populateReeferDetails(PIBCEquipmentType keBCEquipmentType,
                                              EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateReeferDetails]");
        if (null != bkHarmEquipmentType.getReeferDetails()) {
            ReeferDetailsType bkHarmReeferDetails = bkHarmEquipmentType
                    .getReeferDetails();

            PIBCEquipReeferDetailsType keBCEquipReeferDetailsType = null;

            IndicatorTypeValues inactiveReeferIndicator = getInactiveReeferIndicator(bkHarmReeferDetails);
            if (null != inactiveReeferIndicator) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setInactiveReeferIndicator(inactiveReeferIndicator);
            }
            PITemperatureType keTemperatureType = getTemperature(bkHarmReeferDetails);
            if (null != keTemperatureType) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setTemperature(keTemperatureType);
            }
            VentSettingValues ventSettingValues = getVentSetting(bkHarmReeferDetails);
            if (null != ventSettingValues) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setVentSetting(ventSettingValues);
            }

            PIAirFlowType keAirFlowType = getAirFlow(bkHarmReeferDetails);
            if (null != keAirFlowType) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setAirFlow(keAirFlowType);
            }
            IndicatorTypeValues humidificationRequested = getHumidificationRequested(bkHarmReeferDetails);
            if (null != humidificationRequested) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setHumidificationRequested(humidificationRequested);
            }
            PIHumidityType keHumidityType = getPercentHumidity(bkHarmReeferDetails);
            if (null != keHumidityType) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setPercentHumidity(keHumidityType);
            }
            IndicatorTypeValues gensetRequested = getGensetRequested(bkHarmReeferDetails);
            if (null != gensetRequested) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setGensetRequested(gensetRequested);
            }
            IndicatorTypeValues controlledAtmosphereRequested = getControlledAtmosphereRequested(bkHarmReeferDetails);
            if (null != controlledAtmosphereRequested) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setControlledAtmosphereRequested(controlledAtmosphereRequested);
            }
            List<PIBKControlledAtmosphereType> keBKControlledAtmosphereTypeList = getControlledAtmosphereSettings(bkHarmReeferDetails);
            if (null != keBKControlledAtmosphereTypeList) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.getControlledAtmosphereSettings().addAll(keBKControlledAtmosphereTypeList);
            }
            IndicatorTypeValues superFreezerRequested = getSuperFreezerRequested(bkHarmReeferDetails);
            if (null != superFreezerRequested) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setSuperFreezerRequested(superFreezerRequested);
            }
            IndicatorTypeValues intransitColdSterilizationRequested = getIntransitColdSterilizationRequested(bkHarmReeferDetails);
            if (null != intransitColdSterilizationRequested) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setIntransitColdSterilizationRequested(intransitColdSterilizationRequested);
            }
            String USDProbesCount = getUSDProbesCount(bkHarmReeferDetails);
            if (null != USDProbesCount) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setUSDProbesCount(USDProbesCount);
            }
            String reeferProbesCount = getReeferProbesCount(bkHarmReeferDetails);
            if (null != reeferProbesCount) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setReeferProbesCount(reeferProbesCount);
            }
            String temperatureVariance = getTemperatureVariance(bkHarmReeferDetails);
            if (null != temperatureVariance) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setTemperatureVariance(temperatureVariance);
            }
            String temperatureControlInstructions = getTemperatureControlInstructions(bkHarmReeferDetails);
            if (null != temperatureControlInstructions) {
                keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                keBCEquipReeferDetailsType.setTemperatureControlInstructions(temperatureControlInstructions);
            }
            if (null != bkHarmEquipmentType.getEquipmentHaulage()) {
                if (null != bkHarmEquipmentType.getEquipmentHaulage()
                        .getHaulagePoint()
                        && !bkHarmEquipmentType.getEquipmentHaulage()
                        .getHaulagePoint().isEmpty()) {
                    List<HaulagePointType> haulagePointTypeList = bkHarmEquipmentType.getEquipmentHaulage().getHaulagePoint();
                    for (HaulagePointType haulagePointType : haulagePointTypeList) {
                        if (null != haulagePointType.getHaulageAddress()) {
                            PartyType haulageAddress = haulagePointType.getHaulageAddress();
                            if (null != haulageAddress.getRole()) {
                                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REEFER_SUBCONTRACTOR
                                        .equals(haulageAddress.getRole())) {
                                    PIBCReeferPartiesType keBCReeferPartiesType = getReeferParties(haulageAddress);
                                    if (null != keBCReeferPartiesType) {
                                        keBCEquipReeferDetailsType = getObject(PIBCEquipReeferDetailsType.class, keBCEquipReeferDetailsType);
                                        keBCEquipReeferDetailsType.setReeferParties(keBCReeferPartiesType);
                                        break;
                                    }
                                } else
                                    continue; //Only SUBCONTRACTOR needs to be mapped for ReeferParty Role
                            }

                        }
                    }

                }

            }

            if (null != keBCEquipReeferDetailsType) {
                keBCEquipmentType.setReeferDetails(keBCEquipReeferDetailsType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferDetails]");

    }

    /**
     * Function to get InactiveReeferIndicator
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static IndicatorTypeValues getInactiveReeferIndicator(
            ReeferDetailsType bkHarmReeferDetails) {
        IndicatorTypeValues inactiveReeferIndicator = null;
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getInactiveReeferIndicator]");

        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getInactiveReeferIndicator())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getInactiveReeferIndicator())) {
                inactiveReeferIndicator = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getInactiveReeferIndicator]");
        return inactiveReeferIndicator;

    }

    /**
     * Function to get Temperature
     *
     * @param bkHarmReeferDetails
     * @return
     */

    private static PITemperatureType getTemperature(ReeferDetailsType bkHarmReeferDetails) {
        PITemperatureType keTemperatureType = null;
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getTemperature]");
        if (null != bkHarmReeferDetails.getTemperature()) {
            if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getTemperature()
                    .getUOM())
                    && !CBKFeedUtil.isEmpty(bkHarmReeferDetails
                    .getTemperature().getValue())) {
                keTemperatureType = getObject(PITemperatureType.class, keTemperatureType);
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_CEL
                        .equals(bkHarmReeferDetails.getTemperature().getUOM())) {
                    keTemperatureType = getObject(PITemperatureType.class, keTemperatureType);
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.CEL);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_FAH
                        .equals(bkHarmReeferDetails.getTemperature().getUOM())) {
                    keTemperatureType = getObject(PITemperatureType.class, keTemperatureType);
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.FAH);
                }
                if (null != keTemperatureType && null != keTemperatureType.getUOM()) {
                    try {
                        keTemperatureType.setValue(new BigDecimal(bkHarmReeferDetails
                                .getTemperature().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in getTemperature :" + CIntegratorUtil.getStackTrace(e));
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getTemperature]");
        return keTemperatureType;
    }

    /**
     * Function to get VentSetting
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static VentSettingValues getVentSetting(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateVentSetting]");
        VentSettingValues ventSettingValues = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getVentSetting())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_VENT_SETTING_OPEN
                    .equals(bkHarmReeferDetails.getVentSetting())) {
                ventSettingValues = VentSettingValues.OPEN;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_VENT_SETTING_CLOSED
                    .equals(bkHarmReeferDetails.getVentSetting())) {
                ventSettingValues = VentSettingValues.CLOSED;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateVentSetting]");
        return ventSettingValues;
    }

    /**
     * Function to get AirFlow
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static PIAirFlowType getAirFlow(ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCarrierEquipmentBuilder:getAirFlow]");
        PIAirFlowType keAirFlowType = null;
        if (null != bkHarmReeferDetails.getAirFlow()) {
            if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getAirFlow().getUOM())
                    && !CBKFeedUtil.isEmpty(bkHarmReeferDetails.getAirFlow()
                    .getValue())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CBF
                        .equals(bkHarmReeferDetails.getAirFlow().getUOM())) {
                    keAirFlowType = getObject(PIAirFlowType.class, keAirFlowType);
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBF);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CBM
                        .equals(bkHarmReeferDetails.getAirFlow().getUOM())) {
                    keAirFlowType = getObject(PIAirFlowType.class, keAirFlowType);
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBM);
                }

                if (null != keAirFlowType && null != keAirFlowType.getUOM()) {
                    try {
                        keAirFlowType.setValue(new BigDecimal(bkHarmReeferDetails
                                .getAirFlow().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in getAirFlow: " + CIntegratorUtil.getStackTrace(e));
                    }
                }
            }

        }
        log.debug("[Method Exit][CBookingCarrierEquipmentBuilder:getAirFlow]");
        return keAirFlowType;
    }

    /**
     * Function to get HumidificationRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */

    private static IndicatorTypeValues getHumidificationRequested(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getHumidificationRequested]");
        IndicatorTypeValues humidificationRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getHumidificationRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getHumidificationRequested())) {
                humidificationRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getHumidificationRequested]");
        return humidificationRequested;
    }

    /**
     * Function to populate PercentHumidity
     *
     * @param bkHarmReeferDetails
     */
    private static PIHumidityType getPercentHumidity(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getercentHumidity]");
        PIHumidityType keHumidityType = null;
        if (null != bkHarmReeferDetails.getPercentHumidity()) {

            if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getPercentHumidity()
                    .getUOM())
                    && !CBKFeedUtil.isEmpty(bkHarmReeferDetails
                    .getPercentHumidity().getValue())) {

                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_PERCENT_HUMIDITY_PERCENT_OF_MOISTURE_IN_AIR
                        .equals(bkHarmReeferDetails.getPercentHumidity()
                                .getUOM())) {
                    keHumidityType = getObject(PIHumidityType.class, keHumidityType);
                    keHumidityType
                            .setUOM(PIHumidityUOMTypeValues.PERCENT_OF_MOISTURE_IN_AIR);
                }
                if (null != keHumidityType && null != keHumidityType.getUOM()) {
                    try {
                        keHumidityType.setValue(new BigDecimal(bkHarmReeferDetails
                                .getPercentHumidity().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in getPercentHumidity: " + CIntegratorUtil.getStackTrace(e));
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getPercentHumidity]");
        return keHumidityType;
    }

    /**
     * Function to get GensetRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */

    private static IndicatorTypeValues getGensetRequested(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getGensetRequested]");
        IndicatorTypeValues gensetRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getGensetRequested())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getGensetRequested())) {
                gensetRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getGensetRequested]");
        return gensetRequested;
    }

    /**
     * Function to getControlledAtmosphereRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static IndicatorTypeValues getControlledAtmosphereRequested(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getControlledAtmosphereRequested]");
        IndicatorTypeValues controlledAtmosphereRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getControlledAtmosphereRequested())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmReeferDetails
                            .getControlledAtmosphereRequested())) {
                controlledAtmosphereRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getControlledAtmosphereRequested]");
        return controlledAtmosphereRequested;
    }

    /**
     * Function to getControlledAtmosphereSettings
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static List<PIBKControlledAtmosphereType> getControlledAtmosphereSettings(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getControlledAtmosphereSettings]");
        List<PIBKControlledAtmosphereType> keBKControlledAtmosphereTypeList = null;
        if (null != bkHarmReeferDetails.getControlledAtmosphereSettings()
                && !bkHarmReeferDetails.getControlledAtmosphereSettings().isEmpty()) {
            List<ControlledAtmosphereSettingsType> bkHarmControlledAtmosphereSettingsList = bkHarmReeferDetails
                    .getControlledAtmosphereSettings();


            for (ControlledAtmosphereSettingsType bkHarmControlledAtmosphereSettings : bkHarmControlledAtmosphereSettingsList) {
                PIBKControlledAtmosphereType keBKControlledAtmosphereType = new PIBKControlledAtmosphereType();
                if (!CBKFeedUtil.isEmpty(bkHarmControlledAtmosphereSettings
                        .getGas())
                        && !CBKFeedUtil
                        .isEmpty(bkHarmControlledAtmosphereSettings
                                .getValue())
                        && !CBKFeedUtil
                        .isEmpty(bkHarmControlledAtmosphereSettings
                                .getUOM())) {
                    if (null == keBKControlledAtmosphereTypeList) {
                        keBKControlledAtmosphereTypeList = new ArrayList<PIBKControlledAtmosphereType>();
                    }

                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_NITROGEN
                            .equals(bkHarmControlledAtmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.NITROGEN);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_OXYGEN
                            .equals(bkHarmControlledAtmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.OXYGEN);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_CARBON_DIOXIDE
                            .equals(bkHarmControlledAtmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.CARBON_DIOXIDE);
                    } else {
                        continue;
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_PERCENT
                            .equals(bkHarmControlledAtmosphereSettings.getUOM())) {
                        keBKControlledAtmosphereType
                                .setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
                    } else {
                        continue;
                    }

                    try {
                        keBKControlledAtmosphereType.setValue(new BigDecimal(
                                bkHarmControlledAtmosphereSettings.getValue()));
                    } catch (Exception e) {
                        log.error("Exception in getControlledAtmosphereSettings :" + CIntegratorUtil.getStackTrace(e));
                    }
                    keBKControlledAtmosphereTypeList.add(keBKControlledAtmosphereType);

                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getControlledAtmosphereSettings]");
        return keBKControlledAtmosphereTypeList;
    }

    /**
     * Function to get SuperFreezerRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static IndicatorTypeValues getSuperFreezerRequested(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSuperFreezerRequested]");
        IndicatorTypeValues superFreezerRequested = null;
        if (!CBKFeedUtil
                .isEmpty(bkHarmReeferDetails.getSuperFreezerRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getSuperFreezerRequested())) {
                superFreezerRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSuperFreezerRequested]");
        return superFreezerRequested;
    }

    /**
     * Function to get IntransitColdSterilizationRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static IndicatorTypeValues getIntransitColdSterilizationRequested(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getIntransitColdSterilizationRequested]");
        IndicatorTypeValues intransitColdSterilizationRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getIntransitColdSterilizationRequested())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmReeferDetails
                            .getIntransitColdSterilizationRequested())) {
                intransitColdSterilizationRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getIntransitColdSterilizationRequested]");
        return intransitColdSterilizationRequested;
    }

    /**
     * Function to get USDProbesCount
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static String getUSDProbesCount(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getUSDProbesCount]");
        String USDProbesCount = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getUSDProbesCount())) {
            USDProbesCount = bkHarmReeferDetails.getUSDProbesCount();
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getUSDProbesCount]");
        return USDProbesCount;
    }

    /**
     * Function to get ReeferProbesCount
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static String getReeferProbesCount(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getReeferProbesCount]");
        String reeferProbesCount = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getReeferProbesCount())) {
            reeferProbesCount = bkHarmReeferDetails.getReeferProbesCount();
        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getReeferProbesCount]");
        return reeferProbesCount;
    }

    /**
     * Function to get TemperatureVariance
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static String getTemperatureVariance(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getTemperatureVariance]");
        String temperatureVariance = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getTemperatureVariance())) {
            temperatureVariance = bkHarmReeferDetails.getTemperatureVariance();
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getTemperatureVariance]");
        return temperatureVariance;
    }

    /**
     * Function to get TemperatureControlInstructions
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private static String getTemperatureControlInstructions(ReeferDetailsType bkHarmReeferDetails) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getTemperatureControlInstructions]");
        String temperatureControlInstructions = null;
        if (null != bkHarmReeferDetails.getTemperatureControlInstructions()
                && !bkHarmReeferDetails.getTemperatureControlInstructions().isEmpty()) {
            List<String> bkHarmTemperatureControlInstructionsList = bkHarmReeferDetails
                    .getTemperatureControlInstructions();
            temperatureControlInstructions = CBKFeedUtil.concatWithSpace(bkHarmTemperatureControlInstructionsList);

        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getTemperatureControlInstructions]");
        return temperatureControlInstructions;
    }

    /**
     * Function to get ReeferParties
     *
     * @param haulageAddress
     * @return
     */
    private static PIBCReeferPartiesType getReeferParties(PartyType haulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getReeferParties]");
        PIBCReeferPartiesType keBCReeferPartiesType = null;

        PIBCReeferPartyType keBCReeferPartyType = getReeferParty(haulageAddress);
        if (null != keBCReeferPartyType) {
            keBCReeferPartiesType = getObject(PIBCReeferPartiesType.class, keBCReeferPartiesType);
            keBCReeferPartiesType.setParty(keBCReeferPartyType);
        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getReeferParties]");
        return keBCReeferPartiesType;
    }

    private static PIBCReeferPartyType getReeferParty(PartyType haulageAddress) {
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateReeferParty]");
        PIBCReeferPartyType keBCReeferPartyType = new PIBCReeferPartyType();
        populateReeferPartyRole(keBCReeferPartyType, haulageAddress);
        if (null != keBCReeferPartyType.getRole()) {
            populateReeferPartyPartyIdentifier(keBCReeferPartyType,
                    haulageAddress);
            populateReeferPartyPartyName(keBCReeferPartyType, haulageAddress);
            populateReeferPartyDUNSNumberAndPassThroughCode(
                    keBCReeferPartyType, haulageAddress);
            populateReeferPartyAddress(keBCReeferPartyType, haulageAddress);
        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferParty]");
        return keBCReeferPartyType;

    }

    /**
     * Function to populate ReeferParty PartyIdentifier
     */
    private static void populateReeferPartyPartyIdentifier(
            PIBCReeferPartyType keBCReeferPartyType, PartyType haulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateReeferPartyPartyIdentifier]");

        if (null != haulageAddress.getPartyIdentifier()
                && !haulageAddress.getPartyIdentifier().isEmpty()) {
            List<StringAttributeTypeType> bkHarmReeferPartyIdentifierList = haulageAddress
                    .getPartyIdentifier();
            PIPartyIdentifierType kePartyIdentifierType = CBookingCarrierHelper.populatePartyIdentifier(bkHarmReeferPartyIdentifierList);
            if (null != kePartyIdentifierType && null != kePartyIdentifierType.getType() && null != kePartyIdentifierType.getValue()) {
                keBCReeferPartyType.setPartyIdentifier(kePartyIdentifierType);
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferPartyPartyIdentifier]");
    }

    /**
     * Function to populate ReeferPartyRole
     */
    private static void populateReeferPartyRole(
            PIBCReeferPartyType keBCReeferPartyType, PartyType haulageAddress) {

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferPartyRole]");

        if (!CBKFeedUtil.isEmpty(haulageAddress.getRole())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REEFER_SUBCONTRACTOR
                    .equals(haulageAddress.getRole())) {
                keBCReeferPartyType
                        .setRole(PIBKReeferPartyTypeValues.REEFER_SUBCONTRACTOR);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferPartyRole]");
    }

    /**
     * Function to populate ReeferParty PartyName
     */
    private static void populateReeferPartyPartyName(
            PIBCReeferPartyType keBCReeferPartyType, PartyType haulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateReeferPartyPartyName]");
        if (null != haulageAddress.getPartyName()
                && !haulageAddress.getPartyName().isEmpty()) {
            List<String> reeferPartyNameList = haulageAddress.getPartyName();
            for (String reeferPartyName : reeferPartyNameList) {
                keBCReeferPartyType.getPartyName().add(reeferPartyName);
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferPartyPartyName]");
    }

    /**
     * Function to populate ReeferParty DUNSNumber And PassThroughCode(
     */
    private static void populateReeferPartyDUNSNumberAndPassThroughCode(
            PIBCReeferPartyType keBCReeferPartyType, PartyType haulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateReeferPartyDUNSNumberAndPassThroughCode(]");
        if (null != haulageAddress.getPartyIdentifier()
                && !haulageAddress.getPartyIdentifier().isEmpty()
                && null != haulageAddress.getPartyIdentifier().get(0)
                && null != haulageAddress.getPartyIdentifier().get(0).getValue()) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_DUNS_NUMBER
                    .equals(haulageAddress.getPartyIdentifier().get(0).getType())) {
                keBCReeferPartyType.setDUNSNumber(haulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE
                    .equals(haulageAddress.getPartyIdentifier().get(0).getType())) {
                keBCReeferPartyType.setPassThroughCode(haulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferPartyDUNSNumberAndPassThroughCode(]");
    }

    /**
     * Function to populate ReeferPartyAddress
     */
    private static void populateReeferPartyAddress(
            PIBCReeferPartyType keBCReeferPartyType, PartyType haulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateReeferPartyAddress]");

        if (!CBKFeedUtil.isEmpty(haulageAddress.getAddress())) {
            PIAddressType keAddressType = null;
            UnstructuredAddressType bkHarmUnstructuredAddressType = null;
            if (null != haulageAddress.getAddress().getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = haulageAddress.getAddress()
                        .getUnstructuredAddress();
            }
            if (null != haulageAddress.getAddress()
                    .getStructuredAddress()) {
                StructuredAddressType bkHarmStructuredAddressType = haulageAddress
                        .getAddress().getStructuredAddress();
                PISIStructuredAddressType keSIStructuredAddressType = CBookingCarrierHelper.getStructuredAddress(bkHarmStructuredAddressType, bkHarmUnstructuredAddressType);
                if (null != keSIStructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType.setStructuredAddress(keSIStructuredAddressType);
                }
            }
            if (null != haulageAddress.getAddress()
                    .getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = haulageAddress
                        .getAddress().getUnstructuredAddress();
                PISIUnstructuredAddressType keSIUnstructuredAddressType = CBookingCarrierHelper.getUnstructuredAddress(bkHarmUnstructuredAddressType);
                if (null != keSIUnstructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType
                            .setUnstructuredAddress(keSIUnstructuredAddressType);
                }
            }
            if (null != keAddressType) {
                keBCReeferPartyType.setAddress(keAddressType);
            }

        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateReeferPartyAddress]");

    }

    /**
     * Function to populate SpecialServices
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */

    private static void populateSpecialServices(PIBCEquipmentType keBCEquipmentType,
                                                EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateSpecialServices]");

        if (null != bkHarmEquipmentType.getSpecialServices()) {

            SpecialServicesType bkHarmSpecialServicesType = bkHarmEquipmentType
                    .getSpecialServices();
            PIBKSpecialServicesType keBKSpecialServicesType = null;

            StowageValues stowageValues = getSpecialServicesStowage(bkHarmSpecialServicesType);
            if (null != stowageValues) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setStowage(stowageValues);
            }
            IndicatorTypeValues foodGradeEquipmentRequested = getSpecialServicesFoodGradeEquipmentRequested(bkHarmSpecialServicesType);
            if (null != foodGradeEquipmentRequested) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setFoodGradeEquipmentRequested(foodGradeEquipmentRequested);
            }
            IndicatorTypeValues fumigationRequested = getSpecialServicesFumigationRequested(bkHarmSpecialServicesType);
            if (null != fumigationRequested) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setFumigationRequested(fumigationRequested);
            }
            IndicatorTypeValues garmentOnHangersRequested = getSpecialServicesGarmentOnHangersRequested(bkHarmSpecialServicesType);
            if (null != garmentOnHangersRequested) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setGarmentOnHangersRequested(garmentOnHangersRequested);
            }
            IndicatorTypeValues heavyWeightTestedRequested = getSpecialServicesHeavyWeightTestedRequested(bkHarmSpecialServicesType);
            if (null != heavyWeightTestedRequested) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setHeavyWeightTestedRequested(heavyWeightTestedRequested);
            }
            IndicatorTypeValues sweptEquipmentRequested = getSpecialServicesSweptEquipmentRequested(bkHarmSpecialServicesType);
            if (null != sweptEquipmentRequested) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setSweptEquipmentRequested(sweptEquipmentRequested);
            }
            IndicatorTypeValues cleanEquipmentRequested = getSpecialServicesCleanEquipmentRequested(bkHarmSpecialServicesType);
            if (null != cleanEquipmentRequested) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setCleanEquipmentRequested(cleanEquipmentRequested);
            }
            IndicatorTypeValues equipmentSubstituted = getSpecialServicesEquipmentSubstituted(bkHarmSpecialServicesType);
            if (null != equipmentSubstituted) {
                keBKSpecialServicesType = getObject(PIBKSpecialServicesType.class, keBKSpecialServicesType);
                keBKSpecialServicesType.setEquipmentSubstituted(equipmentSubstituted);
            }
            if (null != keBKSpecialServicesType) {
                keBCEquipmentType.setSpecialServices(keBKSpecialServicesType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateSpecialServices]");

    }

    /**
     * Function to get SpecialServices Stowage
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static StowageValues getSpecialServicesStowage(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesStowage]");
        StowageValues stowageValues = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType.getStowage())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_ABOVE_DECK
                    .equals(bkHarmSpecialServicesType.getStowage())) {
                stowageValues = StowageValues.ABOVE_DECK;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_BELOW_DECK
                    .equals(bkHarmSpecialServicesType.getStowage())) {
                stowageValues = StowageValues.BELOW_DECK;
            }
        }
        log.debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesStowage]");
        return stowageValues;
    }

    /**
     * Function to get SpecialServices FoodGradeEquipmentRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static IndicatorTypeValues getSpecialServicesFoodGradeEquipmentRequested(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesFoodGradeEquipmentRequested]");
        IndicatorTypeValues foodGradeEquipmentRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getFoodGradeEquipmentRequested())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getFoodGradeEquipmentRequested())) {
                foodGradeEquipmentRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getFoodGradeEquipmentRequested())) {
                foodGradeEquipmentRequested = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesFoodGradeEquipmentRequested]");
        return foodGradeEquipmentRequested;
    }

    /**
     * Function to get SpecialServices FumigationRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static IndicatorTypeValues getSpecialServicesFumigationRequested(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesFumigationRequested]");
        IndicatorTypeValues fumigationRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getFumigationRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType.getFumigationRequested())) {
                fumigationRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType.getFumigationRequested())) {
                fumigationRequested = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesFumigationRequested]");
        return fumigationRequested;
    }

    /**
     * Function to get SpecialServices GarmentOnHangersRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static IndicatorTypeValues getSpecialServicesGarmentOnHangersRequested(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesGarmentOnHangersRequested]");
        IndicatorTypeValues garmentOnHangersRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getGarmentOnHangersRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getGarmentOnHangersRequested())) {
                garmentOnHangersRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getGarmentOnHangersRequested())) {
                garmentOnHangersRequested = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesGarmentOnHangersRequested]");
        return garmentOnHangersRequested;
    }

    /**
     * Function to get SpecialServices HeavyWeightTestedRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static IndicatorTypeValues getSpecialServicesHeavyWeightTestedRequested(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesHeavyWeightTestedRequested]");
        IndicatorTypeValues heavyWeightTestedRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getHeavyWeightTestedRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getHeavyWeightTestedRequested())) {
                heavyWeightTestedRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getHeavyWeightTestedRequested())) {
                heavyWeightTestedRequested = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesHeavyWeightTestedRequested]");
        return heavyWeightTestedRequested;
    }

    /**
     * Function to get SpecialServices SweptEquipmentRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static IndicatorTypeValues getSpecialServicesSweptEquipmentRequested(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesSweptEquipmentRequested]");
        IndicatorTypeValues sweptEquipmentRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getSweptEquipmentRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getSweptEquipmentRequested())) {
                sweptEquipmentRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getSweptEquipmentRequested())) {
                sweptEquipmentRequested = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesSweptEquipmentRequested]");
        return sweptEquipmentRequested;
    }

    /**
     * Function to get SpecialServices CleanEquipmentRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static IndicatorTypeValues getSpecialServicesCleanEquipmentRequested(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesCleanEquipmentRequested]");
        IndicatorTypeValues cleanEquipmentRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getCleanEquipmentRequested())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getCleanEquipmentRequested())) {
                cleanEquipmentRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getCleanEquipmentRequested())) {
                cleanEquipmentRequested = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesCleanEquipmentRequested]");
        return cleanEquipmentRequested;
    }

    /**
     * Function to get SpecialServices EquipmentSubstituted
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private static IndicatorTypeValues getSpecialServicesEquipmentSubstituted(SpecialServicesType bkHarmSpecialServicesType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:getSpecialServicesEquipmentSubstituted]");
        IndicatorTypeValues equipmentSubstituted = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getEquipmentSubstituted())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType.getEquipmentSubstituted())) {
                equipmentSubstituted = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType.getEquipmentSubstituted())) {
                equipmentSubstituted = IndicatorTypeValues.FALSE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:getSpecialServicesEquipmentSubstituted]");
        return equipmentSubstituted;
    }

    /**
     * Function to populate EquipmentOutOfGaugeDetails
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */
    private static void populateEquipmentOutOfGaugeDetails(
            PIBCEquipmentType keBCEquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetails]");
        if (null != bkHarmEquipmentType
                .getEquipmentOutOfGaugeDetails()) {
            OutOfGaugeDetailsType bkHarmOutOfGaugeDetailsType = bkHarmEquipmentType
                    .getEquipmentOutOfGaugeDetails();
            if (null != bkHarmOutOfGaugeDetailsType.getLength() || null != bkHarmOutOfGaugeDetailsType.getHeight() ||
                    null != bkHarmOutOfGaugeDetailsType.getWidth()) {
                PIOutOfGaugeDetailsType keOutOfGaugeDetailsType = getOutOfGuageDetails(bkHarmOutOfGaugeDetailsType);
                if (null != keOutOfGaugeDetailsType) {
                    keBCEquipmentType.setEquipmentOutOfGaugeDetails(keOutOfGaugeDetailsType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetails]");
    }

    /**
     * Function to populate OutOfGuageDetails
     */
    private static PIOutOfGaugeDetailsType getOutOfGuageDetails(
            OutOfGaugeDetailsType bkHarmOutOfGaugeDetailsType) {
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateOutOfGaugeDetails]");
        PIOutOfGaugeDetailsType keOutOfGaugeDetailsType = null;
        if (null != bkHarmOutOfGaugeDetailsType.getLength()) {
            PIDimensionType keDimensionTypeLength = getOutOfGaugeDetailsLength(bkHarmOutOfGaugeDetailsType.getLength());
            if (null != keDimensionTypeLength) {
                keOutOfGaugeDetailsType = getObject(PIOutOfGaugeDetailsType.class, keOutOfGaugeDetailsType);
                keOutOfGaugeDetailsType.setLength(keDimensionTypeLength);
            }
        }
        if (null != bkHarmOutOfGaugeDetailsType.getHeight()) {
            PIDimensionType keDimensionTypeHeight = getOutOfGaugeDetailsHeight(bkHarmOutOfGaugeDetailsType.getHeight());
            if (null != keDimensionTypeHeight) {
                keOutOfGaugeDetailsType = getObject(PIOutOfGaugeDetailsType.class, keOutOfGaugeDetailsType);
                keOutOfGaugeDetailsType.setHeight(keDimensionTypeHeight);
            }
        }

        if (null != bkHarmOutOfGaugeDetailsType.getWidth()) {
            PIDimensionType keDimensionTypeWidth = getOutOfGaugeDetailsWidth(bkHarmOutOfGaugeDetailsType.getWidth());
            if (null != keDimensionTypeWidth) {
                keOutOfGaugeDetailsType = getObject(PIOutOfGaugeDetailsType.class, keOutOfGaugeDetailsType);
                keOutOfGaugeDetailsType.setWidth(keDimensionTypeWidth);
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateOutOfGaugeDetails]");
        return keOutOfGaugeDetailsType;
    }


    private static PIDimensionType getOutOfGaugeDetailsLength(MeasurementType lengthMeasurementType) {
        log.debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetailsLength]");
        PIDimensionType keDimensionTypeLength = null;
        if (!CBKFeedUtil.isEmpty(lengthMeasurementType.getUOM())
                && !CBKFeedUtil.isEmpty(lengthMeasurementType.getValue())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_METER
                    .equals(lengthMeasurementType.getUOM())) {
                keDimensionTypeLength = getObject(PIDimensionType.class, keDimensionTypeLength);
                keDimensionTypeLength.setUOM(PIDimensionUOMTypeValues.METER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_FEET
                    .equals(lengthMeasurementType.getUOM())) {
                keDimensionTypeLength = getObject(PIDimensionType.class, keDimensionTypeLength);
                keDimensionTypeLength.setUOM(PIDimensionUOMTypeValues.FEET);
            }
            if (null != keDimensionTypeLength && null != keDimensionTypeLength.getUOM()) {
                keDimensionTypeLength.setValue(new BigDecimal(lengthMeasurementType
                        .getValue()));
            }
        }
        log.debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetailsLength]");
        return keDimensionTypeLength;
    }


    private static PIDimensionType getOutOfGaugeDetailsHeight(MeasurementType HeightMeasurementType) {
        log.debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetailsHeight]");
        PIDimensionType keDimensionTypeHeight = null;
        if (!CBKFeedUtil.isEmpty(HeightMeasurementType.getUOM())
                && !CBKFeedUtil.isEmpty(HeightMeasurementType.getValue())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_METER
                    .equals(HeightMeasurementType.getUOM())) {
                keDimensionTypeHeight = getObject(PIDimensionType.class, keDimensionTypeHeight);
                keDimensionTypeHeight.setUOM(PIDimensionUOMTypeValues.METER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_FEET
                    .equals(HeightMeasurementType.getUOM())) {
                keDimensionTypeHeight = getObject(PIDimensionType.class, keDimensionTypeHeight);
                keDimensionTypeHeight.setUOM(PIDimensionUOMTypeValues.FEET);
            }
            if (null != keDimensionTypeHeight && null != keDimensionTypeHeight.getUOM()) {
                keDimensionTypeHeight.setValue(new BigDecimal(HeightMeasurementType
                        .getValue()));
            }
        }
        log.debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetailsHeight]");
        return keDimensionTypeHeight;
    }

    private static PIDimensionType getOutOfGaugeDetailsWidth(MeasurementType WidthMeasurementType) {
        log.debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetailsWidth]");
        PIDimensionType keDimensionTypeWidth = null;
        if (!CBKFeedUtil.isEmpty(WidthMeasurementType.getUOM())
                && !CBKFeedUtil.isEmpty(WidthMeasurementType.getValue())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_METER
                    .equals(WidthMeasurementType.getUOM())) {
                keDimensionTypeWidth = getObject(PIDimensionType.class, keDimensionTypeWidth);
                keDimensionTypeWidth.setUOM(PIDimensionUOMTypeValues.METER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_FEET
                    .equals(WidthMeasurementType.getUOM())) {
                keDimensionTypeWidth = getObject(PIDimensionType.class, keDimensionTypeWidth);
                keDimensionTypeWidth.setUOM(PIDimensionUOMTypeValues.FEET);
            }
            if (null != keDimensionTypeWidth && null != keDimensionTypeWidth.getUOM()) {
                keDimensionTypeWidth.setValue(new BigDecimal(WidthMeasurementType
                        .getValue()));
            }
        }
        log.debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentOutOfGaugeDetailsWidth]");
        return keDimensionTypeWidth;
    }

    /**
     * Function to populate EquipmentHaulage
     *
     * @param keBCEquipmentType
     * @param bkHarmEquipmentType
     */

    private static void populateEquipmentHaulage(PIBCEquipmentType keBCEquipmentType,
                                                 EquipmentType bkHarmEquipmentType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateEquipmentHaulage]");
        if (null != bkHarmEquipmentType.getEquipmentHaulage()) {
            EquipmentHaulageType bkHarmEquipmentHaulageType = bkHarmEquipmentType.getEquipmentHaulage();
            PIBCEquipHaulageType keBCEquipHaulageType = new PIBCEquipHaulageType();
            populateHaulageArrangement(keBCEquipHaulageType, bkHarmEquipmentHaulageType);
            populateHaulagePoint(keBCEquipHaulageType, bkHarmEquipmentHaulageType);
            keBCEquipmentType.setEquipmentHaulage(keBCEquipHaulageType);
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateEquipmentHaulage]");
    }

    /**
     * Function to get Haulage Arrangement
     *
     * @param bkHarmEquipmentHaulageType
     * @return
     */

    private static void populateHaulageArrangement(PIBCEquipHaulageType keBCEquipHaulageType, EquipmentHaulageType bkHarmEquipmentHaulageType) {
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulageArrangement]");

        if (null != bkHarmEquipmentHaulageType
                .getHaulageArrangement()) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_CARRIER
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                keBCEquipHaulageType.setHaulageArrangement(HaulageTypeValues.CARRIER_CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_MERCHANT
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                keBCEquipHaulageType.setHaulageArrangement(HaulageTypeValues.CARRIER_MERCHANT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_CARRIER
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                keBCEquipHaulageType.setHaulageArrangement(HaulageTypeValues.MERCHANT_CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_MERCHANT
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                keBCEquipHaulageType.setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateHaulageArrangement]");

    }

    /**
     * Function to populate HaulagePoint
     */

    private static void populateHaulagePoint(
            PIBCEquipHaulageType keBCEquipHaulageType,
            EquipmentHaulageType bkHarmEquipmentHaulageType) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulagePoint]");
        List<HaulagePointType> bkHarmHaulagePointTypeList = bkHarmEquipmentHaulageType
                .getHaulagePoint();
        if (null != bkHarmHaulagePointTypeList
                && !bkHarmHaulagePointTypeList.isEmpty()) {
            for (HaulagePointType bkHarmHaulagePointType : bkHarmHaulagePointTypeList) {
                PIBCHaulagePointType keBCHaulagePointType = null;
                if (null != bkHarmHaulagePointType.getHaulageAddress()) {
                    keBCHaulagePointType = getHaulageAddress(bkHarmHaulagePointType
                            .getHaulageAddress());
                    if (null != keBCHaulagePointType && null != keBCHaulagePointType
                            .getHaulageAddress()) {
                        keBCEquipHaulageType.getHaulagePoint().add(
                                keBCHaulagePointType);
                        if (null != bkHarmHaulagePointType.getDate()
                                && bkHarmHaulagePointType.getDate().size() > 0
                                && null != keBCHaulagePointType
                                .getHaulageAddress().getRole()) {

                            for (DateType bkHarmHaulageDateType : bkHarmHaulagePointType
                                    .getDate()) {
                                populateHaulagePointDate(keBCHaulagePointType,
                                        bkHarmHaulageDateType,
                                        keBCHaulagePointType
                                                .getHaulageAddress());

                            }

                        }
                    }
                }
            }

        }
        log.debug("[Method Exit][CBookingCarrierrProcessor:populateHaulagePoint]");

    }


    /**
     * Function to populate HaulagePointDate
     */
    private static void populateHaulagePointDate(PIBCHaulagePointType keBCHaulagePointType,
                                                 DateType haulageDate, PIBCHaulagePartyType keBCHaulagePartyType) {
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulagePointDate]");
        if (!CBKFeedUtil.isEmpty(haulageDate.getFormat())
                && !CBKFeedUtil.isEmpty(haulageDate.getType())
                && !CBKFeedUtil.isEmpty(haulageDate.getValue())) {
            PIBCHaulageDateType keBCHaulageDateType = new PIBCHaulageDateType();
            if (PIBCHaulagePartyTypeValues.SHIP_FROM_DOOR.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_FULL_PICK_UP_DATE_TIME
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
            } else if (PIBCHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_FULL_PICK_UP_DATE_TIME
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
            } else if (PIBCHaulagePartyTypeValues.SHIP_TO_DOOR.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_ESTIMATED_DOOR_DELIVERY_DATE
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.ESTIMATED_DOOR_DELIVERY_DATE);
            } else if (PIBCHaulagePartyTypeValues.SHIP_FROM_DOOR.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_EMPTY_POSITIONING_DATE
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.EMPTY_POSITIONING_DATE);
            } else if (PIBCHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_STOP_OFF_POSITIONING_DATE
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.STOP_OFF_POSITIONING_DATE);
            } else if (PIBCHaulagePartyTypeValues.FULL_DROP_OFF.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_EARLIEST_DROP_OFF_DATE
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.EARLIEST_DROP_OFF_DATE);
            } else if (PIBCHaulagePartyTypeValues.EMPTY_PICK_UP.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_EMPTY_PICKUP_DATE
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.EMPTY_PICKUP_DATE);
            } else if (PIBCHaulagePartyTypeValues.FULL_DROP_OFF.equals(keBCHaulagePartyType.getRole()) &&
                    IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_DATE_TYPE_CLOSING_DATE
                            .equals(haulageDate.getType())) {
                keBCHaulageDateType
                        .setType(PIBCHaulageDateTypeValues.CLOSING_DATE);
            }

            if (null != keBCHaulageDateType && null != keBCHaulageDateType.getType()) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDD
                        .equals(haulageDate.getFormat())) {
                    keBCHaulageDateType.setFormat(PIDateFormatValues.CCYYMMDD);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMM
                        .equals(haulageDate.getFormat())) {
                    keBCHaulageDateType.setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMMSS
                        .equals(haulageDate.getFormat())) {
                    keBCHaulageDateType
                            .setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
                }
                keBCHaulageDateType.setValue(haulageDate.getValue());
                keBCHaulagePointType.getDate().add(keBCHaulageDateType);
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateHaulagePointDate]");
    }

    /**
     * Function to get HaulageAddress
     *
     * @param bkHarmHaulageAddress
     * @return
     */
    private static PIBCHaulagePointType getHaulageAddress(PartyType bkHarmHaulageAddress) {


        log.debug("[Method Entry][CBookingCustomerProcessor:getHaulageAddress]");
        PIBCHaulagePointType keBCHaulagePointType = null;
        PIBCHaulagePartyType keBCHaulagePartyType = null;
        if (null != bkHarmHaulageAddress.getRole()) {
            PIBCHaulagePartyTypeValues keBCHaulagePartyTypeValues = getHaulageAddressRole(bkHarmHaulageAddress);
            if (null != keBCHaulagePartyTypeValues) { //populate other details only if address role is populated
                keBCHaulagePartyType = getObject(PIBCHaulagePartyType.class, keBCHaulagePartyType);
                keBCHaulagePartyType.setRole(keBCHaulagePartyTypeValues);
                PIPartyIdentifierType kePartyIdentifierType = getHaulageAddressPartyIdentifier(bkHarmHaulageAddress);
                if (null != kePartyIdentifierType) {
                    keBCHaulagePartyType.setPartyIdentifier(kePartyIdentifierType);
                }
                populateHaulageAddressDUNSNumberAndPassThroughCode(
                        keBCHaulagePartyType, bkHarmHaulageAddress);
                populateHaulageAddressAddress(keBCHaulagePartyType,
                        bkHarmHaulageAddress);

                populateHaulageAddressPartyName(keBCHaulagePartyType,
                        bkHarmHaulageAddress);
                keBCHaulagePointType = getObject(PIBCHaulagePointType.class, keBCHaulagePointType);
                keBCHaulagePointType.setHaulageAddress(keBCHaulagePartyType);

            }
        }
        log.debug("[Method Exit][CBookingCustomerProcessor:populateHaulageAddress]");
        return keBCHaulagePointType;

    }

    /**
     * Function to get HaulageAddress Role
     *
     * @param bkHarmHaulageAddress
     */
    private static PIBCHaulagePartyTypeValues getHaulageAddressRole(PartyType bkHarmHaulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulageAddressRole]");
        PIBCHaulagePartyTypeValues keBCHaulagePartyTypeValues = null;
        if (!CBKFeedUtil.isEmpty(bkHarmHaulageAddress.getRole())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_SHIP_FROM_DOOR
                    .equals(bkHarmHaulageAddress.getRole())) {
                keBCHaulagePartyTypeValues = PIBCHaulagePartyTypeValues.SHIP_FROM_DOOR;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_SHIP_TO_DOOR
                    .equals(bkHarmHaulageAddress.getRole())) {
                keBCHaulagePartyTypeValues = PIBCHaulagePartyTypeValues.SHIP_TO_DOOR;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_INTERMEDIATE_STOP_OFF
                    .equals(bkHarmHaulageAddress.getRole())) {
                keBCHaulagePartyTypeValues = PIBCHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_FULL_DROP_OFF
                    .equals(bkHarmHaulageAddress.getRole())) {
                keBCHaulagePartyTypeValues = PIBCHaulagePartyTypeValues.FULL_DROP_OFF;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_PICK_UP
                    .equals(bkHarmHaulageAddress.getRole())) {
                keBCHaulagePartyTypeValues = PIBCHaulagePartyTypeValues.EMPTY_PICK_UP;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateHaulageAddressRole]");
        return keBCHaulagePartyTypeValues;
    }

    /**
     * Function to get HaulageAddress PartyIdentifier
     *
     * @param bkHarmHaulageAddress
     */
    private static PIPartyIdentifierType getHaulageAddressPartyIdentifier(PartyType bkHarmHaulageAddress) {
        log.debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulageAddressPartyIdentifier]");
        PIPartyIdentifierType kePartyIdentifierType = null;
        if (null != bkHarmHaulageAddress.getPartyIdentifier() && !bkHarmHaulageAddress.getPartyIdentifier().isEmpty()) {
            List<StringAttributeTypeType> bkHarmPartyIdentifierList = bkHarmHaulageAddress.getPartyIdentifier();
            for (StringAttributeTypeType bkHarmPartyIdentifier : bkHarmPartyIdentifierList) {
                String partyIdentifierType = bkHarmPartyIdentifier.getType();
                String partyIdentifierValue = bkHarmPartyIdentifier.getValue();
                if (!CBKFeedUtil.isEmpty(partyIdentifierType) && !CBKFeedUtil.isEmpty(partyIdentifierValue)) {
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID.equals(partyIdentifierType)) {
                        kePartyIdentifierType = new PIPartyIdentifierType();
                        kePartyIdentifierType.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                        kePartyIdentifierType.setValue(partyIdentifierValue);
                    }
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateHaulageAddressPartyIdentifier]");
        return kePartyIdentifierType;

    }

    /**
     * Function to populate HaulageAddress PartyName
     *
     * @param keBCHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private static void populateHaulageAddressPartyName(
            PIBCHaulagePartyType keBCHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulageAddressPartyName]");

        if (null != bkHarmHaulageAddress.getPartyName()
                && !bkHarmHaulageAddress.getPartyName().isEmpty()) {

            List<String> bkHarmHaulagePartyNameList = bkHarmHaulageAddress
                    .getPartyName();
            for (String bkHarmHaulagePartyName : bkHarmHaulagePartyNameList) {
                keBCHaulagePartyType.getPartyName().add(
                        bkHarmHaulagePartyName);
            }

        }

        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateHaulageAddressPartyName]");
    }

    /**
     * Function to populate HaulageAddress DUNSNumber And PassThroughCode
     *
     * @param keBCHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private static void populateHaulageAddressDUNSNumberAndPassThroughCode(
            PIBCHaulagePartyType keBCHaulagePartyType,
            PartyType bkHarmHaulageAddress) {
        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulageAddressDUNSNumberAndPassThroughCode]");

        if (null != bkHarmHaulageAddress.getPartyIdentifier()
                && !bkHarmHaulageAddress.getPartyIdentifier().isEmpty()
                && null != bkHarmHaulageAddress.getPartyIdentifier().get(0)
                && null != bkHarmHaulageAddress.getPartyIdentifier().get(0)
                .getValue()) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_DUNS_NUMBER
                    .equals(bkHarmHaulageAddress.getPartyIdentifier().get(0)
                            .getType())) {
                keBCHaulagePartyType.setDUNSNumber(bkHarmHaulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE
                    .equals(bkHarmHaulageAddress.getPartyIdentifier().get(0)
                            .getType())) {
                keBCHaulagePartyType.setPassThroughCode(bkHarmHaulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateHaulageAddressDUNSNumberAndPassThroughCode]");
    }

    /**
     * Function to populate HaulageAddress Address Element
     *
     * @param keBCHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private static void populateHaulageAddressAddress(
            PIBCHaulagePartyType keBCHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log
                .debug("[Method Entry][CBookingCarrierEquipmentBuilder:populateHaulageAddress]");

        if (null != bkHarmHaulageAddress.getAddress()) {
            PIAddressType keAddressType = null;
            UnstructuredAddressType bkHarmUnstructuredAddressType = null;
            if (null != bkHarmHaulageAddress.getAddress().getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = bkHarmHaulageAddress.getAddress()
                        .getUnstructuredAddress();
            }
            if (null != bkHarmHaulageAddress.getAddress()
                    .getStructuredAddress()) {
                StructuredAddressType bkHarmStructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getStructuredAddress();
                PISIStructuredAddressType keSIStructuredAddressType = CBookingCarrierHelper.getStructuredAddress(bkHarmStructuredAddressType, bkHarmUnstructuredAddressType);
                if (null != keSIStructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType.setStructuredAddress(keSIStructuredAddressType);
                }
            }
            if (null != bkHarmHaulageAddress.getAddress()
                    .getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getUnstructuredAddress();
                PISIUnstructuredAddressType keSIUnstructuredAddressType = CBookingCarrierHelper.getUnstructuredAddress(bkHarmUnstructuredAddressType);
                if (null != keSIUnstructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType
                            .setUnstructuredAddress(keSIUnstructuredAddressType);
                }
            }
            if (null != keAddressType) {
                keBCHaulagePartyType.setAddress(keAddressType);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierEquipmentBuilder:populateHaulageAddress]");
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
