package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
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
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.StowageValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKControlledAtmosphereType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKReeferPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKSpecialServicesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipHaulageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType.EquipmentReferences;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePointType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIOutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Class to populate equipment details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCustomerEquipmentBuilder extends
        CBKCustomerEquipmentBuilder {


    /**
     * Function to populate Equipments
     *
     * @param piBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateEquipments(PIBRDetailsType piBRDetailsType,
                                      DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipments]");
        if (null != bkHarmDetailsType.getEquipments()) {
            EquipmentsType bkHarmEquipmentsType = bkHarmDetailsType
                    .getEquipments();
            if (null != bkHarmEquipmentsType.getEquipment()
                    && !bkHarmEquipmentsType.getEquipment().isEmpty()) {
                List<EquipmentType> bkHarmEquipmentTypeList = bkHarmEquipmentsType
                        .getEquipment();
                PIBREquipmentsType piBREquipmentsType = getEquipment(bkHarmEquipmentTypeList);
                if (null != piBREquipmentsType) {
                    piBRDetailsType.setEquipments(piBREquipmentsType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipments]");
    }

    /**
     * Function to populate Equipment
     */
    @Override
    protected PIBREquipmentsType getEquipment(
            List<EquipmentType> bkHarmEquipmentTypeList) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipment]");
        PIBREquipmentsType piBREquipmentsType = null;
        for (EquipmentType bkHarmEquipmentType : bkHarmEquipmentTypeList) {
            if (null != bkHarmEquipmentType.getEquipmentCount()) {
                PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
                populateEquipmentCount(piBREquipmentType, bkHarmEquipmentType);
                populateEquipmentIdentifier(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentSizeType(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentSupplier(piBREquipmentType,
                        bkHarmEquipmentType);
                populateServiceType(piBREquipmentType, bkHarmEquipmentType);
                populateEquipmentComments(piBREquipmentType,
                        bkHarmEquipmentType);
                populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);
                populateEquipmentHaulage(piBREquipmentType, bkHarmEquipmentType);
                populateFullIndicator(piBREquipmentType, bkHarmEquipmentType);
                populateEquipmentNetWeight(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentNetVolume(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentReferences(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentOutOfGaugeDetails(piBREquipmentType,
                        bkHarmEquipmentType);
                populateSpecialServices(piBREquipmentType, bkHarmEquipmentType);
                if (null == piBREquipmentsType) {
                    piBREquipmentsType = new PIBREquipmentsType();
                }
                piBREquipmentsType.getEquipment().add(piBREquipmentType);
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipment]");
        return piBREquipmentsType;
    }

    /**
     * Function to populate EquipmentNetWeight
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */
    protected void populateEquipmentNetWeight(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentNetWeight]");

        MeasurementType bkHarmEquipmentNetWeight = bkHarmEquipmentType
                .getEquipmentNetWeight();
        if (null != bkHarmEquipmentNetWeight) {
            String weightUOM = bkHarmEquipmentNetWeight.getUOM();
            String weightValue = bkHarmEquipmentNetWeight.getValue();
            if (!CBKFeedUtil.isEmpty(weightUOM)
                    && !CBKFeedUtil.isEmpty(weightValue)) {
                PIWeightType piWeightType = new PIWeightType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM
                        .equals(weightUOM)) {
                    piWeightType.setUOM(WeightUOMTypeValues.KGM);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_LBS
                        .equals(weightUOM)) {
                    piWeightType.setUOM(WeightUOMTypeValues.LBR);
                }
                if (null != piWeightType.getUOM()) {
                    try {
                        piWeightType.setValue(new BigDecimal(weightValue));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerEquipmentBuilder:populateEquipmentNetWeight "
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBREquipmentType.setEquipmentNetWeight(piWeightType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentNetWeight]");
    }

    /**
     * Function to populate EquipmentNetVolume
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */
    protected void populateEquipmentNetVolume(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentNetVolume]");
        MeasurementType bkHarmNetVolume = bkHarmEquipmentType
                .getEquipmentNetVolume();
        if (null != bkHarmNetVolume) {
            String volumeUOM = bkHarmNetVolume.getUOM();
            String volumeValue = bkHarmNetVolume.getValue();
            if (!CBKFeedUtil.isEmpty(volumeUOM)
                    && !CBKFeedUtil.isEmpty(volumeValue)) {
                PIVolumeType piVolumeType = new PIVolumeType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CFT
                        .equals(volumeUOM)) {
                    piVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CBM
                        .equals(volumeUOM)) {
                    piVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
                }
                if (null != piVolumeType.getUOM()) {
                    try {
                        piVolumeType.setValue(new BigDecimal(volumeValue));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerEquipmentBuilder:populateEquipmentNetVolume "
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBREquipmentType.setEquipmentNetVolume(piVolumeType);
                }
            }
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentNetVolume]");
    }

    /**
     * Function to populate FullIndicator
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */
    private void populateFullIndicator(PIBREquipmentType piBREquipmentType,
                                       EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateFullIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType.getFullIndicator())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmEquipmentType.getFullIndicator())) {
                piBREquipmentType.setFullIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmEquipmentType.getFullIndicator())) {
                piBREquipmentType.setFullIndicator(IndicatorTypeValues.FALSE);
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateFullIndicator]");
    }

    /**
     * Function to populate EquipmentReferences
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */
    private void populateEquipmentReferences(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentReferences]");
        if (null != bkHarmEquipmentType.getEquipmentReferences()) {
            ReferencesType bkHarmReferencesType = bkHarmEquipmentType
                    .getEquipmentReferences();
            if (null != bkHarmReferencesType.getReference()
                    && !bkHarmReferencesType.getReference().isEmpty()) {
                PIBREquipmentType.EquipmentReferences equipmentReferences = getEquipmentReference(bkHarmReferencesType
                        .getReference());
                if (null != equipmentReferences) {
                    piBREquipmentType
                            .setEquipmentReferences(equipmentReferences);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentReferences]");
    }

    private EquipmentReferences getEquipmentReference(
            List<ReferenceType> reference) {
        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentReference]");
        PIBREquipReferenceType piBREquipReferenceType = null;
        PIBREquipmentType.EquipmentReferences equipmentReferences = null;
        for (ReferenceType bkHarmReference : reference) {
            piBREquipReferenceType = new PIBREquipReferenceType();
            if (!CBKFeedUtil.isEmpty(bkHarmReference.getType())
                    && !CBKFeedUtil.isEmpty(bkHarmReference.getValue())) {
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER
                        .equals(bkHarmReference.getType())) {
                    piBREquipReferenceType
                            .setType(PIBREquipReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER
                        .equals(bkHarmReference.getType())) {
                    piBREquipReferenceType
                            .setType(PIBREquipReferenceTypeValues.PURCHASE_ORDER_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER
                        .equals(bkHarmReference.getType())) {
                    piBREquipReferenceType
                            .setType(PIBREquipReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER
                        .equals(bkHarmReference.getType())) {
                    piBREquipReferenceType
                            .setType(PIBREquipReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCE_CUSTOMER_LOAD_REFERENCE
                        .equals(bkHarmReference.getType())) {
                    piBREquipReferenceType
                            .setType(PIBREquipReferenceTypeValues.CUSTOMER_LOAD_REFERENCE);
                } else { // other references in harm payload are not required in
                    // partner payload
                    continue;
                }
                piBREquipReferenceType.setValue(bkHarmReference.getValue());
                if (null == equipmentReferences) {
                    equipmentReferences = new PIBREquipmentType.EquipmentReferences();
                }
                equipmentReferences.getReference().add(piBREquipReferenceType);
            }
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentReference]");
        return equipmentReferences;
    }

    /**
     * Function to populate ReeferDetails
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */
    @Override
    protected void populateReeferDetails(PIBREquipmentType piBREquipmentType,
                                         EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateReeferDetails]");
        super.populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);

        if (null != bkHarmEquipmentType.getReeferDetails()) {
            ReeferDetailsType bkHarmReeferDetails = bkHarmEquipmentType
                    .getReeferDetails();
            PIBREquipReeferDetailsType piBREquipReeferDetailsType = piBREquipmentType
                    .getReeferDetails();

            IndicatorTypeValues inactiveReeferIndicator = getInactiveReeferIndicator(bkHarmReeferDetails);
            if (null != inactiveReeferIndicator) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType
                        .setInactiveReeferIndicator(inactiveReeferIndicator);
            }
            VentSettingValues ventSettingValues = getVentSetting(bkHarmReeferDetails);
            if (null != ventSettingValues) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType.setVentSetting(ventSettingValues);
            }
            IndicatorTypeValues humidificationRequested = getHumidificationRequested(bkHarmReeferDetails);
            if (null != humidificationRequested) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType
                        .setHumidificationRequested(humidificationRequested);
            }
            PIHumidityType piHumidityType = getPercentHumidity(bkHarmReeferDetails);
            if (null != piHumidityType) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType.setPercentHumidity(piHumidityType);
            }
            IndicatorTypeValues gensetRequested = getGensetRequested(bkHarmReeferDetails);
            if (null != gensetRequested) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType.setGensetRequested(gensetRequested);
            }
            IndicatorTypeValues controlledAtmosphereRequested = getControlledAtmosphereRequested(bkHarmReeferDetails);
            if (null != controlledAtmosphereRequested) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType
                        .setControlledAtmosphereRequested(controlledAtmosphereRequested);
            }
            List<PIBKControlledAtmosphereType> piBKControlledAtmosphereTypeList = getControlledAtmosphereSettings(bkHarmReeferDetails);
            if (null != piBKControlledAtmosphereTypeList) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType.getControlledAtmosphereSettings()
                        .addAll(piBKControlledAtmosphereTypeList);
            }
            IndicatorTypeValues superFreezerRequested = getSuperFreezerRequested(bkHarmReeferDetails);
            if (null != superFreezerRequested) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType
                        .setSuperFreezerRequested(superFreezerRequested);
            }
            IndicatorTypeValues intransitColdSterilizationRequested = getIntransitColdSterilizationRequested(bkHarmReeferDetails);
            if (null != intransitColdSterilizationRequested) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType
                        .setIntransitColdSterilizationRequested(intransitColdSterilizationRequested);
            }
            String USDProbesCount = getUSDProbesCount(bkHarmReeferDetails);
            if (null != USDProbesCount) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType.setUSDProbesCount(USDProbesCount);
            }
            String reeferProbesCount = getReeferProbesCount(bkHarmReeferDetails);
            if (null != reeferProbesCount) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType
                        .setReeferProbesCount(reeferProbesCount);
            }
            String temperatureVariance = getTemperatureVariance(bkHarmReeferDetails);
            if (null != temperatureVariance) {
                piBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        piBREquipReeferDetailsType);
                piBREquipReeferDetailsType
                        .setTemperatureVariance(temperatureVariance);
            }
            if (null != piBREquipReeferDetailsType) {
                piBREquipmentType.setReeferDetails(piBREquipReeferDetailsType);
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferDetails]");

    }

    /**
     * Function to get InactiveReeferIndicator
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private IndicatorTypeValues getInactiveReeferIndicator(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getInactiveReeferIndicator]");
        IndicatorTypeValues inactiveReeferIndicator = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getInactiveReeferIndicator())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getInactiveReeferIndicator())) {
                inactiveReeferIndicator = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmReeferDetails.getInactiveReeferIndicator())) {
                inactiveReeferIndicator = IndicatorTypeValues.FALSE;
            }
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getInactiveReeferIndicator]");
        return inactiveReeferIndicator;

    }

    /**
     * Function to get VentSetting
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private VentSettingValues getVentSetting(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateVentSetting]");
        VentSettingValues ventSettingValues = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getVentSetting())) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_VENT_SETTING_OPEN
                    .equals(bkHarmReeferDetails.getVentSetting())) {
                ventSettingValues = VentSettingValues.OPEN;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_VENT_SETTING_CLOSED
                    .equals(bkHarmReeferDetails.getVentSetting())) {
                ventSettingValues = VentSettingValues.CLOSED;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateVentSetting]");
        return ventSettingValues;
    }

    /**
     * Function to get HumidificationRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */

    private IndicatorTypeValues getHumidificationRequested(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getHumidificationRequested]");
        IndicatorTypeValues humidificationRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getHumidificationRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getHumidificationRequested())) {
                humidificationRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getHumidificationRequested]");
        return humidificationRequested;
    }

    /**
     * Function to populate PercentHumidity
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private PIHumidityType getPercentHumidity(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getercentHumidity]");
        PIHumidityType piHumidityType = null;
        if (null != bkHarmReeferDetails.getPercentHumidity()) {
            if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getPercentHumidity()
                    .getUOM())
                    && !CBKFeedUtil.isEmpty(bkHarmReeferDetails
                    .getPercentHumidity().getValue())) {
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_PERCENT_HUMIDITY_PERCENT_OF_MOISTURE_IN_AIR
                        .equals(bkHarmReeferDetails.getPercentHumidity()
                                .getUOM())) {
                    piHumidityType = new PIHumidityType();
                    try {
                        piHumidityType.setValue(new BigDecimal(
                                bkHarmReeferDetails.getPercentHumidity()
                                        .getValue()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerEquipmentBuilder:getPercentHumidity "
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piHumidityType
                            .setUOM(PIHumidityUOMTypeValues.PERCENT_OF_MOISTURE_IN_AIR);
                } else {
                    return null;
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getPercentHumidity]");
        return piHumidityType;
    }

    /**
     * Function to get GensetRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */

    private IndicatorTypeValues getGensetRequested(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getGensetRequested]");
        IndicatorTypeValues gensetRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getGensetRequested())) {

            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getGensetRequested())) {
                gensetRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getGensetRequested]");
        return gensetRequested;
    }

    /**
     * Function to getControlledAtmosphereRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private IndicatorTypeValues getControlledAtmosphereRequested(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getControlledAtmosphereRequested]");
        IndicatorTypeValues controlledAtmosphereRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getControlledAtmosphereRequested())) {

            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmReeferDetails
                            .getControlledAtmosphereRequested())) {
                controlledAtmosphereRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getControlledAtmosphereRequested]");
        return controlledAtmosphereRequested;
    }

    /**
     * Function to getControlledAtmosphereSettings
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private List<PIBKControlledAtmosphereType> getControlledAtmosphereSettings(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getControlledAtmosphereSettings]");
        List<PIBKControlledAtmosphereType> piBKControlledAtmosphereTypeList = null;
        if (null != bkHarmReeferDetails.getControlledAtmosphereSettings()
                && !bkHarmReeferDetails.getControlledAtmosphereSettings()
                .isEmpty()) {
            List<ControlledAtmosphereSettingsType> bkHarmControlledAtmosphereSettingsList = bkHarmReeferDetails
                    .getControlledAtmosphereSettings();

            for (ControlledAtmosphereSettingsType bkHarmControlledAtmosphereSettings : bkHarmControlledAtmosphereSettingsList) {
                PIBKControlledAtmosphereType piBKControlledAtmosphereType = new PIBKControlledAtmosphereType();
                if (!CBKFeedUtil.isEmpty(bkHarmControlledAtmosphereSettings
                        .getGas())
                        && !CBKFeedUtil
                        .isEmpty(bkHarmControlledAtmosphereSettings
                                .getValue())
                        && !CBKFeedUtil
                        .isEmpty(bkHarmControlledAtmosphereSettings
                                .getUOM())) {
                    if (null == piBKControlledAtmosphereTypeList) {
                        piBKControlledAtmosphereTypeList = new ArrayList<PIBKControlledAtmosphereType>();
                    }

                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_NITROGEN
                            .equals(bkHarmControlledAtmosphereSettings.getGas())) {
                        piBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.NITROGEN);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_OXYGEN
                            .equals(bkHarmControlledAtmosphereSettings.getGas())) {
                        piBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.OXYGEN);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_CARBON_DIOXIDE
                            .equals(bkHarmControlledAtmosphereSettings.getGas())) {
                        piBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.CARBON_DIOXIDE);
                    } else {
                        continue;
                    }
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_PERCENT
                            .equals(bkHarmControlledAtmosphereSettings.getUOM())) {
                        piBKControlledAtmosphereType
                                .setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
                    } else {
                        continue;
                    }
                    if (null != piBKControlledAtmosphereType.getGas()
                            && null != piBKControlledAtmosphereType.getUOM()) {
                        try {
                            piBKControlledAtmosphereType
                                    .setValue(new BigDecimal(
                                            bkHarmControlledAtmosphereSettings
                                                    .getValue()));
                        } catch (Exception ex) {
                            log.error("Exception caught inside CBookingCustomerEquipmentBuilder:getControlledAtmosphereSettings "
                                    + CIntegratorUtil.getStackTrace(ex));
                        }
                        piBKControlledAtmosphereTypeList
                                .add(piBKControlledAtmosphereType);
                    }
                }
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getControlledAtmosphereSettings]");
        return piBKControlledAtmosphereTypeList;
    }

    /**
     * Function to get SuperFreezerRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private IndicatorTypeValues getSuperFreezerRequested(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSuperFreezerRequested]");
        IndicatorTypeValues superFreezerRequested = null;
        if (!CBKFeedUtil
                .isEmpty(bkHarmReeferDetails.getSuperFreezerRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmReeferDetails.getSuperFreezerRequested())) {
                superFreezerRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSuperFreezerRequested]");
        return superFreezerRequested;
    }

    /**
     * Function to get IntransitColdSterilizationRequested
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private IndicatorTypeValues getIntransitColdSterilizationRequested(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getIntransitColdSterilizationRequested]");
        IndicatorTypeValues intransitColdSterilizationRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails
                .getIntransitColdSterilizationRequested())) {

            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmReeferDetails
                            .getIntransitColdSterilizationRequested())) {
                intransitColdSterilizationRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getIntransitColdSterilizationRequested]");
        return intransitColdSterilizationRequested;
    }

    /**
     * Function to get USDProbesCount
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private String getUSDProbesCount(ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getUSDProbesCount]");
        String USDProbesCount = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getUSDProbesCount())) {
            USDProbesCount = bkHarmReeferDetails.getUSDProbesCount();
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getUSDProbesCount]");
        return USDProbesCount;
    }

    /**
     * Function to get ReeferProbesCount
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private String getReeferProbesCount(ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getReeferProbesCount]");
        String reeferProbesCount = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getReeferProbesCount())) {
            reeferProbesCount = bkHarmReeferDetails.getReeferProbesCount();
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getReeferProbesCount]");
        return reeferProbesCount;
    }

    /**
     * Function to get TemperatureVariance
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private String getTemperatureVariance(ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getTemperatureVariance]");
        String temperatureVariance = null;
        if (!CBKFeedUtil.isEmpty(bkHarmReeferDetails.getTemperatureVariance())) {
            temperatureVariance = bkHarmReeferDetails.getTemperatureVariance();
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getTemperatureVariance]");
        return temperatureVariance;
    }

    /**
     * Function to populate ReeferParty
     */
    @Override
    protected void populateReeferParty(
            PIBRReeferPartiesType piBRReeferPartiesType,
            PartyType haulageAddress) {
        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateReeferParty]");


        PIBRReeferPartyType piBRReeferPartyType = new PIBRReeferPartyType();

        populateReeferPartyDUNSNumberAndPassThroughCode(
                piBRReeferPartyType, haulageAddress);
        populateReeferPartyRole(piBRReeferPartyType, haulageAddress);
        populateReeferPartyPartyIdentifier(piBRReeferPartyType,
                haulageAddress);
        populateReeferPartyPartyName(piBRReeferPartyType, haulageAddress);
        populateReeferPartyAddress(piBRReeferPartyType, haulageAddress);
        populateReeferPartyContacts(piBRReeferPartyType, haulageAddress);
        piBRReeferPartiesType.setParty(piBRReeferPartyType);


        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferParty]");

    }

    /**
     * Function to populate ReeferPartyRole
     */
    private void populateReeferPartyRole(
            PIBRReeferPartyType piBRReeferPartyType, PartyType haulageAddress) {

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferPartyRole]");
        String reeferPartyRole = haulageAddress.getRole();
        if (!CBKFeedUtil.isEmpty(reeferPartyRole)) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REEFER_SUBCONTRACTOR
                    .equals(reeferPartyRole)) {
                piBRReeferPartyType
                        .setRole(PIBKReeferPartyTypeValues.REEFER_SUBCONTRACTOR);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferPartyRole]");
    }

    /**
     * Function to populate ReeferParty PartyIdentifier
     */
    private void populateReeferPartyPartyIdentifier(
            PIBRReeferPartyType piBRReeferPartyType, PartyType haulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateReeferPartyPartyIdentifier]");
        if (null != haulageAddress.getPartyIdentifier()
                && haulageAddress.getPartyIdentifier().size() > 0) {
            PIPartyIdentifierType KePartyIdentifierType = new PIPartyIdentifierType();
            for (StringAttributeTypeType bkHarmReeferPartyIdentifier : haulageAddress.getPartyIdentifier()) {
                String identifierType = bkHarmReeferPartyIdentifier.getType();
                String identifierValue = bkHarmReeferPartyIdentifier.getValue();

                if (!CBKFeedUtil.isEmpty(identifierType)
                        && !CBKFeedUtil.isEmpty(identifierValue)) {
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID
                            .equals(identifierType)) {
                        KePartyIdentifierType
                                .setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                    }

                }
                if (null != KePartyIdentifierType && null != KePartyIdentifierType.getType()) {
                    KePartyIdentifierType.setValue(identifierValue);
                    piBRReeferPartyType.setPartyIdentifier(KePartyIdentifierType);
                }

            }

        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferPartyPartyIdentifier]");
    }

    /**
     * Function to populate ReeferParty PartyName
     */
    private void populateReeferPartyPartyName(
            PIBRReeferPartyType piBRReeferPartyType, PartyType haulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateReeferPartyPartyName]");
        if (null != haulageAddress.getPartyName() && haulageAddress.getPartyName().size() > 0) {
            for (String reeferPartyName : haulageAddress.getPartyName()) {
                piBRReeferPartyType.getPartyName().add(reeferPartyName);
            }
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferPartyPartyName]");
    }

    /**
     * Function to populate ReeferPartyAddress
     */
    private void populateReeferPartyAddress(
            PIBRReeferPartyType piBRReeferPartyType, PartyType haulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateReeferPartyAddress]");
        if (null != haulageAddress.getAddress()) {
            CBKCustomerHelper cBKCustomerHelper = new CBKCustomerHelper();
            PIAddressType piAddressType = null;
            UnstructuredAddressType bkHarmUnstructuredAddressType = null;
            if (null != haulageAddress.getAddress().getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = haulageAddress.getAddress()
                        .getUnstructuredAddress();
            }
            if (null != haulageAddress.getAddress().getStructuredAddress()) {
                StructuredAddressType bkHarmStructuredAddressType = haulageAddress
                        .getAddress().getStructuredAddress();
                PISIStructuredAddressType piSIStructuredAddressType = cBKCustomerHelper
                        .getStructuredAddress(bkHarmStructuredAddressType,
                                bkHarmUnstructuredAddressType);
                if (null != piSIStructuredAddressType) {
                    piAddressType = getObject(PIAddressType.class,
                            piAddressType);
                    piAddressType
                            .setStructuredAddress(piSIStructuredAddressType);
                }
            }
            if (null != bkHarmUnstructuredAddressType) {
                bkHarmUnstructuredAddressType = haulageAddress.getAddress()
                        .getUnstructuredAddress();
                PISIUnstructuredAddressType piSIUnstructuredAddressType = cBKCustomerHelper
                        .getUnstructuredAddress(bkHarmUnstructuredAddressType);
                if (null != piSIUnstructuredAddressType) {
                    piAddressType = getObject(PIAddressType.class,
                            piAddressType);
                    piAddressType
                            .setUnstructuredAddress(piSIUnstructuredAddressType);
                }
            }
            if (null != piAddressType) {
                piBRReeferPartyType.setAddress(piAddressType);
            }

        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferPartyAddress]");

    }

    /**
     * Function to populate ReeferPartyContacts
     */
    private void populateReeferPartyContacts(
            PIBRReeferPartyType piBRReeferPartyType, PartyType haulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateReeferPartyContacts]");

        ContactsType reeferPartyContact = haulageAddress.getContacts();
        if (null != reeferPartyContact) {
            PIEquipmentContactType piEquipmentContactType = getEquipmentContact(reeferPartyContact);
            if (null != piEquipmentContactType) {
                PIEquipmentContactsType piEquipmentContactsType = new PIEquipmentContactsType();
                piEquipmentContactsType.setContact(piEquipmentContactType);
                piBRReeferPartyType.setContacts(piEquipmentContactsType);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateReeferPartyContacts]");

    }

    /**
     * Function to populate SpecialServices
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */

    private void populateSpecialServices(PIBREquipmentType piBREquipmentType,
                                         EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateSpecialServices]");

        if (null != bkHarmEquipmentType.getSpecialServices()) {

            SpecialServicesType bkHarmSpecialServicesType = bkHarmEquipmentType
                    .getSpecialServices();
            PIBKSpecialServicesType piBKSpecialServicesType = null;
            StowageValues stowageValues = getSpecialServicesStowage(bkHarmSpecialServicesType);
            if (null != stowageValues) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType.setStowage(stowageValues);
            }
            IndicatorTypeValues foodGradeEquipmentRequested = getSpecialServicesFoodGradeEquipmentRequested(bkHarmSpecialServicesType);
            if (null != foodGradeEquipmentRequested) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType
                        .setFoodGradeEquipmentRequested(foodGradeEquipmentRequested);
            }
            IndicatorTypeValues fumigationRequested = getSpecialServicesFumigationRequested(bkHarmSpecialServicesType);
            if (null != fumigationRequested) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType
                        .setFumigationRequested(fumigationRequested);
            }
            IndicatorTypeValues garmentOnHangersRequested = getSpecialServicesGarmentOnHangersRequested(bkHarmSpecialServicesType);
            if (null != garmentOnHangersRequested) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType
                        .setGarmentOnHangersRequested(garmentOnHangersRequested);
            }
            IndicatorTypeValues heavyWeightTestedRequested = getSpecialServicesHeavyWeightTestedRequested(bkHarmSpecialServicesType);
            if (null != heavyWeightTestedRequested) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType
                        .setHeavyWeightTestedRequested(heavyWeightTestedRequested);
            }
            IndicatorTypeValues sweptEquipmentRequested = getSpecialServicesSweptEquipmentRequested(bkHarmSpecialServicesType);
            if (null != sweptEquipmentRequested) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType
                        .setSweptEquipmentRequested(sweptEquipmentRequested);
            }
            IndicatorTypeValues cleanEquipmentRequested = getSpecialServicesCleanEquipmentRequested(bkHarmSpecialServicesType);
            if (null != cleanEquipmentRequested) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType
                        .setCleanEquipmentRequested(cleanEquipmentRequested);
            }
            IndicatorTypeValues equipmentSubstituted = getSpecialServicesEquipmentSubstituted(bkHarmSpecialServicesType);
            if (null != equipmentSubstituted) {
                piBKSpecialServicesType = getObject(
                        PIBKSpecialServicesType.class, piBKSpecialServicesType);
                piBKSpecialServicesType
                        .setEquipmentSubstituted(equipmentSubstituted);
            }
            if (null != piBKSpecialServicesType) {
                piBREquipmentType.setSpecialServices(piBKSpecialServicesType);
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateSpecialServices]");

    }

    /**
     * Function to get SpecialServices Stowage
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private StowageValues getSpecialServicesStowage(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesStowage]");
        StowageValues stowageValues = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType.getStowage())) {

            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_ABOVE_DECK
                    .equals(bkHarmSpecialServicesType.getStowage())) {
                stowageValues = StowageValues.ABOVE_DECK;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_BELOW_DECK
                    .equals(bkHarmSpecialServicesType.getStowage())) {
                stowageValues = StowageValues.BELOW_DECK;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesStowage]");
        return stowageValues;
    }

    /**
     * Function to get SpecialServices FoodGradeEquipmentRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private IndicatorTypeValues getSpecialServicesFoodGradeEquipmentRequested(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesFoodGradeEquipmentRequested]");
        IndicatorTypeValues foodGradeEquipmentRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getFoodGradeEquipmentRequested())) {

            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getFoodGradeEquipmentRequested())) {
                foodGradeEquipmentRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getFoodGradeEquipmentRequested())) {
                foodGradeEquipmentRequested = IndicatorTypeValues.FALSE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesFoodGradeEquipmentRequested]");
        return foodGradeEquipmentRequested;
    }

    /**
     * Function to get SpecialServices FumigationRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private IndicatorTypeValues getSpecialServicesFumigationRequested(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesFumigationRequested]");
        IndicatorTypeValues fumigationRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getFumigationRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType.getFumigationRequested())) {
                fumigationRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType.getFumigationRequested())) {
                fumigationRequested = IndicatorTypeValues.FALSE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesFumigationRequested]");
        return fumigationRequested;
    }

    /**
     * Function to get SpecialServices GarmentOnHangersRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private IndicatorTypeValues getSpecialServicesGarmentOnHangersRequested(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesGarmentOnHangersRequested]");
        IndicatorTypeValues garmentOnHangersRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getGarmentOnHangersRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getGarmentOnHangersRequested())) {
                garmentOnHangersRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getGarmentOnHangersRequested())) {
                garmentOnHangersRequested = IndicatorTypeValues.FALSE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesGarmentOnHangersRequested]");
        return garmentOnHangersRequested;
    }

    /**
     * Function to get SpecialServices HeavyWeightTestedRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private IndicatorTypeValues getSpecialServicesHeavyWeightTestedRequested(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesHeavyWeightTestedRequested]");
        IndicatorTypeValues heavyWeightTestedRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getHeavyWeightTestedRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getHeavyWeightTestedRequested())) {
                heavyWeightTestedRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getHeavyWeightTestedRequested())) {
                heavyWeightTestedRequested = IndicatorTypeValues.FALSE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesHeavyWeightTestedRequested]");
        return heavyWeightTestedRequested;
    }

    /**
     * Function to get SpecialServices SweptEquipmentRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private IndicatorTypeValues getSpecialServicesSweptEquipmentRequested(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesSweptEquipmentRequested]");
        IndicatorTypeValues sweptEquipmentRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getSweptEquipmentRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getSweptEquipmentRequested())) {
                sweptEquipmentRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getSweptEquipmentRequested())) {
                sweptEquipmentRequested = IndicatorTypeValues.FALSE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesSweptEquipmentRequested]");
        return sweptEquipmentRequested;
    }

    /**
     * Function to get SpecialServices CleanEquipmentRequested
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private IndicatorTypeValues getSpecialServicesCleanEquipmentRequested(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesCleanEquipmentRequested]");
        IndicatorTypeValues cleanEquipmentRequested = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getCleanEquipmentRequested())) {

            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType
                            .getCleanEquipmentRequested())) {
                cleanEquipmentRequested = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType
                            .getCleanEquipmentRequested())) {
                cleanEquipmentRequested = IndicatorTypeValues.FALSE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesCleanEquipmentRequested]");
        return cleanEquipmentRequested;
    }

    /**
     * Function to get SpecialServices EquipmentSubstituted
     *
     * @param bkHarmSpecialServicesType
     * @return
     */
    private IndicatorTypeValues getSpecialServicesEquipmentSubstituted(
            SpecialServicesType bkHarmSpecialServicesType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getSpecialServicesEquipmentSubstituted]");
        IndicatorTypeValues equipmentSubstituted = null;
        if (!CBKFeedUtil.isEmpty(bkHarmSpecialServicesType
                .getEquipmentSubstituted())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHarmSpecialServicesType.getEquipmentSubstituted())) {
                equipmentSubstituted = IndicatorTypeValues.TRUE;
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHarmSpecialServicesType.getEquipmentSubstituted())) {
                equipmentSubstituted = IndicatorTypeValues.FALSE;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getSpecialServicesEquipmentSubstituted]");
        return equipmentSubstituted;
    }

    /**
     * Function to populate EquipmentOutOfGaugeDetails
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */
    private void populateEquipmentOutOfGaugeDetails(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentOutOfGaugeDetails]");
        OutOfGaugeDetailsType bkHarmOutOfGaugeDetailsType = bkHarmEquipmentType
                .getEquipmentOutOfGaugeDetails();
        if (null != bkHarmOutOfGaugeDetailsType) {
            if (null != bkHarmOutOfGaugeDetailsType.getLength()
                    || null != bkHarmOutOfGaugeDetailsType.getHeight()
                    || null != bkHarmOutOfGaugeDetailsType.getWidth()) {
                PIOutOfGaugeDetailsType piOutOfGaugeDetailsType = new PIOutOfGaugeDetailsType();
                populateOutOfGuageDetails(piOutOfGaugeDetailsType,
                        bkHarmOutOfGaugeDetailsType);

                piBREquipmentType
                        .setEquipmentOutOfGaugeDetails(piOutOfGaugeDetailsType);
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentOutOfGaugeDetails]");
    }

    /**
     * Function to populate OutOfGuageDetails
     *
     * @param piOutOfGaugeDetailsType
     * @param bkHarmOutOfGaugeDetailsType
     */
    private void populateOutOfGuageDetails(
            PIOutOfGaugeDetailsType piOutOfGaugeDetailsType,
            OutOfGaugeDetailsType bkHarmOutOfGaugeDetailsType) {
        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateOutOfGaugeDetails]");
        CBKCustomerHelper cbkCustomerHelper = new CBKCustomerHelper();
        if (null != bkHarmOutOfGaugeDetailsType.getLength()) {
            PIDimensionType piDimensionType = cbkCustomerHelper
                    .getPIDimensionType(bkHarmOutOfGaugeDetailsType.getLength());
            if (null != piDimensionType) {
                piOutOfGaugeDetailsType.setLength(piDimensionType);
            }
        }
        if (null != bkHarmOutOfGaugeDetailsType.getHeight()) {
            PIDimensionType piDimensionType = cbkCustomerHelper
                    .getPIDimensionType(bkHarmOutOfGaugeDetailsType.getHeight());
            if (null != piDimensionType) {
                piOutOfGaugeDetailsType.setHeight(piDimensionType);
            }
        }
        if (null != bkHarmOutOfGaugeDetailsType.getWidth()) {
            PIDimensionType piDimensionType = cbkCustomerHelper
                    .getPIDimensionType(bkHarmOutOfGaugeDetailsType.getWidth());
            if (null != piDimensionType) {
                piOutOfGaugeDetailsType.setWidth(piDimensionType);
            }
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateOutOfGaugeDetails]");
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
    private PIEquipmentContactType getEquipmentContact(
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
     * Function to populate EquipmentHaulage
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */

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
