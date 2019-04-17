package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CAtmosphereSettingsVO;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CLineItemReeferVO;
import com.inttra.mercury.common.schema.bkws.core.v1.CargoType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.bkws.core.v1.InnerPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.core.v1.SplitGoodsType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAirFlowType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKControlledAtmosphereType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKHazardousGoodsContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBROuterPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType.GoodsClassification;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType.GoodsReferences;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType.SplitGoodsDetails;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHazardousGoodsContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPackageTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISplitGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import com.inttra.mercury.common.util.CUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Class to populate cargo details common to Booking and SO requests
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public abstract class CBKCustomerCargoBuilder {


    protected abstract PIBRHazardousDetailsType getCargoHazardousDetails(
            PackageDetailsType bkHarmPackageDetailsType);

    /**
     * Function to populate Cargo
     *
     * @param keBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateCargo(PIBRDetailsType keBRDetailsType,
                                 DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargo]");
        if (null != bkHarmDetailsType.getCargo()) {
            CargoType bkHarmCargoType = bkHarmDetailsType.getCargo();
            if (null != bkHarmCargoType.getCargoLine()
                    && !bkHarmCargoType.getCargoLine().isEmpty()) {
                PIBRCargoType keBRCargoType = new PIBRCargoType();
                populateCargoLine(keBRCargoType, bkHarmCargoType, bookingVO);
                // QC 20196 Check if Cargoline list is empty
                if (keBRCargoType.getCargoLine() != null && !keBRCargoType.getCargoLine().isEmpty()) {
                    keBRDetailsType.setCargo(keBRCargoType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargo]");
    }

    /**
     * Function to populate CargoLine
     *
     * @param keBRCargoType
     * @param bkHarmCargoType
     */
    private void populateCargoLine(PIBRCargoType keBRCargoType,
                                   CargoType bkHarmCargoType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoLine]");

        if (null != bkHarmCargoType.getCargoLine()
                && !bkHarmCargoType.getCargoLine().isEmpty()) {
            List<CargoType.CargoLine> bkHarmCargoLineList = bkHarmCargoType
                    .getCargoLine();

            for (CargoType.CargoLine bkHarmCargoLine : bkHarmCargoLineList) {
                if (!CBKFeedUtil.isEmpty(bkHarmCargoLine.getLineNumber())) {
                    PIBRCargoType.CargoLine keBRCargoTypeCargoLine = new PIBRCargoType.CargoLine();
                    try {
                        keBRCargoTypeCargoLine.setLineNumber(Integer.parseInt(
                                bkHarmCargoLine.getLineNumber()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBKCustomerCargoBuilder:populateCargoLine" + CUtil.getStackTrace(ex));
                    }
                    populateOuterPackage(keBRCargoTypeCargoLine,
                            bkHarmCargoLine, bookingVO);
                    // QC 20196 Check outer package exists
                    if (keBRCargoTypeCargoLine.getOuterPackage() != null) {
                        keBRCargoType.getCargoLine().add(keBRCargoTypeCargoLine);
                    }
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoLine]");
    }

    /**
     * Function to populate Outer Package
     *
     * @param keBRCargoTypeCargoLine
     * @param bkHarmCargoLine
     */
    private void populateOuterPackage(
            PIBRCargoType.CargoLine keBRCargoTypeCargoLine,
            com.inttra.mercury.common.schema.bkws.core.v1.CargoType.CargoLine bkHarmCargoLine,
            CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateOuterPackage]");
        if (null != bkHarmCargoLine.getOuterPackage()) {
            if (null != bkHarmCargoLine.getOuterPackage().getPackageDetails()) {
                PIBROuterPackageType keBROuterPackageType = new PIBROuterPackageType();
                /* Populate package details */
                OuterPackageType bkHarmOuterPackageType = bkHarmCargoLine
                        .getOuterPackage();

                if (null != bkHarmOuterPackageType.getPackageDetails()) {
                    populateCargoOuterPackageDetailsType(keBROuterPackageType,
                            bkHarmOuterPackageType.getPackageDetails());
                }
                /* Populate inner package details */
                if (null != bkHarmOuterPackageType.getInnerPackage()
                        && !bkHarmOuterPackageType.getInnerPackage().isEmpty()) {
                    List<InnerPackageType> bkHarmInnerPackageTypeList = bkHarmOuterPackageType
                            .getInnerPackage();
                    for (InnerPackageType bkHarmInnerPackageType : bkHarmInnerPackageTypeList) {
                        PIBRInnerPackageType kebrInnerPackageType = new PIBRInnerPackageType();
                        populateCargoInnerPackage(kebrInnerPackageType,
                                bkHarmInnerPackageType);
                        keBROuterPackageType.getInnerPackage().add(
                                kebrInnerPackageType);
                    }
                }
                /* Populate ReeferDetails */

                if (null != bookingVO
                        && null != bookingVO.getReeferDetailsMap()) {
                    try {
                        Integer lineItemNumber = Integer.parseInt(
                                bkHarmCargoLine.getLineNumber());
                        if (null != bookingVO.getReeferDetailsMap().get(
                                lineItemNumber)) {

                            populateCargoReeferDetails(
                                    keBROuterPackageType,
                                    bookingVO.getReeferDetailsMap().get(
                                            lineItemNumber));
                        }
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBKCustomerCargoBuilder:populateOuterPackage : "
                                + CUtil.getStackTrace(ex));
                    }
                }
                // QC 20196 Check package details exist for the Outer package
                if (null != keBROuterPackageType && keBROuterPackageType.getPackageDetails() != null) {
                    keBRCargoTypeCargoLine
                            .setOuterPackage(keBROuterPackageType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateOuterPackage]");
    }

    /**
     * Function to populate Cargo ReeferDetails with values from DB
     *
     * @param keBROuterPackageType
     * @param keCLineItemReeferVO
     */
    private void populateCargoReeferDetails(
            PIBROuterPackageType keBROuterPackageType,
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoReeferDetails]");

        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getTemperature())) {

            PIBKGoodsReeferDetailsType keBKGoodsReeferDetailsType = null;
            PITemperatureType keTemperatureType = getReeferDetailsTemperature(keCLineItemReeferVO);
            if (null != keTemperatureType) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setTemperature(keTemperatureType);
            }
            VentSettingValues reeferDetailsVentSetting = getReeferDetailsVentSetting(keCLineItemReeferVO);
            if (null != reeferDetailsVentSetting) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType
                        .setVentSetting(reeferDetailsVentSetting);
            }
            PIAirFlowType keAirFlowType = getReeferDetailsAirFlow(keCLineItemReeferVO);
            if (null != keAirFlowType) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setAirFlow(keAirFlowType);
            }
            IndicatorTypeValues reeferDetailsHumidificationRequested = getReeferDetailsHumidificationRequested(keCLineItemReeferVO);
            if (null != reeferDetailsHumidificationRequested) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType
                        .setHumidificationRequested(reeferDetailsHumidificationRequested);
            }
            PIHumidityType keHumidityType = getReeferDetailsPercentHumidity(keCLineItemReeferVO);
            if (null != keHumidityType) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setPercentHumidity(keHumidityType);
            }
            IndicatorTypeValues reeferDetailsGensetRequested = getReeferDetailsGensetRequested(keCLineItemReeferVO);
            if (null != reeferDetailsGensetRequested) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType
                        .setGensetRequested(reeferDetailsGensetRequested);
            }
            IndicatorTypeValues reeferDetailsControlledAtmosphereRequested = getReeferDetailsControlledAtmosphereRequested(keCLineItemReeferVO);
            if (null != reeferDetailsControlledAtmosphereRequested) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType
                        .setControlledAtmosphereRequested(reeferDetailsControlledAtmosphereRequested);
            }
            String reeferDetailsTemperatureControlInstructions = getReeferDetailsTemperatureControlInstructions(keCLineItemReeferVO);
            if (!CBKFeedUtil
                    .isEmpty(reeferDetailsTemperatureControlInstructions)) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType
                        .setTemperatureControlInstructions(reeferDetailsTemperatureControlInstructions);
            }
            List<PIBKControlledAtmosphereType> keBKControlledAtmosphereTypeList = getReeferDetailsControlledAtmosphereSettings(keCLineItemReeferVO);
            if (null != keBKControlledAtmosphereTypeList) {
                keBKGoodsReeferDetailsType = getObject(
                        PIBKGoodsReeferDetailsType.class,
                        keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.getControlledAtmosphereSettings()
                        .addAll(keBKControlledAtmosphereTypeList);
            }
            if (null != keBKGoodsReeferDetailsType) {
                keBROuterPackageType
                        .setReeferDetails(keBKGoodsReeferDetailsType);
            }

        }

        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoReeferDetails]");
    }

    /**
     * Function to get ReeferDetailsTemperature
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private PITemperatureType getReeferDetailsTemperature(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsTemperature]");
        PITemperatureType keTemperatureType = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getTemperatureUOM())) {
            keTemperatureType = new PITemperatureType();
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_CEL
                    .equals(keCLineItemReeferVO.getTemperatureUOM())) {
                keTemperatureType.setUOM(TemperatureUOMTypeValues.CEL);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_FAH
                    .equals(keCLineItemReeferVO.getTemperatureUOM())) {
                keTemperatureType.setUOM(TemperatureUOMTypeValues.FAH);
            } else {
                return null;
            }

            try {
                keTemperatureType.setValue(new BigDecimal(keCLineItemReeferVO
                        .getTemperature()));
            } catch (Exception ex) {
                log.error("Exception in CBKCustomerCargoBuilder:getReeferDetailsTemperature"
                        + CIntegratorUtil.getStackTrace(ex));
            }
        }
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsTemperature]");
        return keTemperatureType;
    }

    /**
     * Function to get ReeferDetailsVentSetting
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private VentSettingValues getReeferDetailsVentSetting(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsVentSetting]");
        VentSettingValues reeferDetailsVentSetting = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getVentSetting())) {

            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_VENT_SETTING_OPEN
                    .equals(keCLineItemReeferVO.getVentSetting())) {
                reeferDetailsVentSetting = VentSettingValues.OPEN;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_VENT_SETTING_CLOSED
                    .equals(keCLineItemReeferVO.getVentSetting())) {
                reeferDetailsVentSetting = VentSettingValues.CLOSED;
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getReeferDetailsVentSetting]");
        return reeferDetailsVentSetting;
    }

    /**
     * Function to get ReeferDetailsAirFlow
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private PIAirFlowType getReeferDetailsAirFlow(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsAirFlow]");
        PIAirFlowType keAirFlowType = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getAirFlow())) {
            keAirFlowType = new PIAirFlowType();

            if (null != keCLineItemReeferVO.getAirFlowUOM()
                    && null != keCLineItemReeferVO.getAirFlow()) {
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CBF
                        .equals(keCLineItemReeferVO.getAirFlowUOM())) {
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBF);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CBM
                        .equals(keCLineItemReeferVO.getAirFlowUOM())) {
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBM);
                } else {
                    return null;
                }
                try {
                    keAirFlowType.setValue(new BigDecimal(keCLineItemReeferVO
                            .getAirFlow()));
                } catch (Exception ex) {
                    log.error("Exception in CBKCustomerCargoBuilder:getReeferDetailsAirFlow : "
                            + CIntegratorUtil.getStackTrace(ex));
                }
            }

        }
        log.debug("[Method Exit][CBKCustomerProcessor:getReeferDetailsAirFlow]");
        return keAirFlowType;
    }

    /**
     * Function to get ReeferDetails HumidificationRequested
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private IndicatorTypeValues getReeferDetailsHumidificationRequested(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsHumidificationRequested]");
        IndicatorTypeValues reeferDetailsHumidificationRequested = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                .getHumidificationRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equalsIgnoreCase(keCLineItemReeferVO
                            .getHumidificationRequested())) {
                reeferDetailsHumidificationRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getReeferDetailsHumidificationRequested]");
        return reeferDetailsHumidificationRequested;
    }

    /**
     * Function to get ReeferDetails PercentHumidity
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private PIHumidityType getReeferDetailsPercentHumidity(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsPercentHumidity]");
        PIHumidityType keHumidityType = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getPercentHumidity())) {

            keHumidityType = new PIHumidityType();
            if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                    .getPercentHumidityUOM())
                    && !CBKFeedUtil.isEmpty(keCLineItemReeferVO
                    .getPercentHumidity())) {
                try {
                    keHumidityType.setValue(new BigDecimal(keCLineItemReeferVO
                            .getPercentHumidity()));
                } catch (Exception ex) {
                    log.error("Exception in CBKCustomerCargoBuilder:getReeferDetailsPercentHumidity : "
                            + CIntegratorUtil.getStackTrace(ex));
                }
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_PERCENT_HUMIDITY_PERCENT_OF_MOISTURE_IN_AIR
                        .equalsIgnoreCase(keCLineItemReeferVO
                                .getPercentHumidityUOM())) {
                    keHumidityType
                            .setUOM(PIHumidityUOMTypeValues.PERCENT_OF_MOISTURE_IN_AIR);
                } else {
                    return null;
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getReeferDetailsPercentHumidity]");
        return keHumidityType;

    }

    /**
     * Function to get ReeferDetails GensetRequested
     *
     * @return
     */
    private IndicatorTypeValues getReeferDetailsGensetRequested(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsGensetRequested]");
        IndicatorTypeValues reeferDetailsGensetRequested = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getGensetRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equalsIgnoreCase(keCLineItemReeferVO.getGensetRequested())) {
                reeferDetailsGensetRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getReeferDetailsGensetRequested]");
        return reeferDetailsGensetRequested;
    }

    /**
     * Function to get ReeferDetails ControlledAtmosphereRequested
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private IndicatorTypeValues getReeferDetailsControlledAtmosphereRequested(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsControlledAtmosphereRequested]");
        IndicatorTypeValues reeferDetailsControlledAtmosphereRequested = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                .getControlledAtmosphereRequested())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equalsIgnoreCase(keCLineItemReeferVO
                            .getControlledAtmosphereRequested())) {
                reeferDetailsControlledAtmosphereRequested = IndicatorTypeValues.TRUE;
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getReeferDetailsControlledAtmosphereRequested]");
        return reeferDetailsControlledAtmosphereRequested;
    }

    /**
     * Function to get ReeferDetails ControlledAtmosphereSettings
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private List<PIBKControlledAtmosphereType> getReeferDetailsControlledAtmosphereSettings(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsControlledAtmosphereSettings]");
        List<PIBKControlledAtmosphereType> keBKControlledAtmosphereTypeList = null;
        if (null != keCLineItemReeferVO.getAtmosphereSettings()
                && !keCLineItemReeferVO.getAtmosphereSettings().isEmpty()) {

            List<CAtmosphereSettingsVO> atmosphereSettingsList = keCLineItemReeferVO
                    .getAtmosphereSettings();

            for (CAtmosphereSettingsVO atmosphereSettings : atmosphereSettingsList) {
                PIBKControlledAtmosphereType keBKControlledAtmosphereType = new PIBKControlledAtmosphereType();
                if (!CBKFeedUtil.isEmpty(atmosphereSettings.getGas())
                        && !CBKFeedUtil.isEmpty(atmosphereSettings.getLevel())
                        && !CBKFeedUtil.isEmpty(atmosphereSettings.getUOM())) {
                    if (null == keBKControlledAtmosphereTypeList) {
                        keBKControlledAtmosphereTypeList = new ArrayList<PIBKControlledAtmosphereType>();
                    }
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_NITROGEN
                            .equals(atmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.NITROGEN);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_OXYGEN
                            .equals(atmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.OXYGEN);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_CARBON_DIOXIDE
                            .equals(atmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.CARBON_DIOXIDE);
                    }
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS_PERCENT
                            .equals(atmosphereSettings.getUOM())) {
                        keBKControlledAtmosphereType
                                .setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
                    }

                    if (null != keBKControlledAtmosphereType.getGas()
                            && null != keBKControlledAtmosphereType.getUOM()) {
                        try {
                            keBKControlledAtmosphereType
                                    .setValue(new BigDecimal(atmosphereSettings
                                            .getLevel()));
                        } catch (Exception ex) {
                            log.error("Exception caught inside CBKCustomerCargoBuilder:getReeferDetailsControlledAtmosphereSettings "
                                    + CIntegratorUtil.getStackTrace(ex));
                        }
                        keBKControlledAtmosphereTypeList
                                .add(keBKControlledAtmosphereType);
                    }
                }

            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getReeferDetailsControlledAtmosphereSettings]");
        return keBKControlledAtmosphereTypeList;
    }

    /**
     * Function to get ReeferDetails TemperatureControlInstructions
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private String getReeferDetailsTemperatureControlInstructions(
            CLineItemReeferVO keCLineItemReeferVO) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getReeferDetailsTemperatureControlInstructions]");
        String reeferDetailsTemperatureControlInstructions = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                .getTemperatureInstruction())) {
            reeferDetailsTemperatureControlInstructions = keCLineItemReeferVO
                    .getTemperatureInstruction();
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getReeferDetailsTemperatureControlInstructions]");
        return reeferDetailsTemperatureControlInstructions;
    }

    /**
     * Function to populate CargoInnerPackage
     *
     * @param kebrInnerPackageType
     * @param bkHarmInnerPackageType
     */
    private void populateCargoInnerPackage(
            PIBRInnerPackageType kebrInnerPackageType,
            InnerPackageType bkHarmInnerPackageType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoInnerPackage]");
        if (null != bkHarmInnerPackageType.getPackageDetails()) {
            populateCargoInnerPackageDetailsType(kebrInnerPackageType,
                    bkHarmInnerPackageType.getPackageDetails());
        }
        if (null != bkHarmInnerPackageType.getInnerInnerPackage()
                && bkHarmInnerPackageType.getInnerInnerPackage().size() > 0) {
            List<com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType> innerInnerPackageTypeList = bkHarmInnerPackageType
                    .getInnerInnerPackage();
            for (com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType innerInnerPackageType : innerInnerPackageTypeList) {
                if (null != innerInnerPackageType.getPackageDetails()) {
                    PIBRInnerInnerPackageType kebrInnerInnerPackageType = new PIBRInnerInnerPackageType();
                    populateCargoInnerPackageDetailsType(
                            kebrInnerInnerPackageType,
                            innerInnerPackageType.getPackageDetails());
                    kebrInnerPackageType.getInnerInnerPackage().add(
                            kebrInnerInnerPackageType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoInnerPackage]");
    }

    /**
     * Function to populate Cargo PackageDetailsType for outer package Split
     * good details are required for outer package only Out of Gauge Details is
     * required only in booking.Hence this method is overidden in
     * CBookingCustomerProcessor to populate out of gauge details also. THis
     * method is overiden in CSOCustomerPRocessor to populate PackageMarks which
     * is required only for SO
     *
     * @param keBROuterPackageType
     * @param bkHarmPackageDetailsType
     */
    protected void populateCargoOuterPackageDetailsType(
            PIBROuterPackageType keBROuterPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoPackageDetailsType]");
        PIBRPackageDetailsType keBRPackageDetailsType = null;
        keBRPackageDetailsType = getCargoOuterInnerPackageDetailsType(bkHarmPackageDetailsType);
        if (null != keBRPackageDetailsType) {
            keBROuterPackageType.setPackageDetails(keBRPackageDetailsType);
        }
        if (null != bkHarmPackageDetailsType.getSplitGoodsDetails()) {
            if (null != bkHarmPackageDetailsType.getSplitGoodsDetails()
                    .getSplitGoods()
                    && !bkHarmPackageDetailsType.getSplitGoodsDetails()
                    .getSplitGoods().isEmpty()) {
                if (null == keBRPackageDetailsType) {
                    keBRPackageDetailsType = new PIBRPackageDetailsType();
                }
                populateCargoSplitGoodsDetails(keBRPackageDetailsType,
                        bkHarmPackageDetailsType);
            }
        }
        if (null != keBRPackageDetailsType) {
            keBROuterPackageType.setPackageDetails(keBRPackageDetailsType);
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoPackageDetailsType]");
    }

    /**
     * Function to populate Cargo PackageDetailsType for inner package Split
     * good details & out of gauge details are not required for inner packages
     * Hence both booking & SO will invoke this common method for populating
     * inner package details.This method is overidden in CSOCustomerProcessor to
     * populate package marks which is applicable only for SO.
     *
     * @param kebrInnerPackageType
     * @param bkHarmPackageDetailsType
     */
    protected void populateCargoInnerPackageDetailsType(
            PIBRInnerPackageType kebrInnerPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
        PIBRPackageDetailsType keBRPackageDetailsType = getCargoOuterInnerPackageDetailsType(bkHarmPackageDetailsType);
        if (null != keBRPackageDetailsType) {
            kebrInnerPackageType.setPackageDetails(keBRPackageDetailsType);
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
    }

    /**
     * Function to populate Cargo PackageDetailsType for inner inner package
     * Split good details & out of gauge details are not required for inner
     * packages Hence both booking & SO will invoke this common method for
     * populating inner package details.This method is overidden in
     * CSOCustomerProcessor to populate package marks which is applicable only
     * for SO.
     *
     * @param kebrInnerInnerPackageType
     * @param bkHarmPackageDetailsType
     */
    protected void populateCargoInnerPackageDetailsType(
            PIBRInnerInnerPackageType kebrInnerInnerPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
        PIBRPackageDetailsType kebrPackageDetailsType = getCargoOuterInnerPackageDetailsType(bkHarmPackageDetailsType);
        if (null != kebrPackageDetailsType) {
            kebrInnerInnerPackageType.setPackageDetails(kebrPackageDetailsType);
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
    }

    /**
     * Function to get Cargo PackageDetailsType This function includes the
     * package information that is required in both inner and outer packages
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private PIBRPackageDetailsType getCargoOuterInnerPackageDetailsType(
            PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoOuterInnerPackageDetailsType]");
        PIBRPackageDetailsType keBRPackageDetailsType = null;
        Integer packageCount = getCargoPackageCount(bkHarmPackageDetailsType);
        if (null != packageCount) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType.setPackageCount(packageCount);
        }
        PIPackageTypeType kePackageTypeType = getCargoPackageType(bkHarmPackageDetailsType);
        if (null != kePackageTypeType) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType.setPackageType(kePackageTypeType);
        }
        String cargoGoodsDescription = getCargoGoodsDescription(bkHarmPackageDetailsType);
        if (null != cargoGoodsDescription) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType.setGoodsDescription(cargoGoodsDescription);
        }
        GoodsClassification keBRGoodsClassification = getCargoGoodsClassification(bkHarmPackageDetailsType);
        if (null != keBRGoodsClassification) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType
                    .setGoodsClassification(keBRGoodsClassification);
        }
        PIWeightType keWeightType = getCargoGoodsGrossWeight(bkHarmPackageDetailsType);
        if (null != keWeightType) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType.setGoodsGrossWeight(keWeightType);
        }
        PIVolumeType keVolumeType = getCargoGoodsGrossVolume(bkHarmPackageDetailsType);
        if (null != keVolumeType) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType.setGoodsGrossVolume(keVolumeType);
        }
        GoodsReferences goodsReferences = getCargoGoodsReferences(bkHarmPackageDetailsType);
        if (null != goodsReferences) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType.setGoodsReferences(goodsReferences);
        }
        PIBRHazardousDetailsType keBRHazardousDetailsType = getCargoHazardousDetails(bkHarmPackageDetailsType);
        if (null != keBRHazardousDetailsType) {
            keBRPackageDetailsType = getObject(PIBRPackageDetailsType.class,
                    keBRPackageDetailsType);
            keBRPackageDetailsType.getHazardousDetails().add(
                    keBRHazardousDetailsType);
        }
        return keBRPackageDetailsType;
    }

    /**
     * Function to populate Cargo PackageCount
     *
     * @param keBRPackageDetailsType
     * @param bkHarmPackageDetailsType
     */
    private void populateCargoSplitGoodsDetails(
            PIBRPackageDetailsType keBRPackageDetailsType,
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoSplitGoodsDetails]");
        if (null != bkHarmPackageDetailsType
                && null != bkHarmPackageDetailsType.getSplitGoodsDetails()
                && null != bkHarmPackageDetailsType.getSplitGoodsDetails()
                .getSplitGoods()
                && bkHarmPackageDetailsType.getSplitGoodsDetails()
                .getSplitGoods().size() > 0) {
            List<SplitGoodsType> bkHarmSplitGoodsTypeList = bkHarmPackageDetailsType
                    .getSplitGoodsDetails().getSplitGoods();

            for (SplitGoodsType bkHarmsplitGoodsType : bkHarmSplitGoodsTypeList) {

                if (null != bkHarmsplitGoodsType) {
                    PISplitGoodsType keSplitGoodsType = null;
                    String splitGoodsEquipmentIdentifier = getSplitGoodsEquipmentIdentifier(bkHarmsplitGoodsType);
                    if (null != splitGoodsEquipmentIdentifier) {
                        keSplitGoodsType = getObject(PISplitGoodsType.class,
                                keSplitGoodsType);
                        keSplitGoodsType
                                .setEquipmentIdentifier(splitGoodsEquipmentIdentifier);
                    }

                    String splitGoodsPackageCount = getSplitGoodsPackageCount(bkHarmsplitGoodsType);
                    if (null != splitGoodsPackageCount) {
                        keSplitGoodsType = getObject(PISplitGoodsType.class,
                                keSplitGoodsType);
                        try {
                            keSplitGoodsType.setPackageCount(Integer.parseInt(
                                    splitGoodsPackageCount));
                        } catch (Exception ex) {
                            log.error("Exception caught inside CBKCustomerCargoBuilder:populateCargoSplitGoodsDetails : "
                                    + CUtil.getStackTrace(ex));
                        }
                    }
                    PIWeightType keWeightType = getSplitGoodsGrossWeight(bkHarmsplitGoodsType);
                    if (null != keWeightType) {
                        keSplitGoodsType = getObject(PISplitGoodsType.class,
                                keSplitGoodsType);
                        keSplitGoodsType.setGrossWeight(keWeightType);
                    }
                    PIVolumeType keVolumeType = getSplitGoodsGrossVolume(bkHarmsplitGoodsType);
                    if (null != keVolumeType) {
                        keSplitGoodsType = getObject(PISplitGoodsType.class,
                                keSplitGoodsType);
                        keSplitGoodsType.setGrossVolume(keVolumeType);
                    }
                    if (null != keSplitGoodsType) {
                        if (null == keBRPackageDetailsType
                                .getSplitGoodsDetails()) {
                            keBRPackageDetailsType
                                    .setSplitGoodsDetails(new SplitGoodsDetails());
                        }
                        keBRPackageDetailsType.getSplitGoodsDetails()
                                .getSplitGoods().add(keSplitGoodsType);
                    }

                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoSplitGoodsDetails]");
    }

    /**
     * Function to get Cargo PackageCount
     *
     * @param bkHarmsplitGoodsType
     * @return
     */
    private String getSplitGoodsEquipmentIdentifier(
            SplitGoodsType bkHarmsplitGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getSplitGoodsEquipmentIdentifier]");
        String splitGoodsEquipmentIdentifier = null;
        if (!CBKFeedUtil.isEmpty(bkHarmsplitGoodsType.getEquipmentIdentifier())) {
            splitGoodsEquipmentIdentifier = bkHarmsplitGoodsType
                    .getEquipmentIdentifier();
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getSplitGoodsEquipmentIdentifier]");
        return splitGoodsEquipmentIdentifier;

    }

    /**
     * Function to get Cargo PackageCount
     *
     * @param bkHarmsplitGoodsType
     * @return
     */
    private String getSplitGoodsPackageCount(SplitGoodsType bkHarmsplitGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getSplitGoodsPackageCount]");
        String splitGoodsPackageCount = null;
        if (!CBKFeedUtil.isEmpty(bkHarmsplitGoodsType.getPackageCount())) {
            try {
                splitGoodsPackageCount = bkHarmsplitGoodsType.getPackageCount();
            } catch (NumberFormatException e) {
                log.error("Exception in  populateSplitGoodsPackageCount "
                        + e.getMessage());
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getSplitGoodsPackageCount]");
        return splitGoodsPackageCount;
    }

    /**
     * Function to get split goods gross weight Map 'LBS' to 'LBR'
     *
     * @param bkHarmsplitGoodsType
     * @return
     */
    private PIWeightType getSplitGoodsGrossWeight(
            SplitGoodsType bkHarmsplitGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getSplitGoodsGrossWeight]");
        PIWeightType keWeightType = null;
        if (!CBKFeedUtil.isEmpty(bkHarmsplitGoodsType.getGrossWeight())) {
            MeasurementType bkHarmMeasurementType = bkHarmsplitGoodsType
                    .getGrossWeight();
            keWeightType = new CBookingCustomerMeasurementTypeBuilder()
                    .getWeight(bkHarmMeasurementType);

        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getSplitGoodsGrossWeight]");
        return keWeightType;
    }

    /**
     * Function to get split goods gross volume Map 'CBM' to 'MTQ' Map 'CFT' to
     * 'FTQ'
     *
     * @param bkHarmsplitGoodsType
     * @return
     */
    private PIVolumeType getSplitGoodsGrossVolume(
            SplitGoodsType bkHarmsplitGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getSplitGoodsGrossVolume]");
        PIVolumeType keVolumeType = null;
        if (!CBKFeedUtil.isEmpty(bkHarmsplitGoodsType.getGrossVolume())) {
            MeasurementType bkHarmMeasurementType = bkHarmsplitGoodsType
                    .getGrossVolume();
            keVolumeType = new CBookingCustomerMeasurementTypeBuilder()
                    .getVolume(bkHarmMeasurementType);

        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getSplitGoodsGrossVolume]");
        return keVolumeType;
    }

    /**
     * Function to get Cargo PackageCount
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private Integer getCargoPackageCount(
            PackageDetailsType bkHarmPackageDetailsType) {
        Integer packageCount = null;
        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoPackageCount]");
        if (null != bkHarmPackageDetailsType.getPackageCount()) {
            try {
                packageCount = Integer.parseInt(bkHarmPackageDetailsType
                        .getPackageCount());
            } catch (NumberFormatException e) {
                log.error("Exception caught in getCargoPackageCount"
                        + e.getMessage());
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getCargoPackageCount]");
        return packageCount;
    }

    /**
     * Function to get Cargo Package Type
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private PIPackageTypeType getCargoPackageType(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoPackageDetailsType]");
        PIPackageTypeType kePackageTypeType = null;
        if (null != bkHarmPackageDetailsType.getPackageType()
                && bkHarmPackageDetailsType.getPackageType().size() > 0) {
            List<StringAttributeCodeType> bkHarmPackageTypeList = bkHarmPackageDetailsType
                    .getPackageType();
            kePackageTypeType = new PIPackageTypeType();
            for (StringAttributeCodeType bkHarmPackageType : bkHarmPackageTypeList) {
                if (!CBKFeedUtil.isEmpty(bkHarmPackageType.getCode())
                        && !CBKFeedUtil.isEmpty(bkHarmPackageType.getValue())) {
                    kePackageTypeType.setCode(bkHarmPackageType.getCode());
                    kePackageTypeType.setValue(bkHarmPackageType.getValue());
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getCargoPackageDetailsType]");
        return kePackageTypeType;
    }

    /**
     * Function to get Cargo GoodsDescription
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private String getCargoGoodsDescription(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoGoodsDescription]");
        String cargoGoodsDescription = null;
        if (null != bkHarmPackageDetailsType.getGoodsDescription()
                && !bkHarmPackageDetailsType.getGoodsDescription().isEmpty()) {
            cargoGoodsDescription = CBKFeedUtil
                    .concatWithSpace(bkHarmPackageDetailsType
                            .getGoodsDescription());

        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getCargoGoodsDescription]");
        return cargoGoodsDescription;
    }

    /**
     * Function to get Cargo GoodsClassification
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private GoodsClassification getCargoGoodsClassification(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoGoodsClassification]");
        GoodsClassification keBRGoodsClassification = null;
        if (null != bkHarmPackageDetailsType.getGoodsClassification()
                && null != bkHarmPackageDetailsType.getGoodsClassification()
                .getClassification()
                && !bkHarmPackageDetailsType.getGoodsClassification()
                .getClassification().isEmpty()) {
            keBRGoodsClassification = new PIBRPackageDetailsType.GoodsClassification();
            populateClassification(keBRGoodsClassification,
                    bkHarmPackageDetailsType.getGoodsClassification()
                            .getClassification());
            if (keBRGoodsClassification.getClassification().isEmpty())
                return null;
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getCargoGoodsClassification]");
        return keBRGoodsClassification;
    }

    /**
     * Function to populate Classification
     *
     * @param goodsClassification
     * @param bkHarmClassificationList
     */
    private void populateClassification(
            GoodsClassification goodsClassification,
            List<StringAttributeTypeType> bkHarmClassificationList) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateClassification]");
        for (StringAttributeTypeType bkHarmClassification : bkHarmClassificationList) {
            if (!CBKFeedUtil.isEmpty(bkHarmClassification.getType())
                    && !CBKFeedUtil.isEmpty(bkHarmClassification.getValue())) {
                PIBKClassificationType keBKClassificationType = new PIBKClassificationType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CARGO_SCHEDB
                        .equals(bkHarmClassification.getType())) {
                    keBKClassificationType
                            .setType(PIBKClassificationTypeValues.SCHED_B);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CARGO_WCO
                        .equals(bkHarmClassification.getType())) {
                    keBKClassificationType
                            .setType(PIBKClassificationTypeValues.WCO);
                } else {
                    continue; // If type is not set, don't set the value
                }
                keBKClassificationType
                        .setValue(bkHarmClassification.getValue());
                goodsClassification.getClassification().add(
                        keBKClassificationType);
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateClassification]");
    }

    /**
     * Function to get Cargo GoodsGrossWeight
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    protected PIWeightType getCargoGoodsGrossWeight(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoGoodsGrossWeight]");
        PIWeightType keWeightType = null;
        if (null != bkHarmPackageDetailsType.getGoodsGrossWeight()
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossWeight().getUOM())
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossWeight().getValue())) {
            keWeightType = new PIWeightType();
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM
                    .equals(bkHarmPackageDetailsType.getGoodsGrossWeight()
                            .getUOM())) {
                keWeightType.setUOM(WeightUOMTypeValues.KGM);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_LBS
                    .equals(bkHarmPackageDetailsType.getGoodsGrossWeight()
                            .getUOM())) {
                keWeightType.setUOM(WeightUOMTypeValues.LBR);
            } else {
                return null; // If type is not set, don't set the value
            }
            try {
                keWeightType.setValue(new BigDecimal(bkHarmPackageDetailsType
                        .getGoodsGrossWeight().getValue()));
            } catch (Exception ex) {
                log.error("Exception caught inside CBKCustomerCargoBuilder:getCargoGoodsGrossWeight "
                        + CIntegratorUtil.getStackTrace(ex));
            }

        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getCargoGoodsGrossWeight]");
        return keWeightType;
    }

    /**
     * Function to get Cargo GoodsGrossVolume
     *
     * @param bkHarmPackageDetailsType
     * @return
     */

    protected PIVolumeType getCargoGoodsGrossVolume(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoGoodsGrossVolume]");
        PIVolumeType keVolumeType = null;
        if (null != bkHarmPackageDetailsType.getGoodsGrossVolume()
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossVolume().getUOM())
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossVolume().getValue())) {

            keVolumeType = new PIVolumeType();
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_CBM
                    .equals(bkHarmPackageDetailsType.getGoodsGrossVolume()
                            .getUOM())) {
                keVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_CFT
                    .equals(bkHarmPackageDetailsType.getGoodsGrossVolume()
                            .getUOM())) {
                keVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
            } else {
                return null;
            }
            try {
                keVolumeType.setValue(new BigDecimal(bkHarmPackageDetailsType
                        .getGoodsGrossVolume().getValue()));
            } catch (Exception ex) {
                log.error("Exception caught inside CBKCustomerCargoBuilder:getCargoGoodsGrossVolume "
                        + CIntegratorUtil.getStackTrace(ex));
            }

        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getCargoGoodsGrossVolume]");
        return keVolumeType;
    }

    /**
     * Function to get Cargo GoodsReferences
     *
     * @param bkHarmPackageDetailsType
     * @return
     */

    private PIBRPackageDetailsType.GoodsReferences getCargoGoodsReferences(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:getCargoGoodsReferences]");
        GoodsReferences goodsReference = null;
        if (null != bkHarmPackageDetailsType.getGoodsReferences()) {
            List<PIBKGoodsReferenceType> keBKGoodsReferenceTypeList = getCargoReference(bkHarmPackageDetailsType
                    .getGoodsReferences());
            if (keBKGoodsReferenceTypeList != null
                    && !keBKGoodsReferenceTypeList.isEmpty()) {
                goodsReference = new PIBRPackageDetailsType.GoodsReferences();
                goodsReference.getReference()
                        .addAll(keBKGoodsReferenceTypeList);
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:getCargoGoodsReferences]");
        return goodsReference;
    }

    /**
     * Function to populate CargoReference
     */
    private List<PIBKGoodsReferenceType> getCargoReference(
            ReferencesType bkHarmGoodsReferenceType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateCargoReference]");
        List<PIBKGoodsReferenceType> keBKGoodsReferenceTypeList = null;

        if (null != bkHarmGoodsReferenceType.getReference()
                && !bkHarmGoodsReferenceType.getReference().isEmpty()) {

            for (ReferenceType bkHarmCargoGoodsReferenceType : bkHarmGoodsReferenceType
                    .getReference()) {

                if (!CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType
                        .getType())
                        && !CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType
                        .getValue())) {
                    PIBKGoodsReferenceType keBKGoodsReferenceType = new PIBKGoodsReferenceType();

                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_EXPORT_LICENSE_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        if (!CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType
                                .getExpiryDate())) {
                            keBKGoodsReferenceType
                                    .setExpiryDate(bkHarmCargoGoodsReferenceType
                                            .getExpiryDate());
                        }
                        if (!CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType
                                .getIssueDate())) {
                            keBKGoodsReferenceType
                                    .setIssueDate(bkHarmCargoGoodsReferenceType
                                            .getIssueDate());
                        }
                        if (null != bkHarmCargoGoodsReferenceType
                                .getExpiryDate()
                                || null != bkHarmCargoGoodsReferenceType
                                .getIssueDate()) {
                            keBKGoodsReferenceType
                                    .setDateFormat(PIDateFormatValues.CCYYMMDD);
                            keBKGoodsReferenceType
                                    .setType(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER);
                        }
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_STOCK_KEEPING_UNIT
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.STOCK_KEEPING_UNIT);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER);
                    } else { // other references need not be mapped
                        continue;
                    }
                    keBKGoodsReferenceType
                            .setValue(bkHarmCargoGoodsReferenceType.getValue());
                    if (null == keBKGoodsReferenceTypeList) {
                        keBKGoodsReferenceTypeList = new ArrayList<PIBKGoodsReferenceType>();
                    }
                    keBKGoodsReferenceTypeList.add(keBKGoodsReferenceType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateCargoReference]");
        return keBKGoodsReferenceTypeList;
    }

    /**
     * Function to populate HazardousGoods IMDGPageNumber
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsIMDGPageNumber(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsIMDGPageNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getIMDGPageNumber())) {
            keBRHazardousGoodsType.setIMDGPageNumber(bkHazardousGoodsType
                    .getIMDGPageNumber());
        }
        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsIMDGPageNumber]");
    }

    /**
     * Function to populate HazardousGoods UNDGNumber
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsUNDGNumber(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsUNDGNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getUNDGNumber())) {
            try {
                keBRHazardousGoodsType.setUNDGNumber(new BigInteger(
                        bkHazardousGoodsType.getUNDGNumber()));
            } catch (Exception ex) {
                log.error("Exception caught inside CBKCustomerCargoBuilder:populateHazardousGoodsUNDGNumber" +
                        CUtil.getStackTrace(ex));
            }
        }
        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsUNDGNumber]");
    }

    /**
     * Function to populate HazardousGoods IMOClassCode
     */
    protected void populateHazardousGoodsIMOClassCode(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHarmHazardousGoodsIMOClassCode) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsIMOClassCode]");
        if (null != bkHarmHazardousGoodsIMOClassCode.getIMOClassCode()
                && bkHarmHazardousGoodsIMOClassCode.getIMOClassCode().size() > 0) {
            List<String> imoClassCodeList = bkHarmHazardousGoodsIMOClassCode.getIMOClassCode();
            for (String imoClassCode : imoClassCodeList) {
                if (!CBKFeedUtil.isEmpty(imoClassCode)) {
                    keBRHazardousGoodsType.getIMOClassCode().add(imoClassCode);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsIMOClassCode]");
    }

    /**
     * Function to populate HazardousGoods PackingGroupCode
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsPackingGroupCode(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsPackingGroupCode]");
        if (null != bkHazardousGoodsType.getPackingGroupCode()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GREAT_DANGER
                    .equals(bkHazardousGoodsType.getPackingGroupCode())) {
                keBRHazardousGoodsType
                        .setPackingGroupCode(PackingGroupCodeTypeValues.GREAT_DANGER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MEDIUM_DANGER
                    .equals(bkHazardousGoodsType.getPackingGroupCode())) {
                keBRHazardousGoodsType
                        .setPackingGroupCode(PackingGroupCodeTypeValues.MEDIUM_DANGER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MINOR_DANGER
                    .equals(bkHazardousGoodsType.getPackingGroupCode())) {
                keBRHazardousGoodsType
                        .setPackingGroupCode(PackingGroupCodeTypeValues.MINOR_DANGER);
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsPackingGroupCode]");
    }

    /**
     * Function to populate HazardousGoods ProperShippingName
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsProperShippingName(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsProperShippingName]");
        if (null != bkHazardousGoodsType.getProperShippingName()
                && bkHazardousGoodsType.getProperShippingName().size() > 0) {

            keBRHazardousGoodsType.setProperShippingName(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getProperShippingName()));
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsProperShippingName]");
    }

    /**
     * Function to populate HazardousGoods FlashPointTemperature
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsFlashPointTemperature(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsFlashPointTemperature]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getFlashpointTemperature())) {
            PITemperatureType keTemperatureType = new PITemperatureType();
            if (null != bkHazardousGoodsType.getFlashpointTemperature()
                    .getUOM()
                    && null != bkHazardousGoodsType.getFlashpointTemperature()
                    .getValue()) {

                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TEMP_CEL
                        .equals(bkHazardousGoodsType.getFlashpointTemperature()
                                .getUOM())) {
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.CEL);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TEMP_FAH
                        .equals(bkHazardousGoodsType.getFlashpointTemperature()
                                .getUOM())) {
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.FAH);
                }
                if (null != keTemperatureType.getUOM()) {
                    try {
                        keTemperatureType.setValue(new BigDecimal(
                                bkHazardousGoodsType.getFlashpointTemperature()
                                        .getValue()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBKCustomerCargoBuilder:populateHazardousGoodsFlashPointTemperature "
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    keBRHazardousGoodsType
                            .setFlashpointTemperature(keTemperatureType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsFlashPointTemperature]");
    }

    /**
     * Function to populateHazardousGoodsEMSNumber
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsEMSNumber(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsEMSNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getEMSNumber())) {
            keBRHazardousGoodsType.setEMSNumber(bkHazardousGoodsType
                    .getEMSNumber());
        }
        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsEMSNumber]");
    }

    /**
     * Function to populate HazardousGoodsTremCardNumber
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsTremCardNumber(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsTremCardNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getTremCardNumber())) {
            keBRHazardousGoodsType.setTremCardNumber(bkHazardousGoodsType
                    .getTremCardNumber());
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsTremCardNumber]");

    }

    /**
     * Function to populate HazardousGoods PlacardInformation
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    protected void populateHazardousGoodsPlacardInformation(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsPlacardInformation]");
        if (null != bkHazardousGoodsType.getPlacardInformation()
                && bkHazardousGoodsType.getPlacardInformation().size() > 0) {
            keBRHazardousGoodsType.setPlacardInformation(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getPlacardInformation()));
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsPlacardInformation]");
    }

    /**
     * Function to populate HazardousGoods HazardousGoodsComments
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    protected void populateHazardousGoodsHazardousGoodsComments(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsHazardousGoodsComments]");
        if (null != bkHazardousGoodsType.getHazardousGoodsComments()
                && bkHazardousGoodsType.getHazardousGoodsComments().size() > 0) {
            keBRHazardousGoodsType.setHazardousGoodsComments(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getHazardousGoodsComments()));
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsHazardousGoodsComments]");
    }

    /**
     * Function to populate HazardousGoods HazardousGoodsContacts
     *
     * @param keBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    protected void populateHazardousGoodsHazardousGoodsContacts(
            PIBRHazardousGoodsType keBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsHazardousGoodsContacts]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getContacts())
                && null != bkHazardousGoodsType.getContacts().getContact()
                && bkHazardousGoodsType.getContacts().getContact().size() > 0) {
            PIBKHazardousGoodsContactsType keBKHazardousGoodsContactsType = new PIBKHazardousGoodsContactsType();
            PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
            List<ContactType> bkHarmContactTypeList = bkHazardousGoodsType
                    .getContacts().getContact();
            for (ContactType contactType : bkHarmContactTypeList) {
                populateHazardousGoodsContactName(keHazardousGoodsContactType,
                        contactType);
                populateHazardousGoodsContactPhone(keHazardousGoodsContactType,
                        contactType);
                keBKHazardousGoodsContactsType.getContact().add(
                        keHazardousGoodsContactType);
            }
            keBRHazardousGoodsType
                    .setHazardousGoodsContacts(keBKHazardousGoodsContactsType);
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsHazardousGoodsContacts]");

    }

    /**
     * Function to populate HazardousGoods ContactPhone
     *
     * @param keHazardousGoodsContactType
     * @param contactType
     */

    protected void populateHazardousGoodsContactPhone(
            PIHazardousGoodsContactType keHazardousGoodsContactType,
            ContactType contactType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsContactPhone]");
        if (null != contactType.getCommunicationDetails().getPhone()
                && !contactType.getCommunicationDetails().getPhone().isEmpty()) {
            List<String> phoneList = contactType.getCommunicationDetails()
                    .getPhone();
            for (String phone : phoneList) {
                keHazardousGoodsContactType.setPhone(phone);
            }

        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsContactPhone]");
    }

    /**
     * Function to populate HazardousGoods ContactName
     *
     * @param keHazardousGoodsContactType
     * @param contactType
     */
    protected void populateHazardousGoodsContactName(
            PIHazardousGoodsContactType keHazardousGoodsContactType,
            ContactType contactType) {

        log.debug("[Method Entry][CBKCustomerCargoBuilder:populateHazardousGoodsContactName]");
        if (null != contactType.getName() && contactType.getName().size() > 0) {
            List<String> bkHarmContactNameList = contactType.getName();
            for (String contactName : bkHarmContactNameList) {
                keHazardousGoodsContactType.setName(contactName);
            }
        }
        log.debug("[Method Exit][CBKCustomerCargoBuilder:populateHazardousGoodsContactName]");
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
